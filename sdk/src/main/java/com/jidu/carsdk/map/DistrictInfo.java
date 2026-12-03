package com.jidu.carsdk.map;

import org.json.JSONObject;

/** 最近一次行政区。没有 ExportBaseError 外壳。字段名 updataTime 沿用源码拼写，单位毫秒。 */
public final class DistrictInfo {
    public final Integer cityId;
    public final String cityName;
    public final String districtName;
    public final String provinceName;
    public final Long updataTime;

    private DistrictInfo(Integer cityId, String cityName, String districtName, String provinceName, Long updataTime) {
        this.cityId = cityId;
        this.cityName = cityName;
        this.districtName = districtName;
        this.provinceName = provinceName;
        this.updataTime = updataTime;
    }

    public static DistrictInfo parse(String raw) {
        JSONObject object = MapJson.object(raw);
        if (object == null) {
            return null;
        }
        return new DistrictInfo(
                MapJson.integer(object, "cityId"),
                MapJson.text(object, "cityName"),
                MapJson.text(object, "districtName"),
                MapJson.text(object, "provinceName"),
                MapJson.longer(object, "updataTime"));
    }
}
