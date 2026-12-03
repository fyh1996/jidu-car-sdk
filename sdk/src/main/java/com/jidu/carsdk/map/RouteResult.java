package com.jidu.carsdk.map;

import org.json.JSONObject;

/** 算路成功回调的 ExportRouteResult。失败回调另走 ExportBody。 */
public final class RouteResult {
    public final Integer routeSize;
    public final Boolean skipRoute;
    public final Boolean reRoute;
    public final Boolean supplyRoute;
    public final JSONObject tags;

    private RouteResult(Integer routeSize, Boolean skipRoute, Boolean reRoute, Boolean supplyRoute, JSONObject tags) {
        this.routeSize = routeSize;
        this.skipRoute = skipRoute;
        this.reRoute = reRoute;
        this.supplyRoute = supplyRoute;
        this.tags = tags;
    }

    public static RouteResult parse(String raw) {
        JSONObject object = MapJson.object(raw);
        if (object == null) {
            return null;
        }
        return new RouteResult(
                MapJson.integer(object, "routeSize"),
                MapJson.bool(object, "isSkipRoute"),
                MapJson.bool(object, "isReRoute"),
                MapJson.bool(object, "isSupplyRoute"),
                MapJson.child(object, "tags"));
    }
}
