package com.jidu.carsdk.map;

import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

import com.jidu.carsdk.BinderCalls;

import java.util.concurrent.Callable;

/**
 * IVoiceBinder，地图语音服务 com.jidu.map.voice.service.VoiceService 的 Binder。
 *
 * <p>127 个事务全部按服务端 Stub.Proxy 的写入形状实现。返回值有四种：
 * String、int、boolean、void。写操作会改变实车导航状态，自动化测试前需人工确认环境。
 *
 * <p>本类只做协议转发，不解析返回内容。String 返回空串表示服务端没有数据，不要当 JSON 解析。
 */
public final class VoiceClient {
    public static final String DESCRIPTOR = "com.jidu.navi.exportservice.IVoiceBinder";
    /** 语音协议没有超时参数，客户端按这个上限兜底。 */
    public static final long DEFAULT_TIMEOUT_MS = 5000L;

    // ---- 监听器注册与注销（1-12）----
    public static final int TRANSACTION_REGISTER_SEARCH_OBSERVER = 1;
    public static final int TRANSACTION_UNREGISTER_SEARCH_OBSERVER = 2;
    public static final int TRANSACTION_REGISTER_GUIDANCE = 3;
    public static final int TRANSACTION_UNREGISTER_GUIDANCE = 4;
    public static final int TRANSACTION_REGISTER_ROUTE = 5;
    public static final int TRANSACTION_UNREGISTER_ROUTE = 6;
    public static final int TRANSACTION_REGISTER_ENGINE = 7;
    public static final int TRANSACTION_UNREGISTER_ENGINE = 8;
    public static final int TRANSACTION_REGISTER_MAP_STATUS = 9;
    public static final int TRANSACTION_UNREGISTER_MAP_STATUS = 10;
    public static final int TRANSACTION_REGISTER_MAP_ABILITY = 11;
    public static final int TRANSACTION_UNREGISTER_MAP_ABILITY = 12;

    // ---- 地图视图与缩放（13-23）----
    public static final int TRANSACTION_OPEN_MAP_VIEW_APP = 13;
    public static final int TRANSACTION_CLOSE_MAP_VIEW = 14;
    public static final int TRANSACTION_EXIT_MAP_VIEW_APP = 15;
    public static final int TRANSACTION_SET_CLIENT_ID = 16;
    public static final int TRANSACTION_SET_SCALE_LEVEL = 17;
    public static final int TRANSACTION_SET_MAX_LEVEL = 18;
    public static final int TRANSACTION_SET_MIN_LEVEL = 19;
    public static final int TRANSACTION_CURRENT_LEVEL = 20;
    public static final int TRANSACTION_BACK_TO_CAR = 21;
    public static final int TRANSACTION_SWITCH_MAP_MODE = 22;
    public static final int TRANSACTION_MAP_VIEW_MODE = 23;

    // ---- 路线与地址（24-38）----
    public static final int TRANSACTION_SET_ROUTE_OPTION = 24;
    public static final int TRANSACTION_QUERY_AHEAD_TRAFFIC = 25;
    public static final int TRANSACTION_SWITCH_ROUTE = 26;
    public static final int TRANSACTION_SET_HOME_ADDRESS = 27;
    public static final int TRANSACTION_SET_COMPANY_ADDRESS = 28;
    public static final int TRANSACTION_ADD_COLLECTION = 29;
    public static final int TRANSACTION_OPEN_HISTORY = 30;
    public static final int TRANSACTION_NAVIGATION_CONTROL = 31;
    public static final int TRANSACTION_START_ROUTE = 32;
    public static final int TRANSACTION_SELECT_ROUTE = 33;
    public static final int TRANSACTION_QUERY_DESTINATION_SURPLUS = 34;
    public static final int TRANSACTION_HOME_ADDRESS = 35;
    public static final int TRANSACTION_COMPANY_ADDRESS = 36;
    public static final int TRANSACTION_ENTER_FULL_VIEW = 37;
    public static final int TRANSACTION_EXIT_FULL_VIEW = 38;

    // ---- 限速与途经点（39-44）----
    /**
     * 服务端 ExportNaviUtils.getCurrentSpeedLimit 硬编码 return 0，且 invokeMethod 只认 String 返回值。
     * 这个事务能正常返回 int，但值恒为 0。要当前道路限速用 {@link #getGuidanceCurrentRoadLimitInfo()}。
     */
    public static final int TRANSACTION_CURRENT_SPEED_LIMIT = 39;
    public static final int TRANSACTION_SWITCH_TRAFFIC = 40;
    public static final int TRANSACTION_OPEN_OFFLINE_MAP_PAGE = 41;
    public static final int TRANSACTION_DELETE_WAY_POINT = 42;
    public static final int TRANSACTION_ADD_WAY_POINT = 43;
    public static final int TRANSACTION_SURPLUS_TRAFFIC_LIGHTS = 44;

