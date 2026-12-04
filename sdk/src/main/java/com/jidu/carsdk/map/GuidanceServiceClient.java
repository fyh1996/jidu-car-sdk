package com.jidu.carsdk.map;

import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

import java.util.List;

/**
 * com.jidu.map.mapapi.IMapGuidanceService，mapservice 的导航服务。
 *
 * <p>由 {@link MapApiClient#getAPIBinder(String)} 传入
 * {@link MapApiClient#MODULE_GUIDANCE_SERVICE} 拿到。
 *
 * <p>注意服务端 MapGuidanceServiceImp 实现的是 jidu 版接口
 * （DESCRIPTOR com.jidu.map.mapapi.IMapGuidanceService，监听器 IIMSGuideInfoListener），
 * 不是百度 naviauto 版（com.baidu.naviauto.mapapi.IMapGuidanceService，IMCGuideInfoListener）。
 * 两者事务号和监听器结构都不同，不要混用。
 *
 * <p>addGuideInfoListener 走 MapGuidanceServiceImp 的直接注册，<b>不包 MSGuideInfoListenerWrap</b>，
 * 所以没有事件类型订阅过滤。这是选它而不是 {@link EventManagerClient} 的原因。
 *
 * <p>完整事务表（47 个）：
 *
 * <pre>
 *  1 addGuideInfoListener(IIMSGuideInfoListener)                 MSBaseError
 *  2 removeGuideInfoListener(IIMSGuideInfoListener)              MSBaseError
 *  3 addGuideOperationListener(IIMSGuideOperationListener)       MSBaseError
 *  4 removeGuideOperationListener(IIMSGuideOperationListener)    MSBaseError
 *  5 addRCPredictionListener(IIMSRCPredictionListener)           MSBaseError
 *  6 removeRCPredictionListener(IIMSRCPredictionListener)        MSBaseError
 *  7 addAssistantDriveRoadInfoListener(...)                      MSBaseError
 *  8 removeAssistantDriveRoadInfoListener(...)                   MSBaseError
 *  9 convertHdToSdInfo(long, MSGeoPoint, IIMSHdToSdConvertListener)  void
 * 10 isCruise()                                                  boolean
 * 11 addCruiseInfoListener(IIMSCruiseInfoListener)               MSBaseError
 * 12 removeCruiseInfoListener(IIMSCruiseInfoListener)            MSBaseError
 * 13 getAnpRender()                                              boolean
 * 14 getEnableAnp()                                              boolean
 * 15 getAssistantDriveRoadInfo()                                 MSAssistantDriveRoadInfo
 * 16 getCarProgress()                                            float
 * 17 getCruiseRoadCondition()                                    List&lt;MSCruiseRoadCondition&gt;
 * 18 getCurrentRoadCondition()                                   List&lt;MSRoadCondition&gt;
 * 19 getRouteSpeedInfo()                                         List&lt;MSRouteSpeedInfo&gt;
 * 20 getCurRouteTurnInfo(int)                                    List&lt;MSTurnInfo&gt;
 * 21 getGuidanceRouteDetailType()                                int
 * 22 getNearestElementRemainInfo(int)                            MSElementRemainInfo
 * 23 getPointAddDistance(MSGeoPoint)                             int
 * 24 getRouteRoadEventList(int)                                  List&lt;MSRoadEventInfo&gt;
 * 25 getRouteSafetyInfoList(int)                                 List&lt;MSRouteSafetyInfo&gt;
 * 26 getSelectedRouteIndex()                                     int
 * 27 getTripSummaryInfo()                                        MSTripSummaryInfo
 * 28 getTripSummaryInfoEndOfManual(IIMSGetTripSummaryInfoListener)  void
 * 29 isGuidance()                                                boolean
 * 30 getRouteLinkInfoList()                                      void
 * 31 addRouteLinkInfoListener(IIMSLinkInfoListener)               void
 * 32 removeRouteLinkInfoListener(IIMSLinkInfoListener)            void
 * 33 requestGSNumber(String, IIMSGSNumberListener)               void
 * 34 addMapMatchListener(IIMSMapMatchingListener)                MSBaseError
 * 35 removeMapMatchListener(IIMSMapMatchingListener)             MSBaseError
 * 36 addAnpInfoListener(IIMSAnpInfoListener)                     void
 * 37 removeAnpInfoListener(IIMSAnpInfoListener)                  void
 * 38 addRoutePlanResultListener(MSToken, IIMSRoutePlanResultListener)     void
 * 39 removeRoutePlanResultListener(MSToken, IIMSRoutePlanResultListener)  void
 * 40 addIIMSGuideInfoListenerEx(MSToken, IIMSGuideInfoListenerEx)         void
 * 41 removeIIMSGuideInfoListenerEx(MSToken, IIMSGuideInfoListenerEx)      void
 * 42 startGuidance(MSToken)                                      MSResult
 * 43 addIIMSEtaForBatteryListener(MSToken, IIMSEtaForBatteryListener)     void
 * 44 removeIIMSEtaForBatteryListener(MSToken, IIMSEtaForBatteryListener)  void
 * 45 startGuidance2(MSToken, MSGuidanceParams, IIMSCommandListener)       MSResult
 * 46 requestPoiEtaInfo(MSToken, MSGuidanceParams, IIMSCommandListener)    MSResult
 * 47 getRemainInfo(MSToken)                                      MSResult
 * </pre>
 *
 * <p>事务 15 的 MSAssistantDriveRoadInfo 是两个未知结构的 typed list，
 * {@link #getAssistantDriveRoadInfo()} 返回原始字节。
 */
