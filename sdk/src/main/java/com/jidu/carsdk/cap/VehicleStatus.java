package com.jidu.carsdk.cap;

/**
 * 文档里的语义读。都走 interactSync，不要在主线程调用。
 * 结果键按该行文档的顺序取第一个可用值。
 */
public final class VehicleStatus {
    private final CapSession session;

    public VehicleStatus(CapSession session) {
        if (session == null) {
            throw new IllegalArgumentException("session");
        }
        this.session = session;
    }

    public CapResponse bulk() {
        return session.readBulk();
    }

    public CapResponse signals(String... names) {
        return session.readSignals(names);
    }

    public Read displaySoc() {
        return read("carsettings", "power", "getDisplaySoc",
                SignalNames.DISPLAY_SOC, SignalNames.DISPLAY_SOC_ALT);
    }

    public Read displayRange() {
        return read("carsettings", "power", "getDisplayRange",
                SignalNames.DISPLAY_RANGE, SignalNames.REAL_REMAIN);
    }

    public Read realRemainMileage() {
        return read("carsettings", "power", "getRealRemainMileage",
                SignalNames.REAL_REMAIN, SignalNames.DISPLAY_RANGE);
    }

    public Read cltcRemainMileage() {
        return read("carsettings", "power", "getCLTCRemainMileage", SignalNames.CLTC_REMAIN);
    }

    public Read limitSoc() {
        return read("carsettings", "power", "getLimitSoc",
                SignalNames.CHARGE_TARGET, SignalNames.LIMIT_SOC, SignalNames.LIMIT_SOC_ALT);
    }

    public Read remainChargingTime() {
        return read("carsettings", "power", "getRemainChargingTime",
                SignalNames.REMAIN_CHARGING_TIME, SignalNames.REMAIN_CHARGING_TIME_ALT);
    }

    public Read chargingState() {
        return read("carsettings", "power", "getMWHVChargingState", SignalNames.CHARGING_STATE);
    }

    public Read configEnergy() {
        return read("carsettings", "energy", "getConfigEnergy",
                SignalNames.CONFIG_ENERGY, SignalNames.CONFIG_ENERGY_ALT, SignalNames.CONFIG_ENERGY_ALT2);
    }

    public Read energyRecoveryRate() {
        return read("carsettings", "energy", "getEnergyRecoveryRate", SignalNames.ENERGY_RECOVERY_RATE);
    }

    public Read batteryTemp() {
        return read("carsettings", "battery", "getBatteryTemp", SignalNames.BATTERY_TEMP);
    }

    public Read batteryMaxCapacity() {
        return read("carsettings", "battery", "getBatteryMaxCapacity", SignalNames.BATTERY_MAX_CAPACITY);
    }

    public Read speed() {
        return read("carsettings", "vehiclemode", "getSpeed", SignalNames.SPEED);
    }

    public Read gear() {
        return read("carsettings", "assisteddriving", "getGearState",
                SignalNames.GEAR, SignalNames.GEAR_ALT, SignalNames.GEAR_ALT2);
    }

    public Read driveMode() {
        return read("carsettings", "driveMode", "getDriveMode",
                SignalNames.DRIVE_MODE, SignalNames.DRIVE_MODE_ALT, SignalNames.DRIVE_MODE_SIGNAL);
    }

    /** params 是车门参数。返回键就是这次传入的那一项。 */
    public Read door(String params) {
        if (params == null) {
            throw new IllegalArgumentException("params");
        }
        return read("carsettings", "doorlockwindow", "getDoorSts", new String[] {params}, params);
    }

    public Read tailgate() {
        return read("carsettings", "doorlockwindow", "getTailgateState",
                SignalNames.TAILGATE, SignalNames.TAILGATE_ALT);
    }

    /** 结果键与传入的位置相同。 */
    public Read doorChildLock(String params) {
        if (params == null) {
            throw new IllegalArgumentException("params");
        }
        return read("carsettings", "doorlockwindow", "getDoorChildLock", new String[] {params}, params);
    }

    public Read leftRearChildLock() {
        return read("carsettings", "doorlockwindow", "getLeftRearChildLockState", SignalNames.CHILD_LOCK_RL);
    }

    public Read rightRearChildLock() {
        return read("carsettings", "doorlockwindow", "getRightRearChildLockState", SignalNames.CHILD_LOCK_RR);
    }

    public Read centralLock() {
        return read("carsettings", "doorlockwindow", "getCentralDoorLockDetailState", SignalNames.CENTRAL_LOCK);
    }

