package com.jidu.carsdk.map;

import android.os.Parcel;

/**
 * MSCruiseRoadCondition，巡航（未导航）状态下的路况分段。
 *
 * <p>{@code IMapGuidanceService.getCruiseRoadCondition()} 的元素。
 * 写入形状：{@code int conditionType, int remainLength, int addDistance, int travelTime}。
 */
public final class CruiseRoadCondition {
    public final int conditionType;
    public final int remainLength;
    public final int addDistance;
    public final int travelTime;

    CruiseRoadCondition(int conditionType, int remainLength, int addDistance, int travelTime) {
        this.conditionType = conditionType;
        this.remainLength = remainLength;
        this.addDistance = addDistance;
        this.travelTime = travelTime;
    }

    static CruiseRoadCondition readBody(Parcel in) {
        return new CruiseRoadCondition(in.readInt(), in.readInt(), in.readInt(), in.readInt());
    }

    @Override
    public String toString() {
        return "CruiseRoadCondition{conditionType=" + conditionType
                + ", remainLength=" + remainLength + ", addDistance=" + addDistance
                + ", travelTime=" + travelTime + "}";
    }
}