    // ---- 泊车与状态（45-51）----
    public static final int TRANSACTION_SET_APA_STATUS = 45;
    public static final int TRANSACTION_SET_AVP_WORKING_STATUS = 46;
    public static final int TRANSACTION_SELECT_PARKING_SPACE_ID = 47;
    public static final int TRANSACTION_SET_AVP_LEARN_STATUS = 48;
    public static final int TRANSACTION_ENGINE_STATUS = 49;
    public static final int TRANSACTION_MAP_PAGE = 50;
    public static final int TRANSACTION_GUIDANCE_STATUS = 51;

    // ---- 导航控制与收藏（52-64）----
    public static final int TRANSACTION_CONTINUE_NAVI = 52;
    public static final int TRANSACTION_GO_HOME = 53;
    public static final int TRANSACTION_GO_TO_COMPANY = 54;
    public static final int TRANSACTION_ADDRESS = 55;
    public static final int TRANSACTION_WAY_POINTS_SIZE = 56;
    public static final int TRANSACTION_EDIT_WAY_POINT = 57;
    public static final int TRANSACTION_START_NAVI = 58;
    public static final int TRANSACTION_REMOVE_SCENE = 59;
    public static final int TRANSACTION_FAVORITE_LIST = 60;
    public static final int TRANSACTION_CHECK_KEY_WORD_MATCH = 61;
    public static final int TRANSACTION_ALL_FILTER_KEY = 62;
    public static final int TRANSACTION_ALL_FILTER_TYPE = 63;
    public static final int TRANSACTION_ALL_SDK_FILTER_CATEGORY = 64;

    // ---- 路线链接与视图状态（65-72）----
    public static final int TRANSACTION_ROUTE_LINK_INFO_LIST = 65;
    public static final int TRANSACTION_MAP_FULL_VIEW_STATUS = 66;
    public static final int TRANSACTION_LAST_DISTRICT_DETAIL_INFO = 67;
    public static final int TRANSACTION_TURN_PAGES = 68;
    public static final int TRANSACTION_OPEN_HISTORY_PAGE = 69;
    public static final int TRANSACTION_CLEAR_HISTORY = 70;
    public static final int TRANSACTION_SWITCH_GUIDANCE_ROAD = 71;
    public static final int TRANSACTION_CHANGE_OPTION_RE_ROUTE = 72;

    // ---- 导航信息查询（73-77）----
    public static final int TRANSACTION_GUIDANCE_TBT_INFO = 73;
    public static final int TRANSACTION_GUIDANCE_NEXT_ROAD_INFO = 74;
    public static final int TRANSACTION_GUIDANCE_TRAFFIC_LIGHTS = 75;
    public static final int TRANSACTION_GUIDANCE_CURRENT_ROAD_LIMIT_INFO = 76;
    public static final int TRANSACTION_TRAFFIC_JAM_INFO = 77;

    // ---- 播报与场景（78-83）----
    public static final int TRANSACTION_SWITCH_TTS_PLAY_MODE = 78;
    public static final int TRANSACTION_DELETE_FAVORITE = 79;
    public static final int TRANSACTION_OPEN_SCENE = 80;
    public static final int TRANSACTION_SEND_POC_DATA = 81;
    public static final int TRANSACTION_ALONG_SEARCH_VALUES = 82;
    public static final int TRANSACTION_MAP_DB_TABLE_STATUS = 83;

    // ---- 路况与视图（84-99）----
    public static final int TRANSACTION_CURRENT_TRAFFIC = 84;
    public static final int TRANSACTION_CURRENT_TTS_PLAY_MODE = 85;
    public static final int TRANSACTION_BEFORE_DISABLE_TTS_PLAY_MODE = 86;
    public static final int TRANSACTION_MAP_VIEW_STATE = 87;
    public static final int TRANSACTION_LAST_LOCATION = 88;
    public static final int TRANSACTION_SHOW_ETA_WAY_POINT_INFO = 89;
    public static final int TRANSACTION_CHANGE_ROAD_TYPE = 90;
    public static final int TRANSACTION_EXPORT_SEARCH = 91;
    public static final int TRANSACTION_CURRENT_GUIDANCE_OPTION = 92;
    public static final int TRANSACTION_ALL_WAY_POINTS = 93;
    public static final int TRANSACTION_END_POINT = 94;
    public static final int TRANSACTION_OPEN_HAVP = 95;
    public static final int TRANSACTION_OPEN_SLAM_MAP = 96;
    public static final int TRANSACTION_SETTING_ROUTE_OPTION = 97;
    public static final int TRANSACTION_AUTO_NAVI_SWITCH = 98;
    public static final int TRANSACTION_SWITCH_AUTO_NAVI = 99;

