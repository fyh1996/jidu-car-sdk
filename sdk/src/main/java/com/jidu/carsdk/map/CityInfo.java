package com.jidu.carsdk.map;

import org.json.JSONObject;

/** currentCityInfo 的 JSON。 */
public final class CityInfo {
    public final Integer cityId;
    public final String cityName;
    public final String districtName;
    public final String provinceName;

    private CityInfo(Integer cityId, String cityName, String districtName, String provinceName) {
        this.cityId = cityId;
        this.cityName = cityName;
        this.districtName = districtName;
        this.provinceName = provinceName;
    }

    public static CityInfo parse(String raw) {
        JSONObject object = MapJson.object(raw);
        if (object == null) {
            return null;
        }
        return new CityInfo(
                MapJson.integer(object, "cityId"),
                MapJson.text(object, "cityName"),
                MapJson.text(object, "districtName"),
                MapJson.text(object, "provinceName"));
    }
}
