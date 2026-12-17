package com.itheima.reggie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.reggie.common.R;
import com.itheima.reggie.entity.Employee;

import java.util.List;

public interface EmployeeService extends IService<Employee> {

    R<Employee> login(String username, String password);

    List<Employee> getByNameAndStatus(String name, Integer status);

    int disableByIds(List<Long> ids);
}