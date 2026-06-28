package com.example.demo;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import vo.Result;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.util.HashMap;
import java.util.Map;

/**
 * 全局异常处理器
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理 @RequestParam 和 @PathVariable 参数校验异常
     * 当使用 @Validated 注解时，参数校验失败会抛出此异常
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Map<String, String>> handleConstraintViolationException(ConstraintViolationException ex) {
        Map<String, String> errors = new HashMap<>();
        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            // 获取参数名（去掉方法名前缀）
            String fieldName = violation.getPropertyPath().toString();
            if (fieldName.contains(".")) {
                fieldName = fieldName.substring(fieldName.lastIndexOf(".") + 1);
            }
            errors.put(fieldName, violation.getMessage());
        }
        Result<Map<String, String>> result = new Result<>();
        result.setCode(400);
        result.setMsg("参数校验失败");
        result.setData(errors);
        return result;
    }

    /**
     * 处理 @RequestBody 参数校验异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Map<String, String>> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }
        Result<Map<String, String>> result = new Result<>();
        result.setCode(400);
        result.setMsg("参数校验失败");
        result.setData(errors);
        return result;
    }

    /**
     * 处理缺少必填参数异常
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result<String> handleMissingParams(MissingServletRequestParameterException ex) {
        Result<String> result = new Result<>();
        result.setCode(400);
        result.setMsg("缺少必填参数: " + ex.getParameterName());
        return result;
    }

    /**
     * 处理其他未知异常
     */
    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception ex) {
        Result<String> result = new Result<>();
        result.setCode(500);
        result.setMsg("服务器内部错误: " + ex.getMessage());
        return result;
    }
}