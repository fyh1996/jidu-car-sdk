package com.jidu.carsdk;

import android.os.RemoteException;

/** 车机在约定时间内没有返回。用于把"服务端卡住"和"Binder 断开"区分开。 */
public final class JiduTimeoutException extends RemoteException {
    public final long waitedMs;

    public JiduTimeoutException(String operation, long waitedMs) {
        super(operation + " 等待 " + waitedMs + "ms 后超时");
        this.waitedMs = waitedMs;
    }
}
