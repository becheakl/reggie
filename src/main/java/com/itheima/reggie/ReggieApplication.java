package com.itheima.reggie;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.reggie.common.EmployeePasswordPolicy;
import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.context.annotation.Bean;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.util.DigestUtils;
import com.itheima.reggie.common.BaseContext;
import java.time.LocalDateTime;

@Slf4j
@SpringBootApplication
@ServletComponentScan
@EnableTransactionManagement
public class ReggieApplication {
    public static void main(String[] args) {
        SpringApplication.run(ReggieApplication.class, args);
        log.info("项目启动成功...");
    }

    @Bean
    public CommandLineRunner initAdminPassword(EmployeeService employeeService,
                                               EmployeePasswordPolicy passwordPolicy) {
        return args -> {
            String initPwd = "admin123";
            passwordPolicy.validate(initPwd); // 校验必须包含英文字母和数字
            String initMd5 = DigestUtils.md5DigestAsHex(initPwd.getBytes());
            String oldWeakMd5 = DigestUtils.md5DigestAsHex("123456".getBytes());

            try {
                BaseContext.setCurrentId(1L); // 启动初始化时提供默认操作人ID

                LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(Employee::getUsername, "admin");
                Employee admin = employeeService.getOne(wrapper);

                if (admin == null) {
                    admin = new Employee();
                    admin.setId(1L);
                    admin.setName("管理员");
                    admin.setUsername("admin");
                    admin.setPassword(initMd5);
                    admin.setPhone("13812312312");
                    admin.setSex("1");
                    admin.setIdNumber("110101199001010047");
                    admin.setStatus(1);
                    employeeService.save(admin);
                } else if (oldWeakMd5.equals(admin.getPassword())) {
                    admin.setPassword(initMd5);
                    employeeService.updateById(admin);
                }
            } finally {
                BaseContext.removeCurrentId();
            }
        };
    }
}