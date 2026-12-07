package com.jidu.carsdk.dvr;

import com.jidu.carsdk.cap.CapResponse;
import com.jidu.carsdk.cap.CapSession;
import com.jidu.carsdk.cap.CapSignalListener;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 行车记录仪：CAP 状态/配置与磁盘存档列举。与 {@link com.jidu.carsdk.cap.CameraPhoto}
 * 单张抓拍无关；不负责实时预览或相册 Room 索引。
 * <p>
 * 通过 {@link CapSession#dvr()} 获取，同一会话内复用同一实例以合并订阅。
 */
public final class DvrAccess {

    private final CapSession session;
    private final Set<DvrListener> listeners = new HashSet<DvrListener>();
    private CapSignalListener enableListener;
    private CapSignalListener usbDeviceListener;
    private CapSignalListener serviceListener;
    private CapSignalListener cameraListener;
    private CapSignalListener albumUsbListener;
    private CapSignalListener recordingListener;
    private CapSignalListener eventProcessListener;
    private boolean signalsSubscribed;

    public DvrAccess(CapSession session) {
        if (session == null) {
            throw new IllegalArgumentException("session");
        }
        this.session = session;
    }

    public static DvrAccess from(CapSession session) {
        return session.dvr();
    }

    // —— CAP 查询（阻塞，勿在主线程）——

    /** 语音路由：{@code camera / dvr / getFullConfig}。body 常为 JSON，见 {@link CapResponse#get(String)}。 */
    public CapResponse fullConfig() {
        return session.call(DvrRoutes.CAMERA_DOMAIN, DvrRoutes.CAMERA_DVR, DvrRoutes.GET_FULL_CONFIG);
    }

    /** 语音路由：{@code camera / dvr / getUSBDeviceState}。状态见 {@link DvrResponse#usbStateData(CapResponse)}。 */
    public CapResponse usbDeviceStateViaDvr() {
        return session.call(DvrRoutes.CAMERA_DOMAIN, DvrRoutes.CAMERA_DVR, DvrRoutes.GET_USB_DEVICE_STATE_DVR);
    }

    /** 车设同款：{@code camera / proxy / execute}，data：{@code /dvr/main}、{@code getUSBDeviceState}。 */
    public CapResponse usbDeviceStateViaProxy() {
        return session.call(DvrRoutes.CAMERA_DOMAIN, DvrRoutes.CAMERA_PROXY, DvrRoutes.PROXY_EXECUTE,
                DvrRoutes.MODULE_MAIN, DvrRoutes.GET_USB_DEVICE_STATE_PROXY);
    }

    public CapResponse cameraConfig() {
        return session.call(DvrRoutes.CAMERA_DOMAIN, DvrRoutes.CAMERA_PROXY, DvrRoutes.PROXY_EXECUTE,
                DvrRoutes.MODULE_MAIN, DvrRoutes.GET_CAMERA_CONFIG);
    }

    public CapResponse serviceAvailable() {
        return session.call(DvrRoutes.CAMERA_DOMAIN, DvrRoutes.CAMERA_PROXY, DvrRoutes.PROXY_EXECUTE,
                DvrRoutes.MODULE_MAIN, DvrRoutes.GET_SERVICE_AVAILABLE);
    }

    public CapResponse recorderConfig() {
        return session.call(DvrRoutes.CARSETTINGS, DvrRoutes.SECURITY, DvrRoutes.GET_RECORDER_CONFIG);
    }

  /**
   * 打开/关闭行车录像开关。会改变实车录制行为；自动化前需人工确认环境。
   * data 为 {@link DvrRoutes#RECORDING_ON} / {@link DvrRoutes#RECORDING_OFF}。
   */
    public CapResponse setRecordingEnabled(boolean enabled) {
        return session.call(DvrRoutes.CARSETTINGS, DvrRoutes.SECURITY, DvrRoutes.SET_RECORDING_STATE,
                enabled ? DvrRoutes.RECORDING_ON : DvrRoutes.RECORDING_OFF);
    }

    // —— 存档 ——

    /** 在 {@link DvrStorage} 约定目录下只读扫描视频文件。 */
    public List<DvrArchiveFile> listArchive(DvrArchiveQuery query) {
        return DvrArchiveScanner.scan(query == null ? DvrArchiveQuery.defaults() : query);
    }

    public List<DvrArchiveFile> listArchive() {
        return listArchive(DvrArchiveQuery.defaults());
    }

    // —— 订阅 ——

    public void addListener(DvrListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("listener");
        }
        synchronized (listeners) {
            if (!listeners.add(listener)) {
                return;
            }
            if (!signalsSubscribed) {
                subscribeAllSignals();
                signalsSubscribed = true;
            }
        }
    }

    public void removeListener(DvrListener listener) {
        if (listener == null) {
            return;
        }
        synchronized (listeners) {
            listeners.remove(listener);
            if (listeners.isEmpty() && signalsSubscribed) {
                unsubscribeAllSignals();
                signalsSubscribed = false;
            }
        }
    }

    /** {@link CapSession} 关闭时调用；也可在移除全部监听器后手动调用。 */
    public void close() {
        synchronized (listeners) {
            listeners.clear();
            if (signalsSubscribed) {
                unsubscribeAllSignals();
                signalsSubscribed = false;
            }
        }
    }

    private void subscribeAllSignals() {
        enableListener = new CapSignalListener() {
            @Override
            public void onSignal(String signal, String value, CapResponse response) {
                fanEnable(value, response);
            }
        };
        session.subscribe(DvrSignals.ENABLE_STATE, CapSession.TYPE_PROXY, enableListener);

        usbDeviceListener = new CapSignalListener() {
            @Override
            public void onSignal(String signal, String value, CapResponse response) {
                fanUsbDevice(value, response);
            }
        };
        session.subscribe(DvrSignals.USB_DEVICE_STATE, CapSession.TYPE_PROXY, usbDeviceListener);

        serviceListener = new CapSignalListener() {
            @Override
            public void onSignal(String signal, String value, CapResponse response) {
                fanService(value, response);
            }
        };
        session.subscribe(DvrSignals.SERVICE_AVAILABLE, CapSession.TYPE_PROXY, serviceListener);

        cameraListener = new CapSignalListener() {
            @Override
            public void onSignal(String signal, String value, CapResponse response) {
                fanCamera(value, response);
            }
        };
        session.subscribe(DvrSignals.CAMERA_STATE, CapSession.TYPE_PROXY, cameraListener);

        albumUsbListener = new CapSignalListener() {
            @Override
            public void onSignal(String signal, String value, CapResponse response) {
                fanAlbumUsb(response);
            }
        };
        session.subscribe(DvrSignals.USB_STATE_ALBUM, CapSession.TYPE_PROXY, albumUsbListener);

        recordingListener = new CapSignalListener() {
            @Override
            public void onSignal(String signal, String value, CapResponse response) {
                fanRecording(value, response);
            }
        };
        session.subscribe(DvrSignals.RECORDING_STATE, CapSession.TYPE_PROXY, recordingListener);

        eventProcessListener = new CapSignalListener() {
            @Override
            public void onSignal(String signal, String value, CapResponse response) {
                fanEventProcess(value, response);
            }
        };
        session.subscribeSticky(DvrSignals.EVENT_PROCESS_STATE, CapSession.TYPE_PROXY, null,
                eventProcessListener);
    }

    private void unsubscribeAllSignals() {
        if (enableListener != null) {
            session.unsubscribe(DvrSignals.ENABLE_STATE, CapSession.TYPE_PROXY, enableListener);
            enableListener = null;
        }
        if (usbDeviceListener != null) {
            session.unsubscribe(DvrSignals.USB_DEVICE_STATE, CapSession.TYPE_PROXY, usbDeviceListener);
            usbDeviceListener = null;
        }
        if (serviceListener != null) {
            session.unsubscribe(DvrSignals.SERVICE_AVAILABLE, CapSession.TYPE_PROXY, serviceListener);
            serviceListener = null;
        }
        if (cameraListener != null) {
            session.unsubscribe(DvrSignals.CAMERA_STATE, CapSession.TYPE_PROXY, cameraListener);
            cameraListener = null;
        }
        if (albumUsbListener != null) {
            session.unsubscribe(DvrSignals.USB_STATE_ALBUM, CapSession.TYPE_PROXY, albumUsbListener);
            albumUsbListener = null;
        }
        if (recordingListener != null) {
            session.unsubscribe(DvrSignals.RECORDING_STATE, CapSession.TYPE_PROXY, recordingListener);
            recordingListener = null;
        }
        if (eventProcessListener != null) {
            session.unsubscribe(DvrSignals.EVENT_PROCESS_STATE, CapSession.TYPE_PROXY, eventProcessListener);
            eventProcessListener = null;
        }
    }

    private void fanEnable(final String value, final CapResponse response) {
        dispatch(new Runnable() {
            @Override
            public void run() {
                for (DvrListener l : snapshot()) {
                    l.onEnableStateChange(value, response);
                }
            }
        });
    }

    private void fanUsbDevice(final String value, final CapResponse response) {
        dispatch(new Runnable() {
            @Override
            public void run() {
                for (DvrListener l : snapshot()) {
                    l.onUsbDeviceStateChange(value, response);
                }
            }
        });
    }

    private void fanService(final String value, final CapResponse response) {
        dispatch(new Runnable() {
            @Override
            public void run() {
                for (DvrListener l : snapshot()) {
                    l.onServiceAvailableChange(value, response);
                }
            }
        });
    }

    private void fanCamera(final String value, final CapResponse response) {
        dispatch(new Runnable() {
            @Override
            public void run() {
                for (DvrListener l : snapshot()) {
                    l.onCameraStateChange(value, response);
                }
            }
        });
    }

    private void fanAlbumUsb(final CapResponse response) {
        final Integer state = DvrResponse.usbStateFromSignalBundle(response);
        final int value = state == null ? -1 : state.intValue();
        dispatch(new Runnable() {
            @Override
            public void run() {
                for (DvrListener l : snapshot()) {
                    l.onAlbumUsbStateChange(value, response);
                }
            }
        });
    }

    private void fanRecording(final String value, final CapResponse response) {
        dispatch(new Runnable() {
            @Override
            public void run() {
                for (DvrListener l : snapshot()) {
                    l.onRecordingState(value, response);
                }
            }
        });
    }

    private void fanEventProcess(final String value, final CapResponse response) {
        dispatch(new Runnable() {
            @Override
            public void run() {
                for (DvrListener l : snapshot()) {
                    l.onEventProcessState(value, response);
                }
            }
        });
    }

    private List<DvrListener> snapshot() {
        synchronized (listeners) {
            return new ArrayList<DvrListener>(listeners);
        }
    }

    private static void dispatch(Runnable runnable) {
        runnable.run();
    }
}