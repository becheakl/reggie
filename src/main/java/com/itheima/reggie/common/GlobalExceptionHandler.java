package com.itheima.reggie.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLIntegrityConstraintViolationException;

/**
 * 全局异常处理
 */
@ControllerAdvice(annotations = {RestController.class, Controller.class})
@ResponseBody
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(SQLIntegrityConstraintViolationException.class)
    public R<String> exceptionHandler(SQLIntegrityConstraintViolationException ex) {
        log.error(ex.getMessage());
        if (ex.getMessage().contains("Duplicate entry")) {
            String[] split = ex.getMessage().split(" ");
            String msg = split[2] + "已存在";
            return R.error(msg);
        }
        return R.error("未知错误");
    }

    @ExceptionHandler(CustomException.class)
    public R<String> exceptionHandler(CustomException ex) {
        log.error(ex.getMessage());
        return R.error(ex.getMessage());
    }

    /**
     * 业务异常（如密码错误 4001、参数缺失 400）
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException ex)
    {
        log.warn(
                "业务异常: code={}, msg={}"
                , ex.getCode(), ex.getMessage());
        return
                Result.error(ex.getCode(), ex.getMessage());
    }

    /**
     * 参数校验 / 非法参数异常 -> 400
     */
    @ExceptionHandler({
            IllegalArgumentException.class,
            MethodArgumentNotValidException.class,
            HttpMessageNotReadableException.class
    })
    public Result<Void> handleBadRequest(Exception ex)
    {
        log.warn(
                "参数异常: {}"
                , ex.getMessage());
        return
                Result.error(ResultCode.BAD_REQUEST, ex.getMessage());
    }

    /**
     * 兜底未知异常 -> 500
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception ex)
    {
        log.error(
                "系统异常"
                , ex);
        return
                Result.error(ResultCode.INTERNAL_ERROR);
    }
}
