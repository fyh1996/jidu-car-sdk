package com.jidu.carsdk.map;

import android.os.Parcel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 手动读取 mapservice 的 Parcelable 结构。
 *
 * <p>SDK 不依赖地图 APK 的类，所以不能用 readParcelable / createTypedArrayList，
 * 必须按服务端 writeToParcel 的字段顺序逐个读。顺序已逐个核对：
 *
 * <pre>
 * MSForwardCameraInfo: int type, int remainDistance, int speedLimit,
 *                      byte isOverSpeed, Parcelable position
 * MSGeoPoint:         Parcelable bdll, bdmc, gcjll, wgsll, int defaultType
 * MSPoint:            double longitudeX, double latitudeY, double altitude,
 *                      int longitudeE6, int latitudeE6, int type
 * MSCameraInfo:       int id, int type, int remainDistance, int speedLimit,
 *                      int averageSpeed, float startX, startY, endX, endY
 * </pre>
 *
 * <p>Android 的 writeParcelable 先写类名再写 body，所以读嵌套 Parcelable 时
 * 必须先 readString 判空，不能直接读 body。
 */
final class CameraParcel {
    private CameraParcel() {
    }

    /** 读一个 writeParcelable 写出的 MSPoint。类名为 null 表示对象本身为 null。 */
    static McPoint readPoint(Parcel p) {
        if (p.readString() == null) {
            return null;
        }
        double longitudeX = p.readDouble();
        double latitudeY = p.readDouble();
        double altitude = p.readDouble();
        int longitudeE6 = p.readInt();
        int latitudeE6 = p.readInt();
        int type = p.readInt();
        return McPoint.of(Double.valueOf(longitudeX), Double.valueOf(latitudeY),
                Integer.valueOf(longitudeE6), Integer.valueOf(latitudeE6),
                Double.valueOf(altitude), Integer.valueOf(type));
    }

    /** 读一个 writeParcelable 写出的 MSGeoPoint。 */
    static McGeoPoint readGeoPoint(Parcel p) {
        if (p.readString() == null) {
            return null;
        }
        return readGeoPointBody(p);
    }

    /** 读 MSGeoPoint 的 body，不含类名。 */
    static McGeoPoint readGeoPointBody(Parcel p) {
        McPoint bdll = readPoint(p);
        McPoint bdmc = readPoint(p);
        McPoint gcjll = readPoint(p);
        McPoint wgsll = readPoint(p);
        int defaultType = p.readInt();
        return McGeoPoint.of(defaultType, bdll, bdmc, gcjll, wgsll);
    }

    /** 读 MSForwardCameraInfo 的 body，不含类名。 */
    static ForwardCamera readForwardCamera(Parcel p) {
        int type = p.readInt();
        int remainDistance = p.readInt();
        int speedLimit = p.readInt();
        boolean isOverSpeed = p.readByte() != 0;
        McGeoPoint position = readGeoPoint(p);
        return new ForwardCamera(type, remainDistance, speedLimit, isOverSpeed, position);
    }

    /** 读 MSCameraInfo 的 body，不含类名。 */
    static IntervalCamera readIntervalCamera(Parcel p) {
        int id = p.readInt();
        int type = p.readInt();
        int remainDistance = p.readInt();
        int speedLimit = p.readInt();
        int averageSpeed = p.readInt();
        float startX = p.readFloat();
        float startY = p.readFloat();
        float endX = p.readFloat();
        float endY = p.readFloat();
        return new IntervalCamera(id, type, remainDistance, speedLimit, averageSpeed,
                startX, startY, endX, endY);
    }

    /**
     * 按 createTypedArrayList 的格式读列表：先读长度，负数表示 null；
     * 每个元素前有一个 int 标记，非 0 才读 body。
     */
    static List<ForwardCamera> readForwardCameraList(Parcel p) {
        int count = p.readInt();
        if (count < 0) {
            return null;
        }
        if (count == 0) {
            return Collections.emptyList();
        }
        List<ForwardCamera> list = new ArrayList<ForwardCamera>(count);
        for (int i = 0; i < count; i++) {
            if (p.readInt() != 0) {
                list.add(readForwardCamera(p));
            } else {
                list.add(null);
            }
        }
        return list;
    }

    /**
     * 按 readInt() != 0 ? CREATOR.createFromParcel : null 的格式读单个可空对象。
     * 事务 7 和 8 的 MSCameraInfo 用这个形状。
     */
    static IntervalCamera readNullableIntervalCamera(Parcel p) {
        if (p.readInt() == 0) {
            return null;
        }
        return readIntervalCamera(p);
    }
}
