package com.finflow.user.exception;

import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class ExceptionWithStatusCode extends RuntimeException {

    private Integer httpStatusCode;

    private String msg;

    private Object[] args;

    private Integer code = 4000;

    public ExceptionWithStatusCode(Integer httpStatusCode, String msg, Integer code) {
        this.httpStatusCode = httpStatusCode;
        this.msg = msg;
        this.code = code;
    }

    public ExceptionWithStatusCode( String msg) {
        this.msg = msg;
    }

    public ExceptionWithStatusCode(Integer httpStatusCode, String msg) {
        super(msg);
        this.httpStatusCode = httpStatusCode;
        this.msg = msg;
    }

    public ExceptionWithStatusCode(Integer httpStatusCode, String msg, Throwable cause) {
        super(msg, cause);
        this.httpStatusCode = httpStatusCode;
        this.msg = msg;
    }

    public ExceptionWithStatusCode(Integer httpStatusCode, String errorMessageKey, Throwable cause, Integer code) {
        super(errorMessageKey, cause);
        this.httpStatusCode = httpStatusCode;
        this.msg = errorMessageKey;
        this.code = code;
    }

    public ExceptionWithStatusCode(Integer httpStatusCode, String msg, Throwable cause, Object[] args) {
        super(msg, cause);
        this.httpStatusCode = httpStatusCode;
        this.msg = msg;
        this.args = args;
    }

    public ExceptionWithStatusCode(Integer httpStatusCode, String msg, Throwable cause, Object[] args, Integer code) {
        super(msg, cause);
        this.httpStatusCode = httpStatusCode;
        this.msg = msg;
        this.args = args;
        this.code = code;
    }

    public ExceptionWithStatusCode setHttpStatusCode(Integer httpStatusCode) {
        this.httpStatusCode = httpStatusCode;
        return this;
    }

    public void set(String msg) {
        this.msg = msg;
    }

    public void setArgs(Object[] args) {
        this.args = args;
    }

    public void setCode(Integer code) {
        this.code = code;
    }
}
