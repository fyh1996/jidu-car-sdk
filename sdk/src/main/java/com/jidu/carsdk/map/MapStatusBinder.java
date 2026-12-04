package com.jidu.carsdk.map;

import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Looper;
import android.os.Parcel;
import android.os.RemoteException;

/**
 * IMapStatusListener。oneway，全部 5 个事务。回调在主线程。
 * 整数含义在导出层没有枚举。
 */
public final class MapStatusBinder extends Binder implements IInterface {
    public static final String DESCRIPTOR = "com.jidu.navi.exportservice.IMapStatusListener";

    public interface Callback {
        /** 地图加载完成。无参数。 */
        default void onMapLoadSuccess() {
        }

        default void onMapStatusChanged(int status) {
        }

        default void onMapPageChanged(int page) {
        }

        /** 地图显示或隐藏。 */
        default void onMapShowHideChanged(boolean shown) {
        }

        default void onAnpStatusChanged(int status) {
        }
    }

    private final Callback callback;
    private final Handler main = new Handler(Looper.getMainLooper());

    public MapStatusBinder(Callback callback) {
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
        if (code < 1 || code > 5) {
            return super.onTransact(code, data, reply, flags);
        }
        data.enforceInterface(DESCRIPTOR);
        switch (code) {
            case 1:
                // onMapLoadSuccess 没有参数，Parcel 里没有数据可读。
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onMapLoadSuccess();
                    }
                });
                return true;
            case 2: {
                final int status = data.readInt();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onMapStatusChanged(status);
                    }
                });
                return true;
            }
            case 3: {
                final int page = data.readInt();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onMapPageChanged(page);
                    }
                });
                return true;
            }
            case 4: {
                // 服务端按 writeInt 写布尔，客户端读 int 判非零。
                final boolean shown = data.readInt() != 0;
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onMapShowHideChanged(shown);
                    }
                });
                return true;
            }
            case 5: {
                final int status = data.readInt();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onAnpStatusChanged(status);
                    }
                });
                return true;
            }
            default:
                return super.onTransact(code, data, reply, flags);
        }
    }

    @Override
    public IBinder asBinder() {
        return this;
    }
}
