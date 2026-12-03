package com.jidu.carsdk.cap;

/**
 * 设置包里已经写明的返回值。同一个数字对应两个常量时，名字写在一起，不单选一个。
 * 文档没有给出的数字不在这里补。
 */
public final class SignalValues {
    private SignalValues() {
    }

    public static final class Gear {
        private Gear() {
        }

        public static final int P = 0;
        public static final int R = 1;
        public static final int N = 2;
        public static final int D = 3;
        public static final int UNKNOWN = 4;
    }

    public static final class DriveMode {
        private DriveMode() {
        }

        public static final int UNDEFINED = 0;
        public static final int ECO = 1;
        public static final int COMFORT_NORMAL = 2;
        public static final int DYNAMIC_SPORT = 3;
        public static final int RESERVED = 4;
        public static final int OFFROAD = 5;
        public static final int ADAPTIVE = 6;
        public static final int RACE = 7;
        public static final int RESERVED_2 = 8;
        public static final int ECO_PLUS = 9;
        public static final int POWER = 10;
        public static final int SNOW = 11;
        public static final int SAND = 12;
        public static final int MUD = 13;
        public static final int ROCK = 14;
        public static final int ERROR = 15;
    }

    public static final class UsageMode {
        private UsageMode() {
        }

        public static final int ABANDONED = 0;
        public static final int INACTIVE = 1;
        public static final int ACTIVE = 2;
        public static final int CONVENIENCE = 3;
        public static final int DRIVING = 4;
    }

    public static final class CarMode {
        private CarMode() {
        }

        public static final int NORMAL = 0;
        public static final int TRANSPORT = 1;
        public static final int FACTORY = 2;
        public static final int CRASH = 3;
        public static final int DYNO = 4;
        /** 常量名是 WORM。 */
        public static final int WORM = 5;
    }

    public static final class Epb {
        private Epb() {
        }

        public static final int RESD0 = 0;
        public static final int RESD1 = 1;
        public static final int RESD2 = 2;
        /** 已拉起。常量名仍是 ALL_APPID。 */
        public static final int ALL_APPID = 3;
        public static final int RESD4 = 4;
        public static final int IN_TRAN = 5;
        public static final int BRKG_DYN_BY_ACTR = 6;
        public static final int RESD7 = 7;
        public static final int RESD8 = 8;
        public static final int ACT_RELEASED = 9;
        public static final int ACTR_DYN_DEGRADED = 10;
        public static final int RESD11 = 11;
        public static final int BRKG_DYN = 12;
        public static final int RESD13 = 13;
        public static final int RESD14 = 14;
        public static final int ERR = 15;
    }

    public static final class Esc {
        private Esc() {
        }

        public static final int LNIN = 0;
        public static final int OK = 1;
        public static final int TEMP_ERR = 2;
        public static final int PERMANENT_ERR = 3;
        public static final int USER_OFF = 4;
    }

    public static final class Hdc {
        private Hdc() {
        }

        public static final int SWITCH_OFF = 0;
        public static final int SWITCH_ON = 1;
        public static final int UNAVAILABLE = 0;
        public static final int AVAILABLE = 1;
        public static final int NOT_REQUEST = 0;
        public static final int ON_REQUEST = 1;
        public static final int BRAKING = 2;
        /** 源码拼写就是 REQUET。 */
        public static final int OFF_REQUET = 3;
        public static final int RESERVED = 4;
    }

    /** 四门共用。0 同时是打开和解锁，1 同时是关闭中和上锁。2 只有关闭。 */
    public static final class Door {
        private Door() {
        }

        public static final int OPENED_OR_UNLOCK = 0;
        public static final int CLOSING_OR_LOCK = 1;
        public static final int CLOSED = 2;
        public static final int LOCKED = 3;
        public static final int UNLOCKED = 4;
        public static final int OPENING = 5;
        public static final int HOVER = 6;
        public static final int UNKNOWN = 7;
    }

    public static final class Tailgate {
        private Tailgate() {
        }

        public static final int OPENED = 0;
        public static final int CLOSING = 1;
        public static final int CLOSED = 2;
        public static final int OPENING = 3;
        public static final int HOVER = 4;
        public static final int UNKNOWN = 5;
    }

    public static final class CentralLock {
        private CentralLock() {
        }

        public static final int UNDEFINE = 0;
        public static final int ALL_UNLOCKED = 1;
        public static final int FOUR_DOOR_LOCKED_TAIL_UNLOCKED = 2;
        public static final int ALL_LOCKED = 3;
    }

    public static final class LockTrigger {
        private LockTrigger() {
        }

