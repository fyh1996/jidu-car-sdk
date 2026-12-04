package com.jidu.carsdk.map;

import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Looper;
import android.os.Parcel;
import android.os.RemoteException;

/**
 * ISearchResultObserver。IVoiceBinder 的 registerSearchResultObserver 用。
 *
 * <p>与 ICallback 不同，这个接口**是 oneway**：事务 1 和 2 读完就 return true，不写 reply。
 * 回调在主线程。
 */
public final class SearchResultObserverBinder extends Binder implements IInterface {
    public static final String DESCRIPTOR = "com.jidu.navi.exportservice.ISearchResultObserver";

    public interface Callback {
        /** 搜索失败。code 的含义在本导出层没有枚举。 */
        default void onError(int code, String message) {
        }

        /** 搜索成功。json 形状随触发的搜索能力变化。 */
        default void onSuccess(String json) {
        }
    }

    private final Callback callback;
    private final Handler main = new Handler(Looper.getMainLooper());

    public SearchResultObserverBinder(Callback callback) {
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
        final boolean success = code == 2;
        final int errorCode = success ? 0 : data.readInt();
        final String payload = data.readString();
        main.post(new Runnable() {
            @Override
            public void run() {
                if (success) {
                    callback.onSuccess(payload);
                } else {
                    callback.onError(errorCode, payload);
                }
            }
        });
        // oneway，不写 reply。
        return true;
    }

    @Override
    public IBinder asBinder() {
        return this;
    }
}
