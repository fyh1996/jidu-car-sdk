package com.jidu.carsdk.map;

import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Looper;
import android.os.Parcel;
import android.os.RemoteException;

/** IEngineStatusListener。oneway。0 未就绪，1 就绪但没有定位权限，2 就绪且已授权。回调在主线程。 */
public final class EngineStatusBinder extends Binder implements IInterface {
    public static final String DESCRIPTOR = "com.jidu.navi.exportservice.IEngineStatusListener";

    public interface Callback {
        void onEngineStatus(int status);
    }

    private final Callback callback;
    private final Handler main = new Handler(Looper.getMainLooper());

    public EngineStatusBinder(Callback callback) {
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
        if (code != 1) {
            return super.onTransact(code, data, reply, flags);
        }
        data.enforceInterface(DESCRIPTOR);
        final int status = data.readInt();
        main.post(new Runnable() {
            @Override
            public void run() {
                callback.onEngineStatus(status);
            }
        });
        return true;
    }

    @Override
    public IBinder asBinder() {
        return this;
    }
}
