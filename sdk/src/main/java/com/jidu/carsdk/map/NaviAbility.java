package com.jidu.carsdk.map;

/**
 * execNaviApi（事务 34）能真正拿到结果的 ability 名。
 *
 * 服务端 ExportMapUtils.invokeMethod 的约束：
 * - 按方法名在 getDeclaredMethods 里取**第一个**匹配，同名重载命中哪个不确定；
 * - 参数个数只能是 0、1、2，且第 2 个固定是 ICallback，第 1 个固定是 mapParams；
 * - 返回值必须是 String，否则一律返回 ExportBaseError(-1)。
 *
 * 所以下面只列「返回 String 且参数 0 或 1 个」的方法。
 * 返回 int / boolean / void 的方法（getCurrentSpeedLimit、getGuidanceStatus、
 * getWayPointsSize、controllerEtaBoard、showEtaWayPointInfo 等）**拿不到结果**，
 * 调用它们只会得到 code 为 -1 的 ExportBaseError。
 */
public final class NaviAbility {
    /** 导航状态查询。返回 String，形状未在导出层定义。 */
    public static final String GET_GUIDANCE_STATUS_TEXT = "getGuidanceStatus";
    /** 当前道路限速值，来自 MCMapMatchInfo.getSpeedLimit()。缓存未就绪时返回 "-1"。 */
    public static final String GET_GUIDANCE_CURRENT_ROAD_LIMIT_INFO = "getGuidanceCurrentRoadLimitInfo";
    /** 剩余红绿灯数，来自缓存 DATA_GUIDANCE_REMAIN_LIGHTS。 */
    public static final String GET_GUIDANCE_TRAFFIC_LIGHTS = "getGuidanceTrafficLights";
    /**
     * 下一条路：remainDistance、remainRoadName、directionName、latestTurnInfoSpeechText。
     * 缓存里没有 MCTurnInfo 时前三个键缺失，只有播报文本。
     */
    public static final String GET_GUIDANCE_NEXT_ROAD_INFO = "getGuidanceNextRoadInfo";
    /** 剩余距离、剩余时间、预计到达钟点。 */
    public static final String GET_GUIDANCE_TBT_INFO = "getGuidanceTbtInfo";
    /** 备选路线列表。 */
    public static final String GET_MAP_OTHER_ROUTE_LIST = "getMapOtherRouteList";
    /** 沿途搜索筛选项。 */
    public static final String GET_ALONG_SEARCH_VALUES = "getAlongSearchValues";
    /** 行程信息。 */
    public static final String GET_NAVI_TRIP = "getNaviTrip";
    /** 当前路况。 */
    public static final String GET_CURRENT_ROAD_CONDITION = "getCurrentRoadCondition";
    /** 全部途经点。 */
    public static final String GET_ALL_WAY_POINTS = "getAllWayPoints";
    /** 自动驾驶模式。 */
    public static final String GET_AUTO_DRIVE_MODE = "getAutoDriveMode";
    /** 设置自动驾驶模式。params 是数字字符串。 */
    public static final String SET_AUTO_DRIVE_MODE = "setAutoDriveMode";
    /** 切换到指定路线。params 是 routeId 的数字字符串。 */
    public static final String SWITCH_ROUTE = "switchRoute";
    /** 切换导航中的道路。params 是 routeId 的数字字符串。 */
    public static final String SWITCH_GUIDANCE_ROAD = "switchGuidanceRoad";
    /** 把外部路线喂给车机。 */
    public static final String FEED_SEND_ROUTE_TO_CAR = "feedSendRouteToCar";
    /** 把百度坐标点发到车机。 */
    public static final String SEND_BAIDU_POINTS_TO_CAR = "sendBaiduPointsToCar";
    /**
     * 增途经点。**不要用这个**：服务端有两个重载（3 参和 4 参），
     * 反射取第一个，命中哪个不确定，行为不可预测。
     */
    public static final String ADD_WAY_POINT_ASYNC = "addWayPointAsync";

    private NaviAbility() {
    }
}
