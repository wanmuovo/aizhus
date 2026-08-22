package com.example.wanmuaizhushou.common;

import com.example.wanmuaizhushou.exeception.BusinessException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobarExceptionHandler {

    //处理参数校验异常
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<String> handlerException(MethodArgumentNotValidException e){
        //处理异常数据的处理
      String message =  e.getBindingResult() .getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(","));
      return Result.error(ResultCode.PARAM_ERROR.getCode(), ResultCode.PARAM_ERROR.getMsg(), message) ;
    }

    //处理请求体JSON解析异常
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<String> handlerMessageNotReadable(HttpMessageNotReadableException e){
        return Result.error(ResultCode.PARAM_INVALID.getCode(), "请求体格式错误，请检查JSON格式", null);
    }

    //处理业务异常
    @ExceptionHandler(BusinessException.class)
    public Result<?> handlerBusinessException(BusinessException e){
        if(e.getData() != null){
            return Result.error(e.getCode(), e.getMessage(), e.getData());
        }
        return Result.error(e.getCode(), e.getMessage(),null);

    }
}
