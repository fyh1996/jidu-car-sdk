package com.jidu.carsdk.map;

import android.os.Parcel;

/**
 * mapservice 的 MSResult，MapAPIService 里最常见的返回值。
 *
 * <p>服务端形状（{@code MSResult.writeToParcel}）：
 *
 * <pre>
 * int resultCode, int errorCode, String errorMsg, writeValue(value)
 * </pre>
 *
 * <p>{@code resultCode} 为 {@link #SUCCESS} 表示成功，{@link #FAIL} 表示失败。
 *
 * <p><b>关于 value：</b>它是 {@code Parcel.writeValue} 写的任意对象，类型随方法而变
 * （距离、收藏点、区域信息……）。SDK 不依赖地图 APK 的类，所以这里只解出
 * String / 数值 / boolean / byte[] 这类基础类型；遇到 Parcelable 时给出
 * {@link #valueClassName} 和 {@link #rawValue}（Parcelable body 的原始字节），
 * 由调用方按需要自行解析。body 不会被 SDK 强行解读，避免猜错字段顺序。
 */
public final class MapApiResult {
    public static final int SUCCESS = 1;
    public static final int FAIL = 2;

    private static final int VAL_NULL = -1;
    private static final int VAL_STRING = 0;
    private static final int VAL_INTEGER = 1;
    private static final int VAL_MAP = 2;
    private static final int VAL_BUNDLE = 3;
    private static final int VAL_PARCELABLE = 4;
    private static final int VAL_SHORT = 5;
    private static final int VAL_LONG = 6;
    private static final int VAL_FLOAT = 7;
    private static final int VAL_DOUBLE = 8;
    private static final int VAL_BOOLEAN = 9;
    private static final int VAL_CHARSEQUENCE = 10;
    private static final int VAL_LIST = 11;
    private static final int VAL_SPARSEARRAY = 12;
    private static final int VAL_BYTEARRAY = 13;
    private static final int VAL_STRINGARRAY = 14;
    private static final int VAL_IBINDER = 15;
    private static final int VAL_PARCELABLEARRAY = 16;
    private static final int VAL_OBJECTARRAY = 17;
    private static final int VAL_SERIALIZABLE = 21;

    public final int resultCode;
    public final int errorCode;
    public final String errorMsg;
    /** 基础类型时为实际值（String/Integer/Long/Float/Double/Boolean/byte[]），否则为 null。 */
    public final Object value;
    /** value 是 Parcelable 时的类名，否则为 null。 */
    public final String valueClassName;
    /** value 未能解码时，value 之后剩余的原始字节；已完整解码时为 null。 */
    public final byte[] rawValue;

    private MapApiResult(int resultCode, int errorCode, String errorMsg, Object value,
                         String valueClassName, byte[] rawValue) {
        this.resultCode = resultCode;
        this.errorCode = errorCode;
        this.errorMsg = errorMsg;
        this.value = value;
        this.valueClassName = valueClassName;
        this.rawValue = rawValue;
    }

    public boolean ok() {
        return resultCode == SUCCESS;
    }

    /**
     * 读 {@code readInt() != 0 ? MSResult.CREATOR.createFromParcel : null} 的形状。
     * 外层可空标记已由调用方读过时，用 {@link #readBody(Parcel)}。
     */
    static MapApiResult readNullable(Parcel in) {
        if (in.readInt() == 0) {
            return null;
        }
        return readBody(in);
    }

    static MapApiResult readBody(Parcel in) {
        int resultCode = in.readInt();
        int errorCode = in.readInt();
        String errorMsg = in.readString();

        int valueStart = in.dataPosition();
        int type = in.readInt();
        Object value = null;
        String className = null;
        byte[] raw = null;
        switch (type) {
            case VAL_NULL:
                break;
            case VAL_STRING:
                value = in.readString();
                break;
            case VAL_INTEGER:
                value = Integer.valueOf(in.readInt());
                break;
            case VAL_SHORT:
                value = Short.valueOf((short) in.readInt());
                break;
            case VAL_LONG:
                value = Long.valueOf(in.readLong());
                break;
            case VAL_FLOAT:
                value = Float.valueOf(in.readFloat());
                break;
            case VAL_DOUBLE:
                value = Double.valueOf(in.readDouble());
                break;
            case VAL_BOOLEAN:
                value = Boolean.valueOf(in.readInt() != 0);
                break;
            case VAL_BYTEARRAY:
                value = in.createByteArray();
                break;
            case VAL_STRINGARRAY:
                value = in.createStringArray();
                break;
            case VAL_CHARSEQUENCE:
                value = in.readString();
                break;
            case VAL_PARCELABLE:
                className = in.readString();
                raw = MapApiParcel.readRemaining(in);
                break;
            default:
                // 未覆盖的类型不猜形状，把 value 起始位置之后的字节整体留出来。
                in.setDataPosition(valueStart);
                raw = MapApiParcel.readRemaining(in);
                break;
        }
        return new MapApiResult(resultCode, errorCode, errorMsg, value, className, raw);
    }

    @Override
    public String toString() {
        return "MapApiResult{resultCode=" + resultCode + ", errorCode=" + errorCode
                + ", errorMsg=" + errorMsg + ", value=" + value
                + ", valueClassName=" + valueClassName
                + ", rawValue=" + (rawValue == null ? "null" : rawValue.length + "B") + "}";
    }
}
