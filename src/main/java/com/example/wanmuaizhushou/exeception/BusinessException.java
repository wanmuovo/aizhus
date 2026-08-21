package com.example.wanmuaizhushou.exeception;

import lombok.Getter;

/**
 * 业务异常
 * @author sgstem
 */
@Getter
public class BusinessException extends RuntimeException {

    private final String code;
    private final String message;
    private final Object data;

    public BusinessException(String message) {
        super(message);
        this.code = "BUSINESS_ERROR";
        this.message = message;
        this.data = null;
    }

}
