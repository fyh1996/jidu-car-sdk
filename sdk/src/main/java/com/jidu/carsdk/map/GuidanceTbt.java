package com.jidu.carsdk.map;

import org.json.JSONObject;

/** getGuidanceTbtInfo 的带单位文案。空串表示还没有剩余信息。 */
public final class GuidanceTbt {
    public final String remainDistance;
    public final String remainTime;
    public final String[] arriveTime;
    public final String viaRemainDistance;
    public final String viaRemainTime;
    public final String[] viaArriveTime;

    private GuidanceTbt(String remainDistance, String remainTime, String[] arriveTime,
                        String viaRemainDistance, String viaRemainTime, String[] viaArriveTime) {
        this.remainDistance = remainDistance;
        this.remainTime = remainTime;
        this.arriveTime = arriveTime;
        this.viaRemainDistance = viaRemainDistance;
        this.viaRemainTime = viaRemainTime;
        this.viaArriveTime = viaArriveTime;
    }

    public static GuidanceTbt parse(String raw) {
        JSONObject object = MapJson.object(raw);
        if (object == null) {
            return null;
        }
        return new GuidanceTbt(
                MapJson.text(object, "remainDistance"),
                MapJson.text(object, "remainTime"),
                MapJson.strings(MapJson.children(object, "arriveTime")),
                MapJson.text(object, "viaRemainDistance"),
                MapJson.text(object, "viaRemainTime"),
                MapJson.strings(MapJson.children(object, "viaArriveTime")));
    }
}
