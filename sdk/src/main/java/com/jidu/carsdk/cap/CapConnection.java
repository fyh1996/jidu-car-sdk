package com.jidu.carsdk.cap;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;

/** 显式绑定 com.jidu.capservice.CapService。清单里的权限和 queries 已由本库声明。 */
public final class CapConnection implements ServiceConnection {
    public static final String PACKAGE_NAME = "com.jidu.capservice";
    public static final String SERVICE_CLASS = "com.jidu.capservice.CapService";
    public static final String ACTION = "service.intent.action.CAP";

    public interface Callback {
        void onConnected(CapSession session);

        void onDisconnected();
    }

    private final Context app;
    private final Callback callback;
    private CapSession session;
    private boolean bound;
    private boolean released;

    public CapConnection(Context context, Callback callback) {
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

    public CapSession session() {
        return session;
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        if (released) {
            return;
        }
        session = new CapSession(new CapClient(service));
        callback.onConnected(session);
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
        closeSession();
        callback.onDisconnected();
    }

    private void closeSession() {
        CapSession current = session;
        session = null;
        if (current != null) {
            current.close();
        }
    }
}
