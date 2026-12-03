package com.jidu.carsdk.map;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 导航中的路况段。distance 米，travelTime 秒。roadConditionType 没有枚举。 */
public final class RoadCondition {
    public final int distance;
    public final int travelTime;
    public final int roadConditionType;

    private RoadCondition(int distance, int travelTime, int roadConditionType) {
        this.distance = distance;
        this.travelTime = travelTime;
        this.roadConditionType = roadConditionType;
    }

    public static List<RoadCondition> from(ExportBody body) {
        if (body == null || !body.ok()) {
            return null;
        }
        JSONArray array = body.array();
        if (array == null) {
            return null;
        }
        List<RoadCondition> list = new ArrayList<RoadCondition>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject item = array.optJSONObject(i);
            if (item == null) {
                continue;
            }
            list.add(new RoadCondition(
                    item.optInt("distance"),
                    item.optInt("travelTime"),
                    item.optInt("roadConditionType")));
        }
        return Collections.unmodifiableList(list);
    }
}
