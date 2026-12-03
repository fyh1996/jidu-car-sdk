package com.jidu.carsdk.map;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

/** 地图 JSON 的空串和哨兵。空串不是 JSON。纬度经度的无效值是 Double.MIN_VALUE，E6 是 Integer.MIN_VALUE。 */
public final class MapJson {
    private MapJson() {
    }

    public static JSONObject object(String raw) {
        Object value = value(raw);
        return value instanceof JSONObject ? (JSONObject) value : null;
    }

    public static JSONArray array(String raw) {
        Object value = value(raw);
        return value instanceof JSONArray ? (JSONArray) value : null;
    }

    public static Object value(String raw) {
        if (raw == null || raw.length() == 0) {
            return null;
        }
        try {
            Object parsed = new JSONTokener(raw).nextValue();
            // JSONTokener 会把未加引号的裸文本也读成 String；那不是合法 JSON。
            if (parsed instanceof String && !raw.trim().startsWith("\"")) {
                return null;
            }
            return parsed;
        } catch (JSONException e) {
            return null;
        }
    }

    public static String text(JSONObject object, String key) {
        if (object == null || !object.has(key) || object.isNull(key)) {
            return null;
        }
        return object.optString(key, null);
    }

    public static Double number(JSONObject object, String key) {
        if (object == null || !object.has(key) || object.isNull(key)) {
            return null;
        }
        double value = object.optDouble(key, Double.NaN);
        if (Double.isNaN(value)) {
            return null;
        }
        return Double.valueOf(value);
    }

    /** 纬度或经度。Double.MIN_VALUE 是无效哨兵。 */
    public static Double coordinate(JSONObject object, String key) {
        Double value = number(object, key);
        if (value == null || Double.compare(value.doubleValue(), Double.MIN_VALUE) == 0) {
            return null;
        }
        return value;
    }

    public static Integer integer(JSONObject object, String key) {
        if (object == null || !object.has(key) || object.isNull(key)) {
            return null;
        }
        return Integer.valueOf(object.optInt(key));
    }

    /** E6 的无效哨兵是 Integer.MIN_VALUE。 */
    public static Integer e6(JSONObject object, String key) {
        Integer value = integer(object, key);
        if (value == null || value.intValue() == Integer.MIN_VALUE) {
            return null;
        }
        return value;
    }

    public static Long longer(JSONObject object, String key) {
        if (object == null || !object.has(key) || object.isNull(key)) {
            return null;
        }
        return Long.valueOf(object.optLong(key));
    }

    public static Float floating(JSONObject object, String key) {
        Double value = number(object, key);
        if (value == null) {
            return null;
        }
        return Float.valueOf(value.floatValue());
    }

    public static Boolean bool(JSONObject object, String key) {
        if (object == null || !object.has(key) || object.isNull(key)) {
            return null;
        }
        return Boolean.valueOf(object.optBoolean(key));
    }

    public static JSONObject child(JSONObject object, String key) {
        if (object == null || !object.has(key) || object.isNull(key)) {
            return null;
        }
        return object.optJSONObject(key);
    }

    public static JSONArray children(JSONObject object, String key) {
        if (object == null || !object.has(key) || object.isNull(key)) {
            return null;
        }
        return object.optJSONArray(key);
    }

    public static String enumText(JSONObject object, String key) {
        if (object == null || !object.has(key) || object.isNull(key)) {
            return null;
        }
        Object value = object.opt(key);
        return value instanceof String ? (String) value : String.valueOf(value);
    }

    public static int[] ints(JSONArray array) {
        if (array == null) {
            return null;
        }
        int[] out = new int[array.length()];
        for (int i = 0; i < array.length(); i++) {
            out[i] = array.optInt(i);
        }
        return out;
    }

    public static String[] strings(JSONArray array) {
        if (array == null) {
            return null;
        }
        String[] out = new String[array.length()];
        for (int i = 0; i < array.length(); i++) {
            out[i] = array.isNull(i) ? null : array.optString(i, null);
        }
        return out;
    }
}
