package com.jidu.carsdk.map;

import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

/**
 * MapAPIService 的统一入口：绑定服务、登记版本、按模块取客户端。
 *
 * <p>典型用法：
 *
 * <pre>
 * MapApiSession session = new MapApiSession(context, new MapApiSession.Callback() {
 *     &#64;Override public void onReady(MapApiSession s) {
 *         // 版本登记要在用 Token 之前
 *         s.registerVersion();
 *         List&lt;RouteSafetyInfo&gt; cameras = s.guidance().getRouteSafetyInfoList(0);
 *     }
 *     &#64;Override public void onDisconnected() { }
 * });
 * session.bind();
 * </pre>
 *
 * <p>模块 Binder 都是服务端单例，重复 {@code getAPIBinder} 拿到的是同一个对象，
 * 这里按模块名缓存。
 *
 * <p><b>阻塞调用不要放主线程。</b>所有模块方法都走 {@code BinderCalls} 硬超时，
 * 默认 5 秒。
 */
public final class MapApiSession {
    public interface Callback {
        void onReady(MapApiSession session);

        void onDisconnected();
    }

    private final MapApiConnection connection;
    private final Callback callback;

    private MapApiClient proxy;
    private MapInitClient mapInit;
    private MapViewClient mapView;
    private NoaClient noa;
    private GuidanceServiceClient guidance;
    private SearchClient search;
    private LocationClient location;
    private EventManagerClient events;

    public MapApiSession(Context context, Callback callback) {
        if (callback == null) {
            throw new IllegalArgumentException("callback");
        }
        this.callback = callback;
        this.connection = new MapApiConnection(context, new MapApiConnection.Callback() {
            @Override
            public void onConnected(MapApiClient client) {
                proxy = client;
                mapInit = null;
                mapView = null;
                noa = null;
                guidance = null;
                search = null;
                location = null;
                events = null;
                MapApiSession.this.callback.onReady(MapApiSession.this);
            }

            @Override
            public void onDisconnected() {
                proxy = null;
                mapInit = null;
                mapView = null;
                noa = null;
                guidance = null;
                search = null;
                location = null;
                events = null;
                MapApiSession.this.callback.onDisconnected();
            }
        });
    }

    public boolean bind() {
        return connection.bind();
    }

    public void unbind() {
        connection.unbind();
    }

    public boolean isBound() {
        return connection.isBound();
    }

    /** 未连接时返回 null。 */
    public MapApiClient proxy() {
        return proxy;
    }

    /**
     * 登记本进程为当前协议版本。
     *
     * <p>不做这一步时，服务端 {@code VersionCmp} 会回退到它自己的
     * {@code currentVersion}；两台设备上地图 APK 版本不同，回退结果就不同。
     * 显式登记能让 MSToken 的读写形状确定下来。
     *
     * @param packageName 建议传 {@code context.getPackageName()}
     */
    public void registerVersion(String packageName) throws RemoteException {
        requireProxy().saveVersion(packageName, MapApiToken.CURRENT_VERSION);
    }

    public void registerVersion() throws RemoteException {
        registerVersion("");
    }

    public MapInitClient mapInit() throws RemoteException {
        if (mapInit == null) {
            mapInit = new MapInitClient(module(MapApiClient.MODULE_MAP_INIT_SERVICE));
        }
        return mapInit;
    }

    public MapViewClient mapView() throws RemoteException {
        if (mapView == null) {
            mapView = new MapViewClient(module(MapApiClient.MODULE_MAP_VIEW));
        }
        return mapView;
    }

    public NoaClient noa() throws RemoteException {
        if (noa == null) {
            noa = new NoaClient(module(MapApiClient.MODULE_NOA_SERVICE));
        }
        return noa;
    }

    public GuidanceServiceClient guidance() throws RemoteException {
        if (guidance == null) {
            guidance = new GuidanceServiceClient(module(MapApiClient.MODULE_GUIDANCE_SERVICE));
        }
        return guidance;
    }

    public SearchClient search() throws RemoteException {
        if (search == null) {
            search = new SearchClient(module(MapApiClient.MODULE_SEARCH_SERVICE));
        }
        return search;
    }

    public LocationClient location() throws RemoteException {
        if (location == null) {
            location = new LocationClient(module(MapApiClient.MODULE_LOCATION_SERVICE));
        }
        return location;
    }

    public EventManagerClient events() throws RemoteException {
        if (events == null) {
            events = new EventManagerClient(module(MapApiClient.MODULE_EVENT_MANAGER));
        }
        return events;
    }

    private IBinder module(String name) throws RemoteException {
        IBinder binder = requireProxy().getAPIBinder(name);
        if (binder == null) {
            throw new IllegalStateException("地图服务没有返回模块 " + name
                    + "，模块名由服务端 MSBinderFactory 硬编码");
        }
        return binder;
    }

    private MapApiClient requireProxy() {
        MapApiClient client = proxy;
        if (client == null) {
            throw new IllegalStateException("MapAPIService 尚未连接");
        }
        return client;
    }
}
