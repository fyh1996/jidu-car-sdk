package com.jidu.carsdk.map;

import org.json.JSONObject;

/** 一个地点上的四套坐标。0 用 bdll，1 用 bdmc，2 用 gcjll，3 用 wgsll。 */
public final class McGeoPoint {
    public static final int BD09LL = 0;
    public static final int BD09MC = 1;
    public static final int GCJ02 = 2;
    public static final int WGSLL = 3;

    public final int defaultType;
    public final McPoint bdll;
    public final McPoint bdmc;
    public final McPoint gcjll;
    public final McPoint wgsll;

    private McGeoPoint(int defaultType, McPoint bdll, McPoint bdmc, McPoint gcjll, McPoint wgsll) {
        this.defaultType = defaultType;
        this.bdll = bdll;
        this.bdmc = bdmc;
        this.gcjll = gcjll;
        this.wgsll = wgsll;
    }

    /** 供 CameraParcel 从 mapservice 的 MSGeoPoint Parcel 形状构造。 */
    static McGeoPoint of(int defaultType, McPoint bdll, McPoint bdmc, McPoint gcjll, McPoint wgsll) {
        return new McGeoPoint(defaultType, bdll, bdmc, gcjll, wgsll);
    }

    public static McGeoPoint parse(JSONObject object) {
        if (object == null) {
            return null;
        }
        Integer type = MapJson.integer(object, "defaultType");
        return new McGeoPoint(type == null ? -1 : type.intValue(),
                McPoint.parse(MapJson.child(object, "bdll")),
                McPoint.parse(MapJson.child(object, "bdmc")),
                McPoint.parse(MapJson.child(object, "gcjll")),
                McPoint.parse(MapJson.child(object, "wgsll")));
    }

    /** 按 defaultType 取默认点。不在 0 到 3 时返回 null。 */
    public McPoint selected() {
        switch (defaultType) {
            case BD09LL:
                return bdll;
            case BD09MC:
                return bdmc;
            case GCJ02:
                return gcjll;
            case WGSLL:
                return wgsll;
            default:
                return null;
        }
    }
}
