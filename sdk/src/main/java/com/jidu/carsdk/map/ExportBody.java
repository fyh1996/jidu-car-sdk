package com.jidu.carsdk.map;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 查询外壳。成功 code 是 0，msg 是 "ok"。没有 code 字段时不当成这个外壳。 */
public final class ExportBody {
    public final int code;
    public final String msg;
    private final Object data;
    public final boolean hasData;

    private ExportBody(int code, String msg, Object data, boolean hasData) {
        this.code = code;
        this.msg = msg;
        this.data = data;
        this.hasData = hasData;
    }

    public static ExportBody parse(String raw) {
        JSONObject object = MapJson.object(raw);
        if (object == null || !object.has("code")) {
            return null;
        }
        Object data = null;
        boolean hasData = object.has("data") && !object.isNull("data");
        if (hasData) {
            data = object.opt("data");
        }
        return new ExportBody(object.optInt("code"), MapJson.text(object, "msg"), data, hasData);
    }

    public boolean ok() {
        return code == 0;
    }

    public JSONObject object() {
        return data instanceof JSONObject ? (JSONObject) data : null;
    }

    public JSONArray array() {
        return data instanceof JSONArray ? (JSONArray) data : null;
    }

    public Boolean bool() {
        return data instanceof Boolean ? (Boolean) data : null;
    }

    public Integer integer() {
        return data instanceof Number ? Integer.valueOf(((Number) data).intValue()) : null;
    }

    public Double number() {
        return data instanceof Number ? Double.valueOf(((Number) data).doubleValue()) : null;
    }

    public static String remainRequest(double distanceMeters, double timeSeconds) {
        JSONObject object = new JSONObject();
        try {
            object.put("distance", distanceMeters);
            object.put("time", timeSeconds);
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
        return object.toString();
    }
}
