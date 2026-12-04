package com.jidu.carsdk.map;

import android.os.Parcel;

/**
 * MSRoadEventInfo，路线上的交通事件（事故、施工、管制等）。
 *
 * <p>{@code IMapGuidanceService.getRouteRoadEventList(int)} 的元素。
 *
 * <p>写入形状（16 个字段）：
 *
 * <pre>
 * int remainDistance, int originDistance, int eventType, Parcelable position,
 * int linkIdx, int offsetInLink, String eventDesc, int eventID, int eventWeight,
 * int isGroup, byte verifyTag, String digest, int shapeIdx, int iconType,
 * byte forceShow, byte canExplain
 * </pre>
 */
public final class RoadEventInfo {
    public final int remainDistance;
    public final int originDistance;
    public final int eventType;
    public final McGeoPoint position;
    public final int linkIdx;
    public final int offsetInLink;
    public final String eventDesc;
    public final int eventId;
    public final int eventWeight;
    public final int isGroup;
    public final boolean verifyTag;
    public final String digest;
    public final int shapeIdx;
    public final int iconType;
    public final boolean forceShow;
    public final boolean canExplain;

    RoadEventInfo(int remainDistance, int originDistance, int eventType, McGeoPoint position,
                  int linkIdx, int offsetInLink, String eventDesc, int eventId, int eventWeight,
                  int isGroup, boolean verifyTag, String digest, int shapeIdx, int iconType,
                  boolean forceShow, boolean canExplain) {
        this.remainDistance = remainDistance;
        this.originDistance = originDistance;
        this.eventType = eventType;
        this.position = position;
        this.linkIdx = linkIdx;
        this.offsetInLink = offsetInLink;
        this.eventDesc = eventDesc;
        this.eventId = eventId;
        this.eventWeight = eventWeight;
        this.isGroup = isGroup;
        this.verifyTag = verifyTag;
        this.digest = digest;
        this.shapeIdx = shapeIdx;
        this.iconType = iconType;
        this.forceShow = forceShow;
        this.canExplain = canExplain;
    }

    static RoadEventInfo readBody(Parcel in) {
        int remainDistance = in.readInt();
        int originDistance = in.readInt();
        int eventType = in.readInt();
        McGeoPoint position = MapApiParcel.readGeoPoint(in);
        int linkIdx = in.readInt();
        int offsetInLink = in.readInt();
        String eventDesc = in.readString();
        int eventId = in.readInt();
        int eventWeight = in.readInt();
        int isGroup = in.readInt();
        boolean verifyTag = in.readByte() != 0;
        String digest = in.readString();
        int shapeIdx = in.readInt();
        int iconType = in.readInt();
        boolean forceShow = in.readByte() != 0;
        boolean canExplain = in.readByte() != 0;
        return new RoadEventInfo(remainDistance, originDistance, eventType, position, linkIdx,
                offsetInLink, eventDesc, eventId, eventWeight, isGroup, verifyTag, digest,
                shapeIdx, iconType, forceShow, canExplain);
    }

    @Override
    public String toString() {
        return "RoadEventInfo{remainDistance=" + remainDistance + ", originDistance=" + originDistance
                + ", eventType=" + eventType + ", position=" + position + ", linkIdx=" + linkIdx
                + ", offsetInLink=" + offsetInLink + ", eventDesc=" + eventDesc
                + ", eventId=" + eventId + ", eventWeight=" + eventWeight + ", isGroup=" + isGroup
                + ", verifyTag=" + verifyTag + ", digest=" + digest + ", shapeIdx=" + shapeIdx
                + ", iconType=" + iconType + ", forceShow=" + forceShow
                + ", canExplain=" + canExplain + "}";
    }
}
