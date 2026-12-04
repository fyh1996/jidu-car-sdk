package com.jidu.carsdk.map;

import android.os.Parcel;

import java.util.List;

/**
 * MSGuidanceParams，startGuidance2 / requestPoiEtaInfo 的参数。
 *
 * <p>写入形状（{@code MSGuidanceParams.writeToParcel}）：
 *
 * <pre>
 * Parcelable startPosit (MSGeoPoint), Parcelable endPoint (MSRoutePoint),
 * writeList(wayPointList), long x4, String x4
 * </pre>
 *
 * <p>后四个 long 和四个 String 在本 APK 里恒为 0 / null，没有语义。
 *
 * <p>{@code wayPointList} 服务端用 {@code readArrayList} 读，等价于先读 int 长度、
 * 再逐个 {@code readValue}。写空列表（长度 0）可以完全避开 writeValue 的类型标记差异。
 */
public final class GuidanceParams {
    public McGeoPoint startPosition;
    public RoutePoint endPoint;
    public List<RoutePoint> wayPoints;

    public GuidanceParams() {
    }

    public GuidanceParams(McGeoPoint startPosition, RoutePoint endPoint) {
        this.startPosition = startPosition;
        this.endPoint = endPoint;
    }

    void writeBody(Parcel out) {
        MapApiParcel.writeGeoPoint(out, startPosition);
        if (endPoint == null) {
            out.writeString(null);
        } else {
            out.writeString(MapApiParcel.CLASS_ROUTE_POINT);
            endPoint.writeBody(out);
        }
        if (wayPoints == null || wayPoints.isEmpty()) {
            out.writeInt(0);
        } else {
            out.writeInt(wayPoints.size());
            for (int i = 0; i < wayPoints.size(); i++) {
                RoutePoint point = wayPoints.get(i);
                if (point == null) {
                    out.writeInt(-1); // writeValue(null)
                } else {
                    out.writeInt(4);  // VAL_PARCELABLE
                    out.writeString(MapApiParcel.CLASS_ROUTE_POINT);
                    point.writeBody(out);
                }
            }
        }
        out.writeLong(0L);
        out.writeLong(0L);
        out.writeLong(0L);
        out.writeLong(0L);
        out.writeString(null);
        out.writeString(null);
        out.writeString(null);
        out.writeString(null);
    }

    static MapApiModule.Request tokenRequest(final MapApiToken token, final GuidanceParams params,
                                             final android.os.IBinder listener) {
        return new MapApiModule.Request() {
            @Override
            public void write(Parcel out) {
                MapApiParcel.writeToken(out, token);
                if (params == null) {
                    out.writeInt(0);
                } else {
                    out.writeInt(1);
                    params.writeBody(out);
                }
                out.writeStrongBinder(listener);
            }
        };
    }

    /**
     * MSRoutePoint（route.struct 包），起终点与途经点。
     *
     * <p>写入形状：{@code Parcelable naviPoint, Parcelable viewPoint, String name,
     * String address, String poiId, String routePointId, String stdTag,
     * String distance, int routeId, int poiType}。
     */
    public static final class RoutePoint {
        public McGeoPoint naviPoint;
        public McGeoPoint viewPoint;
        public String name;
        public String address;
        public String poiId;
        public String routePointId;
        public String stdTag;
        public String distance;
        public int routeId;
        public int poiType;

        public RoutePoint() {
        }

        public RoutePoint(McGeoPoint naviPoint, String name) {
            this.naviPoint = naviPoint;
            this.name = name;
        }

        void writeBody(Parcel out) {
            MapApiParcel.writeGeoPoint(out, naviPoint);
            MapApiParcel.writeGeoPoint(out, viewPoint);
            out.writeString(name);
            out.writeString(address);
            out.writeString(poiId);
            out.writeString(routePointId);
            out.writeString(stdTag);
            out.writeString(distance);
            out.writeInt(routeId);
            out.writeInt(poiType);
        }
    }
}
