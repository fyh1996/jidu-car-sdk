package com.jidu.carsdk.map;

import android.os.RemoteException;

import com.jidu.carsdk.JiduCallException;
import com.jidu.carsdk.JiduTimeoutException;
import com.jidu.carsdk.SdkChecks;

/**
 * 已绑定的 VoiceService。127 个能力通过 {@link #client()} 直接调用。
 *
 * <p><b>监听器注册要求地图引擎已就绪。</b>服务端 VoiceServiceStub 的 registerGuidanceListener、
 * registerRouteListener、registerMapStatusListener、registerMapAbilityListener、
 * registerSearchResultObserver 都先判 StatusManager.getEngineReady()，为 false 时**直接返回，
 * 不抛异常也不记失败**。只有 registerEngineStatusListener 无条件注册。
 * 所以引擎未就绪时调用 setXxxListener 会静默失效，需要先用
 * {@link VoiceClient#getEngineStatus()} 确认，或监听 EngineStatusBinder 等就绪后重试。
 *
 * <p>查询会等待地图进程返回，不要在主线程调用。
 */
public final class VoiceSession {
    private final VoiceClient client;
    private SearchResultObserverBinder search;
    private GuidanceBinder guidance;
    private RouteStatusBinder route;
    private EngineStatusBinder engine;
    private MapStatusBinder status;
    private MapAbilityBinder ability;
    private boolean closed;

    VoiceSession(VoiceClient client) {
        this.client = client;
    }

    public VoiceClient client() {
        return client;
    }

    public void setClientId(String packageName) {
        call("setClientId", new Remote<Void>() {
            @Override
            public Void run() throws RemoteException {
                client.setClientId(packageName);
                return null;
            }
        });
    }

    public void setSearchResultObserver(SearchResultObserverBinder.Callback callback) {
        checkOpen();
        final SearchResultObserverBinder next = callback == null ? null : new SearchResultObserverBinder(callback);
        final SearchResultObserverBinder previous = search;
        swap(previous, next, "search", new Registrar() {
            @Override
            public void register(android.os.IBinder binder) throws RemoteException {
                client.registerSearchResultObserver(binder);
            }

            @Override
            public void unregister(android.os.IBinder binder) throws RemoteException {
                client.unRegisterSearchResultObserver(binder);
            }
        }, new Slot() {
            @Override
            public void set(android.os.IBinder binder) {
                search = (SearchResultObserverBinder) binder;
            }
        });
    }

    public void setGuidanceListener(GuidanceBinder.Callback callback) {
        checkOpen();
        final GuidanceBinder next = callback == null ? null : new GuidanceBinder(callback);
        final GuidanceBinder previous = guidance;
        swap(previous, next, "guidance", new Registrar() {
            @Override
            public void register(android.os.IBinder binder) throws RemoteException {
                client.registerGuidanceListener(binder);
            }

            @Override
            public void unregister(android.os.IBinder binder) throws RemoteException {
                client.unRegisterGuidanceListener(binder);
            }
        }, new Slot() {
            @Override
            public void set(android.os.IBinder binder) {
                guidance = (GuidanceBinder) binder;
            }
        });
    }

    public void setRouteListener(RouteStatusBinder.Callback callback) {
        checkOpen();
        final RouteStatusBinder next = callback == null ? null : new RouteStatusBinder(callback);
        final RouteStatusBinder previous = route;
        swap(previous, next, "route", new Registrar() {
            @Override
            public void register(android.os.IBinder binder) throws RemoteException {
                client.registerRouteListener(binder);
            }

            @Override
            public void unregister(android.os.IBinder binder) throws RemoteException {
                client.unRegisterRouteListener(binder);
            }
        }, new Slot() {
            @Override
            public void set(android.os.IBinder binder) {
                route = (RouteStatusBinder) binder;
            }
        });
    }

    public void setEngineStatusListener(EngineStatusBinder.Callback callback) {
        checkOpen();
        final EngineStatusBinder next = callback == null ? null : new EngineStatusBinder(callback);
        final EngineStatusBinder previous = engine;
        swap(previous, next, "engine", new Registrar() {
            @Override
            public void register(android.os.IBinder binder) throws RemoteException {
                client.registerEngineStatusListener(binder);
            }

            @Override
            public void unregister(android.os.IBinder binder) throws RemoteException {
                client.unRegisterEngineStatusListener(binder);
            }
        }, new Slot() {
            @Override
            public void set(android.os.IBinder binder) {
                engine = (EngineStatusBinder) binder;
            }
        });
    }

