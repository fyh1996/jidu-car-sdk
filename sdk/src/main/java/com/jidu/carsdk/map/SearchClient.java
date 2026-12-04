package com.jidu.carsdk.map;

import android.os.IBinder;
import android.os.RemoteException;

/**
 * com.jidu.map.mapapi.IMapSearchService，搜索服务。
 *
 * <p>由 {@link MapApiClient#getAPIBinder(String)} 传入
 * {@link MapApiClient#MODULE_SEARCH_SERVICE} 拿到。
 *
 * <p>事务表（17 个）：
 *
 * <pre>
 *  1 asyncSearchSug(MSSugSearchParams)                  int
 *  2 asyncSearchArea(MSAreaSearchParams)                int
 *  3 asyncSearchPoiDetail(MSPoiDetailSearchParams)      int
 *  4 asyncGetReverseGeocoding(MSReverseGeoSearchParams) int
 *  5 asyncSearchNearby(MSNearbySearchParams)            int
 *  6 asyncSearchAlongRoute(MSAlongRouteSearchParams)    int
 *  7 addSearchResultListener(IIMSSearchResultListener)      MSBaseError
 *  8 removeSearchResultListener(IIMSSearchResultListener)   MSBaseError
 *  9 addDistrictListener(IIMSDistrictListener)              MSBaseError
 * 10 removeDistrictListener(IIMSDistrictListener)           MSBaseError
 * 11 cancelSearch(int)                                  boolean
 * 12 addSearchResultListener2(MSToken, IIMSSearchResultListener)     MSResult
 * 13 removeSearchResultListener2(MSToken, IIMSSearchResultListener)  MSResult
 * 14 asyncGetReverseGeocoding2(MSToken, MSReverseGeoSearchParams)   MSResult
 * 15 asyncSearchSug2(MSToken, MSSugSearchParams)                   MSResult
 * 16 asyncSearchArea2(MSToken, MSAreaSearchParams)                 MSResult
 * 17 asyncSearchPoiDetail2(MSToken, MSPoiDetailSearchParams)       MSResult
 * </pre>
 *
 * <p>1–6 返回 int 搜索请求号，结果通过 {@code IIMSSearchResultListener} 异步回来；
 * {@link #cancelSearch(int)} 用这个号取消。12–17 是带 Token 的 v2 通道。
 *
 * <p>这比 {@code IMapBinder.execMapApi} 的反射通道规范：参数是强类型 Parcelable，
 * 结果走专用监听器而不是 JSON 字符串。
 */
public final class SearchClient extends MapApiModule {
    public static final String DESCRIPTOR = "com.jidu.map.mapapi.IMapSearchService";

    public static final int TRANSACTION_ASYNC_SEARCH_SUG = 1;
    public static final int TRANSACTION_ASYNC_SEARCH_AREA = 2;
    public static final int TRANSACTION_ASYNC_SEARCH_POI_DETAIL = 3;
    public static final int TRANSACTION_ASYNC_GET_REVERSE_GEOCODING = 4;
    public static final int TRANSACTION_ASYNC_SEARCH_NEARBY = 5;
    public static final int TRANSACTION_ASYNC_SEARCH_ALONG_ROUTE = 6;
    public static final int TRANSACTION_ADD_SEARCH_RESULT_LISTENER = 7;
    public static final int TRANSACTION_REMOVE_SEARCH_RESULT_LISTENER = 8;
    public static final int TRANSACTION_ADD_DISTRICT_LISTENER = 9;
    public static final int TRANSACTION_REMOVE_DISTRICT_LISTENER = 10;
    public static final int TRANSACTION_CANCEL_SEARCH = 11;
    public static final int TRANSACTION_ADD_SEARCH_RESULT_LISTENER_2 = 12;
    public static final int TRANSACTION_REMOVE_SEARCH_RESULT_LISTENER_2 = 13;
    public static final int TRANSACTION_ASYNC_GET_REVERSE_GEOCODING_2 = 14;
    public static final int TRANSACTION_ASYNC_SEARCH_SUG_2 = 15;
    public static final int TRANSACTION_ASYNC_SEARCH_AREA_2 = 16;
    public static final int TRANSACTION_ASYNC_SEARCH_POI_DETAIL_2 = 17;

    public SearchClient(IBinder remote) {
        super(remote, DESCRIPTOR, "search");
    }

    // ------------------------------------------------------------ v1 通道

    /** @return 搜索请求号，用于 {@link #cancelSearch(int)} */
    public int asyncSearchSug(SearchParams.Sug params) throws RemoteException {
        return callInt(TRANSACTION_ASYNC_SEARCH_SUG, SearchParams.request(params), "asyncSearchSug");
    }