public final class GuidanceServiceClient extends MapApiModule {
    public static final String DESCRIPTOR = "com.jidu.map.mapapi.IMapGuidanceService";
    public static final long DEFAULT_TIMEOUT_MS = 5000L;

    public static final int TRANSACTION_ADD_GUIDE_INFO_LISTENER = 1;
    public static final int TRANSACTION_REMOVE_GUIDE_INFO_LISTENER = 2;
    public static final int TRANSACTION_ADD_GUIDE_OPERATION_LISTENER = 3;
    public static final int TRANSACTION_REMOVE_GUIDE_OPERATION_LISTENER = 4;
    public static final int TRANSACTION_ADD_RC_PREDICTION_LISTENER = 5;
    public static final int TRANSACTION_REMOVE_RC_PREDICTION_LISTENER = 6;
    public static final int TRANSACTION_ADD_ASSISTANT_DRIVE_ROAD_INFO_LISTENER = 7;
    public static final int TRANSACTION_REMOVE_ASSISTANT_DRIVE_ROAD_INFO_LISTENER = 8;
    public static final int TRANSACTION_CONVERT_HD_TO_SD_INFO = 9;
    public static final int TRANSACTION_IS_CRUISE = 10;
    public static final int TRANSACTION_ADD_CRUISE_INFO_LISTENER = 11;
    public static final int TRANSACTION_REMOVE_CRUISE_INFO_LISTENER = 12;
    public static final int TRANSACTION_GET_ANP_RENDER = 13;
    public static final int TRANSACTION_GET_ENABLE_ANP = 14;
    public static final int TRANSACTION_GET_ASSISTANT_DRIVE_ROAD_INFO = 15;
    public static final int TRANSACTION_GET_CAR_PROGRESS = 16;
    public static final int TRANSACTION_GET_CRUISE_ROAD_CONDITION = 17;
    public static final int TRANSACTION_GET_CURRENT_ROAD_CONDITION = 18;
    public static final int TRANSACTION_GET_ROUTE_SPEED_INFO = 19;
    public static final int TRANSACTION_GET_CUR_ROUTE_TURN_INFO = 20;
    public static final int TRANSACTION_GET_GUIDANCE_ROUTE_DETAIL_TYPE = 21;
    public static final int TRANSACTION_GET_NEAREST_ELEMENT_REMAIN_INFO = 22;
    public static final int TRANSACTION_GET_POINT_ADD_DISTANCE = 23;
    public static final int TRANSACTION_GET_ROUTE_ROAD_EVENT_LIST = 24;
    public static final int TRANSACTION_GET_ROUTE_SAFETY_INFO_LIST = 25;
    public static final int TRANSACTION_GET_SELECTED_ROUTE_INDEX = 26;
    public static final int TRANSACTION_GET_TRIP_SUMMARY_INFO = 27;
    public static final int TRANSACTION_GET_TRIP_SUMMARY_INFO_END_OF_MANUAL = 28;
    public static final int TRANSACTION_IS_GUIDANCE = 29;
    public static final int TRANSACTION_GET_ROUTE_LINK_INFO_LIST = 30;
    public static final int TRANSACTION_ADD_ROUTE_LINK_INFO_LISTENER = 31;
    public static final int TRANSACTION_REMOVE_ROUTE_LINK_INFO_LISTENER = 32;
    public static final int TRANSACTION_REQUEST_GS_NUMBER = 33;
    public static final int TRANSACTION_ADD_MAP_MATCH_LISTENER = 34;
    public static final int TRANSACTION_REMOVE_MAP_MATCH_LISTENER = 35;
    public static final int TRANSACTION_ADD_ANP_INFO_LISTENER = 36;
    public static final int TRANSACTION_REMOVE_ANP_INFO_LISTENER = 37;
    public static final int TRANSACTION_ADD_ROUTE_PLAN_RESULT_LISTENER = 38;
    public static final int TRANSACTION_REMOVE_ROUTE_PLAN_RESULT_LISTENER = 39;
    public static final int TRANSACTION_ADD_GUIDE_INFO_LISTENER_EX = 40;
    public static final int TRANSACTION_REMOVE_GUIDE_INFO_LISTENER_EX = 41;
    public static final int TRANSACTION_START_GUIDANCE = 42;
    public static final int TRANSACTION_ADD_ETA_FOR_BATTERY_LISTENER = 43;
    public static final int TRANSACTION_REMOVE_ETA_FOR_BATTERY_LISTENER = 44;
    public static final int TRANSACTION_START_GUIDANCE_2 = 45;
    public static final int TRANSACTION_REQUEST_POI_ETA_INFO = 46;
    public static final int TRANSACTION_GET_REMAIN_INFO = 47;

