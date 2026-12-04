package com.jidu.carsdk.map;

import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Looper;
import android.os.Parcel;
import android.os.RemoteException;

/**
 * MapAPIService 回调监听器的公共基类。
 *
 * <p>所有 mapservice 监听器都是「服务端 → 客户端」的 Binder，SDK 必须提供一个
 * {@link Binder} 供注册方法传入。这个基类负责三件事：
 *
 * <ol>
 *   <li>应答 {@code INTERFACE_TRANSACTION}，让服务端能反查 DESCRIPTOR；</li>
 *   <li>对已知事务号一律 {@code writeNoException} 返回 true——无论是否 oneway，
 *       写应答都不会有害，而不写会让同步回调的服务端读不到应答而抛异常；</li>
 *   <li>把解析结果投递到主线程再回调用户，和 SDK 其他监听器保持一致。</li>
 * </ol>
 *
 * <p><b>不读 data 是安全的。</b>每个事务用独立 Parcel，客户端不读不会影响后续事务的
 * 偏移。所以对结构未知或没价值的回调，子类可以完全不读——代价只是这次回调的内容被丢弃。
 */
public abstract class MapApiListenerBinder extends Binder implements IInterface {
    private final String descriptor;
    private final int maxCode;
    private final Handler main = new Handler(Looper.getMainLooper());

    protected MapApiListenerBinder(String descriptor, int maxCode) {
        if (descriptor == null) {
            throw new IllegalArgumentException("descriptor");
        }
        this.descriptor = descriptor;
        this.maxCode = maxCode;
        attachInterface(this, descriptor);
    }

    public final String descriptor() {
        return descriptor;
    }

    @Override
    public final boolean onTransact(int code, Parcel data, Parcel reply, int flags)
            throws RemoteException {
        if (code == INTERFACE_TRANSACTION) {
            reply.writeString(descriptor);
            return true;
        }
        if (code < 1 || code > maxCode) {
            return super.onTransact(code, data, reply, flags);
        }
        data.enforceInterface(descriptor);
        handle(code, data);
        reply.writeNoException();
        return true;
    }

    /**
     * 处理一个事务。可以只读一部分字段；不读的部分会被丢弃。
     *
     * @param code 事务号，范围 1..maxCode
     */
    protected abstract void handle(int code, Parcel data);

    /** 投递到主线程执行。 */
    protected final void post(Runnable action) {
        main.post(action);
    }

    @Override
    public final IBinder asBinder() {
        return this;
    }
}
