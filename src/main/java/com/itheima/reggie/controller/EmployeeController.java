package com.itheima.reggie.controller;

import com.itheima.reggie.common.BusinessException;
import com.itheima.reggie.common.R;
import com.itheima.reggie.common.Result;
import com.itheima.reggie.common.ResultCode;
import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 员工管理控制器（包含登录与退出功能）
 */
@Slf4j
@RestController
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    /**
     * 员工登录
     */
    @PostMapping("/employee/login")
    public Result<Employee> login(HttpServletRequest request, @RequestBody Employee employee) {
        // 1. 空用户名或空密码 -> code 400
        if (employee == null || !org.springframework.util.StringUtils.hasText(employee.getUsername())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户名不能为空");
        }
        if (!org.springframework.util.StringUtils.hasText(employee.getPassword())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "密码不能为空");
        }

        // 2. 调用原有登录逻辑校验账号与密码
        R<Employee> r = employeeService.login(employee.getUsername().trim(), employee.getPassword());
        if (r.getCode() != 1) {
            // 错误密码 / 账号异常 -> code 4001
            throw new BusinessException(ResultCode.PASSWORD_ERROR, r.getMsg());
        }

        // 3. 登录成功 -> code 200
        request.getSession().setAttribute("employee", r.getData().getId());
        return Result.success(r.getData());
    }

    /**
     * 员工退出
     */
    @PostMapping("/employee/logout")
    public R<String> logout(HttpServletRequest request) {
        request.getSession().removeAttribute("employee");
        return R.success("退出成功");
    }

    /**
     * 修改密码（校验：必须包含大写字母、小写字母、数字和特殊符号）
     */
    @PostMapping("/employee/updatePassword")
    public R<String> updatePassword(HttpServletRequest request, @RequestBody java.util.Map<String, String> body) {
        Long empId = (Long) request.getSession().getAttribute("employee");
        if (empId == null) {
            return R.error("NOTLOGIN");
        }
        String newPwd = body.get("newPassword");
        if (newPwd == null || !newPwd.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).+$")) {
            return R.error("新密码必须包含大写字母、小写字母、数字和特殊符号");
        }
        Employee emp = employeeService.getById(empId);
        emp.setPassword(org.springframework.util.DigestUtils.md5DigestAsHex(newPwd.getBytes()));
        employeeService.updateById(emp);
        return R.success("密码修改成功");
    }

    /**
     * 按编号查询员工
     */
    @GetMapping("/admin/employee/{id}")
    public Result<Employee> getById(@PathVariable Long id) {
        Employee employee = employeeService.getById(id);
        if (employee != null) {
            employee.setPassword(null);
        }
        return Result.success(employee);
    }

    /**
     * 根据 name 和 status 条件查询员工列表（都不传则全查）
     */
    @GetMapping("/admin/employees")
    public Result<List<Employee>> list(@RequestParam(required = false) String name,
                                       @RequestParam(required = false) Integer status) {
        return Result.success(employeeService.getByNameAndStatus(name, status));
    }

    /**
     * 批量停用员工
     */
    @PutMapping("/admin/employees/disable")
    public Result<Void> disable(@RequestBody(required = false) List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error(ResultCode.BAD_REQUEST);
        }
        employeeService.disableByIds(ids);
        return Result.success();
    }
}