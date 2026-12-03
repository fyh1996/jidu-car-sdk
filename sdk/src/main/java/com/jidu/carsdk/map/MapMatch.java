package com.jidu.carsdk.map;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 事务 11。高精字段名 isHdVaild 沿用源码拼写。speedLimit 为 0 时单位判断不了。 */
public final class MapMatch {
    public final McGeoPoint position;
    public final McGeoPoint originalPosition;
    public final String linkName;
    public final Long linkId;
    public final Integer linkLength;
    public final Integer linkType;
    public final Integer linkProperty;
    public final Integer roadLevel;
    public final Integer speedLimit;
    public final Float speed;
    public final Float angle;
    public final Float orgHeading;
    public final Integer distance;
    public final Float sdPrjDistance;
    public final Boolean onRoad;
    public final Boolean tunnel;
    public final Integer type;
    public final Long tickCount;
    public final Integer probability;
    public final Integer carPositionRoadType;
    public final Integer laneNumber;
    public final Integer laneidValue;
    public final Boolean laneLevelValid;
    public final Boolean hdFlag;
    public final Boolean hdVaild;
    public final Double hdLon;
    public final Double hdLat;
    public final Long hdLinkId;
    public final Long hdLaneId;
    public final Integer hdLaneNum;
    public final Double hdLaneSeq;
    public final Double gyroX;
    public final Double gyroY;
    public final Double gyroZ;
    public final List<TunnelAhead> detectTunnelInfoList;
    public final TunnelState tunnelInfo;

    private MapMatch(McGeoPoint position, McGeoPoint originalPosition, String linkName, Long linkId,
                     Integer linkLength, Integer linkType, Integer linkProperty, Integer roadLevel,
                     Integer speedLimit, Float speed, Float angle, Float orgHeading, Integer distance,
                     Float sdPrjDistance, Boolean onRoad, Boolean tunnel, Integer type, Long tickCount,
                     Integer probability, Integer carPositionRoadType, Integer laneNumber, Integer laneidValue,
                     Boolean laneLevelValid, Boolean hdFlag, Boolean hdVaild, Double hdLon, Double hdLat,
                     Long hdLinkId, Long hdLaneId, Integer hdLaneNum, Double hdLaneSeq, Double gyroX, Double gyroY,
                     Double gyroZ, List<TunnelAhead> detectTunnelInfoList, TunnelState tunnelInfo) {
        this.position = position;
        this.originalPosition = originalPosition;
        this.linkName = linkName;
        this.linkId = linkId;
        this.linkLength = linkLength;
        this.linkType = linkType;
        this.linkProperty = linkProperty;
        this.roadLevel = roadLevel;
        this.speedLimit = speedLimit;
        this.speed = speed;
        this.angle = angle;
        this.orgHeading = orgHeading;
        this.distance = distance;
        this.sdPrjDistance = sdPrjDistance;
        this.onRoad = onRoad;
        this.tunnel = tunnel;
        this.type = type;
        this.tickCount = tickCount;
        this.probability = probability;
        this.carPositionRoadType = carPositionRoadType;
        this.laneNumber = laneNumber;
        this.laneidValue = laneidValue;
        this.laneLevelValid = laneLevelValid;
        this.hdFlag = hdFlag;
        this.hdVaild = hdVaild;
        this.hdLon = hdLon;
        this.hdLat = hdLat;
        this.hdLinkId = hdLinkId;
        this.hdLaneId = hdLaneId;
        this.hdLaneNum = hdLaneNum;
        this.hdLaneSeq = hdLaneSeq;
        this.gyroX = gyroX;
        this.gyroY = gyroY;
        this.gyroZ = gyroZ;
        this.detectTunnelInfoList = detectTunnelInfoList;
        this.tunnelInfo = tunnelInfo;
    }

