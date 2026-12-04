package com.jidu.carsdk.map;

import android.os.RemoteException;

import com.jidu.carsdk.JiduCallException;
import com.jidu.carsdk.JiduTimeoutException;
import com.jidu.carsdk.SdkChecks;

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
        SdkChecks.assertNotMainThread("MapSession.setClientId");
        try {
            client.setClientId(packageName);
        } catch (RemoteException e) {
            throw failure("setClientId", e);
        }
    }

    public void setGuidanceListener(GuidanceBinder.Callback callback) {
        checkOpen();
        final GuidanceBinder next = callback == null ? null : new GuidanceBinder(callback);
        final GuidanceBinder previous = guidance;
        swap(previous, next, new Registrar<GuidanceBinder>() {
            @Override
            public void register(GuidanceBinder binder) throws RemoteException {
                client.registerGuidance(binder);
            }

            @Override
            public void unregister(GuidanceBinder binder) throws RemoteException {
                client.unregisterGuidance(binder);
            }
        }, "guidance", new Slot<GuidanceBinder>() {
            @Override
            public void set(GuidanceBinder value) {
                guidance = value;
            }
        });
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
        }, "position", new Slot<PositionBinder>() {
            @Override
            public void set(PositionBinder value) {
                position = value;
            }
        });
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
        }, "ability", new Slot<MapAbilityBinder>() {
            @Override
            public void set(MapAbilityBinder value) {
                ability = value;
            }
        });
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
        }, "status", new Slot<MapStatusBinder>() {
            @Override
            public void set(MapStatusBinder value) {
                status = value;
            }
        });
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
        }, "route", new Slot<RouteStatusBinder>() {
            @Override
            public void set(RouteStatusBinder value) {
                route = value;
            }
        });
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
        }, "engine", new Slot<EngineStatusBinder>() {
            @Override
            public void set(EngineStatusBinder value) {
                engine = value;
            }
        });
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
            throw failure("selectRoute", e);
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
            throw failure("getEngineStatus", e);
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

    /**
     * 按方法名反射调用导航能力。ability 见 {@link NaviAbility}。
     * 返回值只接受 String，服务端方法返回其他类型时得到 ExportBaseError(-1)。
     * callback 可为 null，但需要异步结果的能力（getNaviSoc）必须传。
     */
    public ExportBody execNaviApi(final String source, final String ability, final String mapParams,
                                  ICallbackBinder.Callback callback) {
        final ICallbackBinder binder = callback == null ? null : new ICallbackBinder(callback);
        return ExportBody.parse(call("execNaviApi", new Remote<String>() {
            @Override
            public String run() throws RemoteException {
                return client.execNaviApi(source, ability, mapParams, binder);
            }
        }));
    }

    /** 按方法名反射调用算路能力。ability 见 {@link RouteAbility}。 */
    public ExportBody execRouteApi(final String source, final String ability, final String mapParams,
                                   ICallbackBinder.Callback callback) {
        final ICallbackBinder binder = callback == null ? null : new ICallbackBinder(callback);
        return ExportBody.parse(call("execRouteApi", new Remote<String>() {
            @Override
            public String run() throws RemoteException {
                return client.execRouteApi(source, ability, mapParams, binder);
            }
        }));
    }

    /** 按方法名反射调用地图能力。ability 见 {@link MapAbility}。 */
    public ExportBody execMapApi(final String source, final String ability, final String mapParams,
                                 ICallbackBinder.Callback callback) {
        final ICallbackBinder binder = callback == null ? null : new ICallbackBinder(callback);
        return ExportBody.parse(call("execMapApi", new Remote<String>() {
            @Override
            public String run() throws RemoteException {
                return client.execMapApi(source, ability, mapParams, binder);
            }
        }));
    }

    /**
     * 按 business 分发非原子业务。business 见 {@link OperationalBusiness}。
     * params 是 VoiceActionParams 的 JSON，形如 {"business":"...","params":{...}}。
     * 未知 business 返回 code 为 -1 的 ExportBaseError。
     */
    public ExportBody operationalHandle(final String params, ICallbackBinder.Callback callback) {
        final ICallbackBinder binder = callback == null ? null : new ICallbackBinder(callback);
        return ExportBody.parse(call("mapOperationalHandle", new Remote<String>() {
            @Override
            public String run() throws RemoteException {
                return client.mapOperationalHandle(params, binder);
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

    /**
     * 替换监听：先注册新的，成功后再把字段指过去，最后注销旧的。
     * 注册失败时字段不动。传 null 是清空，先注销再把字段置空，注销失败时旧监听还在。
     */
    private <T> void swap(T previous, T next, Registrar<T> registrar, String name, Slot<T> slot) {
        if (next == null) {
            if (previous != null) {
                try {
                    registrar.unregister(previous);
                } catch (RemoteException e) {
                    throw failure(name, e);
                }
            }
            slot.set(null);
            return;
        }
        try {
            registrar.register(next);
        } catch (RemoteException e) {
            throw failure(name, e);
        }
        slot.set(next);
        if (previous == null) {
            return;
        }
        try {
            registrar.unregister(previous);
        } catch (RemoteException e) {
            throw failure(name, e);
        }
    }

    private static JiduCallException failure(String name, RemoteException error) {
        if (error instanceof JiduTimeoutException) {
            return new JiduCallException(JiduCallException.TIMEOUT, name, error);
        }
        return new JiduCallException(JiduCallException.BINDER_FAILURE, name, error);
    }

    private interface Registrar<T> {
        void register(T binder) throws RemoteException;

        void unregister(T binder) throws RemoteException;
    }

    private interface Slot<T> {
        void set(T value);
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
            return remote.run();
        } catch (RemoteException e) {
            throw failure(name, e);
        }
    }

    private interface Remote<T> {
        T run() throws RemoteException;
    }
}
