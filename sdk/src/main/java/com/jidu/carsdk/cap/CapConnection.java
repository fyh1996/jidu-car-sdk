package com.jidu.carsdk.cap;

import android.content.Context;
import android.os.IBinder;

import com.jidu.carsdk.ServiceBinding;

/** 显式绑定 com.jidu.capservice.CapService。清单里的权限和 queries 已由本库声明。 */
public final class CapConnection extends ServiceBinding {
    public static final String PACKAGE_NAME = "com.jidu.capservice";
    public static final String SERVICE_CLASS = "com.jidu.capservice.CapService";
    public static final String ACTION = "service.intent.action.CAP";

    public interface Callback {
        void onConnected(CapSession session);

        void onDisconnected();
    }

    private final Callback callback;
    private CapSession session;

    public CapConnection(Context context, Callback callback) {
        super(context);
        if (callback == null) {
            throw new IllegalArgumentException("callback");
        }
        this.callback = callback;
    }

    public CapSession session() {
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
        session = new CapSession(new CapClient(binder));
        callback.onConnected(session);
    }

    @Override
    protected void onBinderDisconnected() {
        CapSession current = session;
        session = null;
        if (current != null) {
            current.close();
        }
        callback.onDisconnected();
    }
}