    /**
     * key 是灯的参数。近光用 {@link SignalNames#LOW_BEAM_KEY}，结果键是 MWLightLowBeamSts。
     * 其他 key 的结果键文档没有单列，调用方再从 response 里取。
     */
    public Read light(String key) {
        if (key == null) {
            throw new IllegalArgumentException("key");
        }
        CapResponse response = session.call("carsettings", "carlighting", "getLightSts", key);
        if (SignalNames.LOW_BEAM_KEY.equals(key)) {
            return new Read(response, SignalNames.LOW_BEAM, key);
        }
        return new Read(response, key);
    }

    public Read exteriorLamp() {
        return read("carsettings", "carlighting", "getExteriorLampControlState",
                SignalNames.EXTERIOR_LAMP, SignalNames.EXTERIOR_LAMP_ALT,
                SignalNames.EXTERIOR_LAMP_ALT2, SignalNames.EXTERIOR_LAMP_ALT3);
    }

    public Read ahbc() {
        return read("carsettings", "carlighting", "getAHBCSwitchState", SignalNames.AHBC);
    }

    public Read wiperFront() {
        return read("carsettings", "windscreenwiper", "getWiperGearFront",
                SignalNames.WIPER_FRONT, SignalNames.WIPER_FRONT_ALT);
    }

    public Read horn() {
        return read("carsettings", "whistle", "getHornSts", SignalNames.HORN, SignalNames.HORN_ALT);
    }

    /** 主驾传 {@link SignalNames#SEAT_DRIVER}。 */
    public Read seatBelt(String seat) {
        if (seat == null) {
            throw new IllegalArgumentException("seat");
        }
        return read("carsettings", "drivingcontrol", "getSeatBeltSts",
                new String[] {SignalNames.SEAT_BELT_FL, SignalNames.SEAT_BELT_ALT, SignalNames.SEAT_BELT_ALT2, seat},
                seat);
    }

    public Read tyrePressureFrontLeft() {
        return read("carsettings", "vehiclemode", "getTyreFLTirePressure", SignalNames.TYRE_FL_PRESSURE);
    }

    public Read tyrePressureFrontRight() {
        return read("carsettings", "vehiclemode", "getTyreFRTirePressure", SignalNames.TYRE_FR_PRESSURE);
    }

    public Read tyrePressureRearLeft() {
        return read("carsettings", "vehiclemode", "getTyreRLTirePressure", SignalNames.TYRE_RL_PRESSURE);
    }

    public Read tyrePressureRearRight() {
        return read("carsettings", "vehiclemode", "getTyreRRTirePressure", SignalNames.TYRE_RR_PRESSURE);
    }

    public Read tyreTempFrontLeft() {
        return read("carsettings", "vehiclemode", "getTyreFLTemp", SignalNames.TYRE_FL_TEMP);
    }

    public Read tyreTempFrontRight() {
        return read("carsettings", "vehiclemode", "getTyreFRTemp", SignalNames.TYRE_FR_TEMP);
    }

    public Read tyreTempRearLeft() {
        return read("carsettings", "vehiclemode", "getTyreRLTemp", SignalNames.TYRE_RL_TEMP);
    }

    public Read tyreTempRearRight() {
        return read("carsettings", "vehiclemode", "getTyreRRTemp", SignalNames.TYRE_RR_TEMP);
    }

    public Read wind() {
        return read("aircondition", "airflow", "getCurrentFlowValue",
                SignalNames.WIND, SignalNames.WIND_ALT, SignalNames.WIND_ALT2);
    }

    public Read driverOccupied() {
        return read("aircondition", "airseatventheat", "getDriverOccupiedSts",
                SignalNames.OCCUPIED_EXT, SignalNames.OCCUPIED, SignalNames.OCCUPIED_ALT);
    }

    private Read read(String domain, String subdomain, String action, String... keys) {
        return new Read(session.call(domain, subdomain, action), keys);
    }

    private Read read(String domain, String subdomain, String action, String[] keys, String... data) {
        return new Read(session.call(domain, subdomain, action, data), keys);
    }

    /** 一次语义读。text/number 按构造时的结果键取值。 */
    public static final class Read {
        public final CapResponse response;
        private final String[] keys;

        Read(CapResponse response, String... keys) {
            this.response = response;
            this.keys = keys == null ? new String[0] : keys;
        }

        public String text() {
            return response.first(keys);
        }

        public Double number() {
            return response.firstNumber(keys);
        }

        public Integer integer() {
            return response.firstInteger(keys);
        }
    }
}