    // ---- 补能与版本（100-110）----
    public static final int TRANSACTION_CHARGING_STATION_SUGGEST = 100;
    public static final int TRANSACTION_MAP_FOREGROUND_STATUS = 101;
    public static final int TRANSACTION_STOP_ROUTE_TIMER = 102;
    public static final int TRANSACTION_MAP_VERSION_INFO = 103;
    public static final int TRANSACTION_FORMAT_REMAIN_INFO = 104;
    public static final int TRANSACTION_OPERATIONAL_HANDLE = 105;
    public static final int TRANSACTION_MAX_WAY_POINTS_COUNT = 106;
    public static final int TRANSACTION_CURRENT_SEARCH_LIST = 107;
    public static final int TRANSACTION_IS_SUPPORT_SUPPLY = 108;
    public static final int TRANSACTION_START_SUPPLY = 109;
    public static final int TRANSACTION_MAP_OTHER_ROUTE_LIST = 110;

    // ---- 算路与能耗（111-124）----
    public static final int TRANSACTION_CONTROLLER_ETA_BOARD = 111;
    public static final int TRANSACTION_CHANGE_ROUTE = 112;
    public static final int TRANSACTION_CANCEL_SEARCH_BY_TASK_ID = 113;
    public static final int TRANSACTION_ROUTE_DIFFERENT_INFO = 114;
    public static final int TRANSACTION_ANP_STATUS = 115;
    public static final int TRANSACTION_CLOSE_SEARCH_SCENE = 116;
    public static final int TRANSACTION_PB_PLAY_STATUS = 117;
    public static final int TRANSACTION_CANCEL_SUPPLY = 118;
    public static final int TRANSACTION_IS_ROUTING = 119;
    public static final int TRANSACTION_NAVI_SOC = 120;
    public static final int TRANSACTION_MAP_TIME_OUT = 121;
    public static final int TRANSACTION_SET_OCC_ENABLE = 122;
    public static final int TRANSACTION_OCC_ENABLE = 123;
    public static final int TRANSACTION_CANCEL_ROUTE = 124;

    // ---- 反射能力通道（125-127）----
    public static final int TRANSACTION_EXEC_NAVI_API = 125;
    public static final int TRANSACTION_EXEC_ROUTE_API = 126;
    public static final int TRANSACTION_EXEC_MAP_API = 127;

    public static final int ADDRESS_HOME = 1;
    public static final int ADDRESS_COMPANY = 2;

    private final IBinder remote;

    public VoiceClient(IBinder remote) {
        if (remote == null) {
            throw new IllegalArgumentException("remote");
        }
        this.remote = remote;
    }

    // ================= 监听器注册与注销 =================

    public void registerSearchResultObserver(IBinder listener) throws RemoteException {
        callVoid(TRANSACTION_REGISTER_SEARCH_OBSERVER, listener);
    }

    public void unRegisterSearchResultObserver(IBinder listener) throws RemoteException {
        callVoid(TRANSACTION_UNREGISTER_SEARCH_OBSERVER, listener);
    }

    public void registerGuidanceListener(IBinder listener) throws RemoteException {
        callVoid(TRANSACTION_REGISTER_GUIDANCE, listener);
    }

    public void unRegisterGuidanceListener(IBinder listener) throws RemoteException {
        callVoid(TRANSACTION_UNREGISTER_GUIDANCE, listener);
    }

    public void registerRouteListener(IBinder listener) throws RemoteException {
        callVoid(TRANSACTION_REGISTER_ROUTE, listener);
    }

    public void unRegisterRouteListener(IBinder listener) throws RemoteException {
        callVoid(TRANSACTION_UNREGISTER_ROUTE, listener);
    }

    public void registerEngineStatusListener(IBinder listener) throws RemoteException {
        callVoid(TRANSACTION_REGISTER_ENGINE, listener);
    }

    public void unRegisterEngineStatusListener(IBinder listener) throws RemoteException {
        callVoid(TRANSACTION_UNREGISTER_ENGINE, listener);
    }

    public void registerMapStatusListener(IBinder listener) throws RemoteException {
        callVoid(TRANSACTION_REGISTER_MAP_STATUS, listener);
    }

    public void unRegisterMapStatusListener(IBinder listener) throws RemoteException {
        callVoid(TRANSACTION_UNREGISTER_MAP_STATUS, listener);
    }

    public void registerMapAbilityListener(IBinder listener) throws RemoteException {
        callVoid(TRANSACTION_REGISTER_MAP_ABILITY, listener);
    }

    public void unRegisterMapAbilityListener(IBinder listener) throws RemoteException {
        callVoid(TRANSACTION_UNREGISTER_MAP_ABILITY, listener);
    }

    // ================= 地图视图与缩放 =================

    public void openMapViewApp(String param) throws RemoteException {
        callVoid(TRANSACTION_OPEN_MAP_VIEW_APP, param);
    }

    public void closeMapView() throws RemoteException {
        callVoid(TRANSACTION_CLOSE_MAP_VIEW);
    }

    public void exitMapViewApp() throws RemoteException {
        callVoid(TRANSACTION_EXIT_MAP_VIEW_APP);
    }

    public void setClientId(String packageName) throws RemoteException {
        callVoid(TRANSACTION_SET_CLIENT_ID, packageName);
    }

