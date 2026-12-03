package com.jidu.carsdk.cap;

/**
 * 车况信号名。语义读的结果键，以及小宇宙批量读的 142 个名字。
 * 批量名单和实车按 15 个一组请求的那份相同。
 */
public final class SignalNames {
    private SignalNames() {
    }

    public static final String ON = "1";
    public static final String OFF = "0";
    /** 小宇宙读近光时 data 里带的灯 key。 */
    public static final String LOW_BEAM_KEY = "11";
    /** 小宇宙读主驾安全带时 data 里带的座位参数。 */
    public static final String SEAT_DRIVER = "1";

    public static final String DISPLAY_SOC = "MWHVSOCDisplaySoc";
    public static final String DISPLAY_SOC_ALT = "displaySoc";
    public static final String REAL_SOC = "MWHVSOCRealSoc";
    public static final String DISPLAY_RANGE = "displayRange";
    public static final String REAL_REMAIN = "sRealRemainMileage";
    public static final String CLTC_REMAIN = "HVSOCRemainCLTCMileage";
    public static final String CHARGE_TARGET = "MWHVChargeTargetSoc";
    public static final String LIMIT_SOC = "LimitSoc";
    public static final String LIMIT_SOC_ALT = "limitSoc";
    public static final String REMAIN_CHARGING_TIME = "MWHVRemainChargingTime";
    public static final String REMAIN_CHARGING_TIME_ALT = "RemainChargingTime";
    public static final String CHARGING_STATE = "MWHVChargingState";
    public static final String CONFIG_ENERGY = "HVConfigEnergy";
    public static final String CONFIG_ENERGY_ALT = "ConfigEnergy";
    public static final String CONFIG_ENERGY_ALT2 = "configEnergy";
    public static final String ENERGY_RECOVERY_RATE = "HVEnergyRecoveryRate";
    public static final String BATTERY_TEMP = "batteryTemp";
    public static final String BATTERY_MAX_CAPACITY = "HVRealMaxCapacity";
    public static final String SPEED = "MWCarSpeed";
    public static final String GEAR = "MWCarGearType";
    public static final String GEAR_ALT = "GearState";
    public static final String GEAR_ALT2 = "gearState";
    public static final String DRIVE_MODE = "DriveMode";
    public static final String DRIVE_MODE_ALT = "driveMode";
    public static final String DRIVE_MODE_SIGNAL = "MWDriveMode";
    public static final String DOOR_FL = "MWDoorFLSts";
    public static final String DOOR_FR = "MWDoorFRSts";
    public static final String DOOR_RL = "MWDoorRLSts";
    public static final String DOOR_RR = "MWDoorRRSts";
    public static final String TAILGATE = "MWDoorTailGateSts";
    public static final String TAILGATE_ALT = "TailgateState";
    public static final String CHILD_LOCK_RL = "MWDoorRLChildLockSts";
    public static final String CHILD_LOCK_RR = "MWDoorRRChildLockSts";
    public static final String CENTRAL_LOCK = "MWDoorCentralLockSts";
    public static final String LOW_BEAM = "MWLightLowBeamSts";
    public static final String EXTERIOR_LAMP = "MWLightExterior";
    public static final String EXTERIOR_LAMP_ALT = "ExteriorLampControl";
    public static final String EXTERIOR_LAMP_ALT2 = "MWExteriorLampControl";
    public static final String EXTERIOR_LAMP_ALT3 = "exteriorLampControl";
    public static final String AHBC = "MWAHBCFunctionSwitch";
    public static final String WIPER_FRONT = "MWWiperFrontWpMode";
    public static final String WIPER_FRONT_ALT = "WiperGearFront";
    public static final String HORN = "MWHornSts";
    public static final String HORN_ALT = "HornSts";
    public static final String SEAT_BELT_FL = "MWSeatFLBeltSts";
    public static final String SEAT_BELT_ALT = "SeatBeltSts";
    public static final String SEAT_BELT_ALT2 = "SeatFLBeltSts";
    public static final String TYRE_FL_PRESSURE = "MWTyreFLTirePressure";
    public static final String TYRE_FR_PRESSURE = "MWTyreFRTirePressure";
    public static final String TYRE_RL_PRESSURE = "MWTyreRLTirePressure";
    public static final String TYRE_RR_PRESSURE = "MWTyreRRTirePressure";
    public static final String TYRE_FL_TEMP = "MWTyreFLTemp";
    public static final String TYRE_FR_TEMP = "MWTyreFRTemp";
    public static final String TYRE_RL_TEMP = "MWTyreRLTemp";
    public static final String TYRE_RR_TEMP = "MWTyreRRTemp";
    public static final String WIND = "MWClimateWindSpeedAll";
    public static final String WIND_ALT = "WindSpeed";
    public static final String WIND_ALT2 = "flowValue";
    public static final String OCCUPIED_EXT = "MWSeatFLOccupiedExtStsSub";
    public static final String OCCUPIED = "MWSeatFLOccupiedSts";
    public static final String OCCUPIED_ALT = "SeatOccupiedSts";
    public static final String AC_SWITCH = "MWClimateACSwitch";

