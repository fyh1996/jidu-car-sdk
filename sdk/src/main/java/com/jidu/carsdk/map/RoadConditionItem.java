package com.jidu.carsdk.map;

import android.os.Parcel;

/**
 * MSRoadCondition，导航路线上的路况分段。
 *
 * <p>{@code IMapGuidanceService.getCurrentRoadCondition()} 的元素。
 * 写入形状：{@code int roadConditionType, int distance, int travelTime}。
 */
public final class RoadConditionItem {
    public final int roadConditionType;
    public final int distance;
    public final int travelTime;

    RoadConditionItem(int roadConditionType, int distance, int travelTime) {
        this.roadConditionType = roadConditionType;
        this.distance = distance;
        this.travelTime = travelTime;
    }

    static RoadConditionItem readBody(Parcel in) {
        return new RoadConditionItem(in.readInt(), in.readInt(), in.readInt());
    }

    @Override
    public String toString() {
        return "RoadConditionItem{roadConditionType=" + roadConditionType
                + ", distance=" + distance + ", travelTime=" + travelTime + "}";
    }
}
