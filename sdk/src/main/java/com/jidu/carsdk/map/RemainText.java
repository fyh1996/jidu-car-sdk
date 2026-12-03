package com.jidu.carsdk.map;

import org.json.JSONObject;

/** formatRemainInfo 返回的 data。surplusTime 里的某一项可以是 null。 */
public final class RemainText {
    public final String[] distance;
    public final String[] surplusTime;
    public final String[] arriveTime;

    private RemainText(String[] distance, String[] surplusTime, String[] arriveTime) {
        this.distance = distance;
        this.surplusTime = surplusTime;
        this.arriveTime = arriveTime;
    }

    public static RemainText from(ExportBody body) {
        if (body == null || !body.ok()) {
            return null;
        }
        JSONObject object = body.object();
        if (object == null) {
            return null;
        }
        return new RemainText(
                MapJson.strings(MapJson.children(object, "distance")),
                MapJson.strings(MapJson.children(object, "surplusTime")),
                MapJson.strings(MapJson.children(object, "arriveTime")));
    }
}
