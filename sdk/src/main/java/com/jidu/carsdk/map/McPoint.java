package com.jidu.carsdk.map;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 定位点。getLastLocation 和 onLocationChange 用的是 GCJ-02，不靠 type 这个整数判断。 */
public final class McPoint {
    public static final int E6 = 100000;

    public final Double latitudeY;
    public final Double longitudeX;
    public final Integer latitudeE6;
    public final Integer longitudeE6;
    public final Double altitude;
    public final Integer type;

    private McPoint(Double latitudeY, Double longitudeX, Integer latitudeE6, Integer longitudeE6,
                    Double altitude, Integer type) {
        this.latitudeY = latitudeY;
        this.longitudeX = longitudeX;
        this.latitudeE6 = latitudeE6;
        this.longitudeE6 = longitudeE6;
        this.altitude = altitude;
        this.type = type;
    }

    /** 供 CameraParcel 从 mapservice 的 MSPoint Parcel 形状构造，不做 JSON 兜底换算。 */
    static McPoint of(Double latitudeY, Double longitudeX, Integer latitudeE6, Integer longitudeE6,
                      Double altitude, Integer type) {
        return new McPoint(latitudeY, longitudeX, latitudeE6, longitudeE6, altitude, type);
    }

    public static McPoint parse(JSONObject object) {
        if (object == null) {
            return null;
        }
        Double latitude = MapJson.coordinate(object, "latitudeY");
        Double longitude = MapJson.coordinate(object, "longitudeX");
        Integer latitudeE6 = MapJson.e6(object, "latitudeE6");
        Integer longitudeE6 = MapJson.e6(object, "longitudeE6");
        if (latitudeE6 == null && latitude != null && !object.has("latitudeE6")) {
            latitudeE6 = Integer.valueOf((int) (latitude.doubleValue() * E6));
        }
        if (longitudeE6 == null && longitude != null && !object.has("longitudeE6")) {
            longitudeE6 = Integer.valueOf((int) (longitude.doubleValue() * E6));
        }
        return new McPoint(latitude, longitude, latitudeE6, longitudeE6,
                MapJson.number(object, "altitude"), MapJson.integer(object, "type"));
    }

    public static McPoint from(ExportBody body) {
        if (body == null || !body.ok()) {
            return null;
        }
        return parse(body.object());
    }

    public boolean validLatLng() {
        return latitudeY != null && longitudeX != null
                && latitudeY.doubleValue() >= -90d && latitudeY.doubleValue() <= 90d
                && longitudeX.doubleValue() >= -180d && longitudeX.doubleValue() <= 180d;
    }
}
