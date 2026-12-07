package com.jidu.carsdk.dvr;

import android.os.PersistableBundle;

import com.jidu.carsdk.cap.CapResponse;

/** 从 CAP 返回里解析行车记录仪常用的 {@code data} 字段。 */
public final class DvrResponse {

    private DvrResponse() {
    }

    /**
     * 语音侧 {@code camera/dvr/getUSBDeviceState} 等在成功时把状态放在字符串键 {@code data}。
     */
    public static Integer usbStateData(CapResponse response) {
        if (response == null || !response.success()) {
            return null;
        }
        Integer direct = response.integer("data");
        if (direct != null) {
            return direct;
        }
        String raw = response.get("data");
        if (raw == null || raw.length() == 0) {
            return null;
        }
        try {
            return Integer.valueOf(raw.trim());
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    /**
     * 相册订阅 {@code onUSBStateChange} 的异步包里，整型可能在 bundle 的 {@code data} 键（非字符串）。
     */
    public static Integer usbStateFromSignalBundle(CapResponse response) {
        if (response == null) {
            return null;
        }
        PersistableBundle bundle = response.bundle();
        if (bundle.containsKey("data")) {
            Object value = bundle.get("data");
            if (value instanceof Integer) {
                return (Integer) value;
            }
            if (value instanceof Long) {
                return Integer.valueOf(((Long) value).intValue());
            }
            if (value instanceof String) {
                try {
                    return Integer.valueOf(((String) value).trim());
                } catch (NumberFormatException ignored) {
                    return null;
                }
            }
        }
        return usbStateData(response);
    }
}