    public static final String[] BULK = new String[] {
            "AirSeatFLMassageStrength",
            "AirSeatFLMassageType",
            "AirSeatFRMassageStrength",
            "AirSeatFRMassageType",
            "CapCarCoastModeOperate",
            "HVCLTCFullLifeMileage",
            "HVRaceStateMachine",
            "HVRaceStateMachine_NOTIFY",
            "HVRealMaxCapacity",
            "HV_SOC_LIMIT_MILEAGE",
            "MWAVPActiveSts",
            "MWAVPApaFunctionSts",
            "MWAVPHAVPSts",
            "MWAutoDrivingANPSts",
            "MWAutoDrivingDarkSts",
            "MWAutoDrivingMarsDriver",
            "MWCarAvhDisplaySts",
            "MWCarBrakeDiscOverHeatSts",
            "MWCarEPBOperationSts",
            "MWCarEPedalModeInhibitSts",
            "MWCarESCWorkSts",
            "MWCarExhibitionMode",
            "MWCarGearType",
            "MWCarHDCFuncAvailableSts",
            "MWCarHDCSwtich",
            "MWCarHDCWorkSts",
            "MWCarLaunchModeSts",
            "MWCarMode",
            "MWCarMotionMode",
            "MWCarParkingComfortMode",
            "MWCarSpeed",
            "MWCarSportModeAvlSts",
            "MWCarTraveledDistance",
            "MWCarUsageMode",
            "MWCarVelMotionSts",
            "MWCarVelStandstillSts",
            "MWCarWashMode",
            "MWClimateAirCondSysSecRowSwitch",
            "MWClimateAirCondSysSwitch",
            "MWClimateAirVentSwitchDriL",
            "MWClimateAirVentSwitchDriR",
            "MWClimateAirVentSwitchPasL",
            "MWClimateAirVentSwitchPasR",
            "MWClimateCockpitCleanMode",
            "MWClimateFastDefrostMode",
            "MWClimateFragranceCh1IdLeftTime",
            "MWClimateFragranceCh1IdSts",
            "MWClimateFragranceCh2IdLeftTime",
            "MWClimateFragranceCh2IdSts",
            "MWClimateFragranceCh3IdLeftTime",
            "MWClimateFragranceCh3IdSts",
            "MWClimateOutdoorCurrentTemp",
            "MWClimateTempZoneFL",
            "MWClimateTempZoneFR",
            "MWClimateTempZoneSec",
            "MWClimateWindSpeedAll",
            "MWComOutsideSpeechEnableSts",
            "MWComRaceModeAvaiSts",
            "MWComRaceModeFailedKeys",
            "MWComRaceModeKeepActiveFailedKeys",
            "MWComRaceModeKeepActiveSts",
            "MWComRaceModeSysSts",
            "MWComTorqueModeDynamicAvaiSts",
            "MWComTowModeActiveSts",
            "MWDoorCentralLockSysInfo",
            "MWDoorCentralLockUnlock",
            "MWDoorFLSts",
            "MWDoorFRSts",
            "MWDoorOpenCloseStsFL",
            "MWDoorOpenCloseStsFR",
            "MWDoorOpenCloseStsRL",
            "MWDoorOpenCloseStsRR",
            "MWDoorRLSts",
            "MWDoorRRSts",
            "MWDoorTailGateSts",
            "MWFotaStatusInfo",
            "MWHALScreenICSts",
            "MWHVBatteryHeatInfo",
            "MWHVBatterySOH",
            "MWHVBatteryTempInfo",
            "MWHVChargeTargetSoc",
            "MWHVChargingGunConnectSts",
            "MWHVChargingState",
            "MWHVChargingSts",
            "MWHVChargingSwitch",
            "MWHVDischargePower",
            "MWHVDischargingSts",
            "MWHVDischargingTimeInfo",
            "MWHVEnergyConsumptionData",
            "MWHVEnergyConsumptionInfo",
            "MWHVEnergyRecoverySwitch",
            "MWHVFrontMotorTemp",
            "MWHVHasValidCharging",
            "MWHVRearMotorTemp",
            "MWHVSOCCalculateDTESoc",
            "MWHVSOCDisplaySoc",
            "MWHVSOCRealSoc",
            "MWHVValidChargingCount",
            "MWHVValidChargingInfo",
            "MWLightExterior",
            "MWLightFogStsR",
            "MWLightLowBeamSts",
            "MWPedalBrakeSts",
            "MWRearViewAllHeat",
            "MWRearViewLeftFault",
            "MWRearViewRightFault",
            "MWSeatAllOccupiedExtSts",
            "MWSeatFLHeatLevel",
            "MWSeatFLOccupiedSts",
            "MWSeatFLVentLevel",
            "MWSeatFRBackAngle",
            "MWSeatFRLtdlPos",
            "MWSeatFROccupiedExtSts",
            "MWSeatFROccupiedSts",
            "MWSeatFRVertlPos",
            "MWSeatHeatSourceIdAll",
            "MWSeatRLOccupiedSts",
            "MWSeatRMOccupiedSts",
            "MWSeatRROccupiedSts",
            "MWSteerWheelHeatSourceId",
            "MWTyreFLFault",
            "MWTyreFLTemp",
            "MWTyreFLTirePressure",
            "MWTyreFRFault",
            "MWTyreFRTemp",
            "MWTyreFRTirePressure",
            "MWTyreRLFault",
            "MWTyreRLTemp",
            "MWTyreRLTirePressure",
            "MWTyreRRFault",
            "MWTyreRRTemp",
            "MWTyreRRTirePressure",
            "MWVelKeyAutoLockOnLeave",
            "MWVelKeyAutoOpenOnUnlock",
            "MWVelKeyAutoUnlockOnApproach",
            "MWVelKeyWirelessKeyConnectSts",
            "MWWindowShieldRHeat",
            "MWWiperFrontWpSwitchSts",
            "OSDOptionActiveFuncType",
            "OSDOptionDialogShowHideState",
            "sRealRemainMileage",
            "whole_car_focus_holder_list"
    };
}
