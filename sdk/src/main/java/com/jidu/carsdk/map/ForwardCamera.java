package com.jidu.carsdk.map;

/**
 * 前向测速摄像头。mapservice 的 MSForwardCameraInfo。
 *
 * <p>这是全地图 APK 唯一带坐标的摄像头结构。{@link #position} 是摄像头经纬度，
 * 与导出层 IGuidanceListener 事务 14 那个被丢弃的回调无关。
 *
 * <p>type 的含义对应 {@link #TYPE_*}，与服务端 NaviService.CameraType 的取值不同，
 * 那是经 transferCameraType 转换后的另一套枚举。
 */
public final class ForwardCamera {
    /** 区间测速起点。 */
    public static final int TYPE_INTERVAL_START = 0;
    /** 区间测速终点。 */
    public static final int TYPE_INTERVAL_END = 1;
    /** 限速摄像头。 */
    public static final int TYPE_SPEED_LIMIT = 2;
    /** 违章拍照。 */
    public static final int TYPE_PECCANCY = 3;

    public final int type;
    /** 到摄像头的剩余距离，单位米。 */
    public final int remainDistance;
    /** 该摄像头限速值，单位 km/h。 */
    public final int speedLimit;
    /** 当前车速是否已超过该摄像头限速。 */
    public final boolean isOverSpeed;
    /** 摄像头位置。四套坐标，用 {@link McGeoPoint#selected()} 取默认坐标系。 */
    public final McGeoPoint position;

    ForwardCamera(int type, int remainDistance, int speedLimit, boolean isOverSpeed, McGeoPoint position) {
        this.type = type;
        this.remainDistance = remainDistance;
        this.speedLimit = speedLimit;
        this.isOverSpeed = isOverSpeed;
        this.position = position;
    }

    @Override
    public String toString() {
        return "ForwardCamera{type=" + type + ", remainDistance=" + remainDistance
                + ", speedLimit=" + speedLimit + ", isOverSpeed=" + isOverSpeed
                + ", position=" + position + "}";
    }
}
