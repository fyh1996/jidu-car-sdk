package com.jidu.carsdk.map;

import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

import com.jidu.carsdk.BinderCalls;

import java.util.concurrent.Callable;

/** IMapBinder。查询返回空串表示引擎还没有这份数据，不要当 JSON 解析。 */
public final class MapClient {
    public static final String DESCRIPTOR = "com.jidu.navi.exportservice.IMapBinder";
    /** 地图协议没有超时参数，客户端按这个上限兜底。 */
    public static final long DEFAULT_TIMEOUT_MS = 5000L;

    public static final int TRANSACTION_REGISTER_POSITION = 1;
    public static final int TRANSACTION_UNREGISTER_POSITION = 2;
    public static final int TRANSACTION_REGISTER_GUIDANCE = 3;
    public static final int TRANSACTION_UNREGISTER_GUIDANCE = 4;
    public static final int TRANSACTION_REGISTER_ABILITY = 5;
    public static final int TRANSACTION_UNREGISTER_ABILITY = 6;
    public static final int TRANSACTION_REGISTER_STATUS = 7;
    public static final int TRANSACTION_UNREGISTER_STATUS = 8;
    public static final int TRANSACTION_REGISTER_ROUTE = 9;
    public static final int TRANSACTION_UNREGISTER_ROUTE = 10;
    public static final int TRANSACTION_REGISTER_ENGINE = 11;
    public static final int TRANSACTION_UNREGISTER_ENGINE = 12;
    public static final int TRANSACTION_SET_CLIENT_ID = 13;
    public static final int TRANSACTION_LAST_LOCATION = 14;
    public static final int TRANSACTION_ADDRESS = 15;
    public static final int TRANSACTION_WAY_POINTS = 16;
    public static final int TRANSACTION_END_POINT = 17;
    public static final int TRANSACTION_NAVIGATION = 18;
    public static final int TRANSACTION_START_ROUTE = 19;
    public static final int TRANSACTION_SELECT_ROUTE = 20;
    public static final int TRANSACTION_DISTRICT = 21;
    /**
     * 服务端 MapServiceStub.notifyLocationChanged 只打一行日志，方法体没有别的动作。
     * 调用它不会有任何效果，所以 SDK 不暴露这个事务。
     */
    public static final int TRANSACTION_NOTIFY_LOCATION = 22;
    public static final int TRANSACTION_BAIDU_VERSION = 23;
    public static final int TRANSACTION_GUIDANCE_TBT = 24;
    public static final int TRANSACTION_ROAD_CONDITION = 25;
    public static final int TRANSACTION_SUPPLY = 26;
    public static final int TRANSACTION_MAP_VIEW = 27;
    public static final int TRANSACTION_MAP_VERSION = 28;
    public static final int TRANSACTION_FORMAT_REMAIN = 29;
    public static final int TRANSACTION_FOREGROUND = 30;
    public static final int TRANSACTION_OPERATIONAL_HANDLE = 31;
    public static final int TRANSACTION_ENGINE = 32;
    public static final int TRANSACTION_ANP = 33;
    public static final int TRANSACTION_EXEC_NAVI_API = 34;
    public static final int TRANSACTION_EXEC_ROUTE_API = 35;
    public static final int TRANSACTION_EXEC_MAP_API = 36;

    public static final int ENGINE_NOT_READY = 0;
    public static final int ENGINE_NO_LOCATION = 1;
    public static final int ENGINE_READY = 2;
    public static final int NAV_START = 0;
    public static final int NAV_END = 1;
    public static final int NAV_CONTINUE = 2;
    public static final int ADDRESS_HOME = 1;
    public static final int ADDRESS_COMPANY = 2;

    private final IBinder remote;

    public MapClient(IBinder remote) {
        if (remote == null) {
            throw new IllegalArgumentException("remote");
        }
        this.remote = remote;
    }

    public void setClientId(String packageName) throws RemoteException {
        transactVoid(TRANSACTION_SET_CLIENT_ID, packageName);
    }

    public void registerPosition(IBinder listener) throws RemoteException {
        transactBinder(TRANSACTION_REGISTER_POSITION, listener);
    }

