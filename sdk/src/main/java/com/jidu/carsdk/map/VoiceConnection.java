package com.jidu.carsdk.map;

import android.content.Context;
import android.os.IBinder;

import com.jidu.carsdk.ServiceBinding;

/**
 * 显式绑定 com.jidu.map.voice.service.VoiceService。
 *
 * <p>与 {@link MapConnection} 绑的是同一个地图进程里的两个不同 Service，Binder 接口不同：
 * MapService 暴露 IMapBinder（36 方法），VoiceService 暴露 IVoiceBinder（127 方法）。
 * 两者可以同时绑定，互不影响。
 */
public final class VoiceConnection extends ServiceBinding {
    public static final String PACKAGE_NAME = "com.jidu.map";
    public static final String SERVICE_CLASS = "com.jidu.map.voice.service.VoiceService";
    public static final String ACTION = "jidu.intent.action.VoiceService";

    public interface Callback {
        void onConnected(VoiceSession session);

        void onDisconnected();
    }

    private final Callback callback;
    private VoiceSession session;

    public VoiceConnection(Context context, Callback callback) {
        super(context);
        if (callback == null) {
            throw new IllegalArgumentException("callback");
        }
        this.callback = callback;
    }

    public VoiceSession session() {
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
        session = new VoiceSession(new VoiceClient(binder));
        callback.onConnected(session);
    }

    @Override
    protected void onBinderDisconnected() {
        VoiceSession current = session;
        session = null;
        if (current != null) {
            current.close();
        }
        callback.onDisconnected();
    }
}
