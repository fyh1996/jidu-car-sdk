package com.jidu.carsdk.map;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 事务 10 的原始剩余信息。remainDistance 单位米，remainTime 单位秒。-1 表示被重置。 */
public final class RemainInfo {
    public final Integer remainDistance;
    public final Integer remainTime;
    public final int[] auxRemainDist;
    public final int[] auxRemainTime;
    public final String[] auxLabelInfo;
    public final String[] auxTollInfo;
    public final int[] remainTrafficLight;
    public final List<Way> wayList;

    private RemainInfo(Integer remainDistance, Integer remainTime, int[] auxRemainDist, int[] auxRemainTime,
                       String[] auxLabelInfo, String[] auxTollInfo, int[] remainTrafficLight, List<Way> wayList) {
        this.remainDistance = remainDistance;
        this.remainTime = remainTime;
        this.auxRemainDist = auxRemainDist;
        this.auxRemainTime = auxRemainTime;
        this.auxLabelInfo = auxLabelInfo;
        this.auxTollInfo = auxTollInfo;
        this.remainTrafficLight = remainTrafficLight;
        this.wayList = wayList;
    }

    public static RemainInfo parse(String raw) {
        JSONObject object = MapJson.object(raw);
        if (object == null) {
            return null;
        }
        JSONArray ways = MapJson.children(object, "wayList");
        List<Way> list = new ArrayList<Way>();
        if (ways != null) {
            for (int i = 0; i < ways.length(); i++) {
                Way way = Way.parse(ways.optJSONObject(i));
                if (way != null) {
                    list.add(way);
                }
            }
        }
        return new RemainInfo(
                MapJson.integer(object, "remainDistance"),
                MapJson.integer(object, "remainTime"),
                MapJson.ints(MapJson.children(object, "auxRemainDist")),
                MapJson.ints(MapJson.children(object, "auxRemainTime")),
                MapJson.strings(MapJson.children(object, "auxLabelInfo")),
                MapJson.strings(MapJson.children(object, "auxTollInfo")),
                MapJson.ints(MapJson.children(object, "remainTrafficLight")),
                Collections.unmodifiableList(list));
    }

    public static final class Way {
        public final Integer viaNumber;
        public final Integer remainDistance;
        public final Integer remainTime;

        private Way(Integer viaNumber, Integer remainDistance, Integer remainTime) {
            this.viaNumber = viaNumber;
            this.remainDistance = remainDistance;
            this.remainTime = remainTime;
        }

        static Way parse(JSONObject object) {
            if (object == null) {
                return null;
            }
            return new Way(MapJson.integer(object, "viaNumber"),
                    MapJson.integer(object, "remainDistance"),
                    MapJson.integer(object, "remainTime"));
        }
    }
}