    public void unregisterPosition(IBinder listener) throws RemoteException {
        transactBinder(TRANSACTION_UNREGISTER_POSITION, listener);
    }

    public void registerGuidance(IBinder listener) throws RemoteException {
        transactBinder(TRANSACTION_REGISTER_GUIDANCE, listener);
    }

    public void unregisterGuidance(IBinder listener) throws RemoteException {
        transactBinder(TRANSACTION_UNREGISTER_GUIDANCE, listener);
    }

    public void registerAbility(IBinder listener) throws RemoteException {
        transactBinder(TRANSACTION_REGISTER_ABILITY, listener);
    }

    public void unregisterAbility(IBinder listener) throws RemoteException {
        transactBinder(TRANSACTION_UNREGISTER_ABILITY, listener);
    }

    public void registerStatus(IBinder listener) throws RemoteException {
        transactBinder(TRANSACTION_REGISTER_STATUS, listener);
    }

    public void unregisterStatus(IBinder listener) throws RemoteException {
        transactBinder(TRANSACTION_UNREGISTER_STATUS, listener);
    }

    public void registerRoute(IBinder listener) throws RemoteException {
        transactBinder(TRANSACTION_REGISTER_ROUTE, listener);
    }

    public void unregisterRoute(IBinder listener) throws RemoteException {
        transactBinder(TRANSACTION_UNREGISTER_ROUTE, listener);
    }

    public void registerEngine(IBinder listener) throws RemoteException {
        transactBinder(TRANSACTION_REGISTER_ENGINE, listener);
    }

    public void unregisterEngine(IBinder listener) throws RemoteException {
        transactBinder(TRANSACTION_UNREGISTER_ENGINE, listener);
    }

    public String getLastLocation() throws RemoteException {
        return transactString(TRANSACTION_LAST_LOCATION);
    }

    public String getAddress(int type) throws RemoteException {
        return transactString(TRANSACTION_ADDRESS, type);
    }

    public String getAllWayPoints() throws RemoteException {
        return transactString(TRANSACTION_WAY_POINTS);
    }

    public String getEndPoint() throws RemoteException {
        return transactString(TRANSACTION_END_POINT);
    }

    public String navigationControl(int state, String operationType) throws RemoteException {
        return transactString(TRANSACTION_NAVIGATION, state, operationType);
    }

    public String startRoute(String routeParams, String operationType) throws RemoteException {
        return transactString(TRANSACTION_START_ROUTE, routeParams, operationType);
    }

    public void selectRoute(int index) throws RemoteException {
        transactVoid(TRANSACTION_SELECT_ROUTE, index);
    }

    public String getLastDistrictDetailInfo() throws RemoteException {
        return transactString(TRANSACTION_DISTRICT);
    }

    public String getBaiBuSDKVersion() throws RemoteException {
        return transactString(TRANSACTION_BAIDU_VERSION);
    }

    public String getGuidanceTbtInfo() throws RemoteException {
        return transactString(TRANSACTION_GUIDANCE_TBT);
    }

    public String getCurrentRoadCondition() throws RemoteException {
        return transactString(TRANSACTION_ROAD_CONDITION);
    }

    public String getGuidanceSupplyStatus() throws RemoteException {
        return transactString(TRANSACTION_SUPPLY);
    }

    public String getMapViewState() throws RemoteException {
        return transactString(TRANSACTION_MAP_VIEW);
    }

    public String getMapVersionInfo() throws RemoteException {
        return transactString(TRANSACTION_MAP_VERSION);
    }

    public String formatRemainInfo(String json) throws RemoteException {
        return transactString(TRANSACTION_FORMAT_REMAIN, json);
    }

    public String getMapForegroundStatus() throws RemoteException {
        return transactString(TRANSACTION_FOREGROUND);
    }

    public int getEngineStatus() throws RemoteException {
        return BinderCalls.await(new Callable<Integer>() {
            @Override
            public Integer call() throws RemoteException {
                Parcel in = Parcel.obtain();
                Parcel out = Parcel.obtain();
                try {
                    in.writeInterfaceToken(DESCRIPTOR);
                    remote.transact(TRANSACTION_ENGINE, in, out, 0);
                    out.readException();
                    return Integer.valueOf(out.readInt());
                } finally {
                    out.recycle();
                    in.recycle();
                }
            }
        }, "getEngineStatus", DEFAULT_TIMEOUT_MS).intValue();
    }

