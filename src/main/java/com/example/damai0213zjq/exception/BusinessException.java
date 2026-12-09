package com.example.damai0213zjq.exception;

import lombok.Getter;

/**
 * 可预期的业务异常。
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        this(400, message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
