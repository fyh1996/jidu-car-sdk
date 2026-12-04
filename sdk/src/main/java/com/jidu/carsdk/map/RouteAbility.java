package com.jidu.carsdk.map;

/**
 * execRouteApi（事务 35）能真正拿到结果的 ability 名。
 * 服务端约束见 {@link NaviAbility}。
 */
public final class RouteAbility {
    /** 取消算路。 */
    public static final String CANCEL_ROUTE = "cancelRoute";
    /** 终点。 */
    public static final String GET_END_POINT = "getEndPoint";
    /** 按 POI 查 ETA。params 是 POI 参数，callback 收异步结果。 */
    public static final String GET_ETA_INFO_BY_POI_ASYNC = "getEtaInfoByPoiAsync";
    /** 回家或去公司。params 决定方向。 */
    public static final String GO_HOME_OR_COMPANY_ASYNC = "goHomeOrCompanyAsync";
    /** 开始补能。 */
    public static final String START_SUPPLY = "startSupply";

    private RouteAbility() {
    }
}
