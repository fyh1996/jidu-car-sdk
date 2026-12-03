package com.jidu.carsdk;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;

/**
 * 显式绑定车机系统服务的公共状态机。
 * 处理服务断开、binding 死亡和 bindService 返回 false 的情况。
 */
public abstract class ServiceBinding implements ServiceConnection {
    private final Context app;
    private boolean bound;
    private boolean released;

    protected ServiceBinding(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("context");
        }
        this.app = context.getApplicationContext();
    }

    /** 子类提供要绑定的组件与 action。 */
    protected abstract String packageName();

    protected abstract String serviceClass();

    protected abstract String action();

    /** 服务端连接建立，子类在这里创建 Session 并回调用户。 */
    protected abstract void onBinderConnected(IBinder binder);

    /** 服务端连接断开，子类关闭 Session 并回调用户。 */
    protected abstract void onBinderDisconnected();

    public final boolean bind() {
        if (bound) {
            return true;
        }
        released = false;
        Intent intent = new Intent(action());
        intent.setComponent(new ComponentName(packageName(), serviceClass()));
        bound = app.bindService(intent, this, Context.BIND_AUTO_CREATE);
        return bound;
    }

    public final void unbind() {
        released = true;
        onBinderDisconnected();
        if (bound) {
            app.unbindService(this);
            bound = false;
        }
    }

    public final boolean isBound() {
        return bound;
    }

    @Override
    public final void onServiceConnected(ComponentName name, IBinder service) {
        if (released) {
            return;
        }
        onBinderConnected(service);
    }

    @Override
    public final void onServiceDisconnected(ComponentName name) {
        // 服务进程崩溃后 bound 必须复位，否则下一次 bind() 会误以为还连着。
        bound = false;
        if (!released) {
            onBinderDisconnected();
        }
    }

    @Override
    public final void onBindingDied(ComponentName name) {
        bound = false;
        if (!released) {
            onBinderDisconnected();
        }
    }

    @Override
    public final void onNullBinding(ComponentName name) {
        bound = false;
        if (!released) {
            onBinderDisconnected();
        }
    }
}
