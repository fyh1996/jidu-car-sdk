package com.jidu.carsdk.map;

import android.os.Parcel;

/**
 * MSRouteSafetyInfo，路线上的安全设施（测速摄像头等）。
 *
 * <p>{@code IMapGuidanceService.getRouteSafetyInfoList(int)} 的元素。
 *
 * <p>写入形状：{@code int type, int originDistance, int remainDistance, Parcelable position}。
 * {@code position} 是 MSGeoPoint，<b>带坐标</b>，与前向摄像头
 * {@link ForwardCamera#getPosition()} 同源。
 */
public final class RouteSafetyInfo {
    public final int type;
    public final int originDistance;
    public final int remainDistance;
    public final McGeoPoint position;

    RouteSafetyInfo(int type, int originDistance, int remainDistance, McGeoPoint position) {
        this.type = type;
        this.originDistance = originDistance;
        this.remainDistance = remainDistance;
        this.position = position;
    }

    static RouteSafetyInfo readBody(Parcel in) {
        int type = in.readInt();
        int originDistance = in.readInt();
        int remainDistance = in.readInt();
        McGeoPoint position = MapApiParcel.readGeoPoint(in);
        return new RouteSafetyInfo(type, originDistance, remainDistance, position);
    }

    @Override
    public String toString() {
        return "RouteSafetyInfo{type=" + type + ", originDistance=" + originDistance
                + ", remainDistance=" + remainDistance + ", position=" + position + "}";
    }
}
