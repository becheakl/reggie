package com.itheima.reggie.common;

import org.springframework.stereotype.Component;

/**
 * 员工密码复杂性校验策略：必须同时包含英文字母和数字
 */
@Component
public class EmployeePasswordPolicy {

    private static final String LETTER_AND_DIGIT_REGEX = "^(?=.*[A-Za-z])(?=.*\\d).+$";

    public boolean isValid(String password) {
        return password != null && password.matches(LETTER_AND_DIGIT_REGEX);
    }

    public void validate(String password) {
        if (!isValid(password)) {
            throw new CustomException("密码复杂性太低，必须同时包含英文字母和数字");
        }
    }
}