package com.jidu.carsdk.map;

/**
 * 区间测速摄像头。mapservice 的 MSCameraInfo。
 *
 * <p>比 {@link ForwardCamera} 更详细：带区间起止点坐标、平均车速和摄像头 id。
 * 但起止点是 float 坐标对，不带坐标系标记，含义在本导出层没有文档。
 */
public final class IntervalCamera {
    public final int id;
    public final int type;
    /** 到区间起点的剩余距离，单位米。 */
    public final int remainDistance;
    /** 区间限速值，单位 km/h。 */
    public final int speedLimit;
    /** 区间内平均车速，单位 km/h。 */
    public final int averageSpeed;
    public final float intervalStartPointX;
    public final float intervalStartPointY;
    public final float intervalEndPointX;
    public final float intervalEndPointY;

    IntervalCamera(int id, int type, int remainDistance, int speedLimit, int averageSpeed,
                  float intervalStartPointX, float intervalStartPointY,
                  float intervalEndPointX, float intervalEndPointY) {
        this.id = id;
        this.type = type;
        this.remainDistance = remainDistance;
        this.speedLimit = speedLimit;
        this.averageSpeed = averageSpeed;
        this.intervalStartPointX = intervalStartPointX;
        this.intervalStartPointY = intervalStartPointY;
        this.intervalEndPointX = intervalEndPointX;
        this.intervalEndPointY = intervalEndPointY;
    }

    @Override
    public String toString() {
        return "IntervalCamera{id=" + id + ", type=" + type + ", remainDistance=" + remainDistance
                + ", speedLimit=" + speedLimit + ", averageSpeed=" + averageSpeed
                + ", start=(" + intervalStartPointX + "," + intervalStartPointY + ")"
                + ", end=(" + intervalEndPointX + "," + intervalEndPointY + ")}";
    }
}
