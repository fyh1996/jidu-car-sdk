package com.jidu.carsdk.map;

/**
 * mapservice 的 MSBaseError。code 为 0 通常表示成功，msg 是错误文本。
 * 本导出层没有 code 的枚举表。
 */
public final class MapServiceError {
    public final int code;
    public final String msg;

    MapServiceError(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public boolean ok() {
        return code == 0;
    }

    @Override
    public String toString() {
        return "MapServiceError{code=" + code + ", msg=" + msg + "}";
    }
}