    public GuidanceServiceClient(IBinder remote) {
        super(remote, DESCRIPTOR, "guidance");
    }

    // ------------------------------------------------------------ 监听器

    /** 注册导航信息监听器。返回 null 表示服务端没有给出 MSBaseError。 */
    public MapServiceError addGuideInfoListener(IBinder listener) throws RemoteException {
        return callError(TRANSACTION_ADD_GUIDE_INFO_LISTENER, binder(listener),
                "addGuideInfoListener");
    }

    public MapServiceError removeGuideInfoListener(IBinder listener) throws RemoteException {
        return callError(TRANSACTION_REMOVE_GUIDE_INFO_LISTENER, binder(listener),
                "removeGuideInfoListener");
    }

    public MapServiceError addGuideOperationListener(IBinder listener) throws RemoteException {
        return callError(TRANSACTION_ADD_GUIDE_OPERATION_LISTENER, binder(listener),
                "addGuideOperationListener");
    }

    public MapServiceError removeGuideOperationListener(IBinder listener) throws RemoteException {
        return callError(TRANSACTION_REMOVE_GUIDE_OPERATION_LISTENER, binder(listener),
                "removeGuideOperationListener");
    }

    public MapServiceError addRcPredictionListener(IBinder listener) throws RemoteException {
        return callError(TRANSACTION_ADD_RC_PREDICTION_LISTENER, binder(listener),
                "addRCPredictionListener");
    }

    public MapServiceError removeRcPredictionListener(IBinder listener) throws RemoteException {
        return callError(TRANSACTION_REMOVE_RC_PREDICTION_LISTENER, binder(listener),
                "removeRCPredictionListener");
    }

    public MapServiceError addAssistantDriveRoadInfoListener(IBinder listener)
            throws RemoteException {
        return callError(TRANSACTION_ADD_ASSISTANT_DRIVE_ROAD_INFO_LISTENER, binder(listener),
                "addAssistantDriveRoadInfoListener");
    }

