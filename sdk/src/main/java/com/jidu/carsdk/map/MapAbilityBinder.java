package com.jidu.carsdk.map;

import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Looper;
import android.os.Parcel;
import android.os.RemoteException;

/**
 * IMapAbilityListener。oneway。
 * 文档写明服务端会派发定位、家公司地址、发送到车。其余事务按声明读完，不另作含义。
 * 回调在主线程。
 */
public final class MapAbilityBinder extends Binder implements IInterface {
    public static final String DESCRIPTOR = "com.jidu.navi.exportservice.IMapAbilityListener";

    public interface Callback {
        /** ExportBaseError.data 是 GCJ-02 的 MCPoint。 */
        default void onLocationChange(String json) {
        }

        /** type 1 家，2 公司。poiJson 是地址转成的 POI。 */
        default void onGetAddressSuccess(int type, String poiJson) {
        }

        /** id、end、wayList。 */
        default void onSendRouteToCar(String json) {
        }
    }

    private final Callback callback;
    private final Handler main = new Handler(Looper.getMainLooper());

    public MapAbilityBinder(Callback callback) {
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
        if (code < 1 || code > 17) {
            return super.onTransact(code, data, reply, flags);
        }
        data.enforceInterface(DESCRIPTOR);
        switch (code) {
            case 1:
                data.readString();
                return true;
            case 2:
                data.readInt();
                return true;
            case 3: {
                final int type = data.readInt();
                final String poi = data.readString();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onGetAddressSuccess(type, poi);
                    }
                });
                return true;
            }
            case 4:
            case 5:
            case 6:
            case 8:
            case 9:
            case 10:
            case 11:
            case 12:
                data.readString();
                return true;
            case 7:
                data.readInt();
                data.readString();
                return true;
            case 13: {
                final String json = data.readString();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onLocationChange(json);
                    }
                });
                return true;
            }
            case 14:
                data.readString();
                return true;
            case 15: {
                final String json = data.readString();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onSendRouteToCar(json);
                    }
                });
                return true;
            }
            case 16:
            case 17:
                data.readInt();
                data.readInt();
                return true;
            default:
                return super.onTransact(code, data, reply, flags);
        }
    }

    @Override
    public IBinder asBinder() {
        return this;
    }
}
