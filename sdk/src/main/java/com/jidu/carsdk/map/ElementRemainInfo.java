package com.jidu.carsdk.map;

import android.os.Parcel;

/**
 * MSElementRemainInfo，路线元素（收费站、服务区等）的剩余距离与耗时。
 *
 * <p>{@code IMapGuidanceService.getNearestElementRemainInfo(int)} 的返回值。
 * 写入形状：{@code int elementType, int remainDistance, int remainTravelTime, byte validData}。
 */
public final class ElementRemainInfo {
    public final int elementType;
    public final int remainDistance;
    public final int remainTravelTime;
    public final boolean validData;

    ElementRemainInfo(int elementType, int remainDistance, int remainTravelTime, boolean validData) {
        this.elementType = elementType;
        this.remainDistance = remainDistance;
        this.remainTravelTime = remainTravelTime;
        this.validData = validData;
    }

    static ElementRemainInfo readBody(Parcel in) {
        return new ElementRemainInfo(in.readInt(), in.readInt(), in.readInt(), in.readByte() != 0);
    }

    @Override
    public String toString() {
        return "ElementRemainInfo{elementType=" + elementType
                + ", remainDistance=" + remainDistance
                + ", remainTravelTime=" + remainTravelTime + ", validData=" + validData + "}";
    }
}
