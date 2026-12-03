package com.jidu.carsdk.map;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** onSendRouteToCar。id 是路线 id，end 是终点，wayList 是途经点。 */
public final class SendRoute {
    public final String id;
    public final McRoutePoint end;
    public final List<McRoutePoint> wayList;

    private SendRoute(String id, McRoutePoint end, List<McRoutePoint> wayList) {
        this.id = id;
        this.end = end;
        this.wayList = wayList;
    }

    public static SendRoute parse(String raw) {
        JSONObject object = MapJson.object(raw);
        if (object == null) {
            return null;
        }
        JSONArray ways = MapJson.children(object, "wayList");
        List<McRoutePoint> list = new ArrayList<McRoutePoint>();
        if (ways != null) {
            for (int i = 0; i < ways.length(); i++) {
                McRoutePoint point = McRoutePoint.parse(ways.optJSONObject(i));
                if (point != null) {
                    list.add(point);
                }
            }
        }
        Object id = object.has("id") && !object.isNull("id") ? object.opt("id") : null;
        return new SendRoute(id == null ? null : String.valueOf(id),
                McRoutePoint.parse(MapJson.child(object, "end")),
                Collections.unmodifiableList(list));
    }
}
