package com.jidu.carsdk.map;

import android.os.RemoteException;

import com.jidu.carsdk.JiduCallException;

import java.util.List;

/**
 * 已绑定的 MapService。查询会等待地图进程返回，不要在主线程调用。
 * 空串表示还没有数据，解析方法返回 null。
 */
public final class MapSession {
    private final MapClient client;
    private GuidanceBinder guidance;
    private PositionBinder position;
    private MapAbilityBinder ability;
    private MapStatusBinder status;
    private RouteStatusBinder route;
    private EngineStatusBinder engine;
    private boolean closed;

    MapSession(MapClient client) {
        this.client = client;
    }

    public MapClient client() {
        return client;
    }

    public void setClientId(String packageName) {
        checkOpen();
        try {
            client.setClientId(packageName);
        } catch (RemoteException e) {
            throw new JiduCallException("setClientId", e);
        }
    }

    public void setGuidanceListener(GuidanceBinder.Callback callback) {
        checkOpen();
        GuidanceBinder previous = guidance;
        guidance = callback == null ? null : new GuidanceBinder(callback);
        swap(previous, guidance);
    }

    public void setPositionListener(PositionBinder.Callback callback) {
        checkOpen();
        PositionBinder previous = position;
        position = callback == null ? null : new PositionBinder(callback);
        try {
            if (previous != null) {
                client.unregisterPosition(previous);
            }
            if (position != null) {
                client.registerPosition(position);
            }
        } catch (RemoteException e) {
            throw new JiduCallException("position", e);
        }
    }

    public void setAbilityListener(MapAbilityBinder.Callback callback) {
        checkOpen();
        MapAbilityBinder previous = ability;
        ability = callback == null ? null : new MapAbilityBinder(callback);
        try {
            if (previous != null) {
                client.unregisterAbility(previous);
            }
            if (ability != null) {
                client.registerAbility(ability);
            }
        } catch (RemoteException e) {
            throw new JiduCallException("ability", e);
        }
    }

    public void setStatusListener(MapStatusBinder.Callback callback) {
        checkOpen();
        MapStatusBinder previous = status;
        status = callback == null ? null : new MapStatusBinder(callback);
        try {
            if (previous != null) {
                client.unregisterStatus(previous);
            }
            if (status != null) {
                client.registerStatus(status);
            }
        } catch (RemoteException e) {
            throw new JiduCallException("status", e);
        }
    }

    public void setRouteListener(RouteStatusBinder.Callback callback) {
        checkOpen();
        RouteStatusBinder previous = route;
        route = callback == null ? null : new RouteStatusBinder(callback);
        try {
            if (previous != null) {
                client.unregisterRoute(previous);
            }
            if (route != null) {
                client.registerRoute(route);
            }
        } catch (RemoteException e) {
            throw new JiduCallException("route", e);
        }
    }

    public void setEngineListener(EngineStatusBinder.Callback callback) {
        checkOpen();
        EngineStatusBinder previous = engine;
        engine = callback == null ? null : new EngineStatusBinder(callback);
        try {
            if (previous != null) {
                client.unregisterEngine(previous);
            }
            if (engine != null) {
                client.registerEngine(engine);
            }
        } catch (RemoteException e) {
            throw new JiduCallException("engine", e);
        }
    }

    public ExportBody lastLocation() {
        return ExportBody.parse(call("getLastLocation", new Remote<String>() {
            @Override
            public String run() throws RemoteException {
                return client.getLastLocation();
            }
        }));
    }

    public McPoint lastPoint() {
        return McPoint.from(lastLocation());
    }

    /** 同步返回值恒为空串。结果稍后走能力监听的 onGetAddressSuccess。1 家，2 公司。 */
    public String address(int type) {
        return call("getAddress", new Remote<String>() {
            @Override
            public String run() throws RemoteException {
                return client.getAddress(type);
            }
        });
    }

    public List<McRoutePoint> wayPoints() {
        return McRoutePoint.parseList(call("getAllWayPoints", new Remote<String>() {
            @Override
            public String run() throws RemoteException {
                return client.getAllWayPoints();
            }
        }));
    }

    public McRoutePoint endPoint() {
        return McRoutePoint.parse(call("getEndPoint", new Remote<String>() {
            @Override
            public String run() throws RemoteException {
                return client.getEndPoint();
            }
        }));
    }

    public ExportBody navigation(final int state, final String operationType) {
        return ExportBody.parse(call("navigationControl", new Remote<String>() {
            @Override
            public String run() throws RemoteException {
                return client.navigationControl(state, operationType);
            }
        }));
    }

    public ExportBody startRoute(final String routeParams, final String operationType) {
        return ExportBody.parse(call("startRoute", new Remote<String>() {
            @Override
            public String run() throws RemoteException {
                return client.startRoute(routeParams, operationType);
            }
        }));
    }

    public void selectRoute(int index) {
        checkOpen();
        try {
            client.selectRoute(index);
        } catch (RemoteException e) {
            throw new JiduCallException("selectRoute", e);
        }
    }

