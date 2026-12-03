package com.jidu.carsdk;

/** 车机 Binder 调用失败。 */
public final class JiduCallException extends RuntimeException {
    public JiduCallException(String message, Throwable cause) {
        super(message, cause);
    }
}