    public String setScaleLevel(int level, String first, String second) throws RemoteException {
        return call(TRANSACTION_SET_SCALE_LEVEL, level, first, second);
    }

    public String setMaxLevel(String first, String second) throws RemoteException {
        return call(TRANSACTION_SET_MAX_LEVEL, first, second);
    }

    public String setMinLevel(String first, String second) throws RemoteException {
        return call(TRANSACTION_SET_MIN_LEVEL, first, second);
    }

    public int getCurrentLevel() throws RemoteException {
        return callInt(TRANSACTION_CURRENT_LEVEL);
    }

    public String backToCar(String first, String second) throws RemoteException {
        return call(TRANSACTION_BACK_TO_CAR, first, second);
    }

    public String switchMapMode(int mode, String param) throws RemoteException {
        return call(TRANSACTION_SWITCH_MAP_MODE, mode, param);
    }

    public int getMapViewMode() throws RemoteException {
        return callInt(TRANSACTION_MAP_VIEW_MODE);
    }

    // ================= 路线与地址 =================

    public String setRouteOption(int option, boolean enable) throws RemoteException {
        return call(TRANSACTION_SET_ROUTE_OPTION, option, enable);
    }

    public String queryAheadTraffic() throws RemoteException {
        return call(TRANSACTION_QUERY_AHEAD_TRAFFIC);
    }

    public String switchRoute(int index) throws RemoteException {
        return call(TRANSACTION_SWITCH_ROUTE, index);
    }

    public void setHomeAddress(boolean flag, String address) throws RemoteException {
        callVoid(TRANSACTION_SET_HOME_ADDRESS, flag, address);
    }

    public void setCompanyAddress(boolean flag, String address) throws RemoteException {
        callVoid(TRANSACTION_SET_COMPANY_ADDRESS, flag, address);
    }

    public String addCollection(String param) throws RemoteException {
        return call(TRANSACTION_ADD_COLLECTION, param);
    }

    public void openHistory() throws RemoteException {
        callVoid(TRANSACTION_OPEN_HISTORY);
    }

    public String navigationControl(int action, String param) throws RemoteException {
        return call(TRANSACTION_NAVIGATION_CONTROL, action, param);
    }

    public String startRoute(String first, String second) throws RemoteException {
        return call(TRANSACTION_START_ROUTE, first, second);
    }

    public void selectRoute(int index) throws RemoteException {
        callVoid(TRANSACTION_SELECT_ROUTE, index);
    }

    public String queryDestinationSurplus() throws RemoteException {
        return call(TRANSACTION_QUERY_DESTINATION_SURPLUS);
    }

    public String getHomeAddress() throws RemoteException {
        return call(TRANSACTION_HOME_ADDRESS);
    }

    public String getCompanyAddress() throws RemoteException {
        return call(TRANSACTION_COMPANY_ADDRESS);
    }

    public String enterFullView(String param) throws RemoteException {
        return call(TRANSACTION_ENTER_FULL_VIEW, param);
    }

    public String exitFullView(String param) throws RemoteException {
        return call(TRANSACTION_EXIT_FULL_VIEW, param);
    }

    // ================= 限速与途经点 =================

    /** 服务端硬编码 return 0。要真实限速值用 {@link #getGuidanceCurrentRoadLimitInfo()}。 */
    public int getCurrentSpeedLimit() throws RemoteException {
        return callInt(TRANSACTION_CURRENT_SPEED_LIMIT);
    }

    public void switchTraffic(boolean enable) throws RemoteException {
        callVoid(TRANSACTION_SWITCH_TRAFFIC, enable);
    }

    public void openOfflineMapPage() throws RemoteException {
        callVoid(TRANSACTION_OPEN_OFFLINE_MAP_PAGE);
    }

    public String deleteWayPoint(int index, String param) throws RemoteException {
        return call(TRANSACTION_DELETE_WAY_POINT, index, param);
    }

    public String addWayPoint(String point, boolean flag, String param) throws RemoteException {
        return call(TRANSACTION_ADD_WAY_POINT, point, flag, param);
    }

    public String getSurplusTrafficLights() throws RemoteException {
        return call(TRANSACTION_SURPLUS_TRAFFIC_LIGHTS);
    }

    // ================= 泊车与状态 =================

    public void setApaStatus(int status) throws RemoteException {
        callVoid(TRANSACTION_SET_APA_STATUS, status);
    }

    public void setAvpWorkingStatus(int status) throws RemoteException {
        callVoid(TRANSACTION_SET_AVP_WORKING_STATUS, status);
    }

    public void selectParkingSpaceId(int id) throws RemoteException {
        callVoid(TRANSACTION_SELECT_PARKING_SPACE_ID, id);
    }

    public void setAvpLearnStatus(int status) throws RemoteException {
        callVoid(TRANSACTION_SET_AVP_LEARN_STATUS, status);
    }

    public int getEngineStatus() throws RemoteException {
        return callInt(TRANSACTION_ENGINE_STATUS);
    }

