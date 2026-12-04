package com.jidu.carsdk.map;

import android.os.Parcel;

/**
 * MSTurnInfo，转向引导信息。
 *
 * <p>{@code IMapGuidanceService.getCurRouteTurnInfo(int)} 的元素。
 *
 * <p>写入形状：
 *
 * <pre>
 * Parcelable position, int remainDistance, int distanceToPreTurn,
 * int distanceToNextTurn, String directionName, String roadName,
 * String nextRoadName, byte isStraight, int roadLevel, int roadLength,
 * int addDistance, int turnKindType
 * </pre>
 */
public final class TurnInfo {
    public final McGeoPoint position;
    public final int remainDistance;
    public final int distanceToPreTurn;
    public final int distanceToNextTurn;
    public final String directionName;
    public final String roadName;
    public final String nextRoadName;
    public final boolean straight;
    public final int roadLevel;
    public final int roadLength;
    public final int addDistance;
    public final int turnKindType;

    TurnInfo(McGeoPoint position, int remainDistance, int distanceToPreTurn, int distanceToNextTurn,
             String directionName, String roadName, String nextRoadName, boolean straight,
             int roadLevel, int roadLength, int addDistance, int turnKindType) {
        this.position = position;
        this.remainDistance = remainDistance;
        this.distanceToPreTurn = distanceToPreTurn;
        this.distanceToNextTurn = distanceToNextTurn;
        this.directionName = directionName;
        this.roadName = roadName;
        this.nextRoadName = nextRoadName;
        this.straight = straight;
        this.roadLevel = roadLevel;
        this.roadLength = roadLength;
        this.addDistance = addDistance;
        this.turnKindType = turnKindType;
    }

    static TurnInfo readBody(Parcel in) {
        McGeoPoint position = MapApiParcel.readGeoPoint(in);
        int remainDistance = in.readInt();
        int distanceToPreTurn = in.readInt();
        int distanceToNextTurn = in.readInt();
        String directionName = in.readString();
        String roadName = in.readString();
        String nextRoadName = in.readString();
        boolean straight = in.readByte() != 0;
        int roadLevel = in.readInt();
        int roadLength = in.readInt();
        int addDistance = in.readInt();
        int turnKindType = in.readInt();
        return new TurnInfo(position, remainDistance, distanceToPreTurn, distanceToNextTurn,
                directionName, roadName, nextRoadName, straight, roadLevel, roadLength,
                addDistance, turnKindType);
    }

    @Override
    public String toString() {
        return "TurnInfo{position=" + position + ", remainDistance=" + remainDistance
                + ", distanceToPreTurn=" + distanceToPreTurn
                + ", distanceToNextTurn=" + distanceToNextTurn
                + ", directionName=" + directionName + ", roadName=" + roadName
                + ", nextRoadName=" + nextRoadName + ", straight=" + straight
                + ", roadLevel=" + roadLevel + ", roadLength=" + roadLength
                + ", addDistance=" + addDistance + ", turnKindType=" + turnKindType + "}";
    }
}
