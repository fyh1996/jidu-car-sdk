package com.jidu.carsdk.map;

import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Looper;
import android.os.Parcel;
import android.os.RemoteException;

/** IPositionCallback。oneway。回调在主线程。 */
public final class PositionBinder extends Binder implements IInterface {
    public static final String DESCRIPTOR = "com.jidu.navi.exportservice.IPositionCallback";

    public interface Callback {
        /** JSON 是 CityInfo。 */
        void currentCityInfo(String json);
    }

    private final Callback callback;
    private final Handler main = new Handler(Looper.getMainLooper());

    public PositionBinder(Callback callback) {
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
        final String json = data.readString();
        main.post(new Runnable() {
            @Override
            public void run() {
                callback.currentCityInfo(json);
            }
        });
        return true;
    }

    @Override
    public IBinder asBinder() {
        return this;
    }
}
