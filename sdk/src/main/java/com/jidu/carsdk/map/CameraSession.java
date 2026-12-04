package com.jidu.carsdk.map;

import android.os.IBinder;
import android.os.RemoteException;

import com.jidu.carsdk.JiduCallException;
import com.jidu.carsdk.JiduTimeoutException;
import com.jidu.carsdk.SdkChecks;

/**
 * 摄像头订阅。拿到带坐标的前向测速摄像头和区间测速信息。
 *
 * <p>典型用法：
 * <pre>
 * MapApiConnection conn = new MapApiConnection(context, new MapApiConnection.Callback() {
 *     public void onConnected(MapApiClient client) {
 *         CameraSession session = new CameraSession(client);
 *         session.setCameraListener(new CameraBinder.Callback() {
 *             public void onForwardCamerasUpdated(List&lt;ForwardCamera&gt; cameras) {
 *                 for (ForwardCamera c : cameras) {
 *                     McPoint p = c.position == null ? null : c.position.selected();
 *                     // p.latitudeY / p.longitudeX 是摄像头坐标
 *                 }
 *             }
 *         });
 *     }
 *     public void onDisconnected() { }
 * });
 * conn.bind();
 * </pre>
 *
 * <p><b>静态分析结论，未在实车验证。</b>这条路能通的前提是 MapGuidanceServiceImp 的
 * addGuideInfoListener 确实把监听器挂到 MSGuideInfoListenerImp 并转发事务 20。
 * 服务端实现已逐行核对，但 APK 未执行过。
 */
public final class CameraSession {
    private final MapApiClient mapApi;
    private GuidanceServiceClient guidance;
    private CameraBinder binder;
    private boolean closed;

    public CameraSession(MapApiClient mapApi) {
        if (mapApi == null) {
            throw new IllegalArgumentException("mapApi");
        }
        this.mapApi = mapApi;
    }

    /**
     * 订阅摄像头回调。传 null 注销。
     *
     * <p>会先 getAPIBinder 拿导航服务，首次调用有两次 Binder 往返。
     */
    public MapServiceError setCameraListener(CameraBinder.Callback callback) {
        checkOpen();
        SdkChecks.assertNotMainThread("CameraSession.setCameraListener");
        try {
            if (binder != null) {
                guidance.removeGuideInfoListener(binder);
                binder = null;
            }
            if (callback == null) {
                return null;
            }
            if (guidance == null) {
                IBinder service = mapApi.getAPIBinder(MapApiClient.MODULE_GUIDANCE_SERVICE);
                if (service == null) {
                    throw new JiduCallException(JiduCallException.BINDER_FAILURE,
                            "getAPIBinder(IMapGuidanceService) 返回 null，服务端 MSBinderFactory 不认这个模块名", null);
                }
                guidance = new GuidanceServiceClient(service);
            }
            CameraBinder next = new CameraBinder(callback);
            MapServiceError error = guidance.addGuideInfoListener(next);
            binder = next;
            return error;
        } catch (RemoteException e) {
            throw failure("setCameraListener", e);
        }
    }

    /** 断开时调用。注销失败不影响关闭。 */
    public void close() {
        closed = true;
        CameraBinder current = binder;
        GuidanceServiceClient service = guidance;
        binder = null;
        guidance = null;
        if (current == null || service == null) {
            return;
        }
        try {
            service.removeGuideInfoListener(current);
        } catch (RemoteException ignored) {
        }
    }

    private void checkOpen() {
        if (closed) {
            throw new IllegalStateException("地图 API 连接已断开");
        }
    }

    private static RuntimeException failure(String name, RemoteException e) {
        int code = e instanceof JiduTimeoutException
                ? JiduCallException.TIMEOUT : JiduCallException.BINDER_FAILURE;
        return new JiduCallException(code, "camera:" + name, e);
    }
}
