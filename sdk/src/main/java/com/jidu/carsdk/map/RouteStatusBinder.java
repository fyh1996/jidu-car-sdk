package com.jidu.carsdk.map;

import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Looper;
import android.os.Parcel;
import android.os.RemoteException;

/** IRouteStatusListener。oneway。成功体是 ExportRouteResult，失败体是 ExportBaseError。回调在主线程。 */
public final class RouteStatusBinder extends Binder implements IInterface {
    public static final String DESCRIPTOR = "com.jidu.navi.exportservice.IRouteStatusListener";

    public interface Callback {
        default void onRouteCalCompleted(String json) {
        }

        default void onRouteCalFail(String json) {
        }
    }

    private final Callback callback;
    private final Handler main = new Handler(Looper.getMainLooper());

    public RouteStatusBinder(Callback callback) {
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
        if (code < 1 || code > 7) {
            return super.onTransact(code, data, reply, flags);
        }
        data.enforceInterface(DESCRIPTOR);
        final String json = data.readString();
        if (code == 1) {
            main.post(new Runnable() {
                @Override
                public void run() {
                    callback.onRouteCalCompleted(json);
                }
            });
        } else if (code == 2) {
            main.post(new Runnable() {
                @Override
                public void run() {
                    callback.onRouteCalFail(json);
                }
            });
        }
        return true;
    }

    @Override
    public IBinder asBinder() {
        return this;
    }
}
