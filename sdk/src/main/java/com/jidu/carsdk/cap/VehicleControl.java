package com.jidu.carsdk.cap;

import android.os.PersistableBundle;

import java.util.Collections;

/**
 * 文档控车表里的写动作。布尔开关写成 "1" / "0"。
 * 这些调用会等待车机返回，不要在主线程调用。
 */
public final class VehicleControl {
    /** 设置在关门上锁和中控锁这两条上附带的页面名。 */
    public static final String PAGE_QUICK = "car_settings_quick";
    public static final String POSITION_CENTRAL_PANEL = "CENTRAL_PANEL";

    private final CapSession session;

    public VehicleControl(CapSession session) {
        if (session == null) {
            throw new IllegalArgumentException("session");
        }
        this.session = session;
    }

    /** data 第 1 个是 door，第 2 个是 value。取值表不在控车类里，按字符串原样下发。 */
    public CapResponse setDoor(String door, String value) {
        if (door == null || value == null) {
            throw new IllegalArgumentException("door/value");
        }
        return session.call("carsettings", "doorlockwindow", "setDoor", door, value);
    }

    /** params 是位置。open 为真写 "1"，否则写 "0"。 */
    public CapResponse setDoorChildLock(String params, boolean open) {
        if (params == null) {
            throw new IllegalArgumentException("params");
        }
        return session.call("carsettings", "doorlockwindow", "setDoorChildLock", params, onOff(open));
    }

    public CapResponse setLeftRearChildLock(boolean open) {
        return session.call("carsettings", "doorlockwindow", "setLeftRearChildLock", onOff(open));
    }

    public CapResponse setRightRearChildLock(boolean open) {
        return session.call("carsettings", "doorlockwindow", "setRightRearChildLock", onOff(open));
    }

    public CapResponse openWindowAllUp() {
        return session.call("carsettings", "doorlockwindow", "openWindowAllUp", SignalNames.ON);
    }

    public CapResponse openWindowAllOpenBreathable() {
        return session.call("carsettings", "doorlockwindow", "openWindowAllOpenBreathable", SignalNames.ON);
    }

    /**
     * 允许时关门并上锁。data 是 params 的十进制字符串。
     * 同一份 bundle 里还有 page_name=car_settings_quick、action_position=CENTRAL_PANEL。
     */
    public CapResponse closeAllDoorsThenLockWhenPossible(int params) {
        return session.call("carsettings", "doorlockwindow", "closeAllDoorsThenLockWhenPossible",
                Collections.singletonList(Integer.toString(params)), settingsPage());
    }

    /** 中控门锁操作。整数转成字符串，bundle 与关门上锁相同。 */
    public CapResponse setDoorCentralHmiDoorOpera(int params) {
        return session.call("carsettings", "doorlockwindow", "setDoorCentralHmiDoorOpera",
                Collections.singletonList(Integer.toString(params)), settingsPage());
    }

    public CapResponse setExteriorLampControl(String actionType) {
        if (actionType == null) {
            throw new IllegalArgumentException("actionType");
        }
        return session.call("carsettings", "carlighting", "setExteriorLampControl", actionType);
    }

    public CapResponse setAHBCSwitch(boolean open) {
        return session.call("carsettings", "carlighting", "setAHBCSwitch", onOff(open));
    }

    /** 第 1 个是 key，第 2 个是 value。 */
    public CapResponse setLight(String key, String value) {
        if (key == null || value == null) {
            throw new IllegalArgumentException("key/value");
        }
        return session.call("carsettings", "carlighting", "setLight", key, value);
    }

    private static String onOff(boolean open) {
        return open ? SignalNames.ON : SignalNames.OFF;
    }

    private static PersistableBundle settingsPage() {
        PersistableBundle extra = new PersistableBundle();
        extra.putString("page_name", PAGE_QUICK);
        extra.putString("action_position", POSITION_CENTRAL_PANEL);
        return extra;
    }
}