    public int getMapPage() throws RemoteException {
        return callInt(TRANSACTION_MAP_PAGE);
    }

    public int getGuidanceStatus() throws RemoteException {
        return callInt(TRANSACTION_GUIDANCE_STATUS);
    }

    // ================= 导航控制与收藏 =================

    public String continueNavi(String first, String second) throws RemoteException {
        return call(TRANSACTION_CONTINUE_NAVI, first, second);
    }

    public String goHome(String param) throws RemoteException {
        return call(TRANSACTION_GO_HOME, param);
    }

    public String goToCompany(String param) throws RemoteException {
        return call(TRANSACTION_GO_TO_COMPANY, param);
    }

    public String getAddress(int type) throws RemoteException {
        return call(TRANSACTION_ADDRESS, type);
    }

    public int getWayPointsSize(int type) throws RemoteException {
        return callInt(TRANSACTION_WAY_POINTS_SIZE, type);
    }

    public void editWayPoint(int index, String param) throws RemoteException {
        callVoid(TRANSACTION_EDIT_WAY_POINT, index, param);
    }

    public void startNavi() throws RemoteException {
        callVoid(TRANSACTION_START_NAVI);
    }

    public void removeScene(int scene) throws RemoteException {
        callVoid(TRANSACTION_REMOVE_SCENE, scene);
    }

    /** 无返回值。结果经 IMapAbilityListener.onGetFavoriteListSuccess 异步回调。 */
    public void getFavoriteList() throws RemoteException {
        callVoid(TRANSACTION_FAVORITE_LIST);
    }

    public int checkKeyWordMatch(String keyword) throws RemoteException {
        return callInt(TRANSACTION_CHECK_KEY_WORD_MATCH, keyword);
    }

    public String getAllFilterKey() throws RemoteException {
        return call(TRANSACTION_ALL_FILTER_KEY);
    }

    public String getAllFilterType(int type) throws RemoteException {
        return call(TRANSACTION_ALL_FILTER_TYPE, type);
    }

    /** 无返回值。结果经 IMapAbilityListener.onGetFilterCategorySuccess 异步回调。 */
    public void getAllSdkFilterCategory(String param) throws RemoteException {
        callVoid(TRANSACTION_ALL_SDK_FILTER_CATEGORY, param);
    }

    // ================= 路线链接与视图状态 =================

    /** 无返回值。结果经 ICallback 异步回调。 */
    public void getRouteLinkInfoList(IBinder callback) throws RemoteException {
        callVoid(TRANSACTION_ROUTE_LINK_INFO_LIST, callback);
    }

    public boolean getMapFullViewStatus() throws RemoteException {
        return callInt(TRANSACTION_MAP_FULL_VIEW_STATUS) != 0;
    }

    public String getLastDistrictDetailInfo() throws RemoteException {
        return call(TRANSACTION_LAST_DISTRICT_DETAIL_INFO);
    }

    public String turnPages(boolean forward) throws RemoteException {
        return call(TRANSACTION_TURN_PAGES, forward);
    }

    public String openHistoryPage(String param) throws RemoteException {
        return call(TRANSACTION_OPEN_HISTORY_PAGE, param);
    }

    public String clearHistory(String param, boolean flag) throws RemoteException {
        return call(TRANSACTION_CLEAR_HISTORY, param, flag);
    }

    public String switchGuidanceRoad(int road) throws RemoteException {
        return call(TRANSACTION_SWITCH_GUIDANCE_ROAD, road);
    }

    public String changeOptionReRoute(int option) throws RemoteException {
        return call(TRANSACTION_CHANGE_OPTION_RE_ROUTE, option);
    }

    // ================= 导航信息查询 =================

    public String getGuidanceTbtInfo() throws RemoteException {
        return call(TRANSACTION_GUIDANCE_TBT_INFO);
    }

    public String getGuidanceNextRoadInfo() throws RemoteException {
        return call(TRANSACTION_GUIDANCE_NEXT_ROAD_INFO);
    }

    public String getGuidanceTrafficLights(boolean flag) throws RemoteException {
        return call(TRANSACTION_GUIDANCE_TRAFFIC_LIGHTS, flag);
    }

    /** 当前道路限速值。数据来自 MCMapMatchInfo.speedLimit，不是测速摄像头位置。 */
    public String getGuidanceCurrentRoadLimitInfo() throws RemoteException {
        return call(TRANSACTION_GUIDANCE_CURRENT_ROAD_LIMIT_INFO);
    }

    public String getTrafficJamInfo(String param) throws RemoteException {
        return call(TRANSACTION_TRAFFIC_JAM_INFO, param);
    }

    // ================= 播报与场景 =================

    public String switchTTSPlayMode(int mode) throws RemoteException {
        return call(TRANSACTION_SWITCH_TTS_PLAY_MODE, mode);
    }

    public String deleteFavorite(String param) throws RemoteException {
        return call(TRANSACTION_DELETE_FAVORITE, param);
    }

    public String openScene(int scene, String param) throws RemoteException {
        return call(TRANSACTION_OPEN_SCENE, scene, param);
    }

