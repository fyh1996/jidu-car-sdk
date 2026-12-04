package com.jidu.carsdk.map;

import android.os.Build;
import android.os.Parcel;

import java.util.List;

/**
 * IMapSearchService 的六个搜索参数。
 *
 * <p>每个参数类的 writeToParcel 顺序都已逐个核对，包括两层基类：
 *
 * <pre>
 * MSBaseSearchOptions        int netMode（默认 2）
 * MSBaseKeywordSearchOptions byte isChargingMap, int chargingSpeedType,
 *                            int chargingFreeType, String[] chargingBrands,
 *                            String keyword, Parcelable centerPoint,
 *                            int curPageNum, int pageCount
 * </pre>
 *
 * <p>mapBound / sortParams 这类嵌套结构没有公开语义，这里默认写 null；
 * 需要时用 {@link Area#mapBound} 等字段自行填充。
 */
public final class SearchParams {
    /** MSBaseSearchOptions 的 netMode 默认值。 */
    public static final int NET_MODE_DEFAULT = 2;

    private SearchParams() {
    }

    private static void writeBase(Parcel out, int netMode) {
        out.writeInt(netMode);
    }

    private static void writeKeywordBase(Parcel out, int netMode, String keyword,
                                         McGeoPoint centerPoint, int curPageNum, int pageCount) {
        writeBase(out, netMode);
        out.writeByte((byte) 0);          // isChargingMap
        out.writeInt(0);                  // chargingSpeedType
        out.writeInt(0);                  // chargingFreeType
        out.writeStringArray(null);       // chargingBrands
        out.writeString(keyword);
        MapApiParcel.writeGeoPoint(out, centerPoint);
        out.writeInt(curPageNum);
        out.writeInt(pageCount);
    }

    /** MSSugSearchParams，联想词搜索。 */
    public static final class Sug {
        public String keyword;
        public int districtId = -1;
        public McGeoPoint centerPosition;
        public boolean supportSugWord;
        public boolean supportHtmlName;
        public int netMode = NET_MODE_DEFAULT;

        void writeBody(Parcel out) {
            writeBase(out, netMode);
            out.writeString(keyword);
            out.writeInt(districtId);
            MapApiParcel.writeGeoPoint(out, centerPosition);
            MapApiParcel.writeGeoPoint(out, null); // mapBound
            // 服务端按自身 SDK_INT 决定读 boolean 还是 int，同设备一致。
            if (Build.VERSION.SDK_INT >= 29) {
                out.writeBoolean(supportSugWord);
                out.writeBoolean(supportHtmlName);
            } else {
                out.writeInt(supportSugWord ? 1 : 0);
                out.writeInt(supportHtmlName ? 1 : 0);
            }
            out.writeString("");
            out.writeString("");
        }
    }

    /** MSAreaSearchParams，区域搜索。 */
    public static final class Area {
        public String keyword;
        public McGeoPoint centerPoint;
        public int curPageNum;
        public int pageCount = 20;
        public int districtId;
        public McGeoPoint mapBoundLeftTop;
        public McGeoPoint mapBoundRightBottom;
        public int mapLevel;
        public boolean regionalSearch;
        public List<McGeoPoint> polygonBound;
        public int netMode = NET_MODE_DEFAULT;

        void writeBody(Parcel out) {
            writeKeywordBase(out, netMode, keyword, centerPoint, curPageNum, pageCount);
            out.writeInt(districtId);
            if (mapBoundLeftTop == null && mapBoundRightBottom == null) {
                out.writeString(null); // MSMapBound 整体为 null
            } else {
                out.writeString(MapApiParcel.CLASS_MAP_BOUND);
                MapApiParcel.writeGeoPoint(out, mapBoundLeftTop);
                MapApiParcel.writeGeoPoint(out, mapBoundRightBottom);
            }
            out.writeInt(mapLevel);
            out.writeByte(regionalSearch ? (byte) 1 : (byte) 0);
            out.writeString(null); // MSSearchSortParams
            MapApiParcel.writeTypedList(out, polygonBound, new MapApiParcel.Writer<McGeoPoint>() {
                @Override
                public void write(Parcel parcel, McGeoPoint value) {
                    MapApiParcel.writeGeoPointBody(parcel, value);
                }
            });
        }
    }

    /** MSNearbySearchParams，周边搜索。 */
    public static final class Nearby {
        public String keyword;
        public McGeoPoint centerPoint;
        public int curPageNum;
        public int pageCount = 20;
        public int boundaryRadius;
        public int mapLevel;
        public int netMode = NET_MODE_DEFAULT;

        void writeBody(Parcel out) {
            writeKeywordBase(out, netMode, keyword, centerPoint, curPageNum, pageCount);
            out.writeInt(boundaryRadius);
            out.writeInt(mapLevel);
        }
    }

    /** MSPoiDetailSearchParams，POI 详情。 */
    public static final class PoiDetail {
        public String uid;
        public String name;
        public int netMode = NET_MODE_DEFAULT;

        void writeBody(Parcel out) {
            writeBase(out, netMode);
            out.writeString(uid);
            out.writeString(name);
            out.writeString("");
        }
    }

    /** MSReverseGeoSearchParams，逆地理编码。 */
    public static final class ReverseGeo {
        public McGeoPoint position;
        public int netMode = NET_MODE_DEFAULT;

        void writeBody(Parcel out) {
            writeBase(out, netMode);
            MapApiParcel.writeGeoPoint(out, position);
        }
    }

    /** MSAlongRouteSearchParams，沿路线搜索。 */
    public static final class AlongRoute {
        public String keyword;
        public String subKeyword;
        public int distance;
        public int pageCount = 20;
        public int curPageNum;
        public int brandId;
        public int sortType;
        public boolean enableRouteProject;
        public int netMode = NET_MODE_DEFAULT;

        void writeBody(Parcel out) {
            writeBase(out, netMode);
            out.writeString(keyword);
            out.writeString(subKeyword);
            out.writeInt(distance);
            out.writeInt(pageCount);
            out.writeInt(curPageNum);
            out.writeInt(brandId);
            out.writeInt(sortType);
            out.writeInt(enableRouteProject ? 1 : 0);
        }
    }

    /** 把参数包成 {@code readInt() != 0 ? CREATOR.createFromParcel : null} 的请求。 */
    static MapApiModule.Request request(final Object params) {
        return new MapApiModule.Request() {
            @Override
            public void write(Parcel out) {
                if (params == null) {
                    out.writeInt(0);
                    return;
                }
                out.writeInt(1);
                if (params instanceof Sug) {
                    ((Sug) params).writeBody(out);
                } else if (params instanceof Area) {
                    ((Area) params).writeBody(out);
                } else if (params instanceof Nearby) {
                    ((Nearby) params).writeBody(out);
                } else if (params instanceof PoiDetail) {
                    ((PoiDetail) params).writeBody(out);
                } else if (params instanceof ReverseGeo) {
                    ((ReverseGeo) params).writeBody(out);
                } else if (params instanceof AlongRoute) {
                    ((AlongRoute) params).writeBody(out);
                } else {
                    throw new IllegalArgumentException("unknown search params: " + params.getClass());
                }
            }
        };
    }

    /** Token + 参数，用于 v2 通道。 */
    static MapApiModule.Request tokenRequest(final MapApiToken token, final Object params) {
        final MapApiModule.Request inner = request(params);
        return new MapApiModule.Request() {
            @Override
            public void write(Parcel out) {
                MapApiParcel.writeToken(out, token);
                inner.write(out);
            }
        };
    }
}
