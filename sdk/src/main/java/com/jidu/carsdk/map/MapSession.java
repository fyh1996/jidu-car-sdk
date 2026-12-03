package com.jidu.carsdk.map;

import android.os.RemoteException;

import com.jidu.carsdk.BinderCalls;
import com.jidu.carsdk.JiduCallException;
import com.jidu.carsdk.JiduTimeoutException;
import com.jidu.carsdk.SdkChecks;

import java.util.List;
import java.util.concurrent.Callable;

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
        SdkChecks.assertNotMainThread("MapSession.setClientId");
        try {
            client.setClientId(packageName);
        } catch (RemoteException e) {
            throw new JiduCallException(JiduCallException.BINDER_FAILURE, "setClientId", e);
        }
    }

    public void setGuidanceListener(GuidanceBinder.Callback callback) {
        checkOpen();
        final GuidanceBinder next = callback == null ? null : new GuidanceBinder(callback);
        swap(guidance, next, new Registrar<GuidanceBinder>() {
            @Override
            public void register(GuidanceBinder binder) throws RemoteException {
                client.registerGuidance(binder);
            }

            @Override
            public void unregister(GuidanceBinder binder) throws RemoteException {
                client.unregisterGuidance(binder);
            }
        }, "guidance");
        guidance = next;
    }

    public void setPositionListener(PositionBinder.Callback callback) {
        checkOpen();
        final PositionBinder next = callback == null ? null : new PositionBinder(callback);
        swap(position, next, new Registrar<PositionBinder>() {
            @Override
            public void register(PositionBinder binder) throws RemoteException {
                client.registerPosition(binder);
            }

            @Override
            public void unregister(PositionBinder binder) throws RemoteException {
                client.unregisterPosition(binder);
            }
        }, "position");
        position = next;
    }

    public void setAbilityListener(MapAbilityBinder.Callback callback) {
        checkOpen();
        final MapAbilityBinder next = callback == null ? null : new MapAbilityBinder(callback);
        swap(ability, next, new Registrar<MapAbilityBinder>() {
            @Override
            public void register(MapAbilityBinder binder) throws RemoteException {
                client.registerAbility(binder);
            }

            @Override
            public void unregister(MapAbilityBinder binder) throws RemoteException {
                client.unregisterAbility(binder);
            }
        }, "ability");
        ability = next;
    }

    public void setStatusListener(MapStatusBinder.Callback callback) {
        checkOpen();
        final MapStatusBinder next = callback == null ? null : new MapStatusBinder(callback);
        swap(status, next, new Registrar<MapStatusBinder>() {
            @Override
            public void register(MapStatusBinder binder) throws RemoteException {
                client.registerStatus(binder);
            }

            @Override
            public void unregister(MapStatusBinder binder) throws RemoteException {
                client.unregisterStatus(binder);
            }
        }, "status");
        status = next;
    }

    public void setRouteListener(RouteStatusBinder.Callback callback) {
        checkOpen();
        final RouteStatusBinder next = callback == null ? null : new RouteStatusBinder(callback);
        swap(route, next, new Registrar<RouteStatusBinder>() {
            @Override
            public void register(RouteStatusBinder binder) throws RemoteException {
                client.registerRoute(binder);
            }

            @Override
            public void unregister(RouteStatusBinder binder) throws RemoteException {
                client.unregisterRoute(binder);
            }
        }, "route");
        route = next;
    }

    public void setEngineListener(EngineStatusBinder.Callback callback) {
        checkOpen();
        final EngineStatusBinder next = callback == null ? null : new EngineStatusBinder(callback);
        swap(engine, next, new Registrar<EngineStatusBinder>() {
            @Override
            public void register(EngineStatusBinder binder) throws RemoteException {
                client.registerEngine(binder);
            }

            @Override
            public void unregister(EngineStatusBinder binder) throws RemoteException {
                client.unregisterEngine(binder);
            }
        }, "engine");
        engine = next;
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
        SdkChecks.assertNotMainThread("MapSession.selectRoute");
        try {
            client.selectRoute(index);
        } catch (RemoteException e) {
            throw new JiduCallException(JiduCallException.BINDER_FAILURE, "selectRoute", e);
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
        SdkChecks.assertNotMainThread("MapSession.engineStatus");
        try {
            return client.getEngineStatus();
        } catch (RemoteException e) {
            throw new JiduCallException(JiduCallException.BINDER_FAILURE, "getEngineStatus", e);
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

    /** 先注册新监听，成功后再由调用方替换字段；失败时旧监听仍然有效。 */
    private <T> void swap(T previous, T next, Registrar<T> registrar, String name) {
        try {
            if (next != null) {
                registrar.register(next);
            }
            if (previous != null) {
                registrar.unregister(previous);
            }
        } catch (RemoteException e) {
            throw new JiduCallException(JiduCallException.BINDER_FAILURE, name, e);
        }
    }

    private interface Registrar<T> {
        void register(T binder) throws RemoteException;

        void unregister(T binder) throws RemoteException;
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

    private <T> T call(String name, final Remote<T> remote) {
        checkOpen();
        SdkChecks.assertNotMainThread("MapSession." + name);
        try {
            return BinderCalls.await(new Callable<T>() {
                @Override
                public T call() throws RemoteException {
                    return remote.run();
                }
            }, name, MapClient.DEFAULT_TIMEOUT_MS);
        } catch (JiduTimeoutException e) {
            throw new JiduCallException(JiduCallException.TIMEOUT, name, e);
        } catch (RemoteException e) {
            throw new JiduCallException(JiduCallException.BINDER_FAILURE, name, e);
        }
    }

    private interface Remote<T> {
        T run() throws RemoteException;
    }
}
