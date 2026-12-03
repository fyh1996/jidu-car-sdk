package com.jidu.carsdk;

import android.os.Looper;

/**
 * SDK 内部的前置条件检查。所有会阻塞等待车机/地图进程的方法都会先走这里。
 */
public final class SdkChecks {
    private SdkChecks() {
    }

    /** 同步 Binder 调用不能在主线程执行，否则车机无响应时应用会被卡住。 */
    public static void assertNotMainThread(String api) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            throw new IllegalStateException(api + " 会阻塞等待车机返回，不能在主线程调用");
        }
    }
}
