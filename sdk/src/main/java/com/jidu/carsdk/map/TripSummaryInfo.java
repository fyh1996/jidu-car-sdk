package com.jidu.carsdk.map;

import android.os.Parcel;

/**
 * MSTripSummaryInfo，行程总结。
 *
 * <p>{@code IMapGuidanceService.getTripSummaryInfo()} 的返回值。
 * 写入形状：
 *
 * <pre>
 * long distance, String destination, int startTime, int endTime, int timeUsed,
 * float maxSpeed, float averageSpeed, int timeSaved, byte[] imageBytes
 * </pre>
 */
public final class TripSummaryInfo {
    public final long distance;
    public final String destination;
    public final int startTime;
    public final int endTime;
    public final int timeUsed;
    public final float maxSpeed;
    public final float averageSpeed;
    public final int timeSaved;
    public final byte[] imageBytes;

    TripSummaryInfo(long distance, String destination, int startTime, int endTime, int timeUsed,
                    float maxSpeed, float averageSpeed, int timeSaved, byte[] imageBytes) {
        this.distance = distance;
        this.destination = destination;
        this.startTime = startTime;
        this.endTime = endTime;
        this.timeUsed = timeUsed;
        this.maxSpeed = maxSpeed;
        this.averageSpeed = averageSpeed;
        this.timeSaved = timeSaved;
        this.imageBytes = imageBytes;
    }

    static TripSummaryInfo readBody(Parcel in) {
        long distance = in.readLong();
        String destination = in.readString();
        int startTime = in.readInt();
        int endTime = in.readInt();
        int timeUsed = in.readInt();
        float maxSpeed = in.readFloat();
        float averageSpeed = in.readFloat();
        int timeSaved = in.readInt();
        byte[] imageBytes = in.createByteArray();
        return new TripSummaryInfo(distance, destination, startTime, endTime, timeUsed,
                maxSpeed, averageSpeed, timeSaved, imageBytes);
    }

    @Override
    public String toString() {
        return "TripSummaryInfo{distance=" + distance + ", destination=" + destination
                + ", startTime=" + startTime + ", endTime=" + endTime + ", timeUsed=" + timeUsed
                + ", maxSpeed=" + maxSpeed + ", averageSpeed=" + averageSpeed
                + ", timeSaved=" + timeSaved
                + ", imageBytes=" + (imageBytes == null ? "null" : imageBytes.length + "B") + "}";
    }
}
