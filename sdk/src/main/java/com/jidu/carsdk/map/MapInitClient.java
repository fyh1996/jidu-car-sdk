package com.jidu.carsdk.map;

import android.os.IBinder;
import android.os.RemoteException;

/**
 * com.jidu.map.mapapi.IMSMapInitService，引擎初始化状态。
 *
 * <p>由 {@link MapApiClient#getAPIBinder(String)} 传入
 * {@link MapApiClient#MODULE_MAP_INIT_SERVICE} 拿到。
 *
 * <p>事务表（2 个）：
 *
 * <pre>
 * 1 addEngineListener(IIMSEngineInitListener)  void
 * 2 getEngineState()                           int
 * </pre>
 */
public final class MapInitClient extends MapApiModule {
    public static final String DESCRIPTOR = "com.jidu.map.mapapi.IMSMapInitService";

    public static final int TRANSACTION_ADD_ENGINE_LISTENER = 1;
    public static final int TRANSACTION_GET_ENGINE_STATE = 2;

    public MapInitClient(IBinder remote) {
        super(remote, DESCRIPTOR, "mapinit");
    }

    /**
     * 注册引擎初始化监听器。
     *
     * @param listener {@link MapApiListeners.EngineInit} 之类的 Binder
     */
    public void addEngineListener(IBinder listener) throws RemoteException {
        callVoid(TRANSACTION_ADD_ENGINE_LISTENER, binder(listener), "addEngineListener");
    }

    /**
     * 引擎状态。具体枚举本导出层没有公开，取值含义未核对。
     */
    public int getEngineState() throws RemoteException {
        return callInt(TRANSACTION_GET_ENGINE_STATE, null, "getEngineState");
    }
}