    public static MapMatch parse(String raw) {
        JSONObject object = MapJson.object(raw);
        if (object == null) {
            return null;
        }
        JSONArray ahead = MapJson.children(object, "detectTunnelInfoList");
        List<TunnelAhead> tunnels = new ArrayList<TunnelAhead>();
        if (ahead != null) {
            for (int i = 0; i < ahead.length(); i++) {
                TunnelAhead item = TunnelAhead.parse(ahead.optJSONObject(i));
                if (item != null) {
                    tunnels.add(item);
                }
            }
        }
        return new MapMatch(
                McGeoPoint.parse(MapJson.child(object, "position")),
                McGeoPoint.parse(MapJson.child(object, "originalPosition")),
                MapJson.text(object, "linkName"),
                MapJson.longer(object, "linkId"),
                MapJson.integer(object, "linkLength"),
                MapJson.integer(object, "linkType"),
                MapJson.integer(object, "linkProperty"),
                MapJson.integer(object, "roadLevel"),
                MapJson.integer(object, "speedLimit"),
                MapJson.floating(object, "speed"),
                MapJson.floating(object, "angle"),
                MapJson.floating(object, "orgHeading"),
                MapJson.integer(object, "distance"),
                MapJson.floating(object, "sdPrjDistance"),
                MapJson.bool(object, "isOnRoad"),
                MapJson.bool(object, "isTunnel"),
                MapJson.integer(object, "type"),
                MapJson.longer(object, "tickCount"),
                MapJson.integer(object, "probability"),
                MapJson.integer(object, "carPositionRoadType"),
                MapJson.integer(object, "laneNumber"),
                MapJson.integer(object, "laneidValue"),
                MapJson.bool(object, "isLaneLevelValid"),
                MapJson.bool(object, "isHdFlagValue"),
                MapJson.bool(object, "isHdVaild"),
                MapJson.number(object, "hdLon"),
                MapJson.number(object, "hdLat"),
                MapJson.longer(object, "hdLinkId"),
                MapJson.longer(object, "hdLaneId"),
                MapJson.integer(object, "hdLaneNum"),
                MapJson.number(object, "hdLaneSeq"),
                MapJson.number(object, "gyroX"),
                MapJson.number(object, "gyroY"),
                MapJson.number(object, "gyroZ"),
                Collections.unmodifiableList(tunnels),
                TunnelState.parse(MapJson.child(object, "tunnelInfo")));
    }

    public static final class TunnelAhead {
        public final Integer distToTunnelEntrance;
        public final Integer distToTunnelExit;
        public final Integer tunnelLength;

        private TunnelAhead(Integer distToTunnelEntrance, Integer distToTunnelExit, Integer tunnelLength) {
            this.distToTunnelEntrance = distToTunnelEntrance;
            this.distToTunnelExit = distToTunnelExit;
            this.tunnelLength = tunnelLength;
        }

        static TunnelAhead parse(JSONObject object) {
            if (object == null) {
                return null;
            }
            return new TunnelAhead(
                    MapJson.integer(object, "distToTunnelEntrance"),
                    MapJson.integer(object, "distToTunnelExit"),
                    MapJson.integer(object, "tunnelLength"));
        }
    }

    public static final class TunnelState {
        public final Integer currentTunnelStatus;
        public final Integer distanceToCurTunnelExit;
        public final Integer distanceToNextTunnel;
        public final Integer nextTunnelLength;

        private TunnelState(Integer currentTunnelStatus, Integer distanceToCurTunnelExit,
                            Integer distanceToNextTunnel, Integer nextTunnelLength) {
            this.currentTunnelStatus = currentTunnelStatus;
            this.distanceToCurTunnelExit = distanceToCurTunnelExit;
            this.distanceToNextTunnel = distanceToNextTunnel;
            this.nextTunnelLength = nextTunnelLength;
        }

        static TunnelState parse(JSONObject object) {
            if (object == null) {
                return null;
            }
            return new TunnelState(
                    MapJson.integer(object, "currentTunnelStatus"),
                    MapJson.integer(object, "distanceToCurTunnelExit"),
                    MapJson.integer(object, "distanceToNextTunnel"),
                    MapJson.integer(object, "nextTunnelLength"));
        }
    }
}
