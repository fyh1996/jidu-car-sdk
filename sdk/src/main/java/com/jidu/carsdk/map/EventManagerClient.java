package com.jidu.carsdk.map;

import android.os.IBinder;
import android.os.RemoteException;

import java.util.List;

/**
 * com.jidu.map.mapapi.IMSEventManager，按事件类型订阅的统一入口。
 *
 * <p>由 {@link MapApiClient#getAPIBinder(String)} 传入
 * {@link MapApiClient#MODULE_EVENT_MANAGER} 拿到。
 *
 * <p>事务表（11 个，全部返回 MSResult）：
 *
 * <pre>
 *  1 dumpEventTypes(MSToken)
 *  2 addEventTypes(MSToken, List&lt;String&gt;)
 *  3 removeEventTypes(MSToken, List&lt;String&gt;)
 *  4 addGuideOperationListener(MSToken, IIMSGuideOperationListener)
 *  5 addShowModeListener(MSToken, IIMSShowListener)
 *  6 addTcamLocationListener(MSToken, IIMSTcamLocationListener)
 *  7 addGuideInfoListener(MSToken, IIMSGuideInfoListener)
 *  8 addVMDataListener(MSToken, IIMSVMDataListener)
 *  9 addIMSJdFusionGNSSListener(MSToken, IIMSJdFusionGNSSListener)
 * 10 addIMSSceneInfoChangedListener(MSToken, IIMSSceneInfoChangedListener)
 * 11 dumpEventTypesWithFlag(MSToken)
 * </pre>
 *
 * <p><b>和 IMapGuidanceService 的区别：</b>这里的监听器会被
 * {@code MSGuideInfoListenerWrap} 包一层，只派发 {@code addEventTypes} 订阅过的事件类型；
 * {@link GuidanceServiceClient#addGuideInfoListener(IBinder)} 是直接注册，不过滤。
 * 要摄像头坐标用后者，要按事件类型精确订阅用这里。
 *
 * <p>事件类型名由 {@link #dumpEventTypes(MapApiToken)} 返回，本 SDK 没有内置枚举。
 */
public final class EventManagerClient extends MapApiModule {
    public static final String DESCRIPTOR = "com.jidu.map.mapapi.IMSEventManager";

    public static final int TRANSACTION_DUMP_EVENT_TYPES = 1;
    public static final int TRANSACTION_ADD_EVENT_TYPES = 2;
    public static final int TRANSACTION_REMOVE_EVENT_TYPES = 3;
    public static final int TRANSACTION_ADD_GUIDE_OPERATION_LISTENER = 4;
    public static final int TRANSACTION_ADD_SHOW_MODE_LISTENER = 5;
    public static final int TRANSACTION_ADD_TCAM_LOCATION_LISTENER = 6;
    public static final int TRANSACTION_ADD_GUIDE_INFO_LISTENER = 7;
    public static final int TRANSACTION_ADD_VM_DATA_LISTENER = 8;
    public static final int TRANSACTION_ADD_JD_FUSION_GNSS_LISTENER = 9;
    public static final int TRANSACTION_ADD_SCENE_INFO_CHANGED_LISTENER = 10;
    public static final int TRANSACTION_DUMP_EVENT_TYPES_WITH_FLAG = 11;

    public EventManagerClient(IBinder remote) {
        super(remote, DESCRIPTOR, "event");
    }

    public MapApiResult dumpEventTypes(MapApiToken token) throws RemoteException {
        return callResult(TRANSACTION_DUMP_EVENT_TYPES, token(orDefault(token)), "dumpEventTypes");
    }

    public MapApiResult dumpEventTypesWithFlag(MapApiToken token) throws RemoteException {
        return callResult(TRANSACTION_DUMP_EVENT_TYPES_WITH_FLAG, token(orDefault(token)),
                "dumpEventTypesWithFlag");
    }

    public MapApiResult addEventTypes(MapApiToken token, List<String> eventTypes)
            throws RemoteException {
        return callResult(TRANSACTION_ADD_EVENT_TYPES,
                tokenAndStringList(orDefault(token), eventTypes), "addEventTypes");
    }

    public MapApiResult removeEventTypes(MapApiToken token, List<String> eventTypes)
            throws RemoteException {
        return callResult(TRANSACTION_REMOVE_EVENT_TYPES,
                tokenAndStringList(orDefault(token), eventTypes), "removeEventTypes");
    }

    public MapApiResult addGuideOperationListener(MapApiToken token, IBinder listener)
            throws RemoteException {
        return callResult(TRANSACTION_ADD_GUIDE_OPERATION_LISTENER,
                tokenAndBinder(orDefault(token), listener), "addGuideOperationListener");
    }

    public MapApiResult addShowModeListener(MapApiToken token, IBinder listener)
            throws RemoteException {
        return callResult(TRANSACTION_ADD_SHOW_MODE_LISTENER,
                tokenAndBinder(orDefault(token), listener), "addShowModeListener");
    }

    public MapApiResult addTcamLocationListener(MapApiToken token, IBinder listener)
            throws RemoteException {
        return callResult(TRANSACTION_ADD_TCAM_LOCATION_LISTENER,
                tokenAndBinder(orDefault(token), listener), "addTcamLocationListener");
    }

    /** 会被事件类型过滤；要拿全部导航事件用 {@link GuidanceServiceClient}。 */
    public MapApiResult addGuideInfoListener(MapApiToken token, IBinder listener)
            throws RemoteException {
        return callResult(TRANSACTION_ADD_GUIDE_INFO_LISTENER,
                tokenAndBinder(orDefault(token), listener), "addGuideInfoListener");
    }

    public MapApiResult addVmDataListener(MapApiToken token, IBinder listener)
            throws RemoteException {
        return callResult(TRANSACTION_ADD_VM_DATA_LISTENER,
                tokenAndBinder(orDefault(token), listener), "addVMDataListener");
    }

    public MapApiResult addJdFusionGnssListener(MapApiToken token, IBinder listener)
            throws RemoteException {
        return callResult(TRANSACTION_ADD_JD_FUSION_GNSS_LISTENER,
                tokenAndBinder(orDefault(token), listener), "addIMSJdFusionGNSSListener");
    }

    public MapApiResult addSceneInfoChangedListener(MapApiToken token, IBinder listener)
            throws RemoteException {
        return callResult(TRANSACTION_ADD_SCENE_INFO_CHANGED_LISTENER,
                tokenAndBinder(orDefault(token), listener), "addIMSSceneInfoChangedListener");
    }

    private static MapApiToken orDefault(MapApiToken token) {
        return token == null ? MapApiToken.DEFAULT : token;
    }
}
