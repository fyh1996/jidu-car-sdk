package com.jidu.carsdk;

/** 车机 Binder 调用失败。code 用于区分失败类型，不依赖解析异常文本。 */
public final class JiduCallException extends RuntimeException {
    /** Binder 抛出 RemoteException，通常是服务断开或未安装。 */
    public static final int BINDER_FAILURE = 1;
    /** 客户端硬超时，服务端在约定时间内没有返回。 */
    public static final int TIMEOUT = 2;
    /** 服务端确实返回了，但结果是空 bundle，无法判断业务码。 */
    public static final int EMPTY_RESULT = 3;
    /** 摄像头拍照被拒绝，或返回的图片地址、类型、内容不可用。 */
    public static final int CAMERA_PHOTO_FAILED = 4;

    private final int code;

    public JiduCallException(int code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    /** 兼容旧调用：归为 BINDER_FAILURE。 */
    public JiduCallException(String message, Throwable cause) {
        this(BINDER_FAILURE, message, cause);
    }

    public int code() {
        return code;
    }
}
