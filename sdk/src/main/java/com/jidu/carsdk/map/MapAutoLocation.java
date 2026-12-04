package com.jidu.carsdk.map;

import android.os.Parcel;

/**
 * MSMapAutoLocation，{@code IMapLocationService.getLastValidLocation()} 和
 * {@code IIMSLocationListener.onLocationChange} 的载荷。
 *
 * <p>比 {@code IMapBinder.getLastLocation()} 完整：多出 provider、providerType、
 * sourceFlag、satellitesNumber 和两个 tick。
 *
 * <p>写入形状（{@code MSMapAutoLocation.writeToParcel}）：
 *
 * <pre>
 * Parcelable point, String provider, int providerType, float accuracy,
 * float bearing, float speed, long sysTickCount, long gpsTickCount,
 * int type, int sourceFlag, int satellitesNumber
 * </pre>
 */
public final class MapAutoLocation {
    public final McGeoPoint point;
    public final String provider;
    public final int providerType;
    public final float accuracy;
    public final float bearing;
    public final float speed;
    public final long sysTickCount;
    public final long gpsTickCount;
    public final int type;
    public final int sourceFlag;
    public final int satellitesNumber;

    MapAutoLocation(McGeoPoint point, String provider, int providerType, float accuracy,
                    float bearing, float speed, long sysTickCount, long gpsTickCount,
                    int type, int sourceFlag, int satellitesNumber) {
        this.point = point;
        this.provider = provider;
        this.providerType = providerType;
        this.accuracy = accuracy;
        this.bearing = bearing;
        this.speed = speed;
        this.sysTickCount = sysTickCount;
        this.gpsTickCount = gpsTickCount;
        this.type = type;
        this.sourceFlag = sourceFlag;
        this.satellitesNumber = satellitesNumber;
    }

    static MapAutoLocation readBody(Parcel in) {
        McGeoPoint point = MapApiParcel.readGeoPoint(in);
        String provider = in.readString();
        int providerType = in.readInt();
        float accuracy = in.readFloat();
        float bearing = in.readFloat();
        float speed = in.readFloat();
        long sysTickCount = in.readLong();
        long gpsTickCount = in.readLong();
        int type = in.readInt();
        int sourceFlag = in.readInt();
        int satellitesNumber = in.readInt();
        return new MapAutoLocation(point, provider, providerType, accuracy, bearing, speed,
                sysTickCount, gpsTickCount, type, sourceFlag, satellitesNumber);
    }

    @Override
    public String toString() {
        return "MapAutoLocation{point=" + point + ", provider=" + provider
                + ", providerType=" + providerType + ", accuracy=" + accuracy
                + ", bearing=" + bearing + ", speed=" + speed + ", sysTickCount=" + sysTickCount
                + ", gpsTickCount=" + gpsTickCount + ", type=" + type
                + ", sourceFlag=" + sourceFlag + ", satellitesNumber=" + satellitesNumber + "}";
    }
}
