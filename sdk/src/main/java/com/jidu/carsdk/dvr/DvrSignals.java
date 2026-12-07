package com.jidu.carsdk.dvr;

/**
 * 行车记录仪 CAP 订阅信号名。车设与相册服务使用的名称不完全相同，集成时可按需监听。
 */
public final class DvrSignals {
    /** 车机设置：行车记录仪总开关。 */
    public static final String ENABLE_STATE = "onDVREnableStateChange";
    /** 车机设置：U 盘设备状态。 */
    public static final String USB_DEVICE_STATE = "onUSBDeviceStateChange";
    /** 车机设置：DVR 服务是否可用。 */
    public static final String SERVICE_AVAILABLE = "onDVRServiceAvailableChange";
    /** 车机设置：摄像头状态。 */
    public static final String CAMERA_STATE = "onCameraStateChange";

    /** 相册链路：U 盘可用性（整型 payload，经 CAP 异步包解析）。 */
    public static final String USB_STATE_ALBUM = "onUSBStateChange";
    /** 相册链路：循环录像 / 事件处理进度等，值为 eventId。 */
    public static final String RECORDING_STATE = "onDVRRecordingState";
    /**
     * 相册链路：紧急/事故片段处理完成等；建议 {@code CapSession.subscribeSticky}。
     */
    public static final String EVENT_PROCESS_STATE = "onDVREventProcessState";

    private DvrSignals() {
    }
}