    public MapServiceError removeAssistantDriveRoadInfoListener(IBinder listener)
            throws RemoteException {
        return callError(TRANSACTION_REMOVE_ASSISTANT_DRIVE_ROAD_INFO_LISTENER, binder(listener),
                "removeAssistantDriveRoadInfoListener");
    }

    public MapServiceError addCruiseInfoListener(IBinder listener) throws RemoteException {
        return callError(TRANSACTION_ADD_CRUISE_INFO_LISTENER, binder(listener),
                "addCruiseInfoListener");
    }

    public MapServiceError removeCruiseInfoListener(IBinder listener) throws RemoteException {
        return callError(TRANSACTION_REMOVE_CRUISE_INFO_LISTENER, binder(listener),
                "removeCruiseInfoListener");
    }

    public MapServiceError addMapMatchListener(IBinder listener) throws RemoteException {
        return callError(TRANSACTION_ADD_MAP_MATCH_LISTENER, binder(listener),
                "addMapMatchListener");
    }

    public MapServiceError removeMapMatchListener(IBinder listener) throws RemoteException {
        return callError(TRANSACTION_REMOVE_MAP_MATCH_LISTENER, binder(listener),
                "removeMapMatchListener");
    }

    public void addRouteLinkInfoListener(IBinder listener) throws RemoteException {
        callVoid(TRANSACTION_ADD_ROUTE_LINK_INFO_LISTENER, binder(listener),
                "addRouteLinkInfoListener");
    }

    public void removeRouteLinkInfoListener(IBinder listener) throws RemoteException {
        callVoid(TRANSACTION_REMOVE_ROUTE_LINK_INFO_LISTENER, binder(listener),
                "removeRouteLinkInfoListener");
    }

    public void addAnpInfoListener(IBinder listener) throws RemoteException {
        callVoid(TRANSACTION_ADD_ANP_INFO_LISTENER, binder(listener), "addAnpInfoListener");
    }

    public void removeAnpInfoListener(IBinder listener) throws RemoteException {
        callVoid(TRANSACTION_REMOVE_ANP_INFO_LISTENER, binder(listener), "removeAnpInfoListener");
    }

    public void addRoutePlanResultListener(MapApiToken token, IBinder listener)
            throws RemoteException {
        callVoid(TRANSACTION_ADD_ROUTE_PLAN_RESULT_LISTENER,
                tokenAndBinder(orDefault(token), listener), "addRoutePlanResultListener");
    }

    public void removeRoutePlanResultListener(MapApiToken token, IBinder listener)
            throws RemoteException {
        callVoid(TRANSACTION_REMOVE_ROUTE_PLAN_RESULT_LISTENER,
                tokenAndBinder(orDefault(token), listener), "removeRoutePlanResultListener");
    }

    public void addGuideInfoListenerEx(MapApiToken token, IBinder listener) throws RemoteException {
        callVoid(TRANSACTION_ADD_GUIDE_INFO_LISTENER_EX,
                tokenAndBinder(orDefault(token), listener), "addIIMSGuideInfoListenerEx");
    }

    public void removeGuideInfoListenerEx(MapApiToken token, IBinder listener)
            throws RemoteException {
        callVoid(TRANSACTION_REMOVE_GUIDE_INFO_LISTENER_EX,
                tokenAndBinder(orDefault(token), listener), "removeIIMSGuideInfoListenerEx");
    }

    public void addEtaForBatteryListener(MapApiToken token, IBinder listener)
            throws RemoteException {
        callVoid(TRANSACTION_ADD_ETA_FOR_BATTERY_LISTENER,
                tokenAndBinder(orDefault(token), listener), "addIIMSEtaForBatteryListener");
    }

    public void removeEtaForBatteryListener(MapApiToken token, IBinder listener)
            throws RemoteException {
        callVoid(TRANSACTION_REMOVE_ETA_FOR_BATTERY_LISTENER,
                tokenAndBinder(orDefault(token), listener), "removeIIMSEtaForBatteryListener");
    }

