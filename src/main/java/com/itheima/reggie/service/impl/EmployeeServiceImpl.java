package com.itheima.reggie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.reggie.common.BusinessException;
import com.itheima.reggie.common.R;
import com.itheima.reggie.common.ResultCode;
import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.mapper.EmployeeMapper;
import com.itheima.reggie.service.EmployeeService;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class EmployeeServiceImpl extends ServiceImpl<EmployeeMapper, Employee> implements EmployeeService {

    private static final int MAX_FAIL = 5;
    private static final long LOCK_MILLIS = 5 * 60 * 1000L;
    private final ConcurrentHashMap<String, Integer> failCountMap = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> lockUntilMap = new ConcurrentHashMap<>();

    @Override
    public R<Employee> login(String username, String password) {
        if (username == null || password == null) {
            return R.error("用户名或密码错误");
        }

        // 1. 检查是否处于 5 分钟锁定期内
        Long lockUntil = lockUntilMap.get(username);
        if (lockUntil != null) {
            if (System.currentTimeMillis() < lockUntil) {
                return R.error("失败次数过多，账号已锁定，请 5 分钟后再试");
            }
            lockUntilMap.remove(username);
            failCountMap.remove(username);
        }

        // 2. MD5 加密后查询数据库比对
        String md5Pwd = DigestUtils.md5DigestAsHex(password.getBytes());
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Employee::getUsername, username);
        Employee emp = this.getOne(wrapper);

        if (emp == null || !emp.getPassword().equals(md5Pwd)) {
            int count = failCountMap.merge(username, 1, Integer::sum);
            if (count >= MAX_FAIL) {
                lockUntilMap.put(username, System.currentTimeMillis() + LOCK_MILLIS);
                return R.error("连续失败 5 次，账号已锁定 5 分钟");
            }
            return R.error("用户名或密码错误（还剩 " + (MAX_FAIL - count) + " 次机会）");
        }

        // 3. 检查账号是否禁用
        if (emp.getStatus() == 0) {
            return R.error("账号已禁用");
        }

        // 4. 登录成功清零失败次数
        failCountMap.remove(username);
        lockUntilMap.remove(username);
        return R.success(emp);
    }

    @Override
    public List<Employee> getByNameAndStatus(String name, Integer status) {
        List<Employee> list = this.baseMapper.getByNameAndStatus(name, status);
        if (list != null) {
            for (Employee emp : list) {
                emp.setPassword(null);
            }
        }
        return list;
    }

    @Override
    public int disableByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "员工ID列表不能为空");
        }
        return this.baseMapper.disableByIds(ids);
    }
}