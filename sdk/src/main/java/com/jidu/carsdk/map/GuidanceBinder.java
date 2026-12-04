package com.jidu.carsdk.map;

import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Looper;
import android.os.Parcel;
import android.os.RemoteException;

/**
 * IGuidanceListener。事务 1 到 9 要 writeNoException，10 到 15 是 oneway。
 * 剩余米和秒在事务 10。回调在主线程。
 *
 * 服务端实际派发的只有事务 1、7、9、10、11、12、13、15。
 * 事务 2、3、4、5、6、8 在服务端没有调用点，实现留空即可。
 * 事务 14 同样不派发，详见 {@link Callback#onForwardCamerasUpdated}。
 */
public final class GuidanceBinder extends Binder implements IInterface {
    public static final String DESCRIPTOR = "com.jidu.navi.exportservice.IGuidanceListener";
    public static final int STATUS_START = 0;
    public static final int STATUS_END = 1;
    public static final int STATUS_REROUTE = 2;

    public interface Callback {
        /** 0 导航开始，1 导航结束，2 重算成功。 */
        default void onUpdateGuidanceStatus(int status) {
        }

        /** 事务 2。服务端不派发。 */
        default void onUpdateLaneInfo(boolean visible, String lane) {
        }

        /** 事务 3。服务端不派发。 */
        default void onUpdateRoadName(String road) {
        }

        /** 事务 4。服务端不派发。 */
        default void onUpdateTurnInfo(int a, int b, int c, String primary, String secondary, int d, int e) {
        }

        /** 事务 5。服务端不派发。不要拿它当剩余距离，剩余距离在 onRemainInfoUpdated。 */
        default void onUpdateRemainingInfo(int first, int second, float third) {
        }

        /** 事务 6。服务端不派发。限速读事务 11。 */
        default void onUpdateRoadSpeedLimit(int limit) {
        }

        default void onNaviStart(String destinationName) {
        }

        /** 事务 8。服务端不派发。 */
        default void onNaviResume() {
        }

        /** arriving 是是否处于到达模式。 */
        default void onNaviEnd(boolean arriving) {
        }

        /** json 是 MCRemainInfo，米和秒。carProgress 原样转发。 */
        default void onRemainInfoUpdated(String json, float carProgress) {
        }

        default void onMapMatchInfoUpdated(String json) {
        }

        default void onChangeRouteUpdated(int type) {
        }

        default void onRefreshRouteUpdated(int status, int routeId, String extra) {
        }

        /**
         * 事务 14。前向测速摄像头，服务端不派发，也不是摄像头画面。
         *
         * **服务端不会调用这个方法，收到回调的概率是零。**
         * 服务端 BaseBinderImpl.onGuidingRoutDetailForwardCamerasUpdated 是空方法体，
         * 上游 GuidanceManager 派发的数据在导出层被丢弃，从不写进 remoteGuidanceObserverList。
         * 导出层的 ForwardCameraInfo bean 也没有 position 字段，且全 APK 零引用。
         *
         * 保留实现只是为了协议完整：Binder 必须正确读走这个 String，
         * 否则服务端后续事务会读到错位的数据。
         * 不要基于它写业务逻辑。
         */
        default void onForwardCamerasUpdated(String json) {
        }

        default void onWayPointArrived(int index) {
        }
    }

    private final Callback callback;
    private final Handler main = new Handler(Looper.getMainLooper());

    public GuidanceBinder(Callback callback) {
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
        if (code < 1 || code > 15) {
            return super.onTransact(code, data, reply, flags);
        }
        data.enforceInterface(DESCRIPTOR);
        switch (code) {
            case 1: {
                final int status = data.readInt();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onUpdateGuidanceStatus(status);
                    }
                });
                break;
            }
            case 2: {
                final boolean visible = data.readInt() != 0;
                final String lane = data.readString();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onUpdateLaneInfo(visible, lane);
                    }
                });
                break;
            }
            case 3: {
                final String road = data.readString();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onUpdateRoadName(road);
                    }
                });
                break;
            }
            case 4: {
                final int a = data.readInt();
                final int b = data.readInt();
                final int c = data.readInt();
                final String primary = data.readString();
                final String secondary = data.readString();
                final int d = data.readInt();
                final int e = data.readInt();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onUpdateTurnInfo(a, b, c, primary, secondary, d, e);
                    }
                });
                break;
            }
            case 5: {
                final int first = data.readInt();
                final int second = data.readInt();
                final float third = data.readFloat();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onUpdateRemainingInfo(first, second, third);
                    }
                });
                break;
            }
            case 6: {
                final int limit = data.readInt();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onUpdateRoadSpeedLimit(limit);
                    }
                });
                break;
            }
            case 7: {
                final String name = data.readString();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onNaviStart(name);
                    }
                });
                break;
            }
            case 8:
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onNaviResume();
                    }
                });
                break;
            case 9: {
                final boolean arriving = data.readInt() != 0;
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onNaviEnd(arriving);
                    }
                });
                break;
            }
            case 10: {
                final String json = data.readString();
                final float progress = data.readFloat();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onRemainInfoUpdated(json, progress);
                    }
                });
                return true;
            }
            case 11: {
                final String json = data.readString();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onMapMatchInfoUpdated(json);
                    }
                });
                return true;
            }
            case 12: {
                final int type = data.readInt();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onChangeRouteUpdated(type);
                    }
                });
                return true;
            }
            case 13: {
                final int status = data.readInt();
                final int routeId = data.readInt();
                final String extra = data.readString();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onRefreshRouteUpdated(status, routeId, extra);
                    }
                });
                return true;
            }
            case 14: {
                final String json = data.readString();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onForwardCamerasUpdated(json);
                    }
                });
                return true;
            }
            case 15: {
                final int index = data.readInt();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onWayPointArrived(index);
                    }
                });
                return true;
            }
            default:
                return super.onTransact(code, data, reply, flags);
        }
        reply.writeNoException();
        return true;
    }

    @Override
    public IBinder asBinder() {
        return this;
    }
}
