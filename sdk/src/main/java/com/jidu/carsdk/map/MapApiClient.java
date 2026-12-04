package com.jidu.carsdk.map;

import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

/**
 * com.jidu.map.mapapi.IMSMapAPIProxy，地图 mapservice 的二级 Binder 网关。
 *
 * <p>{@link #getAPIBinder(String)} 按模块名返回另一个 Binder，模块名由服务端
 * MSBinderFactory 硬编码，客户端必须精确匹配：
 *
 * <pre>
 * IMSMapView / IMSNoaService / IMapGuidanceService / IMapSearchService
 * IMSMapInitService / IMapLocationService / IMSMapAPIProxy / IMSEventManager
 * </pre>
 *
 * <p>createAPIBinder 不做调用方校验，也不要求 MSToken 握手，直接返回单例。
 * 模块名不匹配时服务端打日志并返回 null。
 *
 * <p>事务表（9 个）：
 *
 * <pre>
 * 1 getAPIBinder(String)                       IBinder
 * 2 saveVersion(String, String)                void
 * 3 sendCommand(MSToken)                       MSResult
 * 4 addCommandListener(MSToken, IIMSCommandListener)     MSResult
 * 5 removeCommandListener(MSToken, IIMSCommandListener)  MSResult
 * 6 ping(MSToken, IIMSCommandListener)         MSResult
 * 7 sendCommand2(MSToken, byte[])              MSResult
 * 8 registerServer(MSToken, String, IBinder)   MSResult
 * 9 unRegisterServer(MSToken, String)          MSResult
 * </pre>
 *
 * <p><b>saveVersion 是版本协商入口。</b>服务端把它写进
 * {@code ProcessRd.vdMap[callingPid]}，之后 {@code VersionCmp.supportCurrentVersion}
 * 就按这个版本决定 MSToken 读几个字段。接 MapAPIService 后应当先调用
 * {@link #saveVersion(String, String)} 登记 {@link MapApiToken#CURRENT_VERSION}，
 * 再用带 Token 的方法，否则两端对 Token 形状的判断可能不一致。
 *
 * <p>已核对：事务 4 {@code addCommandListener} 服务端直接 {@code return null}，
 * 调用方拿到 null 属正常。
 */
public final class MapApiClient extends MapApiModule {
    public static final String DESCRIPTOR = "com.jidu.map.mapapi.IMSMapAPIProxy";
    public static final long DEFAULT_TIMEOUT_MS = 5000L;

    public static final int TRANSACTION_GET_API_BINDER = 1;
    public static final int TRANSACTION_SAVE_VERSION = 2;
    public static final int TRANSACTION_SEND_COMMAND = 3;
    public static final int TRANSACTION_ADD_COMMAND_LISTENER = 4;
    public static final int TRANSACTION_REMOVE_COMMAND_LISTENER = 5;
    public static final int TRANSACTION_PING = 6;
    public static final int TRANSACTION_SEND_COMMAND_2 = 7;
    public static final int TRANSACTION_REGISTER_SERVER = 8;
    public static final int TRANSACTION_UN_REGISTER_SERVER = 9;

    public static final String MODULE_MAP_VIEW = "IMSMapView";
    public static final String MODULE_NOA_SERVICE = "IMSNoaService";
    public static final String MODULE_GUIDANCE_SERVICE = "IMapGuidanceService";
    public static final String MODULE_SEARCH_SERVICE = "IMapSearchService";
    public static final String MODULE_MAP_INIT_SERVICE = "IMSMapInitService";
    public static final String MODULE_LOCATION_SERVICE = "IMapLocationService";
    public static final String MODULE_MAP_API_PROXY = "IMSMapAPIProxy";
    public static final String MODULE_EVENT_MANAGER = "IMSEventManager";

    public MapApiClient(IBinder remote) {
        super(remote, DESCRIPTOR, "mapapi");
    }

    /** 模块名不匹配时返回 null。 */
    public IBinder getAPIBinder(String moduleName) throws RemoteException {
        return call(TRANSACTION_GET_API_BINDER, stringValue(moduleName), new Reply<IBinder>() {
            @Override
            public IBinder read(Parcel in) {
                return in.readStrongBinder();
            }
        }, "getAPIBinder:" + moduleName);
    }

    /**
     * 登记调用方包名与协议版本。
     *
     * <p>服务端 {@code MapAPIProxyImp.saveVersion} 会把它按 callingPid 存进
     * {@code ProcessRd}，并触发 {@code Enhance.checkListeners}。
     *
     * @param version 建议传 {@link MapApiToken#CURRENT_VERSION}
     */
    public void saveVersion(final String packageName, final String version) throws RemoteException {
        callVoid(TRANSACTION_SAVE_VERSION, new Request() {
            @Override
            public void write(Parcel out) {
                out.writeString(packageName);
                out.writeString(version);
            }
        }, "saveVersion");
    }

    public MapApiResult sendCommand(MapApiToken token) throws RemoteException {
        return callResult(TRANSACTION_SEND_COMMAND, token(orDefault(token)), "sendCommand");
    }

    /** 服务端实现直接返回 null，拿到 null 属正常。 */
    public MapApiResult addCommandListener(MapApiToken token, IBinder listener)
            throws RemoteException {
        return callResult(TRANSACTION_ADD_COMMAND_LISTENER,
                tokenAndBinder(orDefault(token), listener), "addCommandListener");
    }

    public MapApiResult removeCommandListener(MapApiToken token, IBinder listener)
            throws RemoteException {
        return callResult(TRANSACTION_REMOVE_COMMAND_LISTENER,
                tokenAndBinder(orDefault(token), listener), "removeCommandListener");
    }

    /**
     * 保活并监听调用方进程死亡。
     *
     * <p>服务端会对 listener 做 {@code linkToDeath}，进程死时清理 pdMap / vdMap
     * 并派发 {@code onProcessDied}。传 null 监听器会在服务端触发 NPE。
     */
    public MapApiResult ping(MapApiToken token, IBinder listener) throws RemoteException {
        return callResult(TRANSACTION_PING, tokenAndBinder(orDefault(token), listener), "ping");
    }

    public MapApiResult sendCommand2(MapApiToken token, byte[] payload) throws RemoteException {
        return callResult(TRANSACTION_SEND_COMMAND_2, tokenAndByteArray(orDefault(token), payload),
                "sendCommand2");
    }

    public MapApiResult registerServer(MapApiToken token, final String serverName, final IBinder binder)
            throws RemoteException {
        return callResult(TRANSACTION_REGISTER_SERVER, new Request() {
            @Override
            public void write(Parcel out) {
                MapApiParcel.writeToken(out, orDefault(token));
                out.writeString(serverName);
                out.writeStrongBinder(binder);
            }
        }, "registerServer");
    }

    public MapApiResult unRegisterServer(MapApiToken token, String serverName)
            throws RemoteException {
        return callResult(TRANSACTION_UN_REGISTER_SERVER,
                tokenAndString(orDefault(token), serverName), "unRegisterServer");
    }

    private static MapApiToken orDefault(MapApiToken token) {
        return token == null ? MapApiToken.DEFAULT : token;
    }
}
