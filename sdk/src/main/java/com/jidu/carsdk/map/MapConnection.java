package com.jidu.carsdk.map;

import android.content.Context;
import android.os.IBinder;

import com.jidu.carsdk.ServiceBinding;

/**
 * 显式绑定 com.jidu.map.voice.service.MapService。
 * 库清单已声明定位权限和地图包查询。手写 Binder 不传语音 SDK 的版本字符串。
 */
public final class MapConnection extends ServiceBinding {
    public static final String PACKAGE_NAME = "com.jidu.map";
    public static final String SERVICE_CLASS = "com.jidu.map.voice.service.MapService";
    public static final String ACTION = "jidu.intent.action.MapService";

    public interface Callback {
        void onConnected(MapSession session);

        void onDisconnected();
    }

    private final Callback callback;
    private MapSession session;

    public MapConnection(Context context, Callback callback) {
        super(context);
        if (callback == null) {
            throw new IllegalArgumentException("callback");
        }
        this.callback = callback;
    }

    public MapSession session() {
        return session;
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
        session = new MapSession(new MapClient(binder));
        callback.onConnected(session);
    }

    @Override
    protected void onBinderDisconnected() {
        MapSession current = session;
        session = null;
        if (current != null) {
            current.close();
        }
        callback.onDisconnected();
    }
}