    public int asyncSearchArea(SearchParams.Area params) throws RemoteException {
        return callInt(TRANSACTION_ASYNC_SEARCH_AREA, SearchParams.request(params), "asyncSearchArea");
    }

    public int asyncSearchPoiDetail(SearchParams.PoiDetail params) throws RemoteException {
        return callInt(TRANSACTION_ASYNC_SEARCH_POI_DETAIL, SearchParams.request(params),
                "asyncSearchPoiDetail");
    }

    public int asyncGetReverseGeocoding(SearchParams.ReverseGeo params) throws RemoteException {
        return callInt(TRANSACTION_ASYNC_GET_REVERSE_GEOCODING, SearchParams.request(params),
                "asyncGetReverseGeocoding");
    }

    public int asyncSearchNearby(SearchParams.Nearby params) throws RemoteException {
        return callInt(TRANSACTION_ASYNC_SEARCH_NEARBY, SearchParams.request(params),
                "asyncSearchNearby");
    }

    public int asyncSearchAlongRoute(SearchParams.AlongRoute params) throws RemoteException {
        return callInt(TRANSACTION_ASYNC_SEARCH_ALONG_ROUTE, SearchParams.request(params),
                "asyncSearchAlongRoute");
    }

    // ------------------------------------------------------------ 监听器

    public MapServiceError addSearchResultListener(IBinder listener) throws RemoteException {
        return callError(TRANSACTION_ADD_SEARCH_RESULT_LISTENER, binder(listener),
                "addSearchResultListener");
    }

    public MapServiceError removeSearchResultListener(IBinder listener) throws RemoteException {
        return callError(TRANSACTION_REMOVE_SEARCH_RESULT_LISTENER, binder(listener),
                "removeSearchResultListener");
    }

    public MapServiceError addDistrictListener(IBinder listener) throws RemoteException {
        return callError(TRANSACTION_ADD_DISTRICT_LISTENER, binder(listener), "addDistrictListener");
    }

    public MapServiceError removeDistrictListener(IBinder listener) throws RemoteException {
        return callError(TRANSACTION_REMOVE_DISTRICT_LISTENER, binder(listener),
                "removeDistrictListener");
    }

    public MapApiResult addSearchResultListener2(MapApiToken token, IBinder listener)
            throws RemoteException {
        return callResult(TRANSACTION_ADD_SEARCH_RESULT_LISTENER_2,
                tokenAndBinder(orDefault(token), listener), "addSearchResultListener2");
    }

    public MapApiResult removeSearchResultListener2(MapApiToken token, IBinder listener)
            throws RemoteException {
        return callResult(TRANSACTION_REMOVE_SEARCH_RESULT_LISTENER_2,
                tokenAndBinder(orDefault(token), listener), "removeSearchResultListener2");
    }

    /** @param requestId {@code asyncSearch*} 返回的请求号 */
    public boolean cancelSearch(int requestId) throws RemoteException {
        return callBoolean(TRANSACTION_CANCEL_SEARCH, intValue(requestId), "cancelSearch");
    }

    // ------------------------------------------------------------ v2 通道

    public MapApiResult asyncGetReverseGeocoding2(MapApiToken token, SearchParams.ReverseGeo params)
            throws RemoteException {
        return callResult(TRANSACTION_ASYNC_GET_REVERSE_GEOCODING_2,
                SearchParams.tokenRequest(orDefault(token), params), "asyncGetReverseGeocoding2");
    }

    public MapApiResult asyncSearchSug2(MapApiToken token, SearchParams.Sug params)
            throws RemoteException {
        return callResult(TRANSACTION_ASYNC_SEARCH_SUG_2,
                SearchParams.tokenRequest(orDefault(token), params), "asyncSearchSug2");
    }

    public MapApiResult asyncSearchArea2(MapApiToken token, SearchParams.Area params)
            throws RemoteException {
        return callResult(TRANSACTION_ASYNC_SEARCH_AREA_2,
                SearchParams.tokenRequest(orDefault(token), params), "asyncSearchArea2");
    }

    public MapApiResult asyncSearchPoiDetail2(MapApiToken token, SearchParams.PoiDetail params)
            throws RemoteException {
        return callResult(TRANSACTION_ASYNC_SEARCH_POI_DETAIL_2,
                SearchParams.tokenRequest(orDefault(token), params), "asyncSearchPoiDetail2");
    }

    private static MapApiToken orDefault(MapApiToken token) {
        return token == null ? MapApiToken.DEFAULT : token;
    }
}
