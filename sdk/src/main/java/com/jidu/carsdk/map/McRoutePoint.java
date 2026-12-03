package com.jidu.carsdk.map;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 终点和途经点。途经点多 addTime、isPassed。
 * poiType：0 普通点，1 特殊充电点，-1 未检查。
 */
public final class McRoutePoint {
    public static final int POI_NORMAL = 0;
    public static final int POI_SPECIAL_CHARGE = 1;
    public static final int POI_UNCHECKED = -1;

    public final String name;
    public final String address;
    public final String distance;
    public final String phoneNumber;
    public final String poiId;
    public final String routePointId;
    public final Integer poiType;
    public final Integer chargeStationType;
    public final Integer routeId;
    public final String sourceType;
    public final JSONObject tag;
    public final McGeoPoint naviPoint;
    public final McGeoPoint viewPoint;
    public final Long addTime;
    public final Boolean passed;

    private McRoutePoint(String name, String address, String distance, String phoneNumber, String poiId,
                         String routePointId, Integer poiType, Integer chargeStationType, Integer routeId,
                         String sourceType, JSONObject tag, McGeoPoint naviPoint, McGeoPoint viewPoint,
                         Long addTime, Boolean passed) {
        this.name = name;
        this.address = address;
        this.distance = distance;
        this.phoneNumber = phoneNumber;
        this.poiId = poiId;
        this.routePointId = routePointId;
        this.poiType = poiType;
        this.chargeStationType = chargeStationType;
        this.routeId = routeId;
        this.sourceType = sourceType;
        this.tag = tag;
        this.naviPoint = naviPoint;
        this.viewPoint = viewPoint;
        this.addTime = addTime;
        this.passed = passed;
    }

    public static McRoutePoint parse(String raw) {
        return parse(MapJson.object(raw));
    }

    public static McRoutePoint parse(JSONObject object) {
        if (object == null) {
            return null;
        }
        return new McRoutePoint(
                MapJson.text(object, "name"),
                MapJson.text(object, "address"),
                MapJson.text(object, "distance"),
                MapJson.text(object, "phoneNumber"),
                MapJson.text(object, "poiId"),
                MapJson.text(object, "routePointId"),
                MapJson.integer(object, "poiType"),
                MapJson.integer(object, "chargeStationType"),
                MapJson.integer(object, "routeId"),
                MapJson.enumText(object, "sourceType"),
                MapJson.child(object, "tag"),
                McGeoPoint.parse(MapJson.child(object, "naviPoint")),
                McGeoPoint.parse(MapJson.child(object, "viewPoint")),
                MapJson.longer(object, "addTime"),
                MapJson.bool(object, "isPassed"));
    }

    public static List<McRoutePoint> parseList(String raw) {
        JSONArray array = MapJson.array(raw);
        if (array == null) {
            return null;
        }
        List<McRoutePoint> list = new ArrayList<McRoutePoint>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject item = array.optJSONObject(i);
            if (item != null) {
                list.add(parse(item));
            }
        }
        return Collections.unmodifiableList(list);
    }

    public String stdTag() {
        return tag == null ? null : MapJson.text(tag, "stdTag");
    }
}