    public void getTripSummaryInfoEndOfManual(IBinder listener) throws RemoteException {
        callVoid(TRANSACTION_GET_TRIP_SUMMARY_INFO_END_OF_MANUAL, binder(listener),
                "getTripSummaryInfoEndOfManual");
    }

    public void requestGsNumber(String number, IBinder listener) throws RemoteException {
        callVoid(TRANSACTION_REQUEST_GS_NUMBER, stringAndBinder(number, listener), "requestGSNumber");
    }

    public void convertHdToSdInfo(final long linkId, final McGeoPoint point, IBinder listener)
            throws RemoteException {
        callVoid(TRANSACTION_CONVERT_HD_TO_SD_INFO, new Request() {
            @Override
            public void write(Parcel out) {
                out.writeLong(linkId);
                MapApiParcel.writeNullableGeoPoint(out, point);
                out.writeStrongBinder(listener);
            }
        }, "convertHdToSdInfo");
    }

    // ------------------------------------------------------------ 状态查询

    /** 是否处于巡航（未导航）状态。 */
    public boolean isCruise() throws RemoteException {
        return callBoolean(TRANSACTION_IS_CRUISE, null, "isCruise");
    }

    /** 是否处于导航状态。 */
    public boolean isGuidance() throws RemoteException {
        return callBoolean(TRANSACTION_IS_GUIDANCE, null, "isGuidance");
    }

    public boolean getAnpRender() throws RemoteException {
        return callBoolean(TRANSACTION_GET_ANP_RENDER, null, "getAnpRender");
    }

    public boolean getEnableAnp() throws RemoteException {
        return callBoolean(TRANSACTION_GET_ENABLE_ANP, null, "getEnableAnp");
    }

    public float getCarProgress() throws RemoteException {
        return callFloat(TRANSACTION_GET_CAR_PROGRESS, null, "getCarProgress");
    }

    public int getGuidanceRouteDetailType() throws RemoteException {
        return callInt(TRANSACTION_GET_GUIDANCE_ROUTE_DETAIL_TYPE, null,
                "getGuidanceRouteDetailType");
    }

    public int getSelectedRouteIndex() throws RemoteException {
        return callInt(TRANSACTION_GET_SELECTED_ROUTE_INDEX, null, "getSelectedRouteIndex");
    }

    /** 坐标用 {@link MapApiParcel#geoPoint(double, double, int)} 构造。 */
    public int getPointAddDistance(final McGeoPoint point) throws RemoteException {
        return callInt(TRANSACTION_GET_POINT_ADD_DISTANCE, new Request() {
            @Override
            public void write(Parcel out) {
                MapApiParcel.writeNullableGeoPoint(out, point);
            }
        }, "getPointAddDistance");
    }

    // ------------------------------------------------------------ 结构化查询

    public List<CruiseRoadCondition> getCruiseRoadCondition() throws RemoteException {
        return callTypedList(TRANSACTION_GET_CRUISE_ROAD_CONDITION, null,
                new MapApiParcel.Reader<CruiseRoadCondition>() {
                    @Override
                    public CruiseRoadCondition read(Parcel in) {
                        return CruiseRoadCondition.readBody(in);
                    }
                }, "getCruiseRoadCondition");
    }

    public List<RoadConditionItem> getCurrentRoadCondition() throws RemoteException {
        return callTypedList(TRANSACTION_GET_CURRENT_ROAD_CONDITION, null,
                new MapApiParcel.Reader<RoadConditionItem>() {
                    @Override
                    public RoadConditionItem read(Parcel in) {
                        return RoadConditionItem.readBody(in);
                    }
                }, "getCurrentRoadCondition");
    }

    public List<RouteSpeedInfo> getRouteSpeedInfo() throws RemoteException {
        return callTypedList(TRANSACTION_GET_ROUTE_SPEED_INFO, null,
                new MapApiParcel.Reader<RouteSpeedInfo>() {
                    @Override
                    public RouteSpeedInfo read(Parcel in) {
                        return RouteSpeedInfo.readBody(in);
                    }
                }, "getRouteSpeedInfo");
    }

