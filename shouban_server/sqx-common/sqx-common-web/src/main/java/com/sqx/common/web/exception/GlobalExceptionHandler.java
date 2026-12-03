package com.sqx.common.web.exception;

import com.sqx.common.core.domain.Result;
import com.sqx.common.core.enums.SystemErrorCode;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.exception.PayException;
import com.sqx.common.core.exception.SqxException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.yaml.snakeyaml.constructor.DuplicateKeyException;

/**
 * @author chengming
 * @since 2024/7/11
 * 全局异常处理器
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(value = BizException.class)
    public Result<String> handleBizException(BizException e) {
        if (e.getErrorCode() != null) {
            return Result.failed(e.getErrorCode());
        }

        return Result.failed(e.getMessage());
    }

    @ExceptionHandler(value = PayException.class)
    public Result<String> handlePayException(PayException e) {
        if (e.getErrorCode() != null) {
            return Result.failed(e.getErrorCode());
        }

        return Result.failed(e.getMessage());
    }

    @ExceptionHandler(value = SqxException.class)
    public Result<String> handleSqxException(SqxException e) {
        return Result.failed(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public Result<String> handlerNoFoundException(Exception e) {
        logger.error(e.getMessage(), e);
        return Result.failed(SystemErrorCode.NO_HANDLER_FOUND);
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public Result<String> handleDuplicateKeyException(DuplicateKeyException e){
        logger.error(e.getMessage(), e);
        return Result.failed("数据库中已存在该记录");
    }

    /**
     * 参数校验异常处理
     * @param e
     * @return
     */
    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public Result<String> handleValidException(MethodArgumentNotValidException e) {
        BindingResult bindingResult = e.getBindingResult();
        String message = null;
        if (bindingResult.hasErrors()) {
            FieldError fieldError = bindingResult.getFieldError();
            if (fieldError != null) {
                message = fieldError.getDefaultMessage();
            }
        }

        return Result.failed(message);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Result<String> handleTypeMismatchException(MethodArgumentTypeMismatchException e) {
        logger.error(e.getMessage(), e);
        return Result.failed("参数格式错误");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<String> handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
        logger.error(e.getMessage(), e);
        return Result.failed("请求参数格式错误");
    }

    @ExceptionHandler(ServletRequestBindingException.class)
    public Result<String> handleServletRequestBindingException(ServletRequestBindingException e) {
        logger.error(e.getMessage(), e);
        return Result.failed(StringUtils.defaultIfBlank(e.getMessage(), "请求参数错误"));
    }

    @ExceptionHandler(DataAccessException.class)
    public Result<String> handleDataAccessException(DataAccessException e) {
        logger.error(e.getMessage(), e);
        return Result.failed("数据库异常，请稍后重试");
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e){
        logger.error(e.getMessage(), e);
        return Result.failed();
    }
}