    public DistrictInfo district() {
        return DistrictInfo.parse(call("getLastDistrictDetailInfo", new Remote<String>() {
            @Override
            public String run() throws RemoteException {
                return client.getLastDistrictDetailInfo();
            }
        }));
    }

    /** 纯文本。空串返回 null。 */
    public String baiduSdkVersion() {
        String raw = call("getBaiBuSDKVersion", new Remote<String>() {
            @Override
            public String run() throws RemoteException {
                return client.getBaiBuSDKVersion();
            }
        });
        return raw == null || raw.length() == 0 ? null : raw;
    }

    public GuidanceTbt guidance() {
        return GuidanceTbt.parse(call("getGuidanceTbtInfo", new Remote<String>() {
            @Override
            public String run() throws RemoteException {
                return client.getGuidanceTbtInfo();
            }
        }));
    }

    public ExportBody roadCondition() {
        return ExportBody.parse(call("getCurrentRoadCondition", new Remote<String>() {
            @Override
            public String run() throws RemoteException {
                return client.getCurrentRoadCondition();
            }
        }));
    }

    public ExportBody supplyGuidance() {
        return ExportBody.parse(call("getGuidanceSupplyStatus", new Remote<String>() {
            @Override
            public String run() throws RemoteException {
                return client.getGuidanceSupplyStatus();
            }
        }));
    }

    /** data 是页面状态整数。不要把某一次的数字写成导航页。 */
    public ExportBody mapViewState() {
        return ExportBody.parse(call("getMapViewState", new Remote<String>() {
            @Override
            public String run() throws RemoteException {
                return client.getMapViewState();
            }
        }));
    }

    public MapVersion mapVersion() {
        return MapVersion.from(ExportBody.parse(call("getMapVersionInfo", new Remote<String>() {
            @Override
            public String run() throws RemoteException {
                return client.getMapVersionInfo();
            }
        })));
    }

    public RemainText formatRemain(double distanceMeters, double timeSeconds) {
        final String json = ExportBody.remainRequest(distanceMeters, timeSeconds);
        return RemainText.from(ExportBody.parse(call("formatRemainInfo", new Remote<String>() {
            @Override
            public String run() throws RemoteException {
                return client.formatRemainInfo(json);
            }
        })));
    }

    public ExportBody foreground() {
        return ExportBody.parse(call("getMapForegroundStatus", new Remote<String>() {
            @Override
            public String run() throws RemoteException {
                return client.getMapForegroundStatus();
            }
        }));
    }

    public int engineStatus() {
        checkOpen();
        try {
            return client.getEngineStatus();
        } catch (RemoteException e) {
            throw new JiduCallException("getEngineStatus", e);
        }
    }

    public ExportBody anpStatus() {
        return ExportBody.parse(call("getAnpStatus", new Remote<String>() {
            @Override
            public String run() throws RemoteException {
                return client.getAnpStatus();
            }
        }));
    }

    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        quiet(guidance);
        quietPosition(position);
        quietAbility(ability);
        quietStatus(status);
        quietRoute(route);
        quietEngine(engine);
        guidance = null;
        position = null;
        ability = null;
        status = null;
        route = null;
        engine = null;
    }

    private void swap(GuidanceBinder previous, GuidanceBinder next) {
        try {
            if (previous != null) {
                client.unregisterGuidance(previous);
            }
            if (next != null) {
                client.registerGuidance(next);
            }
        } catch (RemoteException e) {
            throw new JiduCallException("guidance", e);
        }
    }

    private void quiet(GuidanceBinder binder) {
        if (binder == null) {
            return;
        }
        try {
            client.unregisterGuidance(binder);
        } catch (RemoteException ignoredError) {
        }
    }

    private void quietPosition(PositionBinder binder) {
        if (binder == null) {
            return;
        }
        try {
            client.unregisterPosition(binder);
        } catch (RemoteException ignored) {
        }
    }

    private void quietAbility(MapAbilityBinder binder) {
        if (binder == null) {
            return;
        }
        try {
            client.unregisterAbility(binder);
        } catch (RemoteException ignored) {
        }
    }

    private void quietStatus(MapStatusBinder binder) {
        if (binder == null) {
            return;
        }
        try {
            client.unregisterStatus(binder);
        } catch (RemoteException ignored) {
        }
    }

    private void quietRoute(RouteStatusBinder binder) {
        if (binder == null) {
            return;
        }
        try {
            client.unregisterRoute(binder);
        } catch (RemoteException ignored) {
        }
    }

    private void quietEngine(EngineStatusBinder binder) {
        if (binder == null) {
            return;
        }
        try {
            client.unregisterEngine(binder);
        } catch (RemoteException ignored) {
        }
    }

    private void checkOpen() {
        if (closed) {
            throw new IllegalStateException("地图已断开");
        }
    }

    private <T> T call(String name, Remote<T> remote) {
        checkOpen();
        try {
            return remote.run();
        } catch (RemoteException e) {
            throw new JiduCallException(name, e);
        }
    }

    private interface Remote<T> {
        T run() throws RemoteException;
    }
}
