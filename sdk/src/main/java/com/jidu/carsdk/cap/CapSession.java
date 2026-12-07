package com.jidu.carsdk.cap;

import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.os.RemoteException;

import com.jidu.carsdk.JiduCallException;
import com.jidu.carsdk.JiduTimeoutException;
import com.jidu.carsdk.SdkChecks;
import com.jidu.carsdk.dvr.DvrAccess;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 已绑定的 CapService。读和写都走 interactSync。
 * 批量读按 15 个信号一组，和实车验证时的分段一致。
 * 这些方法会等待车机返回，不要在主线程调用。
 */
public final class CapSession {
    public static final int CHUNK = 15;
    /** 小于 0：只走通用订阅。 */
    public static final int TYPE_PROXY = -1;
    /** 0 到 99：原生支持时走原生，否则退回通用订阅。 */
    public static final int TYPE_NATIVE_OR_PROXY = 0;

    private final CapClient client;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final List<Sub> subs = new ArrayList<Sub>();
    private final CapAsyncBinder binder = new CapAsyncBinder(new CapAsyncBinder.Callback() {
        @Override
        public void onBundle(PersistableBundle bundle) {
            dispatch(bundle);
        }
    });
    private boolean closed;
    private DvrAccess dvr;

    CapSession(CapClient client) {
        this.client = client;
    }

    public CapResponse call(String domain, String subdomain, String action, String... data) {
        return call(domain, subdomain, action, data == null
                ? Collections.<String>emptyList() : Arrays.asList(data), Collections.<String>emptyList(),
                CapClient.DEFAULT_TIMEOUT_MS);
    }

    public CapResponse call(String domain, String subdomain, String action, List<String> data,
                            List<String> interact, long timeoutMs) {
        return call(domain, subdomain, action, data, interact, timeoutMs, null);
    }

    /** extra 里的键和 CAP_TIMEOUT 写在同一份 PersistableBundle。关门上锁会带 page_name。 */
    public CapResponse call(String domain, String subdomain, String action, List<String> data,
                            PersistableBundle extra) {
        return call(domain, subdomain, action, data, Collections.<String>emptyList(),
                CapClient.DEFAULT_TIMEOUT_MS, extra);
    }

    public CapResponse call(String domain, String subdomain, String action, List<String> data,
                            List<String> interact, long timeoutMs, PersistableBundle extra) {
        checkOpen();
        SdkChecks.assertNotMainThread("CapSession.call(" + action + ")");
        try {
            PersistableBundle raw = client.interactSync(domain, subdomain, action, data, interact, timeoutMs, extra);
            CapResponse response = new CapResponse(raw);
            if (!response.valid()) {
                throw new JiduCallException(JiduCallException.EMPTY_RESULT,
                        domain + "/" + subdomain + "/" + action + " 返回空结果", null);
            }
            return response;
        } catch (JiduTimeoutException e) {
            throw new JiduCallException(JiduCallException.TIMEOUT,
                    domain + "/" + subdomain + "/" + action, e);
        } catch (RemoteException e) {
            throw new JiduCallException(JiduCallException.BINDER_FAILURE,
                    domain + "/" + subdomain + "/" + action, e);
        }
    }

    public void callAsync(String domain, String subdomain, String action, List<String> data,
                          final CapSignalListener listener) {
        checkOpen();
        try {
            client.interactAsync(domain, subdomain, action, data, Collections.<String>emptyList(),
                    CapClient.DEFAULT_TIMEOUT_MS, new CapAsyncBinder(new CapAsyncBinder.Callback() {
                        @Override
                        public void onBundle(final PersistableBundle bundle) {
                            final CapResponse response = new CapResponse(bundle);
                            main.post(new Runnable() {
                                @Override
                                public void run() {
                                    listener.onSignal(actionName(bundle), null, response);
                                }
                            });
                        }
                    }));
        } catch (JiduTimeoutException e) {
            throw new JiduCallException(JiduCallException.TIMEOUT,
                    domain + "/" + subdomain + "/" + action, e);
        } catch (RemoteException e) {
            throw new JiduCallException(JiduCallException.BINDER_FAILURE,
                    domain + "/" + subdomain + "/" + action, e);
        }
    }

    /** carsettings / commonLogic / getSignalsValue。超过 15 个时分段，再合并成一份结果。 */
    public CapResponse readSignals(String... names) {
        return readSignals(names == null ? Collections.<String>emptyList() : Arrays.asList(names));
    }

