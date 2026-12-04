package com.jidu.carsdk.map;

import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Looper;
import android.os.Parcel;
import android.os.RemoteException;

/**
 * ICallback。execNaviApi / execRouteApi / execMapApi / mapOperationalHandle 的异步结果。
 *
 * 与其他监听器不同，这个接口**不是 oneway**：事务 1 和 2 都要 writeNoException。
 * 漏写会让服务端读 reply 时抛异常。
 * 回调在主线程。
 */
public final class ICallbackBinder extends Binder implements IInterface {
    public static final String DESCRIPTOR = "com.jidu.navi.exportservice.ICallback";

    public interface Callback {
        /** 成功。json 是能力方法的返回值，形状随 ability 变化。 */
        default void onSuccess(String json) {
        }

        /** 失败。json 通常是 ExportBaseError。 */
        default void onFailure(String json) {
        }
    }

    private final Callback callback;
    private final Handler main = new Handler(Looper.getMainLooper());

    public ICallbackBinder(Callback callback) {
        if (callback == null) {
            throw new IllegalArgumentException("callback");
        }
        this.callback = callback;
        attachInterface(this, DESCRIPTOR);
    }

    @Override
    public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
        if (code == INTERFACE_TRANSACTION) {
            reply.writeString(DESCRIPTOR);
            return true;
        }
        if (code != 1 && code != 2) {
            return super.onTransact(code, data, reply, flags);
        }
        data.enforceInterface(DESCRIPTOR);
        final String json = data.readString();
        final boolean success = code == 1;
        main.post(new Runnable() {
            @Override
            public void run() {
                if (success) {
                    callback.onSuccess(json);
                } else {
                    callback.onFailure(json);
                }
            }
        });
        // 非 oneway，必须写回。
        reply.writeNoException();
        return true;
    }

    @Override
    public IBinder asBinder() {
        return this;
    }
}