    public String getAnpStatus() throws RemoteException {
        return transactString(TRANSACTION_ANP);
    }

    /**
     * 按 business 分发到地图的九个非原子业务。
     * handleParams 是 VoiceActionParams 的 JSON，business 字段取值见 {@link OperationalBusiness}。
     * 未知 business 时返回 ExportBaseError，code 为 -1。
     */
    public String mapOperationalHandle(String handleParams, IBinder callback) throws RemoteException {
        return transactStringWithCallback(TRANSACTION_OPERATIONAL_HANDLE, handleParams, callback);
    }

    /**
     * 按方法名反射调用 ExportNaviUtils 的能力。
     * ability 是方法名，命中哪个重载由服务端 getDeclaredMethods 的顺序决定，不确定。
     * 返回值只接受 String；服务端方法返回 int、boolean、List 时会得到 ExportBaseError(-1)。
     * 导航类能力清单见 {@link NaviAbility}。
     */
    public String execNaviApi(String source, String ability, String mapParams, IBinder callback) throws RemoteException {
        return transactApi(TRANSACTION_EXEC_NAVI_API, source, ability, mapParams, callback);
    }

    /**
     * 按方法名反射调用 ExportRouteUtils 的能力。约束同 {@link #execNaviApi}。
     * 算路类能力清单见 {@link RouteAbility}。
     */
    public String execRouteApi(String source, String ability, String mapParams, IBinder callback) throws RemoteException {
        return transactApi(TRANSACTION_EXEC_ROUTE_API, source, ability, mapParams, callback);
    }

    /**
     * 按方法名反射调用 ExportMapUtils 的能力。约束同 {@link #execNaviApi}。
     * 地图类能力清单见 {@link MapAbility}。
     */
    public String execMapApi(String source, String ability, String mapParams, IBinder callback) throws RemoteException {
        return transactApi(TRANSACTION_EXEC_MAP_API, source, ability, mapParams, callback);
    }

    private String transactApi(final int code, final String source, final String ability, final String mapParams,
                               final IBinder callback) throws RemoteException {
        return BinderCalls.await(new Callable<String>() {
            @Override
            public String call() throws RemoteException {
                Parcel in = Parcel.obtain();
                Parcel out = Parcel.obtain();
                try {
                    in.writeInterfaceToken(DESCRIPTOR);
                    in.writeString(source);
                    in.writeString(ability);
                    in.writeString(mapParams);
                    in.writeStrongBinder(callback);
                    remote.transact(code, in, out, 0);
                    out.readException();
                    return out.readString();
                } finally {
                    out.recycle();
                    in.recycle();
                }
            }
        }, "map:" + code, DEFAULT_TIMEOUT_MS);
    }

    private String transactStringWithCallback(final int code, final String arg, final IBinder callback)
            throws RemoteException {
        return BinderCalls.await(new Callable<String>() {
            @Override
            public String call() throws RemoteException {
                Parcel in = Parcel.obtain();
                Parcel out = Parcel.obtain();
                try {
                    in.writeInterfaceToken(DESCRIPTOR);
                    in.writeString(arg);
                    in.writeStrongBinder(callback);
                    remote.transact(code, in, out, 0);
                    out.readException();
                    return out.readString();
                } finally {
                    out.recycle();
                    in.recycle();
                }
            }
        }, "map:" + code, DEFAULT_TIMEOUT_MS);
    }

    private void transactBinder(final int code, final IBinder binder) throws RemoteException {
        BinderCalls.await(new Callable<Void>() {
            @Override
            public Void call() throws RemoteException {
                Parcel in = Parcel.obtain();
                Parcel out = Parcel.obtain();
                try {
                    in.writeInterfaceToken(DESCRIPTOR);
                    in.writeStrongBinder(binder);
                    remote.transact(code, in, out, 0);
                    out.readException();
                    return null;
                } finally {
                    out.recycle();
                    in.recycle();
                }
            }
        }, "map:" + code, DEFAULT_TIMEOUT_MS);
    }

