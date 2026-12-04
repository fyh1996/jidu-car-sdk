package com.jidu.carsdk.map;

import android.os.IBinder;
import android.os.RemoteException;

/**
 * com.jidu.map.mapapi.IMSNoaService，NOA（领航辅助）消息通道。
 *
 * <p>由 {@link MapApiClient#getAPIBinder(String)} 传入
 * {@link MapApiClient#MODULE_NOA_SERVICE} 拿到。
 *
 * <p>事务表（2 个）：
 *
 * <pre>
 * 1 addNoaMsgDataListener(MSToken, IIMSNoaMsgListener)     MSResult
 * 2 removeNoaMsgDataListener(MSToken, IIMSNoaMsgListener)  MSResult
 * </pre>
 *
 * <p>回调载荷是 {@code MSNoaMsgData} + {@code SharedMemoryEx}，都是地图 APK 私有结构，
 * SDK 不解码，监听器只按事务号应答。
 */
public final class NoaClient extends MapApiModule {
    public static final String DESCRIPTOR = "com.jidu.map.mapapi.IMSNoaService";

    public static final int TRANSACTION_ADD_NOA_MSG_DATA_LISTENER = 1;
    public static final int TRANSACTION_REMOVE_NOA_MSG_DATA_LISTENER = 2;

    public NoaClient(IBinder remote) {
        super(remote, DESCRIPTOR, "noa");
    }

    public MapApiResult addNoaMsgDataListener(MapApiToken token, IBinder listener)
            throws RemoteException {
        return callResult(TRANSACTION_ADD_NOA_MSG_DATA_LISTENER,
                tokenAndBinder(orDefault(token), listener), "addNoaMsgDataListener");
    }

    public MapApiResult removeNoaMsgDataListener(MapApiToken token, IBinder listener)
            throws RemoteException {
        return callResult(TRANSACTION_REMOVE_NOA_MSG_DATA_LISTENER,
                tokenAndBinder(orDefault(token), listener), "removeNoaMsgDataListener");
    }

    private static MapApiToken orDefault(MapApiToken token) {
        return token == null ? MapApiToken.DEFAULT : token;
    }
}