    public List<TurnInfo> getCurRouteTurnInfo(int type) throws RemoteException {
        return callTypedList(TRANSACTION_GET_CUR_ROUTE_TURN_INFO, intValue(type),
                new MapApiParcel.Reader<TurnInfo>() {
                    @Override
                    public TurnInfo read(Parcel in) {
                        return TurnInfo.readBody(in);
                    }
                }, "getCurRouteTurnInfo");
    }

    public List<RoadEventInfo> getRouteRoadEventList(int type) throws RemoteException {
        return callTypedList(TRANSACTION_GET_ROUTE_ROAD_EVENT_LIST, intValue(type),
                new MapApiParcel.Reader<RoadEventInfo>() {
                    @Override
                    public RoadEventInfo read(Parcel in) {
                        return RoadEventInfo.readBody(in);
                    }
                }, "getRouteRoadEventList");
    }

    /** 路线上的安全设施（测速摄像头等），<b>带坐标</b>。 */
    public List<RouteSafetyInfo> getRouteSafetyInfoList(int type) throws RemoteException {
        return callTypedList(TRANSACTION_GET_ROUTE_SAFETY_INFO_LIST, intValue(type),
                new MapApiParcel.Reader<RouteSafetyInfo>() {
                    @Override
                    public RouteSafetyInfo read(Parcel in) {
                        return RouteSafetyInfo.readBody(in);
                    }
                }, "getRouteSafetyInfoList");
    }

    public ElementRemainInfo getNearestElementRemainInfo(int type) throws RemoteException {
        return callNullable(TRANSACTION_GET_NEAREST_ELEMENT_REMAIN_INFO, intValue(type),
                new MapApiParcel.Reader<ElementRemainInfo>() {
                    @Override
                    public ElementRemainInfo read(Parcel in) {
                        return ElementRemainInfo.readBody(in);
                    }
                }, "getNearestElementRemainInfo");
    }

    public TripSummaryInfo getTripSummaryInfo() throws RemoteException {
        return callNullable(TRANSACTION_GET_TRIP_SUMMARY_INFO, null,
                new MapApiParcel.Reader<TripSummaryInfo>() {
                    @Override
                    public TripSummaryInfo read(Parcel in) {
                        return TripSummaryInfo.readBody(in);
                    }
                }, "getTripSummaryInfo");
    }

    /**
     * MSAssistantDriveRoadInfo 的原始字节。
     *
     * <p>它是两个 typed list，元素结构未核对，SDK 不解码。
     */
    public byte[] getAssistantDriveRoadInfo() throws RemoteException {
        return callRaw(TRANSACTION_GET_ASSISTANT_DRIVE_ROAD_INFO, null, "getAssistantDriveRoadInfo");
    }

    // ------------------------------------------------------------ 命令

    public MapApiResult startGuidance(MapApiToken token) throws RemoteException {
        return callResult(TRANSACTION_START_GUIDANCE, token(orDefault(token)), "startGuidance");
    }

    public MapApiResult startGuidance2(MapApiToken token, GuidanceParams params, IBinder listener)
            throws RemoteException {
        return callResult(TRANSACTION_START_GUIDANCE_2,
                GuidanceParams.tokenRequest(orDefault(token), params, listener), "startGuidance2");
    }

    public MapApiResult requestPoiEtaInfo(MapApiToken token, GuidanceParams params, IBinder listener)
            throws RemoteException {
        return callResult(TRANSACTION_REQUEST_POI_ETA_INFO,
                GuidanceParams.tokenRequest(orDefault(token), params, listener), "requestPoiEtaInfo");
    }

    public MapApiResult getRemainInfo(MapApiToken token) throws RemoteException {
        return callResult(TRANSACTION_GET_REMAIN_INFO, token(orDefault(token)), "getRemainInfo");
    }

    /** 服务端是空实现，只是触发一次内部刷新。 */
    public void getRouteLinkInfoList() throws RemoteException {
        callVoid(TRANSACTION_GET_ROUTE_LINK_INFO_LIST, null, "getRouteLinkInfoList");
    }

    private static MapApiToken orDefault(MapApiToken token) {
        return token == null ? MapApiToken.DEFAULT : token;
    }
}
