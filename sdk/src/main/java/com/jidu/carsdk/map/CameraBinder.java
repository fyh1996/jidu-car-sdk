package com.jidu.carsdk.map;

import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Looper;
import android.os.Parcel;
import android.os.RemoteException;

import java.util.List;

/**
 * IIMSGuideInfoListener 的最小实现，只接摄像头相关的三个事务。
 *
 * <p>这是拿到摄像头坐标的唯一通路。导出层 IGuidanceListener 事务 14 的
 * onForwardCamerasUpdated 在服务端 BaseBinderImpl 是空方法体，永远不会派发；
 * mapservice 这一层才有完整实现。
 *
 * <p><b>关于未实现的 26 个事务：</b>这里对它们一律不读 data、直接 writeNoException 返回 true。
 * Binder 每个事务用独立的 Parcel，不读不会影响后续事务的偏移；而按声明形状硬读反而
 * 要为 26 个结构各写一套解析，出错风险更高。代价是这些事务的回调内容被静默丢弃。
 *
 * <p>三个实现的事务都是**非 oneway**，必须 writeNoException。回调在主线程。
 */
public final class CameraBinder extends Binder implements IInterface {
    public static final String DESCRIPTOR = "com.jidu.map.mapservice.api.guidance.IIMSGuideInfoListener";

    public static final int TRANSACTION_INTERVAL_IN_SPEED_LIMIT = 7;
    public static final int TRANSACTION_INTERVAL_OUT_SPEED_LIMIT = 8;
    public static final int TRANSACTION_FORWARD_CAMERAS = 20;

    public interface Callback {
        /**
         * 前向测速摄像头列表更新。带坐标。
         *
         * @param cameras 可能为 null 或空。服务端在导航态派发。
         */
        default void onForwardCamerasUpdated(List<ForwardCamera> cameras) {
        }

        /**
         * 进入区间测速。
         *
         * @param status 含义在本导出层没有枚举。
         * @param camera 可能为 null。
         */
        default void onIntervalInSpeedLimit(int status, IntervalCamera camera) {
        }

        /**
         * 离开区间测速。
         *
         * @param status 含义在本导出层没有枚举。
         * @param camera 可能为 null。
         */
        default void onIntervalOutSpeedLimit(int status, IntervalCamera camera) {
        }
    }

    private final Callback callback;
    private final Handler main = new Handler(Looper.getMainLooper());

    public CameraBinder(Callback callback) {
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
        if (code < 1 || code > 29) {
            return super.onTransact(code, data, reply, flags);
        }
        if (code == TRANSACTION_FORWARD_CAMERAS) {
            data.enforceInterface(DESCRIPTOR);
            final List<ForwardCamera> cameras = CameraParcel.readForwardCameraList(data);
            main.post(new Runnable() {
                @Override
                public void run() {
                    callback.onForwardCamerasUpdated(cameras);
                }
            });
        } else if (code == TRANSACTION_INTERVAL_IN_SPEED_LIMIT || code == TRANSACTION_INTERVAL_OUT_SPEED_LIMIT) {
            data.enforceInterface(DESCRIPTOR);
            final int status = data.readInt();
            final IntervalCamera camera = CameraParcel.readNullableIntervalCamera(data);
            final boolean enter = code == TRANSACTION_INTERVAL_IN_SPEED_LIMIT;
            main.post(new Runnable() {
                @Override
                public void run() {
                    if (enter) {
                        callback.onIntervalInSpeedLimit(status, camera);
                    } else {
                        callback.onIntervalOutSpeedLimit(status, camera);
                    }
                }
            });
        }
        // 其余事务不读 data。独立 Parcel 不会错位，但回调内容被丢弃。
        reply.writeNoException();
        return true;
    }

    @Override
    public IBinder asBinder() {
        return this;
    }
}