    public CapResponse readSignals(List<String> names) {
        if (names == null || names.isEmpty()) {
            throw new IllegalArgumentException("names");
        }
        if (names.size() <= CHUNK) {
            return call("carsettings", "commonLogic", "getSignalsValue", new ArrayList<String>(names),
                    Collections.<String>emptyList(), CapClient.DEFAULT_TIMEOUT_MS);
        }
        PersistableBundle merged = new PersistableBundle();
        JSONArray errors = new JSONArray();
        JSONArray times = new JSONArray();
        boolean anyCode = false;
        boolean failed = false;
        String failCode = null;
        boolean cached = false;
        for (int offset = 0; offset < names.size(); offset += CHUNK) {
            List<String> chunk = names.subList(offset, Math.min(offset + CHUNK, names.size()));
            CapResponse part = call("carsettings", "commonLogic", "getSignalsValue",
                    new ArrayList<String>(chunk), Collections.<String>emptyList(), CapClient.DEFAULT_TIMEOUT_MS);
            String code = part.errCode();
            if (code != null) {
                anyCode = true;
                if (!CapResponse.OK.equals(code) && !failed) {
                    failed = true;
                    failCode = code;
                }
            }
            if (part.cached()) {
                cached = true;
            }
            appendJson(errors, part.bundle().getString(CapResponse.ERR_JSON));
            appendJson(times, part.bundle().getString(CapResponse.CAP_TIME_JSON));
            for (String key : part.bundle().keySet()) {
                if (CapResponse.ERR_CODE.equals(key) || CapResponse.ERR_JSON.equals(key)
                        || CapResponse.CAP_TIME_JSON.equals(key) || CapResponse.CAP_CACHE.equals(key)) {
                    continue;
                }
                String value = part.bundle().getString(key);
                if (value != null) {
                    merged.putString(key, value);
                }
            }
        }
        if (failed) {
            merged.putString(CapResponse.ERR_CODE, failCode);
        } else if (anyCode) {
            merged.putString(CapResponse.ERR_CODE, CapResponse.OK);
        }
        if (errors.length() > 0) {
            merged.putString(CapResponse.ERR_JSON, errors.toString());
        }
        if (times.length() > 0) {
            merged.putString(CapResponse.CAP_TIME_JSON, times.toString());
        }
        if (cached) {
            merged.putString(CapResponse.CAP_CACHE, "1");
        }
        return new CapResponse(merged);
    }

    public CapResponse readBulk() {
        return readSignals(Arrays.asList(SignalNames.BULK));
    }

    /**
     * 登记信号变化。type 用 {@link #TYPE_NATIVE_OR_PROXY} 或 {@link #TYPE_PROXY}。
     * 同一个信号和 type 第一次登记才会向车机订阅，取消到最后一个监听才 unSubscribe。
     */
    public void subscribe(String signal, int type, CapSignalListener listener) {
        if (signal == null || listener == null) {
            throw new IllegalArgumentException("signal/listener");
        }
        checkOpen();
        Sub sub = new Sub(signal, type, listener);
        synchronized (subs) {
            subs.add(sub);
        }
        // Binder 调用不放在锁内，避免服务端慢时拖住回调线程。
        if (isFirstAndStillPresent(signal, type, sub)) {
            try {
                client.subscribe(signal, type, binder);
            } catch (JiduTimeoutException e) {
                rollback(signal, type, sub);
                throw new JiduCallException(JiduCallException.TIMEOUT, "subscribe " + signal, e);
            } catch (RemoteException e) {
                rollback(signal, type, sub);
                throw new JiduCallException(JiduCallException.BINDER_FAILURE, "subscribe " + signal, e);
            }
        }
    }

    /** subscribeSticky：登记后服务端会先尝试推一次当前值。extra 没有就传 null。 */
    public void subscribeSticky(String signal, int type, PersistableBundle extra, CapSignalListener listener) {
        if (signal == null || listener == null) {
            throw new IllegalArgumentException("signal/listener");
        }
        checkOpen();
        Sub sub = new Sub(signal, type, listener);
        synchronized (subs) {
            subs.add(sub);
        }
        if (isFirstAndStillPresent(signal, type, sub)) {
            try {
                client.subscribeSticky(signal, type, extra, binder);
            } catch (JiduTimeoutException e) {
                rollback(signal, type, sub);
                throw new JiduCallException(JiduCallException.TIMEOUT, "subscribeSticky " + signal, e);
            } catch (RemoteException e) {
                rollback(signal, type, sub);
                throw new JiduCallException(JiduCallException.BINDER_FAILURE, "subscribeSticky " + signal, e);
            }
        }
    }

    public void unsubscribe(String signal, int type, CapSignalListener listener) {
        boolean shouldUnsubscribe;
        synchronized (subs) {
            for (int i = subs.size() - 1; i >= 0; i--) {
                Sub sub = subs.get(i);
                if (sub.signal.equals(signal) && sub.type == type && sub.listener == listener) {
                    subs.remove(i);
                }
            }
            shouldUnsubscribe = !closed && !has(signal, type);
        }
        if (shouldUnsubscribe) {
            try {
                client.unsubscribe(signal, type, binder);
            } catch (JiduTimeoutException e) {
                throw new JiduCallException(JiduCallException.TIMEOUT, "unsubscribe " + signal, e);
            } catch (RemoteException e) {
                throw new JiduCallException(JiduCallException.BINDER_FAILURE, "unsubscribe " + signal, e);
            }
        }
    }