    public void sendPocData(boolean flag, String param) throws RemoteException {
        callVoid(TRANSACTION_SEND_POC_DATA, flag, param);
    }

    public String getAlongSearchValues() throws RemoteException {
        return call(TRANSACTION_ALONG_SEARCH_VALUES);
    }

    public String getMapDBTableStatus(int type) throws RemoteException {
        return call(TRANSACTION_MAP_DB_TABLE_STATUS, type);
    }

    // ================= 路况与视图 =================

    public String getCurrentTraffic() throws RemoteException {
        return call(TRANSACTION_CURRENT_TRAFFIC);
    }

    public String getCurrentTTSPlayMode() throws RemoteException {
        return call(TRANSACTION_CURRENT_TTS_PLAY_MODE);
    }

    public String getBeforeDisableTTSPlayMode() throws RemoteException {
        return call(TRANSACTION_BEFORE_DISABLE_TTS_PLAY_MODE);
    }

    public String getMapViewState() throws RemoteException {
        return call(TRANSACTION_MAP_VIEW_STATE);
    }

    public String getLastLocation() throws RemoteException {
        return call(TRANSACTION_LAST_LOCATION);
    }

    public String showEtaWayPointInfo(boolean show) throws RemoteException {
        return call(TRANSACTION_SHOW_ETA_WAY_POINT_INFO, show);
    }

    public String changeRoadType(int type) throws RemoteException {
        return call(TRANSACTION_CHANGE_ROAD_TYPE, type);
    }

    public String exportSearch(String first, String second) throws RemoteException {
        return call(TRANSACTION_EXPORT_SEARCH, first, second);
    }

    public String getCurrentGuidanceOption() throws RemoteException {
        return call(TRANSACTION_CURRENT_GUIDANCE_OPTION);
    }

    public String getAllWayPoints() throws RemoteException {
        return call(TRANSACTION_ALL_WAY_POINTS);
    }

    public String getEndPoint() throws RemoteException {
        return call(TRANSACTION_END_POINT);
    }

    public String openHavp() throws RemoteException {
        return call(TRANSACTION_OPEN_HAVP);
    }

    public String openSlamMap(boolean flag, String param) throws RemoteException {
        return call(TRANSACTION_OPEN_SLAM_MAP, flag, param);
    }

    public String getSettingRouteOption() throws RemoteException {
        return call(TRANSACTION_SETTING_ROUTE_OPTION);
    }

    public String getAutoNaviSwitch() throws RemoteException {
        return call(TRANSACTION_AUTO_NAVI_SWITCH);
    }

    public String switchAutoNavi(boolean enable) throws RemoteException {
        return call(TRANSACTION_SWITCH_AUTO_NAVI, enable);
    }

    // ================= 补能与版本 =================

    public String chargingStationSuggest(String param) throws RemoteException {
        return call(TRANSACTION_CHARGING_STATION_SUGGEST, param);
    }

    public String getMapForegroundStatus() throws RemoteException {
        return call(TRANSACTION_MAP_FOREGROUND_STATUS);
    }

    public String stopRouteTimer() throws RemoteException {
        return call(TRANSACTION_STOP_ROUTE_TIMER);
    }

    public String getMapVersionInfo() throws RemoteException {
        return call(TRANSACTION_MAP_VERSION_INFO);
    }

    public String formatRemainInfo(String param) throws RemoteException {
        return call(TRANSACTION_FORMAT_REMAIN_INFO, param);
    }

    /** business 取值见 {@link OperationalBusiness}。 */
    public String mapOperationalHandle(String business, IBinder callback) throws RemoteException {
        return call(TRANSACTION_OPERATIONAL_HANDLE, business, callback);
    }

    public String getMaxWayPointsCount() throws RemoteException {
        return call(TRANSACTION_MAX_WAY_POINTS_COUNT);
    }

    public String getCurrentSearchList() throws RemoteException {
        return call(TRANSACTION_CURRENT_SEARCH_LIST);
    }

    public String isSupportSupply() throws RemoteException {
        return call(TRANSACTION_IS_SUPPORT_SUPPLY);
    }

    public String startSupply() throws RemoteException {
        return call(TRANSACTION_START_SUPPLY);
    }

    public String getMapOtherRouteList() throws RemoteException {
        return call(TRANSACTION_MAP_OTHER_ROUTE_LIST);
    }

    // ================= 算路与能耗 =================

    public String controllerEtaBoard(int action) throws RemoteException {
        return call(TRANSACTION_CONTROLLER_ETA_BOARD, action);
    }

    public String changeRoute(int index, String param) throws RemoteException {
        return call(TRANSACTION_CHANGE_ROUTE, index, param);
    }

    public String cancelSearchByTaskId(String taskId) throws RemoteException {
        return call(TRANSACTION_CANCEL_SEARCH_BY_TASK_ID, taskId);
    }

