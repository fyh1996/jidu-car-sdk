package com.jidu.carsdk.cap;

import android.os.IBinder;
import android.os.Parcel;
import android.os.PersistableBundle;
import android.os.RemoteException;

import com.jidu.carsdk.BinderCalls;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;

/** CapService 的 Binder 写入顺序。描述符 com.jidu.capservice.aidl.CapServiceAidlInterface。 */
public final class CapClient {
    public static final String DESCRIPTOR = "com.jidu.capservice.aidl.CapServiceAidlInterface";
    public static final int TRANSACTION_INTERACT_SYNC = 1;
    public static final int TRANSACTION_INTERACT_ASYNC = 2;
    public static final int TRANSACTION_SUBSCRIBE = 3;
    public static final int TRANSACTION_UNSUBSCRIBE = 4;
    public static final int TRANSACTION_SUBSCRIBE_STICKY = 5;
    public static final long DEFAULT_TIMEOUT_MS = 5000L;

    private final IBinder remote;

    public CapClient(IBinder remote) {
        if (remote == null) {
            throw new IllegalArgumentException("remote");
        }
        this.remote = remote;
    }

    public PersistableBundle interactSync(String domain, String subdomain, String action,
                                          List<String> data, List<String> interact, long timeoutMs)
            throws RemoteException {
        return interactSync(domain, subdomain, action, data, interact, timeoutMs, null);
    }

    public PersistableBundle interactSync(String domain, String subdomain, String action,
                                          final List<String> data, final List<String> interact, long timeoutMs,
                                          final PersistableBundle extra)
            throws RemoteException {
        final PersistableBundle bundle = timeout(timeoutMs, extra);
        final String domainRef = domain;
        final String subdomainRef = subdomain;
        final String actionRef = action;
        return BinderCalls.await(new Callable<PersistableBundle>() {
            @Override
            public PersistableBundle call() throws RemoteException {
                Parcel in = Parcel.obtain();
                Parcel out = Parcel.obtain();
                try {
                    in.writeInterfaceToken(DESCRIPTOR);
                    writeRouter(in, domainRef, subdomainRef, actionRef, data, interact);
                    in.writeInt(1);
                    bundle.writeToParcel(in, 0);
                    remote.transact(TRANSACTION_INTERACT_SYNC, in, out, 0);
                    out.readException();
                    if (out.readInt() == 0) {
                        return null;
                    }
                    return PersistableBundle.CREATOR.createFromParcel(out);
                } finally {
                    out.recycle();
                    in.recycle();
                }
            }
        }, "interactSync(" + action + ")", timeoutMs);
    }

    public void interactAsync(String domain, String subdomain, String action,
                              List<String> data, List<String> interact, long timeoutMs, IBinder listener)
            throws RemoteException {
        interactAsync(domain, subdomain, action, data, interact, timeoutMs, null, listener);
    }

    public void interactAsync(String domain, String subdomain, String action,
                              List<String> data, List<String> interact, long timeoutMs,
                              PersistableBundle extra, IBinder listener)
            throws RemoteException {
        PersistableBundle bundle = timeout(timeoutMs, extra);
        Parcel in = Parcel.obtain();
        Parcel out = Parcel.obtain();
        try {
            in.writeInterfaceToken(DESCRIPTOR);
            writeRouter(in, domain, subdomain, action, data, interact);
            in.writeInt(1);
            bundle.writeToParcel(in, 0);
            in.writeStrongBinder(listener);
            remote.transact(TRANSACTION_INTERACT_ASYNC, in, out, 0);
            out.readException();
        } finally {
            out.recycle();
            in.recycle();
        }
    }

    public void subscribe(String signal, int type, IBinder listener) throws RemoteException {
        signalCall(TRANSACTION_SUBSCRIBE, signal, type, listener);
    }

    public void unsubscribe(String signal, int type, IBinder listener) throws RemoteException {
        signalCall(TRANSACTION_UNSUBSCRIBE, signal, type, listener);
    }

    public void subscribeSticky(String signal, int type, PersistableBundle extra, IBinder listener)
            throws RemoteException {
        Parcel in = Parcel.obtain();
        Parcel out = Parcel.obtain();
        try {
            in.writeInterfaceToken(DESCRIPTOR);
            in.writeString(signal);
            in.writeInt(type);
            if (extra == null) {
                in.writeInt(0);
            } else {
                in.writeInt(1);
                extra.writeToParcel(in, 0);
            }
            in.writeStrongBinder(listener);
            remote.transact(TRANSACTION_SUBSCRIBE_STICKY, in, out, 0);
            out.readException();
        } finally {
            out.recycle();
            in.recycle();
        }
    }

    private void signalCall(int code, String signal, int type, IBinder listener) throws RemoteException {
        Parcel in = Parcel.obtain();
        Parcel out = Parcel.obtain();
        try {
            in.writeInterfaceToken(DESCRIPTOR);
            in.writeString(signal);
            in.writeInt(type);
            in.writeStrongBinder(listener);
            remote.transact(code, in, out, 0);
            out.readException();
        } finally {
            out.recycle();
            in.recycle();
        }
    }

    /** 超时和设置附带的 page_name 等键写在同一份 PersistableBundle 里。 */
    private static PersistableBundle timeout(long timeoutMs, PersistableBundle extra) {
        PersistableBundle bundle = new PersistableBundle();
        if (extra != null) {
            bundle.putAll(extra);
        }
        bundle.putLong("CAP_TIMEOUT", timeoutMs);
        return bundle;
    }

    private static void writeRouter(Parcel in, String domain, String subdomain, String action,
                                    List<String> data, List<String> interact) {
        in.writeInt(1);
        in.writeString(domain);
        in.writeString(subdomain);
        in.writeString(action);
        in.writeStringList(data == null ? Collections.<String>emptyList() : new ArrayList<String>(data));
        in.writeStringList(interact == null ? Collections.<String>emptyList() : new ArrayList<String>(interact));
    }
}
