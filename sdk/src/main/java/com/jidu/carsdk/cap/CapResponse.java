package com.jidu.carsdk.cap;

import android.os.PersistableBundle;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 一次 CAP 调用返回的 PersistableBundle。成功码是字符串 "0"。 */
public final class CapResponse {
    public static final String ERR_CODE = "ErrCode";
    public static final String ERR_JSON = "ErrJson";
    public static final String CAP_TIME_JSON = "CapTimeJson";
    public static final String CAP_CACHE = "CAP_CACHE";
    public static final String OK = "0";

    private final PersistableBundle bundle;
    private final boolean valid;

    public CapResponse(PersistableBundle bundle) {
        this.bundle = bundle == null ? new PersistableBundle() : bundle;
        // 空 bundle 意味着服务端没有给出任何可用信息，不能当成成功。
        this.valid = bundle != null && bundle.size() > 0;
    }

    /** 服务端是否确实返回了内容。false 时不要用 success() 的结果做判断。 */
    public boolean valid() {
        return valid;
    }

    public PersistableBundle bundle() {
        return bundle;
    }

    public String get(String key) {
        return bundle.getString(key);
    }

    public String errCode() {
        return bundle.getString(ERR_CODE);
    }

    /** ErrCode 缺失或为 "0"，且 ErrJson 里没有 code 不是 "0" 的项。 */
    public boolean success() {
        String code = errCode();
        if (code != null && !OK.equals(code)) {
            return false;
        }
        for (SignalError error : errors()) {
            if (error.code != null && !OK.equals(error.code)) {
                return false;
            }
        }
        return true;
    }

    public boolean cached() {
        return "1".equals(bundle.getString(CAP_CACHE));
    }

    public Double number(String key) {
        String raw = get(key);
        if (raw == null || raw.length() == 0) {
            return null;
        }
        try {
            return Double.valueOf(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public Integer integer(String key) {
        Double value = number(key);
        if (value == null || value.isNaN() || value.isInfinite()) {
            return null;
        }
        return Integer.valueOf(value.intValue());
    }

    /**
     * 整包 ErrCode 不是 "0"，或 ErrJson 里这一路的 code 不是 "0"，这一路作废。
     * ErrCode 缺失时只看这一路。
     */
    public boolean usable(String signal) {
        if (signal == null) {
            return false;
        }
        String code = errCode();
        if (code != null && !OK.equals(code)) {
            return false;
        }
        for (SignalError error : errors()) {
            if (signal.equals(error.signal) && error.code != null && !OK.equals(error.code)) {
                return false;
            }
        }
        return true;
    }

    /** 按文档列出的结果键，取第一个可用且存在的值。全局失败时返回 null。空字符串会保留。 */
    public String first(String... keys) {
        String code = errCode();
        if (keys == null || (code != null && !OK.equals(code))) {
            return null;
        }
        for (String key : keys) {
            if (key == null || !usable(key) || !bundle.containsKey(key)) {
                continue;
            }
            return bundle.getString(key);
        }
        return null;
    }

    public Double firstNumber(String... keys) {
        String raw = first(keys);
        if (raw == null || raw.length() == 0) {
            return null;
        }
        try {
            return Double.valueOf(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public Integer firstInteger(String... keys) {
        Double value = firstNumber(keys);
        if (value == null || value.isNaN() || value.isInfinite()) {
            return null;
        }
        return Integer.valueOf(value.intValue());
    }

    public List<SignalError> errors() {
        return readErrors(bundle.getString(ERR_JSON));
    }

    public List<SignalTime> times() {
        String raw = bundle.getString(CAP_TIME_JSON);
        if (raw == null || raw.length() == 0) {
            return Collections.emptyList();
        }
        try {
            JSONArray array = new JSONArray(raw);
            List<SignalTime> list = new ArrayList<SignalTime>();
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.optJSONObject(i);
                if (item == null) {
                    continue;
                }
                list.add(new SignalTime(item.optString("signal", null), item.optLong("time")));
            }
            return list;
        } catch (JSONException e) {
            return Collections.emptyList();
        }
    }

    static List<SignalError> readErrors(String raw) {
        if (raw == null || raw.length() == 0) {
            return Collections.emptyList();
        }
        try {
            JSONArray array = new JSONArray(raw);
            List<SignalError> list = new ArrayList<SignalError>();
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.optJSONObject(i);
                if (item == null) {
                    continue;
                }
                list.add(new SignalError(item.optString("signal", null), item.optString("code", null)));
            }
            return list;
        } catch (JSONException e) {
            return Collections.emptyList();
        }
    }

    public static final class SignalError {
        public final String signal;
        public final String code;

        public SignalError(String signal, String code) {
            this.signal = signal;
            this.code = code;
        }
    }

    /** time 是开机后的单调纳秒，不是 Unix 时间。 */
    public static final class SignalTime {
        public final String signal;
        public final long time;

        public SignalTime(String signal, long time) {
            this.signal = signal;
            this.time = time;
        }
    }
}
