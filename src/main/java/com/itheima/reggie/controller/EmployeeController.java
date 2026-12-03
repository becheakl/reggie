package com.itheima.reggie.controller;

import com.itheima.reggie.common.R;
import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * 员工管理控制器（包含登录与退出功能）
 */
@Slf4j
@RestController
@RequestMapping("/employee")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    /**
     * 员工登录
     */
    @PostMapping("/login")
    public R<Employee> login(HttpServletRequest request, @RequestBody Employee employee) {
        R<Employee> result = employeeService.login(employee.getUsername(), employee.getPassword());
        if (result.getCode() == 1) {
            request.getSession().setAttribute("employee", result.getData().getId());
        }
        return result;
    }

    /**
     * 员工退出
     */
    @PostMapping("/logout")
    public R<String> logout(HttpServletRequest request) {
        request.getSession().removeAttribute("employee");
        return R.success("退出成功");
    }
    /**
     * 修改密码（校验：必须包含大写字母、小写字母、数字和特殊符号）
     */
    @PostMapping("/updatePassword")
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
}