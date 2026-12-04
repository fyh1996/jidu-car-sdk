package com.jidu.carsdk.map;

import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Looper;
import android.os.Parcel;
import android.os.RemoteException;

/**
 * IMapAbilityListener。oneway，全部 17 个事务。
 * 回调在主线程。
 *
 * 服务端 BaseBinderImpl 对这 17 个方法都有真实派发点，SDK 全部暴露。
 * 事务 14 是 onSendPoiToCar，不是摄像头；摄像头是 IGuidanceListener 的事务 14，
 * 那条服务端没有实现，见 {@link GuidanceBinder}。
 */
public final class MapAbilityBinder extends Binder implements IInterface {
    public static final String DESCRIPTOR = "com.jidu.navi.exportservice.IMapAbilityListener";

    public interface Callback {
        /** 终点地址判定结果。 */
        default void onEndPointJudgeAddress(String json) {
        }

        /** 添加地址成功。type 1 家，2 公司。 */
        default void onAddAddressSuccess(int type) {
        }

        /** type 1 家，2 公司。poiJson 是地址转成的 POI。 */
        default void onGetAddressSuccess(int type, String poiJson) {
        }

        /** 收藏列表。 */
        default void onGetFavoriteListSuccess(String json) {
        }

        /** 筛选项分类。 */
        default void onGetFilterCategorySuccess(String json) {
        }

        /** 拥堵信息。 */
        default void onGetTrafficJamInfoSuccess(String json) {
        }

        /** 翻页状态。 */
        default void onTurnPageStatus(int status, String json) {
        }

        /** 地图数据库表状态。 */
        default void onGetMapDBTableStatus(String json) {
        }

        /** 地图事件触发。 */
        default void onMapEventTrigger(String json) {
        }

        /** 自动通勤导航。 */
        default void onAutoNavigationInCommute(String json) {
        }

        /** 导航搜索结果。 */
        default void onGuidanceSearch(String json) {
        }

        /** 导航路线更新。 */
        default void onNaviRouteUpdate(String json) {
        }

        /** ExportBaseError.data 是 GCJ-02 的 MCPoint。 */
        default void onLocationChange(String json) {
        }

        /** POI 发送到车。 */
        default void onSendPoiToCar(String json) {
        }

        /** id、end、wayList。 */
        default void onSendRouteToCar(String json) {
        }

        /** 自动驾驶模式不可切换。两个整数的含义在导出层没有枚举。 */
        default void onAutoDriveModeUnableChange(int first, int second) {
        }

        /** 家或公司地址变更。两个整数的含义在导出层没有枚举。 */
        default void onHomeCompanyAddressChange(int first, int second) {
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
            case 1: {
                final String json = data.readString();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onEndPointJudgeAddress(json);
                    }
                });
                return true;
            }
            case 2: {
                final int type = data.readInt();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onAddAddressSuccess(type);
                    }
                });
                return true;
            }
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
            case 4: {
                final String json = data.readString();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onGetFavoriteListSuccess(json);
                    }
                });
                return true;
            }
            case 5: {
                final String json = data.readString();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onGetFilterCategorySuccess(json);
                    }
                });
                return true;
            }
            case 6: {
                final String json = data.readString();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onGetTrafficJamInfoSuccess(json);
                    }
                });
                return true;
            }
            case 7: {
                final int status = data.readInt();
                final String json = data.readString();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onTurnPageStatus(status, json);
                    }
                });
                return true;
            }
            case 8: {
                final String json = data.readString();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onGetMapDBTableStatus(json);
                    }
                });
                return true;
            }
            case 9: {
                final String json = data.readString();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onMapEventTrigger(json);
                    }
                });
                return true;
            }
            case 10: {
                final String json = data.readString();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onAutoNavigationInCommute(json);
                    }
                });
                return true;
            }
            case 11: {
                final String json = data.readString();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onGuidanceSearch(json);
                    }
                });
                return true;
            }
            case 12: {
                final String json = data.readString();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onNaviRouteUpdate(json);
                    }
                });
                return true;
            }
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
            case 14: {
                final String json = data.readString();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onSendPoiToCar(json);
                    }
                });
                return true;
            }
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
            case 16: {
                final int first = data.readInt();
                final int second = data.readInt();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onAutoDriveModeUnableChange(first, second);
                    }
                });
                return true;
            }
            case 17: {
                final int first = data.readInt();
                final int second = data.readInt();
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onHomeCompanyAddressChange(first, second);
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
