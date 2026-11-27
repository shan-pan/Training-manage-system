package com.company.training.common.web;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 全局异常处理：把后端异常统一转换成 Result，避免前端只能看到
 * Spring 默认的 {timestamp,status,error,path}。
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Object>> handleBusiness(BusinessException e, HttpServletRequest request) {
        HttpStatus status = switch (e.getCode()) {
            case 401 -> HttpStatus.UNAUTHORIZED;
            case 403 -> HttpStatus.FORBIDDEN;
            case 404 -> HttpStatus.NOT_FOUND;
            case 400 -> HttpStatus.BAD_REQUEST;
            default -> HttpStatus.OK;
        };
        if (e.getCode() >= 500) {
            log.error("业务异常: {} {} code={} message={}",
                    request.getMethod(), request.getRequestURI(), e.getCode(), e.getMessage(), e);
        } else {
            log.warn("业务异常: {} {} code={} message={}",
                    request.getMethod(), request.getRequestURI(), e.getCode(), e.getMessage());
        }
        Result<Object> body = Result.error(e.getMessage());
        body.setCode(e.getCode());
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Object> handleValidation(MethodArgumentNotValidException e, HttpServletRequest request) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getDefaultMessage())
                .orElse("参数校验失败");
        log.warn("参数校验失败: {} {} - {}", request.getMethod(), request.getRequestURI(), message);
        return Result.error(message);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result<Object> handleMissingParam(MissingServletRequestParameterException e,
                                             HttpServletRequest request) {
        log.warn("缺少必要参数: {} {} - {}", request.getMethod(), request.getRequestURI(), e.getParameterName());
        return Result.error("缺少必要参数: " + e.getParameterName());
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public Result<Object> handleDuplicateKey(DuplicateKeyException e, HttpServletRequest request) {
        log.warn("唯一约束冲突: {} {} - {}", request.getMethod(), request.getRequestURI(), e.getMessage());
        return Result.error("数据已存在，请检查用户名/编号是否重复");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public Result<Object> handleDataIntegrity(DataIntegrityViolationException e, HttpServletRequest request) {
        log.warn("数据完整性异常: {} {} - {}", request.getMethod(), request.getRequestURI(), e.getMessage());
        return Result.error("数据不符合约束（可能缺少必填项或字段超长）");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Result<Object>> handleNoResource(NoResourceFoundException e, HttpServletRequest request) {
        log.warn("资源不存在: {} {} -> {}", request.getMethod(), request.getRequestURI(), e.getResourcePath());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Result.error("资源不存在: /" + e.getResourcePath()));
    }

    @ExceptionHandler(RuntimeException.class)
    public Result<Object> handleRuntime(RuntimeException e, HttpServletRequest request) {
        log.error("业务处理失败: {} {}", request.getMethod(), request.getRequestURI(), e);
        String message = e.getMessage();
        return Result.error(message == null || message.isBlank() ? "服务器处理失败" : message);
    }

    @ExceptionHandler(Exception.class)
    public Result<Object> handleException(Exception e, HttpServletRequest request) {
        log.error("未处理异常: {} {}", request.getMethod(), request.getRequestURI(), e);
        return Result.error("服务器内部错误，请稍后重试");
    }
}
