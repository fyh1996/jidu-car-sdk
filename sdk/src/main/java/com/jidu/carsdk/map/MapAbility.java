package com.jidu.carsdk.map;

/**
 * execMapApi（事务 36）能真正拿到结果的 ability 名。
 * 服务端约束见 {@link NaviAbility}。
 *
 * 地图类里返回 int / boolean / void 的方法很多（getCurrentLevel、getMapPage、
 * getMapViewMode、getMapFullViewStatus、enterFullView、switchMapMode 等），
 * 它们**拿不到结果**，调用只会得到 code 为 -1 的 ExportBaseError。
 * 这类「开页面」「切模式」的动作可以用，但不要指望返回值。
 */
public final class MapAbility {
    /** 地图版本信息。 */
    public static final String GET_MAP_VERSION_INFO = "getMapVersionInfo";
    /** 地图视图状态。 */
    public static final String GET_MAP_VIEW_STATE = "getMapViewState";
    /** 剩余红绿灯。 */
    public static final String GET_SURPLUS_TRAFFIC_LIGHTS = "getSurplusTrafficLights";
    /** 路线差异信息。 */
    public static final String GET_ROUTE_DIFFERENT_INFO = "getRouteDifferentInfo";
    /** 当前限行信息。 */
    public static final String GET_CURRENT_RESTRICTION = "getCurrentRestriction";
    /** 当前路况。 */
    public static final String GET_CURRENT_TRAFFIC = "getCurrentTraffic";
    /** 前方路况。 */
    public static final String QUERY_AHEAD_TRAFFIC = "queryAheadTraffic";
    /** 终点剩余。 */
    public static final String QUERY_DESTINATION_SURPLUS = "queryDestinationSurplus";
    /** 拥堵信息。params 是请求 JSON。 */
    public static final String GET_TRAFFIC_JAM_INFO = "getTrafficJamInfo";
    /** 自动导航开关状态。 */
    public static final String GET_AUTO_NAVI_SWITCH = "getAutoNaviSwitch";
    /** 关闭播报前的播报模式。 */
    public static final String GET_BEFORE_DISABLE_TTS_PLAY_MODE = "getBeforeDisableTTSPlayMode";
    /** 是否正在显示 ASD 地图。 */
    public static final String IS_ASD_MAP_SHOWING = "isAsdMapShowing";
    /** ASD 地图缩放级别。 */
    public static final String GET_ASD_MAP_LEVEL = "getAsdMapLevel";
    /** 设置 ASD 地图缩放级别。params 是级别字符串。 */
    public static final String SET_ASD_MAP_LEVEL = "setAsdMapLevel";
    /** 设置路线偏好。params 是偏好 JSON。 */
    public static final String SET_ROUTE_OPTION = "setRouteOption";
    /** 切换限行。 */
    public static final String SWITCH_RESTRICTION = "switchRestriction";
    /** 切换路况。 */
    public static final String SWITCH_TRAFFIC = "switchTraffic";
    /** 格式化剩余信息。params 是 remain 请求 JSON。 */
    public static final String FORMAT_REMAIN_INFO = "formatRemainInfo";
    /** 打开历史页。无返回值。 */
    public static final String OPEN_HISTORY = "openHistory";
    /** 打开离线地图页。无返回值。 */
    public static final String OPEN_OFFLINE_MAP_PAGE = "openOfflineMapPage";
    /** 打开地图应用。 */
    public static final String OPEN_MAP_VIEW_APP = "openMapViewApp";
    /** 退出地图应用。无返回值。 */
    public static final String EXIT_MAP_VIEW_APP = "exitMapViewApp";
    /** 关闭地图视图。无返回值。 */
    public static final String CLOSE_MAP_VIEW = "closeMapView";

    private MapAbility() {
    }
}
