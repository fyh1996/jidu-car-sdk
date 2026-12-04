package com.jidu.carsdk.map;

import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

/**
 * com.jidu.map.mapapi.IMSMapView，地图视图状态、日志与收藏。
 *
 * <p>由 {@link MapApiClient#getAPIBinder(String)} 传入
 * {@link MapApiClient#MODULE_MAP_VIEW} 拿到。
 *
 * <p>事务表（13 个，全部返回 MSResult）：
 *
 * <pre>
 *  1 getMapViewState(MSToken)
 *  2 getDestination(MSToken)
 *  3 getWayPoints(MSToken)
 *  4 addMapViewListener(MSToken, IIMSMapViewListener)
 *  5 removeMapViewListener(MSToken, IIMSMapViewListener)
 *  6 getMapLogState(MSToken)
 *  7 getLogLevel(MSToken)
 *  8 addMapLogListener(MSToken, IIMSMapLogListener)
 *  9 removeMapLogListener(MSToken, IIMSMapLogListener)
 * 10 addFavoriteListener(MSToken, int, IIMSFavoriteListener)
 * 11 removeFavoriteListener(MSToken, IIMSFavoriteListener)
 * 12 getFavorite(MSToken, int)
 * 13 getDistance(MSToken, MSGeoPoint, MSGeoPoint)
 * </pre>
 *
 * <p>返回值都包在 {@link MapApiResult#value} 里，类型随方法而变，SDK 不解码，
 * 给出 {@link MapApiResult#valueClassName} 和 {@link MapApiResult#rawValue}。
 */
public final class MapViewClient extends MapApiModule {
    public static final String DESCRIPTOR = "com.jidu.map.mapapi.IMSMapView";

    public static final int TRANSACTION_GET_MAP_VIEW_STATE = 1;
    public static final int TRANSACTION_GET_DESTINATION = 2;
    public static final int TRANSACTION_GET_WAY_POINTS = 3;
    public static final int TRANSACTION_ADD_MAP_VIEW_LISTENER = 4;
    public static final int TRANSACTION_REMOVE_MAP_VIEW_LISTENER = 5;
    public static final int TRANSACTION_GET_MAP_LOG_STATE = 6;
    public static final int TRANSACTION_GET_LOG_LEVEL = 7;
    public static final int TRANSACTION_ADD_MAP_LOG_LISTENER = 8;
    public static final int TRANSACTION_REMOVE_MAP_LOG_LISTENER = 9;
    public static final int TRANSACTION_ADD_FAVORITE_LISTENER = 10;
    public static final int TRANSACTION_REMOVE_FAVORITE_LISTENER = 11;
    public static final int TRANSACTION_GET_FAVORITE = 12;
    public static final int TRANSACTION_GET_DISTANCE = 13;

    public MapViewClient(IBinder remote) {
        super(remote, DESCRIPTOR, "mapview");
    }

    public MapApiResult getMapViewState(MapApiToken token) throws RemoteException {
        return callResult(TRANSACTION_GET_MAP_VIEW_STATE, token(orDefault(token)), "getMapViewState");
    }

    public MapApiResult getDestination(MapApiToken token) throws RemoteException {
        return callResult(TRANSACTION_GET_DESTINATION, token(orDefault(token)), "getDestination");
    }

    public MapApiResult getWayPoints(MapApiToken token) throws RemoteException {
        return callResult(TRANSACTION_GET_WAY_POINTS, token(orDefault(token)), "getWayPoints");
    }

    public MapApiResult addMapViewListener(MapApiToken token, IBinder listener) throws RemoteException {
        return callResult(TRANSACTION_ADD_MAP_VIEW_LISTENER,
                tokenAndBinder(orDefault(token), listener), "addMapViewListener");
    }

    public MapApiResult removeMapViewListener(MapApiToken token, IBinder listener)
            throws RemoteException {
        return callResult(TRANSACTION_REMOVE_MAP_VIEW_LISTENER,
                tokenAndBinder(orDefault(token), listener), "removeMapViewListener");
    }

    public MapApiResult getMapLogState(MapApiToken token) throws RemoteException {
        return callResult(TRANSACTION_GET_MAP_LOG_STATE, token(orDefault(token)), "getMapLogState");
    }

    public MapApiResult getLogLevel(MapApiToken token) throws RemoteException {
        return callResult(TRANSACTION_GET_LOG_LEVEL, token(orDefault(token)), "getLogLevel");
    }

    public MapApiResult addMapLogListener(MapApiToken token, IBinder listener) throws RemoteException {
        return callResult(TRANSACTION_ADD_MAP_LOG_LISTENER,
                tokenAndBinder(orDefault(token), listener), "addMapLogListener");
    }

    public MapApiResult removeMapLogListener(MapApiToken token, IBinder listener)
            throws RemoteException {
        return callResult(TRANSACTION_REMOVE_MAP_LOG_LISTENER,
                tokenAndBinder(orDefault(token), listener), "removeMapLogListener");
    }

    /** @param type 收藏类型，含义本导出层没有枚举。 */
    public MapApiResult addFavoriteListener(MapApiToken token, int type, IBinder listener)
            throws RemoteException {
        return callResult(TRANSACTION_ADD_FAVORITE_LISTENER,
                tokenAndIntAndBinder(orDefault(token), type, listener), "addFavoriteListener");
    }

    public MapApiResult removeFavoriteListener(MapApiToken token, IBinder listener)
            throws RemoteException {
        return callResult(TRANSACTION_REMOVE_FAVORITE_LISTENER,
                tokenAndBinder(orDefault(token), listener), "removeFavoriteListener");
    }

    public MapApiResult getFavorite(MapApiToken token, int type) throws RemoteException {
        return callResult(TRANSACTION_GET_FAVORITE, tokenAndInt(orDefault(token), type),
                "getFavorite");
    }

    /** 两点间距离。坐标用 {@link MapApiParcel#geoPoint(double, double, int)} 构造。 */
    public MapApiResult getDistance(MapApiToken token, final McGeoPoint from, final McGeoPoint to)
            throws RemoteException {
        return callResult(TRANSACTION_GET_DISTANCE, new Request() {
            @Override
            public void write(Parcel out) {
                MapApiParcel.writeToken(out, orDefault(token));
                MapApiParcel.writeNullableGeoPoint(out, from);
                MapApiParcel.writeNullableGeoPoint(out, to);
            }
        }, "getDistance");
    }

    private static MapApiToken orDefault(MapApiToken token) {
        return token == null ? MapApiToken.DEFAULT : token;
    }
}
