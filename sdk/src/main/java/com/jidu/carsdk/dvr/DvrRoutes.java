package com.jidu.carsdk.dvr;

/**
 * 行车记录仪相关 CAP 路由常量。来源：车机设置 {@code DrivingRecordCapDataLogic}、
 * 语音 {@code camera / dvr}、{@code CapServiceLogicDefine.DVR}。
 */
public final class DvrRoutes {
    public static final String CAMERA_DOMAIN = "camera";
    public static final String CAMERA_PROXY = "proxy";
    public static final String CAMERA_DVR = "dvr";
    public static final String PROXY_EXECUTE = "execute";

    public static final String CARSETTINGS = "carsettings";
    public static final String SECURITY = "security";

    /** CameraBiz 模块路径，与 {@code /dvr/main} 成对出现在 data 里。 */
    public static final String MODULE_MAIN = "/dvr/main";

    public static final String GET_FULL_CONFIG = "getFullConfig";
    public static final String GET_USB_DEVICE_STATE_DVR = "getUSBDeviceState";
    public static final String GET_USB_DEVICE_STATE_PROXY = "getUSBDeviceState";
    public static final String GET_CAMERA_CONFIG = "getCameraConfig";
    public static final String GET_SERVICE_AVAILABLE = "isDVRServiceAvailable";
    public static final String GET_RECORDER_CONFIG = "getDVRRecorderConfig";
    public static final String SET_RECORDING_STATE = "setDVRRecordingState";
    public static final String RECORDING_ON = "1";
    public static final String RECORDING_OFF = "0";

    private DvrRoutes() {
    }
}