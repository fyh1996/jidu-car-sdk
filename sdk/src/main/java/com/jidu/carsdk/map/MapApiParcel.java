package com.jidu.carsdk.map;

import android.os.Parcel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * MapAPIService 各模块共用的 Parcel 读写工具。
 *
 * <p>SDK 不依赖地图 APK 的类，所以嵌套结构一律手写。类名字符串必须与地图 APK 完全一致，
 * 服务端 {@code readParcelable} 靠它反射找 CREATOR。
 *
 * <p>已逐个核对的服务端形状：
 *
 * <pre>
 * MSPoint          double longitudeX, double latitudeY, double altitude,
 *                  int longitudeE6, int latitudeE6, int type
 * MSGeoPoint       Parcelable bdll, bdmc, gcjll, wgsll, int defaultType
 * MSMapBound       Parcelable leftTop, Parcelable rightBottom
 * MSRoutePoint     Parcelable naviPoint, Parcelable viewPoint, String name,
 *                  String address, String poiId, String routePointId,
 *                  String stdTag, String distance, int routeId, int poiType
 * MSToken          long time, int mapId, int currentCode, int commandCode,
 *                  String commandString
 * MSBaseSearchOptions       int netMode
 * MSBaseKeywordSearchOptions byte isChargingMap, int chargingSpeedType,
 *                  int chargingFreeType, String[] chargingBrands, String keyword,
 *                  Parcelable centerPoint, int curPageNum, int pageCount
 * </pre>
 */
final class MapApiParcel {
    static final String CLASS_POINT = "com.jidu.map.mapservice.api.location.struct.MSPoint";
    static final String CLASS_GEO_POINT = "com.jidu.map.mapservice.api.location.struct.MSGeoPoint";
    static final String CLASS_ROUTE_POINT = "com.jidu.map.mapservice.api.route.struct.MSRoutePoint";
    static final String CLASS_MAP_BOUND = "com.jidu.map.mapservice.api.map.MSMapBound";

    private MapApiParcel() {
    }

    // ------------------------------------------------------------------ 通用

    /**
     * 把当前位置到末尾的字节整体取出，并把位置推到末尾。
     *
     * <p>用于结构未知、但又不想让调用方拿不到数据的返回值。每个事务用独立 Parcel，
     * 不读不会影响后续事务，所以这里可以放心读到末尾。
     */
    static byte[] readRemaining(Parcel in) {
        int start = in.dataPosition();
        int end = in.dataSize();
        if (end <= start) {
            return new byte[0];
        }
        byte[] all = in.marshall();
        in.setDataPosition(end);
        if (all == null || all.length < end) {
            return new byte[0];
        }
        byte[] out = new byte[end - start];
        System.arraycopy(all, start, out, 0, out.length);
        return out;
    }

    /** {@code readInt() != 0 ? CREATOR.createFromParcel : null} 的外层标记。 */
    static boolean readPresent(Parcel in) {
        return in.readInt() != 0;
    }

    /** 读可空的 MSBaseError：{@code int code, String msg}。 */
    static MapServiceError readNullableError(Parcel in) {
        if (in.readInt() == 0) {
            return null;
        }
        return new MapServiceError(in.readInt(), in.readString());
    }

    /** 按 {@code createTypedArrayList} 的格式读列表，元素 body 交给 reader。 */
    static <T> List<T> readTypedList(Parcel in, Reader<T> reader) {
        int count = in.readInt();
        if (count < 0) {
            return null;
        }
        if (count == 0) {
            return Collections.emptyList();
        }
        List<T> list = new ArrayList<T>(count);
        for (int i = 0; i < count; i++) {
            list.add(readPresent(in) ? reader.read(in) : null);
        }
        return list;
    }

    /** 按 {@code writeTypedList} 的格式写列表。 */
    static <T> void writeTypedList(Parcel out, List<T> list, Writer<T> writer) {
        if (list == null) {
            out.writeInt(-1);
            return;
        }
        out.writeInt(list.size());
        for (int i = 0; i < list.size(); i++) {
            T item = list.get(i);
            if (item == null) {
                out.writeInt(0);
            } else {
                out.writeInt(1);
                writer.write(out, item);
            }
        }
    }

    interface Reader<T> {
        T read(Parcel in);
    }

    interface Writer<T> {
        void write(Parcel out, T value);
    }

    // ------------------------------------------------------------------ Token

