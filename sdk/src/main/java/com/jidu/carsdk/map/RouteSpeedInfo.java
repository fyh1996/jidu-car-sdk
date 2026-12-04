package com.jidu.carsdk.map;

import android.os.Parcel;

/**
 * MSRouteSpeedInfo，路线上的速度信息分段。
 *
 * <p>{@code IMapGuidanceService.getRouteSpeedInfo()} 的元素。
 * 写入形状：{@code int conditionType, double speed, int distance, int linkLevel}。
 */
public final class RouteSpeedInfo {
    public final int conditionType;
    public final double speed;
    public final int distance;
    public final int linkLevel;

    RouteSpeedInfo(int conditionType, double speed, int distance, int linkLevel) {
        this.conditionType = conditionType;
        this.speed = speed;
        this.distance = distance;
        this.linkLevel = linkLevel;
    }

    static RouteSpeedInfo readBody(Parcel in) {
        return new RouteSpeedInfo(in.readInt(), in.readDouble(), in.readInt(), in.readInt());
    }

    @Override
    public String toString() {
        return "RouteSpeedInfo{conditionType=" + conditionType + ", speed=" + speed
                + ", distance=" + distance + ", linkLevel=" + linkLevel + "}";
    }
}
