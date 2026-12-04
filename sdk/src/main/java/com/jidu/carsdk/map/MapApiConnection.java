package com.jidu.carsdk.map;

import android.content.Context;
import android.os.IBinder;

import com.jidu.carsdk.ServiceBinding;

/**
 * 显式绑定 com.jidu.map.mapservice.MapAPIService，取摄像头坐标用。
 *
 * <p>这是地图 APK 里与 MapService、VoiceService 并列的第三个导出服务，
 * 走百度 naviauto / jidu mapservice 私有框架，没有公开文档。
 *
 * <p>绑定成功后先 {@link MapApiClient#getAPIBinder(String)} 拿二级 Binder，
 * 再按模块名取具体服务。摄像头在 {@link MapApiClient#MODULE_GUIDANCE_SERVICE}。
 */
public final class MapApiConnection extends ServiceBinding {
    public static final String PACKAGE_NAME = "com.jidu.map";
    public static final String SERVICE_CLASS = "com.jidu.map.mapservice.MapAPIService";
    public static final String ACTION = "com.jidu.map.mapservice.action.mapapi";

    public interface Callback {
        void onConnected(MapApiClient client);

        void onDisconnected();
    }

    private final Callback callback;
    private MapApiClient client;

    public MapApiConnection(Context context, Callback callback) {
        super(context);
        if (callback == null) {
            throw new IllegalArgumentException("callback");
        }
        this.callback = callback;
    }

    public MapApiClient client() {
        return client;
    }

    @Override
    protected String packageName() {
        return PACKAGE_NAME;
    }

    @Override
    protected String serviceClass() {
        return SERVICE_CLASS;
    }

    @Override
    protected String action() {
        return ACTION;
    }

    @Override
    protected void onBinderConnected(IBinder binder) {
        client = new MapApiClient(binder);
        callback.onConnected(client);
    }

    @Override
    protected void onBinderDisconnected() {
        client = null;
        callback.onDisconnected();
    }
}