    public VehicleStatus status() {
        return new VehicleStatus(this);
    }

    public VehicleControl control() {
        return new VehicleControl(this);
    }

    /** 获取指定摄像头的一张照片。 */
    public CameraPhoto cameraPhoto() {
        return new CameraPhoto(this);
    }

    /**
     * 行车记录仪状态与存档列举。同一会话内返回同一 {@link DvrAccess}，便于合并 CAP 订阅。
     */
    public DvrAccess dvr() {
        checkOpen();
        if (dvr == null) {
            dvr = new DvrAccess(this);
        }
        return dvr;
    }

    void close() {
        if (dvr != null) {
            dvr.close();
            dvr = null;
        }
        List<Sub> copy;
        synchronized (subs) {
            closed = true;
            copy = new ArrayList<Sub>(subs);
            subs.clear();
        }
        // 同一 signal+type 只反订阅一次。
        java.util.Set<String> keys = new java.util.HashSet<String>();
        for (Sub sub : copy) {
            String key = sub.signal + "\u0000" + sub.type;
            if (!keys.add(key)) {
                continue;
            }
            try {
                client.unsubscribe(sub.signal, sub.type, binder);
            } catch (RemoteException ignored) {
            }
        }
    }

    private void dispatch(final PersistableBundle bundle) {
        final List<Sub> copy;
        synchronized (subs) {
            copy = new ArrayList<Sub>(subs);
        }
        final CapResponse response = new CapResponse(bundle);
        main.post(new Runnable() {
            @Override
            public void run() {
                if (bundle == null) {
                    return;
                }
                for (Sub sub : copy) {
                    if (!bundle.containsKey(sub.signal)) {
                        continue;
                    }
                    sub.listener.onSignal(sub.signal, bundle.getString(sub.signal), response);
                }
            }
        });
    }

    private boolean has(String signal, int type) {
        for (Sub sub : subs) {
            if (sub.signal.equals(signal) && sub.type == type) {
                return true;
            }
        }
        return false;
    }

    /**
     * 刚加入的这一条是否仍是该 signal+type 的第一条。
     * 别的信号不影响这次判断；候选已被摘掉时返回 false。
     */
    private boolean isFirstAndStillPresent(String signal, int type, Sub candidate) {
        synchronized (subs) {
            List<String> signals = new ArrayList<String>(subs.size());
            List<Integer> types = new ArrayList<Integer>(subs.size());
            int index = -1;
            for (int i = 0; i < subs.size(); i++) {
                Sub sub = subs.get(i);
                signals.add(sub.signal);
                types.add(Integer.valueOf(sub.type));
                if (sub == candidate) {
                    index = i;
                }
            }
            return isFirstOf(signals, types, index);
        }
    }

    /** index 这一条是不是同 signal+type 里的第一条。越界表示这条已经不在列表里。 */
    static boolean isFirstOf(List<String> signals, List<Integer> types, int index) {
        if (signals == null || types == null || index < 0
                || index >= signals.size() || index >= types.size()) {
            return false;
        }
        String signal = signals.get(index);
        int type = types.get(index).intValue();
        for (int i = 0; i < signals.size() && i < types.size(); i++) {
            Integer itemType = types.get(i);
            if (signal.equals(signals.get(i)) && itemType != null && itemType.intValue() == type) {
                return i == index;
            }
        }
        return false;
    }

    private void rollback(String signal, int type, Sub candidate) {
        synchronized (subs) {
            subs.remove(candidate);
            if (!closed && !has(signal, type)) {
                // 订阅失败时服务端通常也没登记，这里不额外发 unsubscribe，避免误操作。
            }
        }
    }

    private void checkOpen() {
        if (closed) {
            throw new IllegalStateException("CAP 已断开");
        }
    }

    private static void appendJson(JSONArray into, String raw) {
        if (raw == null || raw.length() == 0) {
            return;
        }
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                into.put(array.get(i));
            }
        } catch (JSONException e) {
            JSONObject fallback = new JSONObject();
            try {
                fallback.put("signal", "");
                fallback.put("code", raw);
                into.put(fallback);
            } catch (JSONException ignored) {
            }
        }
    }

    private static String actionName(PersistableBundle bundle) {
        if (bundle == null) {
            return "";
        }
        String action = bundle.getString("action");
        return action == null ? "" : action;
    }

    private static final class Sub {
        final String signal;
        final int type;
        final CapSignalListener listener;

        Sub(String signal, int type, CapSignalListener listener) {
            this.signal = signal;
            this.type = type;
            this.listener = listener;
        }
    }
}
