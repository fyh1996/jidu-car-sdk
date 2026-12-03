package com.jidu.carsdk.cap;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.PersistableBundle;
import android.os.RemoteException;

/** IServiceAsyncListener。事务 1 读 PersistableBundle，处理完写 writeNoException。 */
public final class CapAsyncBinder extends Binder implements IInterface {
    public static final String DESCRIPTOR = "com.jidu.capservice.aidl.IServiceAsyncListener";

    public interface Callback {
        void onBundle(PersistableBundle bundle);
    }

    private final Callback callback;

    public CapAsyncBinder(Callback callback) {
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
        PersistableBundle bundle = data.readInt() != 0
                ? PersistableBundle.CREATOR.createFromParcel(data) : null;
        try {
            callback.onBundle(bundle);
            reply.writeNoException();
        } catch (RuntimeException e) {
            RemoteException remote = new RemoteException("CapAsyncBinder callback failed: " + e);
            reply.writeException(remote);
        }
        return true;
    }

    @Override
    public IBinder asBinder() {
        return this;
    }
}