    public String getRouteDifferentInfo() throws RemoteException {
        return call(TRANSACTION_ROUTE_DIFFERENT_INFO);
    }

    public String getAnpStatus() throws RemoteException {
        return call(TRANSACTION_ANP_STATUS);
    }

    public String closeSearchScene() throws RemoteException {
        return call(TRANSACTION_CLOSE_SEARCH_SCENE);
    }

    public String getPbPlayStatus() throws RemoteException {
        return call(TRANSACTION_PB_PLAY_STATUS);
    }

    public String cancelSupply() throws RemoteException {
        return call(TRANSACTION_CANCEL_SUPPLY);
    }

    public String isRouting() throws RemoteException {
        return call(TRANSACTION_IS_ROUTING);
    }

    /** 无返回值。结果经 ICallback 异步回调。 */
    public void getNaviSoc(IBinder callback) throws RemoteException {
        callVoid(TRANSACTION_NAVI_SOC, callback);
    }

    public String getMapTimeOut(int type) throws RemoteException {
        return call(TRANSACTION_MAP_TIME_OUT, type);
    }

    public String setOccEnable(int enable) throws RemoteException {
        return call(TRANSACTION_SET_OCC_ENABLE, enable);
    }

    public String getOccEnable() throws RemoteException {
        return call(TRANSACTION_OCC_ENABLE);
    }

    public String cancelRoute() throws RemoteException {
        return call(TRANSACTION_CANCEL_ROUTE);
    }

    // ================= 反射能力通道 =================

    /** ability 取值见 {@link NaviAbility}。 */
    public String execNaviApi(String source, String ability, String mapParams, IBinder callback)
            throws RemoteException {
        return call(TRANSACTION_EXEC_NAVI_API, source, ability, mapParams, callback);
    }

    /** ability 取值见 {@link RouteAbility}。 */
    public String execRouteApi(String source, String ability, String mapParams, IBinder callback)
            throws RemoteException {
        return call(TRANSACTION_EXEC_ROUTE_API, source, ability, mapParams, callback);
    }

    /** ability 取值见 {@link MapAbility}。 */
    public String execMapApi(String source, String ability, String mapParams, IBinder callback)
            throws RemoteException {
        return call(TRANSACTION_EXEC_MAP_API, source, ability, mapParams, callback);
    }

    // ================= 传输层 =================

    private interface Writer {
        void write(Parcel in);
    }

    private interface Reader<T> {
        T read(Parcel out);
    }

    private <T> T transact(final int code, final Writer writer, final Reader<T> reader, String name)
            throws RemoteException {
        return BinderCalls.await(new Callable<T>() {
            @Override
            public T call() throws RemoteException {
                Parcel in = Parcel.obtain();
                Parcel out = Parcel.obtain();
                try {
                    in.writeInterfaceToken(DESCRIPTOR);
                    writer.write(in);
                    remote.transact(code, in, out, 0);
                    out.readException();
                    return reader.read(out);
                } finally {
                    out.recycle();
                    in.recycle();
                }
            }
        }, "voice:" + name, DEFAULT_TIMEOUT_MS);
    }

    private static final Reader<String> READ_STRING = new Reader<String>() {
        @Override
        public String read(Parcel out) {
            return out.readString();
        }
    };

    private static final Reader<Integer> READ_INT = new Reader<Integer>() {
        @Override
        public Integer read(Parcel out) {
            return Integer.valueOf(out.readInt());
        }
    };

    private static final Reader<Void> READ_VOID = new Reader<Void>() {
        @Override
        public Void read(Parcel out) {
            return null;
        }
    };

    private static final Writer NO_ARGS = new Writer() {
        @Override
        public void write(Parcel in) {
        }
    };

    // ---- String 返回 ----

    private String call(final int code) throws RemoteException {
        return transact(code, NO_ARGS, READ_STRING, String.valueOf(code));
    }

    private String call(final int code, final String a) throws RemoteException {
        return transact(code, new Writer() {
            @Override
            public void write(Parcel in) {
                in.writeString(a);
            }
        }, READ_STRING, String.valueOf(code));
    }

    private String call(final int code, final String a, final String b) throws RemoteException {
        return transact(code, new Writer() {
            @Override
            public void write(Parcel in) {
                in.writeString(a);
                in.writeString(b);
            }
        }, READ_STRING, String.valueOf(code));
    }

    private String call(final int code, final String a, final String b, final String c) throws RemoteException {
        return transact(code, new Writer() {
            @Override
            public void write(Parcel in) {
                in.writeString(a);
                in.writeString(b);
                in.writeString(c);
            }
        }, READ_STRING, String.valueOf(code));
    }

    private String call(final int code, final int a) throws RemoteException {
        return transact(code, new Writer() {
            @Override
            public void write(Parcel in) {
                in.writeInt(a);
            }
        }, READ_STRING, String.valueOf(code));
    }

    private String call(final int code, final int a, final String b) throws RemoteException {
        return transact(code, new Writer() {
            @Override
            public void write(Parcel in) {
                in.writeInt(a);
                in.writeString(b);
            }
        }, READ_STRING, String.valueOf(code));
    }

