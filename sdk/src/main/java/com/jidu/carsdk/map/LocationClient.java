package com.jidu.carsdk.map;

import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

/**
 * com.jidu.map.mapapi.IMapLocationService，定位服务。
 *
 * <p>由 {@link MapApiClient#getAPIBinder(String)} 传入
 * {@link MapApiClient#MODULE_LOCATION_SERVICE} 拿到。
 *
 * <p>事务表（8 个）：
 *
 * <pre>
 * 1 addLocationListener(IIMSLocationListener)              MSBaseError
 * 2 removeLocationListener(IIMSLocationListener)           MSBaseError
 * 3 getLastValidLocation()                                 MSMapAutoLocation
 * 4 getLastDistrictDetailInfo(MSToken)                     MSResult
 * 5 addTcamLocationListener(MSToken, IIMSTcamLocationListener)     MSResult
 * 6 removeTcamLocationListener(MSToken, IIMSTcamLocationListener)  MSResult
 * 7 addDistrictUpdateListener(MSToken, IIMSDistrictUpdateListener)     MSResult
 * 8 removeDistrictUpdateListener(MSToken, IIMSDistrictUpdateListener)  MSResult
 * </pre>
 *
 * <p>已核对实现：Token 只进日志，没有调用方校验；
 * {@code getLastValidLocation()} 先取 TCAM 定位，取不到再回落到百度 SDK 定位。
 */
public final class LocationClient extends MapApiModule {
    public static final String DESCRIPTOR = "com.jidu.map.mapapi.IMapLocationService";

    public static final int TRANSACTION_ADD_LOCATION_LISTENER = 1;
    public static final int TRANSACTION_REMOVE_LOCATION_LISTENER = 2;
    public static final int TRANSACTION_GET_LAST_VALID_LOCATION = 3;
    public static final int TRANSACTION_GET_LAST_DISTRICT_DETAIL_INFO = 4;
    public static final int TRANSACTION_ADD_TCAM_LOCATION_LISTENER = 5;
    public static final int TRANSACTION_REMOVE_TCAM_LOCATION_LISTENER = 6;
    public static final int TRANSACTION_ADD_DISTRICT_UPDATE_LISTENER = 7;
    public static final int TRANSACTION_REMOVE_DISTRICT_UPDATE_LISTENER = 8;

    public LocationClient(IBinder remote) {
        super(remote, DESCRIPTOR, "location");
    }

    public MapServiceError addLocationListener(IBinder listener) throws RemoteException {
        return callError(TRANSACTION_ADD_LOCATION_LISTENER, binder(listener), "addLocationListener");
    }

    public MapServiceError removeLocationListener(IBinder listener) throws RemoteException {
        return callError(TRANSACTION_REMOVE_LOCATION_LISTENER, binder(listener),
                "removeLocationListener");
    }

    /**
     * 最近一次有效定位。字段比 {@code IMapBinder.getLastLocation()} 全，
     * 多出 provider、providerType、sourceFlag、satellitesNumber 和两个 tick。
     */
    public MapAutoLocation getLastValidLocation() throws RemoteException {
        return callNullable(TRANSACTION_GET_LAST_VALID_LOCATION, null,
                new MapApiParcel.Reader<MapAutoLocation>() {
                    @Override
                    public MapAutoLocation read(Parcel in) {
                        return MapAutoLocation.readBody(in);
                    }
                }, "getLastValidLocation");
    }

    /** 当前行政区划。value 是 MSDistrictDetailInfo，SDK 只给类名和原始字节。 */
    public MapApiResult getLastDistrictDetailInfo(MapApiToken token) throws RemoteException {
        return callResult(TRANSACTION_GET_LAST_DISTRICT_DETAIL_INFO, token(orDefault(token)),
                "getLastDistrictDetailInfo");
    }

    public MapApiResult addTcamLocationListener(MapApiToken token, IBinder listener)
            throws RemoteException {
        return callResult(TRANSACTION_ADD_TCAM_LOCATION_LISTENER,
                tokenAndBinder(orDefault(token), listener), "addTcamLocationListener");
    }

    public MapApiResult removeTcamLocationListener(MapApiToken token, IBinder listener)
            throws RemoteException {
        return callResult(TRANSACTION_REMOVE_TCAM_LOCATION_LISTENER,
                tokenAndBinder(orDefault(token), listener), "removeTcamLocationListener");
    }

    public MapApiResult addDistrictUpdateListener(MapApiToken token, IBinder listener)
            throws RemoteException {
        return callResult(TRANSACTION_ADD_DISTRICT_UPDATE_LISTENER,
                tokenAndBinder(orDefault(token), listener), "addDistrictUpdateListener");
    }

    public MapApiResult removeDistrictUpdateListener(MapApiToken token, IBinder listener)
            throws RemoteException {
        return callResult(TRANSACTION_REMOVE_DISTRICT_UPDATE_LISTENER,
                tokenAndBinder(orDefault(token), listener), "removeDistrictUpdateListener");
    }

    private static MapApiToken orDefault(MapApiToken token) {
        return token == null ? MapApiToken.DEFAULT : token;
    }
}
