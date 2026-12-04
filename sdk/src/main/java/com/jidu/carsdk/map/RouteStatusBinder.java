package com.jidu.carsdk.map;

import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Looper;
import android.os.Parcel;
import android.os.RemoteException;

/**
 * IRouteStatusListener。oneway，全部 7 个事务都是单个 String。回调在主线程。
 * 成功体是 ExportRouteResult，失败体是 ExportBaseError。
 */
public final class RouteStatusBinder extends Binder implements IInterface {
    public static final String DESCRIPTOR = "com.jidu.navi.exportservice.IRouteStatusListener";

    public interface Callback {
        /** 算路成功。 */
        default void onRouteCalCompleted(String json) {
        }

        /** 算路失败。内容是 ExportBaseError，msg 为错误文本，code 为错误码。 */
        default void onRouteCalFail(String json) {
        }

        /** 电池列表结果。 */
        default void onBatterListResult(String json) {
        }

        /** 补能点列表结果。 */
        default void onSupplyListResult(String json) {
        }

        /** 需要补能的结果。 */
        default void onNeedSupplyResult(String json) {
        }

        /** 算路页面结束。 */
        default void onRoutePageFinish(String json) {
        }

        /** 路线选择结果。 */
        default void onRouteSelectResult(String json) {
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
        // 七个事务的读取形状相同，都是一个 String。
        final String json = data.readString();
        main.post(new Runnable() {
            @Override
            public void run() {
                switch (code) {
                    case 1:
                        callback.onRouteCalCompleted(json);
                        break;
                    case 2:
                        callback.onRouteCalFail(json);
                        break;
                    case 3:
                        callback.onBatterListResult(json);
                        break;
                    case 4:
                        callback.onSupplyListResult(json);
                        break;
                    case 5:
                        callback.onNeedSupplyResult(json);
                        break;
                    case 6:
                        callback.onRoutePageFinish(json);
                        break;
                    case 7:
                        callback.onRouteSelectResult(json);
                        break;
                    default:
                        break;
                }
            }
        });
        return true;
    }

    @Override
    public IBinder asBinder() {
        return this;
    }
}
