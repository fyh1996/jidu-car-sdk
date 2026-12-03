package com.jidu.carsdk.map;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;

/**
 * 显式绑定 com.jidu.map.voice.service.MapService。
 * 库清单已声明定位权限和地图包查询。手写 Binder 不传语音 SDK 的版本字符串。
 */
public final class MapConnection implements ServiceConnection {
    public static final String PACKAGE_NAME = "com.jidu.map";
    public static final String SERVICE_CLASS = "com.jidu.map.voice.service.MapService";
    public static final String ACTION = "jidu.intent.action.MapService";

    public interface Callback {
        void onConnected(MapSession session);

        void onDisconnected();
    }

    private final Context app;
    private final Callback callback;
    private MapSession session;
    private boolean bound;
    private boolean released;

    public MapConnection(Context context, Callback callback) {
        if (context == null || callback == null) {
            throw new IllegalArgumentException("context/callback");
        }
        this.app = context.getApplicationContext();
        this.callback = callback;
    }

    public boolean bind() {
        if (bound) {
            return true;
        }
        released = false;
        Intent intent = new Intent(ACTION);
        intent.setComponent(new ComponentName(PACKAGE_NAME, SERVICE_CLASS));
        bound = app.bindService(intent, this, Context.BIND_AUTO_CREATE);
        return bound;
    }

    public void unbind() {
        released = true;
        closeSession();
        if (bound) {
            app.unbindService(this);
            bound = false;
        }
    }

    public MapSession session() {
        return session;
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        if (released) {
            return;
        }
        session = new MapSession(new MapClient(service));
        callback.onConnected(session);
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
        closeSession();
        callback.onDisconnected();
    }

    private void closeSession() {
        MapSession current = session;
        session = null;
        if (current != null) {
            current.close();
        }
    }
}