    private void transactVoid(final int code, final String arg) throws RemoteException {
        BinderCalls.await(new Callable<Void>() {
            @Override
            public Void call() throws RemoteException {
                Parcel in = Parcel.obtain();
                Parcel out = Parcel.obtain();
                try {
                    in.writeInterfaceToken(DESCRIPTOR);
                    in.writeString(arg);
                    remote.transact(code, in, out, 0);
                    out.readException();
                    return null;
                } finally {
                    out.recycle();
                    in.recycle();
                }
            }
        }, "map:" + code, DEFAULT_TIMEOUT_MS);
    }

    private void transactVoid(final int code, final int arg) throws RemoteException {
        BinderCalls.await(new Callable<Void>() {
            @Override
            public Void call() throws RemoteException {
                Parcel in = Parcel.obtain();
                Parcel out = Parcel.obtain();
                try {
                    in.writeInterfaceToken(DESCRIPTOR);
                    in.writeInt(arg);
                    remote.transact(code, in, out, 0);
                    out.readException();
                    return null;
                } finally {
                    out.recycle();
                    in.recycle();
                }
            }
        }, "map:" + code, DEFAULT_TIMEOUT_MS);
    }

    private String transactString(final int code) throws RemoteException {
        return BinderCalls.await(new Callable<String>() {
            @Override
            public String call() throws RemoteException {
                Parcel in = Parcel.obtain();
                Parcel out = Parcel.obtain();
                try {
                    in.writeInterfaceToken(DESCRIPTOR);
                    remote.transact(code, in, out, 0);
                    out.readException();
                    return out.readString();
                } finally {
                    out.recycle();
                    in.recycle();
                }
            }
        }, "map:" + code, DEFAULT_TIMEOUT_MS);
    }

    private String transactString(final int code, final int arg) throws RemoteException {
        return BinderCalls.await(new Callable<String>() {
            @Override
            public String call() throws RemoteException {
                Parcel in = Parcel.obtain();
                Parcel out = Parcel.obtain();
                try {
                    in.writeInterfaceToken(DESCRIPTOR);
                    in.writeInt(arg);
                    remote.transact(code, in, out, 0);
                    out.readException();
                    return out.readString();
                } finally {
                    out.recycle();
                    in.recycle();
                }
            }
        }, "map:" + code, DEFAULT_TIMEOUT_MS);
    }

    private String transactString(final int code, final int arg, final String text) throws RemoteException {
        return BinderCalls.await(new Callable<String>() {
            @Override
            public String call() throws RemoteException {
                Parcel in = Parcel.obtain();
                Parcel out = Parcel.obtain();
                try {
                    in.writeInterfaceToken(DESCRIPTOR);
                    in.writeInt(arg);
                    in.writeString(text);
                    remote.transact(code, in, out, 0);
                    out.readException();
                    return out.readString();
                } finally {
                    out.recycle();
                    in.recycle();
                }
            }
        }, "map:" + code, DEFAULT_TIMEOUT_MS);
    }

    private String transactString(final int code, final String first, final String second) throws RemoteException {
        return BinderCalls.await(new Callable<String>() {
            @Override
            public String call() throws RemoteException {
                Parcel in = Parcel.obtain();
                Parcel out = Parcel.obtain();
                try {
                    in.writeInterfaceToken(DESCRIPTOR);
                    in.writeString(first);
                    in.writeString(second);
                    remote.transact(code, in, out, 0);
                    out.readException();
                    return out.readString();
                } finally {
                    out.recycle();
                    in.recycle();
                }
            }
        }, "map:" + code, DEFAULT_TIMEOUT_MS);
    }

    private String transactString(final int code, final String arg) throws RemoteException {
        return BinderCalls.await(new Callable<String>() {
            @Override
            public String call() throws RemoteException {
                Parcel in = Parcel.obtain();
                Parcel out = Parcel.obtain();
                try {
                    in.writeInterfaceToken(DESCRIPTOR);
                    in.writeString(arg);
                    remote.transact(code, in, out, 0);
                    out.readException();
                    return out.readString();
                } finally {
                    out.recycle();
                    in.recycle();
                }
            }
        }, "map:" + code, DEFAULT_TIMEOUT_MS);
    }
}