    private String call(final int code, final int a, final boolean b) throws RemoteException {
        return transact(code, new Writer() {
            @Override
            public void write(Parcel in) {
                in.writeInt(a);
                in.writeInt(b ? 1 : 0);
            }
        }, READ_STRING, String.valueOf(code));
    }

    private String call(final int code, final int a, final String b, final String c) throws RemoteException {
        return transact(code, new Writer() {
            @Override
            public void write(Parcel in) {
                in.writeInt(a);
                in.writeString(b);
                in.writeString(c);
            }
        }, READ_STRING, String.valueOf(code));
    }

    private String call(final int code, final boolean a) throws RemoteException {
        return transact(code, new Writer() {
            @Override
            public void write(Parcel in) {
                in.writeInt(a ? 1 : 0);
            }
        }, READ_STRING, String.valueOf(code));
    }

    private String call(final int code, final String a, final boolean b) throws RemoteException {
        return transact(code, new Writer() {
            @Override
            public void write(Parcel in) {
                in.writeString(a);
                in.writeInt(b ? 1 : 0);
            }
        }, READ_STRING, String.valueOf(code));
    }

    private String call(final int code, final boolean a, final String b) throws RemoteException {
        return transact(code, new Writer() {
            @Override
            public void write(Parcel in) {
                in.writeInt(a ? 1 : 0);
                in.writeString(b);
            }
        }, READ_STRING, String.valueOf(code));
    }

    private String call(final int code, final String a, final IBinder b) throws RemoteException {
        return transact(code, new Writer() {
            @Override
            public void write(Parcel in) {
                in.writeString(a);
                in.writeStrongBinder(b);
            }
        }, READ_STRING, String.valueOf(code));
    }

    private String call(final int code, final String a, final boolean b, final String c) throws RemoteException {
        return transact(code, new Writer() {
            @Override
            public void write(Parcel in) {
                in.writeString(a);
                in.writeInt(b ? 1 : 0);
                in.writeString(c);
            }
        }, READ_STRING, String.valueOf(code));
    }

    private String call(final int code, final String a, final String b, final String c, final IBinder d)
            throws RemoteException {
        return transact(code, new Writer() {
            @Override
            public void write(Parcel in) {
                in.writeString(a);
                in.writeString(b);
                in.writeString(c);
                in.writeStrongBinder(d);
            }
        }, READ_STRING, String.valueOf(code));
    }

    // ---- int 返回 ----

    private int callInt(final int code) throws RemoteException {
        Integer value = transact(code, NO_ARGS, READ_INT, String.valueOf(code));
        return value == null ? 0 : value.intValue();
    }

    private int callInt(final int code, final String a) throws RemoteException {
        Integer value = transact(code, new Writer() {
            @Override
            public void write(Parcel in) {
                in.writeString(a);
            }
        }, READ_INT, String.valueOf(code));
        return value == null ? 0 : value.intValue();
    }

    private int callInt(final int code, final int a) throws RemoteException {
        Integer value = transact(code, new Writer() {
            @Override
            public void write(Parcel in) {
                in.writeInt(a);
            }
        }, READ_INT, String.valueOf(code));
        return value == null ? 0 : value.intValue();
    }

    // ---- void 返回 ----

    private void callVoid(final int code) throws RemoteException {
        transact(code, NO_ARGS, READ_VOID, String.valueOf(code));
    }

    private void callVoid(final int code, final String a) throws RemoteException {
        transact(code, new Writer() {
            @Override
            public void write(Parcel in) {
                in.writeString(a);
            }
        }, READ_VOID, String.valueOf(code));
    }

    private void callVoid(final int code, final int a) throws RemoteException {
        transact(code, new Writer() {
            @Override
            public void write(Parcel in) {
                in.writeInt(a);
            }
        }, READ_VOID, String.valueOf(code));
    }

    private void callVoid(final int code, final boolean a) throws RemoteException {
        transact(code, new Writer() {
            @Override
            public void write(Parcel in) {
                in.writeInt(a ? 1 : 0);
            }
        }, READ_VOID, String.valueOf(code));
    }

    private void callVoid(final int code, final int a, final String b) throws RemoteException {
        transact(code, new Writer() {
            @Override
            public void write(Parcel in) {
                in.writeInt(a);
                in.writeString(b);
            }
        }, READ_VOID, String.valueOf(code));
    }

    private void callVoid(final int code, final boolean a, final String b) throws RemoteException {
        transact(code, new Writer() {
            @Override
            public void write(Parcel in) {
                in.writeInt(a ? 1 : 0);
                in.writeString(b);
            }
        }, READ_VOID, String.valueOf(code));
    }

    private void callVoid(final int code, final IBinder a) throws RemoteException {
        transact(code, new Writer() {
            @Override
            public void write(Parcel in) {
                in.writeStrongBinder(a);
            }
        }, READ_VOID, String.valueOf(code));
    }
}