    public void setMapStatusListener(MapStatusBinder.Callback callback) {
        checkOpen();
        final MapStatusBinder next = callback == null ? null : new MapStatusBinder(callback);
        final MapStatusBinder previous = status;
        swap(previous, next, "status", new Registrar() {
            @Override
            public void register(android.os.IBinder binder) throws RemoteException {
                client.registerMapStatusListener(binder);
            }

            @Override
            public void unregister(android.os.IBinder binder) throws RemoteException {
                client.unRegisterMapStatusListener(binder);
            }
        }, new Slot() {
            @Override
            public void set(android.os.IBinder binder) {
                status = (MapStatusBinder) binder;
            }
        });
    }

    public void setMapAbilityListener(MapAbilityBinder.Callback callback) {
        checkOpen();
        final MapAbilityBinder next = callback == null ? null : new MapAbilityBinder(callback);
        final MapAbilityBinder previous = ability;
        swap(previous, next, "ability", new Registrar() {
            @Override
            public void register(android.os.IBinder binder) throws RemoteException {
                client.registerMapAbilityListener(binder);
            }

            @Override
            public void unregister(android.os.IBinder binder) throws RemoteException {
                client.unRegisterMapAbilityListener(binder);
            }
        }, new Slot() {
            @Override
            public void set(android.os.IBinder binder) {
                ability = (MapAbilityBinder) binder;
            }
        });
    }

    /** 断开时由 VoiceConnection 调用。注销失败不影响关闭。 */
    void close() {
        closed = true;
        quiet(search, new Registrar() {
            @Override
            public void register(android.os.IBinder binder) {
            }

            @Override
            public void unregister(android.os.IBinder binder) throws RemoteException {
                client.unRegisterSearchResultObserver(binder);
            }
        });
        quiet(guidance, new Registrar() {
            @Override
            public void register(android.os.IBinder binder) {
            }

            @Override
            public void unregister(android.os.IBinder binder) throws RemoteException {
                client.unRegisterGuidanceListener(binder);
            }
        });
        quiet(route, new Registrar() {
            @Override
            public void register(android.os.IBinder binder) {
            }

            @Override
            public void unregister(android.os.IBinder binder) throws RemoteException {
                client.unRegisterRouteListener(binder);
            }
        });
        quiet(engine, new Registrar() {
            @Override
            public void register(android.os.IBinder binder) {
            }

            @Override
            public void unregister(android.os.IBinder binder) throws RemoteException {
                client.unRegisterEngineStatusListener(binder);
            }
        });
        quiet(status, new Registrar() {
            @Override
            public void register(android.os.IBinder binder) {
            }

            @Override
            public void unregister(android.os.IBinder binder) throws RemoteException {
                client.unRegisterMapStatusListener(binder);
            }
        });
        quiet(ability, new Registrar() {
            @Override
            public void register(android.os.IBinder binder) {
            }

            @Override
            public void unregister(android.os.IBinder binder) throws RemoteException {
                client.unRegisterMapAbilityListener(binder);
            }
        });
        search = null;
        guidance = null;
        route = null;
        engine = null;
        status = null;
        ability = null;
    }

    private void swap(android.os.IBinder previous, android.os.IBinder next, String name,
                      Registrar registrar, Slot slot) {
        SdkChecks.assertNotMainThread("VoiceSession.set" + name + "Listener");
        try {
            if (previous != null) {
                registrar.unregister(previous);
            }
            if (next != null) {
                registrar.register(next);
            }
            slot.set(next);
        } catch (RemoteException e) {
            throw failure("set" + name + "Listener", e);
        }
    }

    private void quiet(android.os.IBinder binder, Registrar registrar) {
        if (binder == null) {
            return;
        }
        try {
            registrar.unregister(binder);
        } catch (RemoteException ignored) {
        }
    }

    private void checkOpen() {
        if (closed) {
            throw new IllegalStateException("语音服务已断开");
        }
    }

    private <T> T call(String name, Remote<T> remote) {
        checkOpen();
        SdkChecks.assertNotMainThread("VoiceSession." + name);
        try {
            return remote.run();
        } catch (RemoteException e) {
            throw failure(name, e);
        }
    }

    private static RuntimeException failure(String name, RemoteException e) {
        // JiduTimeoutException 继承 RemoteException，必须在这里转成 RuntimeException，
        // 否则调用方拿不到 TIMEOUT 与 BINDER_FAILURE 的区分。
        int code = e instanceof JiduTimeoutException
                ? JiduCallException.TIMEOUT : JiduCallException.BINDER_FAILURE;
        return new JiduCallException(code, "voice:" + name, e);
    }

    private interface Registrar {
        void register(android.os.IBinder binder) throws RemoteException;

        void unregister(android.os.IBinder binder) throws RemoteException;
    }

    private interface Slot {
        void set(android.os.IBinder binder);
    }

    private interface Remote<T> {
        T run() throws RemoteException;
    }
}