    /** 写 {@code readInt() != 0 ? MSToken.CREATOR.createFromParcel : null} 的形状。 */
    static void writeToken(Parcel out, MapApiToken token) {
        if (token == null) {
            out.writeInt(0);
            return;
        }
        out.writeInt(1);
        token.writeBody(out);
    }

    // ------------------------------------------------------------------ 坐标

    /** 按 {@code writeParcelable(MSPoint)} 写：先类名，再 body。 */
    static void writePoint(Parcel out, McPoint point) {
        if (point == null) {
            out.writeString(null);
            return;
        }
        out.writeString(CLASS_POINT);
        out.writeDouble(orMin(point.longitudeX, Double.MIN_VALUE));
        out.writeDouble(orMin(point.latitudeY, Double.MIN_VALUE));
        out.writeDouble(orMin(point.altitude, Double.MIN_VALUE));
        out.writeInt(orMin(point.longitudeE6, Integer.MIN_VALUE));
        out.writeInt(orMin(point.latitudeE6, Integer.MIN_VALUE));
        out.writeInt(point.type == null ? 0 : point.type.intValue());
    }

    /** 按 {@code writeParcelable(MSGeoPoint)} 写：先类名，再 body。 */
    static void writeGeoPoint(Parcel out, McGeoPoint point) {
        if (point == null) {
            out.writeString(null);
            return;
        }
        out.writeString(CLASS_GEO_POINT);
        writePoint(out, point.bdll);
        writePoint(out, point.bdmc);
        writePoint(out, point.gcjll);
        writePoint(out, point.wgsll);
        out.writeInt(point.defaultType);
    }

    /** 写可空的 MSGeoPoint（外层带 int 标记）。 */
    static void writeNullableGeoPoint(Parcel out, McGeoPoint point) {
        if (point == null) {
            out.writeInt(0);
            return;
        }
        out.writeInt(1);
        writeGeoPointBody(out, point);
    }

    /** 只写 MSGeoPoint 的 body，不含类名。 */
    static void writeGeoPointBody(Parcel out, McGeoPoint point) {
        writePoint(out, point.bdll);
        writePoint(out, point.bdmc);
        writePoint(out, point.gcjll);
        writePoint(out, point.wgsll);
        out.writeInt(point.defaultType);
    }

    /**
     * 用一组经纬度构造 MSGeoPoint。
     *
     * <p>四个坐标槽都填同一组数值，只是各自的 type 标成对应坐标系。
     * 这样做是为了避免服务端在 {@code getBdll()} 之类的取值上碰到 null；
     * 真正的换算由服务端按 defaultType 决定，SDK 不做坐标转换。
     *
     * @param type {@link McGeoPoint#BD09LL} / {@link McGeoPoint#BD09MC} /
     *             {@link McGeoPoint#GCJ02} / {@link McGeoPoint#WGSLL}
     */
    static McGeoPoint geoPoint(double longitude, double latitude, int type) {
        McPoint bdll = pointOf(longitude, latitude, McGeoPoint.BD09LL);
        McPoint bdmc = pointOf(longitude, latitude, McGeoPoint.BD09MC);
        McPoint gcjll = pointOf(longitude, latitude, McGeoPoint.GCJ02);
        McPoint wgsll = pointOf(longitude, latitude, McGeoPoint.WGSLL);
        return McGeoPoint.of(type, bdll, bdmc, gcjll, wgsll);
    }

    private static McPoint pointOf(double longitude, double latitude, int type) {
        return McPoint.of(Double.valueOf(latitude), Double.valueOf(longitude),
                Integer.valueOf((int) (latitude * McPoint.E6)),
                Integer.valueOf((int) (longitude * McPoint.E6)),
                Double.valueOf(0d), Integer.valueOf(type));
    }

    private static double orMin(Double value, double fallback) {
        return value == null ? fallback : value.doubleValue();
    }

    private static int orMin(Integer value, int fallback) {
        return value == null ? fallback : value.intValue();
    }

    // ------------------------------------------------------------------ 读坐标

    static McPoint readPoint(Parcel in) {
        return CameraParcel.readPoint(in);
    }

    static McGeoPoint readGeoPoint(Parcel in) {
        return CameraParcel.readGeoPoint(in);
    }

    static McGeoPoint readNullableGeoPoint(Parcel in) {
        return readPresent(in) ? CameraParcel.readGeoPointBody(in) : null;
    }
}