        public static final int NONE = 0;
        public static final int REMOTE_KEY = 1;
        public static final int KEYLESS = 2;
        public static final int INTERIOR_SWITCH = 3;
        public static final int SPEED = 4;
        public static final int RELOCK = 5;
        public static final int REMOTE = 6;
        public static final int CRASH_UNLOCK = 7;
        public static final int APPROACH = 8;
        public static final int OUTSIDE_OTHER = 9;
        public static final int INSIDE_OTHER = 10;
    }

    public static final class ChildLock {
        private ChildLock() {
        }

        public static final int UNLOCK = 0;
        public static final int LOCK = 1;
    }

    public static final class ExteriorLamp {
        private ExteriorLamp() {
        }

        public static final int OFF = 0;
        public static final int AUTO = 1;
        public static final int POSITION = 2;
        public static final int LOW_BEAM = 3;
    }

    /** 近光和后雾灯：0 关，1 开。 */
    public static final class Lamp {
        private Lamp() {
        }

        public static final int OFF = 0;
        public static final int ON = 1;
    }

    public static final class Wiper {
        private Wiper() {
        }

        public static final int OFF = 0;
        public static final int SINGLE = 1;
        public static final int INT_LOW = 2;
        public static final int INT_HIGH = 3;
        public static final int LOW = 4;
        public static final int HIGH = 5;
        public static final int AUTO = 6;
    }

    public static final class SeatBelt {
        private SeatBelt() {
        }

        public static final int BUCKLED = 0;
        public static final int UNBUCKLED = 1;
        public static final int UNKNOWN = 2;
    }

    public static final class Occupied {
        private Occupied() {
        }

        public static final int OFF = 0;
        public static final int ON = 1;
    }

    public static final class Charging {
        private Charging() {
        }

        public static final int NONE = 0;
        public static final int NOT_CHARGING = 1;
        public static final int AC = 2;
        public static final int AC_END = 3;
        public static final int COMPLETE = 4;
        public static final int HEATING = 5;
        public static final int BOOKED = 6;
        public static final int NOT_DISCHARGING = 7;
        public static final int DISCHARGING = 8;
        public static final int DISCHARGE_END = 9;
        public static final int DISCHARGE_COMPLETE = 10;
        public static final int CHARGE_FAULT = 11;
        public static final int DISCHARGE_FAULT = 12;
        public static final int DC = 14;
        public static final int SUPER = 21;
        public static final int BOOST = 25;
        public static final int WIRELESS = 27;
    }

    public static final class ChargeGun {
        private ChargeGun() {
        }

        public static final int DISCONNECTED = 0;
        public static final int CONNECTED_NO_POWER = 1;
        public static final int CONNECTED_INACTIVE = 2;
        public static final int CONNECTED_POWERED = 3;
        public static final int INIT = 4;
        public static final int FAULT = 5;
    }

    public static final class LeaveLock {
        private LeaveLock() {
        }

        public static final int OFF = 0;
        public static final int ON_WITHOUT_ANY_DOOR_CLOSE = 1;
        public static final int ON_WITH_DRIVER_DOOR_CLOSE = 2;
        public static final int ON_WITHOUT_ALL_DOOR_CLOSE = 3;
    }

    public static final class Apa {
        private Apa() {
        }

        public static final int OFF = 0;
        public static final int AVAILABLE = 1;
        public static final int SEARCHING = 2;
        public static final int ACTIVE = 3;
        public static final int PAUSED = 4;
        public static final int TERMINATED = 5;
        public static final int COMPLETE = 6;
        public static final int SYSTEM_ERROR = 7;
        public static final int RELATED_ERROR = 8;
    }

    public static final class Osd {
        private Osd() {
        }

        public static final int HIDDEN = 0;
        public static final int SHOWN = 1;
        public static final int STEERING = 1;
        public static final int MIRROR_LEFT = 2;
        public static final int MIRROR_RIGHT = 3;
        public static final int MIRROR_LEFT_TILT = 4;
        public static final int MIRROR_RIGHT_TILT = 5;
        public static final int SEAT = 6;
        public static final int WIPER = 7;
    }

    /** 0 关，1 开。展车、洗车、露营、座舱清洁、充电开关、自动远光。 */
    public static final class Binary {
        private Binary() {
        }

        public static final int OFF = 0;
        public static final int ON = 1;
    }

    public static final class BrakePedal {
        private BrakePedal() {
        }

        public static final int RELEASED = 0;
        public static final int PRESSED = 1;
        public static final int UNKNOWN = 2;
    }

    /** 智驾 ANP。文档只写了 0 和这次的 12。 */
    public static final class Anp {
        private Anp() {
        }

        public static final int PASSIVE = 0;
        public static final int FAULT = 12;
    }
}
