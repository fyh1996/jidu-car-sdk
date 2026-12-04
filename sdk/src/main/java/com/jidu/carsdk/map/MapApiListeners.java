package com.jidu.carsdk.map;

import android.os.Parcel;

/**
 * MapAPIService 全部回调监听器的 Binder 实现与 DESCRIPTOR 常量。
 *
 * <p>共 29 个监听器接口（IIMSGuideInfoListener 用 {@link CameraBinder}）。
 * 每个实现只解出能确认形状的字段，其余不读——不读不会造成 Parcel 错位，
 * 代价是那些字段被丢弃。哪些字段被解码、哪些被丢弃，都写在各自的类注释里。
 *
 * <p>所有回调都在主线程。
 */
public final class MapApiListeners {
    private MapApiListeners() {
    }

    // ------------------------------------------------------------ DESCRIPTOR

    public static final String NOA_MSG = "com.jidu.map.mapapi.anp.IIMSNoaMsgListener";
    public static final String COMMAND = "com.jidu.map.mapapi.common.IIMSCommandListener";
    public static final String ETA_FOR_BATTERY = "com.jidu.map.mapapi.guidance.IIMSEtaForBatteryListener";
    public static final String GUIDE_INFO_EX = "com.jidu.map.mapapi.guidance.IIMSGuideInfoListenerEx";
    public static final String JD_FUSION_GNSS = "com.jidu.map.mapapi.location.IIMSJdFusionGNSSListener";
    public static final String SCENE_INFO_CHANGED = "com.jidu.map.mapapi.location.IIMSSceneInfoChangedListener";
    public static final String FAVORITE = "com.jidu.map.mapapi.map.IIMSFavoriteListener";
    public static final String MAP_LOG = "com.jidu.map.mapapi.map.IIMSMapLogListener";
    public static final String MAP_VIEW = "com.jidu.map.mapapi.map.IIMSMapViewListener";
    public static final String VM_DATA = "com.jidu.map.mapapi.map.IIMSVMDataListener";
    public static final String ROUTE_PLAN_RESULT = "com.jidu.map.mapapi.route.IIMSRoutePlanResultListener";
    public static final String SHOW = "com.jidu.map.mapapi.show.IIMSShowListener";
    public static final String ENGINE_INIT = "com.jidu.map.mapservice.api.engine.IIMSEngineInitListener";
    public static final String ANP_INFO = "com.jidu.map.mapservice.api.guidance.IIMSAnpInfoListener";
    public static final String ASSISTANT_DRIVE_ROAD_INFO =
            "com.jidu.map.mapservice.api.guidance.IIMSAssistantDriveRoadInfoListener";
    public static final String CRUISE_INFO = "com.jidu.map.mapservice.api.guidance.IIMSCruiseInfoListener";
    public static final String GS_NUMBER = "com.jidu.map.mapservice.api.guidance.IIMSGSNumberListener";
    public static final String TRIP_SUMMARY = "com.jidu.map.mapservice.api.guidance.IIMSGetTripSummaryInfoListener";
    public static final String GUIDE_OPERATION = "com.jidu.map.mapservice.api.guidance.IIMSGuideOperationListener";
    public static final String HD_TO_SD_CONVERT = "com.jidu.map.mapservice.api.guidance.IIMSHdToSdConvertListener";
    public static final String LINK_INFO = "com.jidu.map.mapservice.api.guidance.IIMSLinkInfoListener";
    public static final String RC_PREDICTION = "com.jidu.map.mapservice.api.guidance.IIMSRCPredictionListener";
    public static final String DISTRICT_UPDATE = "com.jidu.map.mapservice.api.location.IIMSDistrictUpdateListener";
    public static final String LOCATION = "com.jidu.map.mapservice.api.location.IIMSLocationListener";
    public static final String TCAM_LOCATION = "com.jidu.map.mapservice.api.location.IIMSTcamLocationListener";
    public static final String MAP_MATCHING = "com.jidu.map.mapservice.api.mm.IIMSMapMatchingListener";
    public static final String DISTRICT = "com.jidu.map.mapservice.api.search.IIMSDistrictListener";
    public static final String SEARCH_RESULT = "com.jidu.map.mapservice.api.search.IIMSSearchResultListener";

    // ------------------------------------------------------------ 通用

    /**
     * 只按事务号应答、不解码任何字段的监听器。
     *
     * <p>用于载荷是地图 APK 私有结构、且没有解码价值的回调：
     * NoaMsg、GuideInfoEx、JdFusionGnss、AssistantDriveRoadInfo、District、
     * DistrictUpdate、MapMatching、TcamLocation。
     */
    public static final class Raw extends MapApiListenerBinder {
        public interface Callback {
            /** @param code 事务号；具体含义见对应接口 */
            void onTransaction(int code);
        }

        private final Callback callback;

        public Raw(String descriptor, int maxCode, Callback callback) {
            super(descriptor, maxCode);
            if (callback == null) {
                throw new IllegalArgumentException("callback");
            }
            this.callback = callback;
        }

        @Override
        protected void handle(final int code, Parcel data) {
            post(new Runnable() {
                @Override
                public void run() {
                    callback.onTransaction(code);
                }
            });
        }
    }

    // ------------------------------------------------------------ 引擎

    /** IIMSEngineInitListener，6 个事务。 */
    public static final class EngineInit extends MapApiListenerBinder {
        public static final int ON_ENGINE_INIT_START = 1;
        public static final int ON_ENGINE_LOW_VERSION_DATA_REMOVE = 2;
        public static final int ON_ENGINE_INIT_COMPLETED = 3;
        public static final int ON_ENGINE_INIT_ALL_COMPLETED = 4;
        public static final int ON_ENGINE_INIT_FAILED = 5;
        public static final int ON_SO_LOADED = 6;

        public interface Callback {
            default void onEngineInitStart() {
            }

            default void onEngineLowVersionDataRemove(boolean removed) {
            }

            default void onEngineInitCompleted() {
            }

            default void onEngineInitAllCompleted() {
            }

            default void onEngineInitFailed(MapServiceError error) {
            }

            default void onSoLoaded() {
            }

            /** 未识别的事务号。 */
            default void onOther(int code) {
            }
        }

        private final Callback callback;

        public EngineInit(Callback callback) {
            super(ENGINE_INIT, 6);
            if (callback == null) {
                throw new IllegalArgumentException("callback");
            }
            this.callback = callback;
        }

        @Override
        protected void handle(int code, final Parcel data) {
            switch (code) {
                case ON_ENGINE_INIT_START:
                    post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onEngineInitStart();
                        }
                    });
                    break;
                case ON_ENGINE_LOW_VERSION_DATA_REMOVE:
                    final boolean removed = data.readInt() != 0;
                    post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onEngineLowVersionDataRemove(removed);
                        }
                    });
                    break;
                case ON_ENGINE_INIT_COMPLETED:
                    post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onEngineInitCompleted();
                        }
                    });
                    break;
                case ON_ENGINE_INIT_ALL_COMPLETED:
                    post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onEngineInitAllCompleted();
                        }
                    });
                    break;
                case ON_ENGINE_INIT_FAILED:
                    final MapServiceError error = MapApiParcel.readNullableError(data);
                    post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onEngineInitFailed(error);
                        }
                    });
                    break;
                case ON_SO_LOADED:
                    post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onSoLoaded();
                        }
                    });
                    break;
                default:
                    final int other = code;
                    post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onOther(other);
                        }
                    });
                    break;
            }
        }
    }

    // ------------------------------------------------------------ 定位

    /** IIMSLocationListener，1 个事务。完整解码 MSMapAutoLocation。 */
    public static final class Location extends MapApiListenerBinder {
        public interface Callback {
            void onLocationChange(MapAutoLocation location);
        }

        private final Callback callback;

        public Location(Callback callback) {
            super(LOCATION, 1);
            if (callback == null) {
                throw new IllegalArgumentException("callback");
            }
            this.callback = callback;
        }

        @Override
        protected void handle(int code, Parcel data) {
            if (code != 1) {
                return;
            }
            final MapAutoLocation location = MapApiParcel.readPresent(data)
                    ? MapAutoLocation.readBody(data) : null;
            post(new Runnable() {
                @Override
                public void run() {
                    callback.onLocationChange(location);
                }
            });
        }
    }

    // ------------------------------------------------------------ 巡航

    /**
     * IIMSCruiseInfoListener，3 个事务。
     *
     * <p>事务 1 / 2 解出 status 和 {@link IntervalCamera}（区间测速）；
     * 事务 3 的 MSLaneInfo 未解码。
     */
    public static final class CruiseInfo extends MapApiListenerBinder {
        public static final int ON_CAMERA_INFO_UPDATED = 1;
        public static final int ON_SAFETY_INFO_UPDATED = 2;
        public static final int ON_LANE_INFO_UPDATED = 3;

        public interface Callback {
            default void onCameraInfoUpdated(int status, IntervalCamera camera) {
            }

            default void onSafetyInfoUpdated(int status, IntervalCamera camera) {
            }

            /** 车道信息未解码，只给事务号。 */
            default void onLaneInfoUpdated() {
            }
        }

        private final Callback callback;

        public CruiseInfo(Callback callback) {
            super(CRUISE_INFO, 3);
            if (callback == null) {
                throw new IllegalArgumentException("callback");
            }
            this.callback = callback;
        }

        @Override
        protected void handle(int code, Parcel data) {
            if (code == ON_LANE_INFO_UPDATED) {
                post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onLaneInfoUpdated();
                    }
                });
                return;
            }
            final int status = data.readInt();
            final IntervalCamera camera = CameraParcel.readNullableIntervalCamera(data);
            final boolean safety = code == ON_SAFETY_INFO_UPDATED;
            post(new Runnable() {
                @Override
                public void run() {
                    if (safety) {
                        callback.onSafetyInfoUpdated(status, camera);
                    } else {
                        callback.onCameraInfoUpdated(status, camera);
                    }
                }
            });
        }
    }

    // ------------------------------------------------------------ 导航操作

    /**
     * IIMSGuideOperationListener，8 个事务。
     *
     * <p>事务 3 的 MSRoutePoint 未解码，只给 routeType。
     */
    public static final class GuideOperation extends MapApiListenerBinder {
        public static final int ON_CRUISE_START = 1;
        public static final int ON_CRUISE_STOP = 2;
        public static final int ON_GUIDANCE_START = 3;
        public static final int ON_GUIDANCE_STOP = 4;
        public static final int ON_SIMULATION_START = 5;
        public static final int ON_SIMULATION_RESUME = 6;
        public static final int ON_SIMULATION_PAUSE = 7;
        public static final int ON_SIMULATION_STOP = 8;

        public interface Callback {
            default void onCruiseStart() {
            }

            default void onCruiseStop() {
            }

            default void onGuidanceStart(int routeType) {
            }

            default void onGuidanceStop() {
            }

            default void onSimulationStart(int routeType) {
            }

            default void onSimulationResume() {
            }

            default void onSimulationPause() {
            }

            default void onSimulationStop() {
            }
        }

        private final Callback callback;

        public GuideOperation(Callback callback) {
            super(GUIDE_OPERATION, 8);
            if (callback == null) {
                throw new IllegalArgumentException("callback");
            }
            this.callback = callback;
        }

        @Override
        protected void handle(int code, Parcel data) {
            final int routeType = (code == ON_GUIDANCE_START || code == ON_SIMULATION_START)
                    ? data.readInt() : 0;
            post(new Runnable() {
                @Override
                public void run() {
                    switch (code) {
                        case ON_CRUISE_START:
                            callback.onCruiseStart();
                            break;
                        case ON_CRUISE_STOP:
                            callback.onCruiseStop();
                            break;
                        case ON_GUIDANCE_START:
                            callback.onGuidanceStart(routeType);
                            break;
                        case ON_GUIDANCE_STOP:
                            callback.onGuidanceStop();
                            break;
                        case ON_SIMULATION_START:
                            callback.onSimulationStart(routeType);
                            break;
                        case ON_SIMULATION_RESUME:
                            callback.onSimulationResume();
                            break;
                        case ON_SIMULATION_PAUSE:
                            callback.onSimulationPause();
                            break;
                        default:
                            callback.onSimulationStop();
                            break;
                    }
                }
            });
        }
    }

    // ------------------------------------------------------------ 路线规划

    /**
     * IIMSRoutePlanResultListener，7 个事务。
     *
     * <p>事务 1 的 {@code List<MSRouteTabInfo>} 未解码，只给两个 int 和「是否有错误」。
     * 事务 2 / 4 / 5 的 MSBaseError 完整解码。
     */
    public static final class RoutePlanResult extends MapApiListenerBinder {
        public static final int ON_GENERATE_STATUS_UPDATED = 1;
        public static final int ON_GUIDANCE_LINK_ID_UPDATED = 2;
        public static final int ON_GUIDANCE_LOAD_COMPLETE = 3;
        public static final int ON_GUIDANCE_LOAD_FAILED = 4;
        public static final int ON_ANP_GENERATE_GUIDE_LINK_ID_HD_UPDATE = 5;
        public static final int ON_GENERATE_NE_ROUTE_PLAN_UPDATE = 6;
        public static final int ON_SELECTED_INDEX = 7;

        public interface Callback {
            default void onGenerateStatusUpdated(int status, int routeCount) {
            }

            default void onGuidanceLinkIdUpdated(MapServiceError error) {
            }

            default void onGuidanceLoadComplete() {
            }

            default void onGuidanceLoadFailed(MapServiceError error) {
            }

            default void onAnpGenerateGuideLinkIdHdUpdate(MapServiceError error) {
            }

            default void onGenerateNeRoutePlanUpdate() {
            }

            default void onSelectedIndex(int index) {
            }
        }

        private final Callback callback;

        public RoutePlanResult(Callback callback) {
            super(ROUTE_PLAN_RESULT, 7);
            if (callback == null) {
                throw new IllegalArgumentException("callback");
            }
            this.callback = callback;
        }

        @Override
        protected void handle(int code, Parcel data) {
            final int first;
            final int second;
            final MapServiceError error;
            switch (code) {
                case ON_GENERATE_STATUS_UPDATED:
                    first = data.readInt();
                    second = data.readInt();
                    error = null;
                    break;
                case ON_SELECTED_INDEX:
                    first = data.readInt();
                    second = 0;
                    error = null;
                    break;
                case ON_GUIDANCE_LINK_ID_UPDATED:
                case ON_GUIDANCE_LOAD_FAILED:
                case ON_ANP_GENERATE_GUIDE_LINK_ID_HD_UPDATE:
                    first = 0;
                    second = 0;
                    error = MapApiParcel.readNullableError(data);
                    break;
                default:
                    first = 0;
                    second = 0;
                    error = null;
                    break;
            }
            post(new Runnable() {
                @Override
                public void run() {
                    switch (code) {
                        case ON_GENERATE_STATUS_UPDATED:
                            callback.onGenerateStatusUpdated(first, second);
                            break;
                        case ON_GUIDANCE_LINK_ID_UPDATED:
                            callback.onGuidanceLinkIdUpdated(error);
                            break;
                        case ON_GUIDANCE_LOAD_COMPLETE:
                            callback.onGuidanceLoadComplete();
                            break;
                        case ON_GUIDANCE_LOAD_FAILED:
                            callback.onGuidanceLoadFailed(error);
                            break;
                        case ON_ANP_GENERATE_GUIDE_LINK_ID_HD_UPDATE:
                            callback.onAnpGenerateGuideLinkIdHdUpdate(error);
                            break;
                        case ON_GENERATE_NE_ROUTE_PLAN_UPDATE:
                            callback.onGenerateNeRoutePlanUpdate();
                            break;
                        default:
                            callback.onSelectedIndex(first);
                            break;
                    }
                }
            });
        }
    }

    // ------------------------------------------------------------ 行程

    /** IIMSGetTripSummaryInfoListener，1 个事务。error 与行程总结都解码。 */
    public static final class TripSummary extends MapApiListenerBinder {
        public interface Callback {
            void onGetTripSummaryInfo(MapServiceError error, TripSummaryInfo summary);
        }

        private final Callback callback;

        public TripSummary(Callback callback) {
            super(TRIP_SUMMARY, 1);
            if (callback == null) {
                throw new IllegalArgumentException("callback");
            }
            this.callback = callback;
        }

        @Override
        protected void handle(int code, Parcel data) {
            final MapServiceError error = MapApiParcel.readNullableError(data);
            final TripSummaryInfo summary = MapApiParcel.readPresent(data)
                    ? TripSummaryInfo.readBody(data) : null;
            post(new Runnable() {
                @Override
                public void run() {
                    callback.onGetTripSummaryInfo(error, summary);
                }
            });
        }
    }

    /** IIMSHdToSdConvertListener，1 个事务。只解 error，转换结果未解码。 */
    public static final class HdToSdConvert extends MapApiListenerBinder {
        public interface Callback {
            void onConvertInfoUpdate(MapServiceError error);
        }

        private final Callback callback;

        public HdToSdConvert(Callback callback) {
            super(HD_TO_SD_CONVERT, 1);
            if (callback == null) {
                throw new IllegalArgumentException("callback");
            }
            this.callback = callback;
        }

        @Override
        protected void handle(int code, Parcel data) {
            final MapServiceError error = MapApiParcel.readNullableError(data);
            post(new Runnable() {
                @Override
                public void run() {
                    callback.onConvertInfoUpdate(error);
                }
            });
        }
    }

    /** IIMSLinkInfoListener，1 个事务。载荷是 String。 */
    public static final class LinkInfo extends MapApiListenerBinder {
        public interface Callback {
            void onRouteLinkInfoUpdated(String info);
        }

        private final Callback callback;

        public LinkInfo(Callback callback) {
            super(LINK_INFO, 1);
            if (callback == null) {
                throw new IllegalArgumentException("callback");
            }
            this.callback = callback;
        }

        @Override
        protected void handle(int code, Parcel data) {
            final String info = data.readString();
            post(new Runnable() {
                @Override
                public void run() {
                    callback.onRouteLinkInfoUpdated(info);
                }
            });
        }
    }

    /** IIMSGSNumberListener，1 个事务。只解 gsNumber，MSDataNumberInfo 未解码。 */
    public static final class GsNumber extends MapApiListenerBinder {
        public interface Callback {
            void onGsNumber(String gsNumber);
        }

        private final Callback callback;

        public GsNumber(Callback callback) {
            super(GS_NUMBER, 1);
            if (callback == null) {
                throw new IllegalArgumentException("callback");
            }
            this.callback = callback;
        }

        @Override
        protected void handle(int code, Parcel data) {
            final String number = data.readString();
            post(new Runnable() {
                @Override
                public void run() {
                    callback.onGsNumber(number);
                }
            });
        }
    }

    /** IIMSRCPredictionListener，1 个事务。只解 boolean，预测信息未解码。 */
    public static final class RcPrediction extends MapApiListenerBinder {
        public interface Callback {
            void onRcPredictionUpdate(boolean valid);
        }

        private final Callback callback;

        public RcPrediction(Callback callback) {
            super(RC_PREDICTION, 1);
            if (callback == null) {
                throw new IllegalArgumentException("callback");
            }
            this.callback = callback;
        }

        @Override
        protected void handle(int code, Parcel data) {
            final boolean valid = data.readInt() != 0;
            post(new Runnable() {
                @Override
                public void run() {
                    callback.onRcPredictionUpdate(valid);
                }
            });
        }
    }

    // ------------------------------------------------------------ 地图视图

    /** IIMSMapViewListener，1 个事务。三个 int。 */
    public static final class MapView extends MapApiListenerBinder {
        public interface Callback {
            void onMapViewStateChange(int state, int second, int third);
        }

        private final Callback callback;

        public MapView(Callback callback) {
            super(MAP_VIEW, 1);
            if (callback == null) {
                throw new IllegalArgumentException("callback");
            }
            this.callback = callback;
        }

        @Override
        protected void handle(int code, Parcel data) {
            final int first = data.readInt();
            final int second = data.readInt();
            final int third = data.readInt();
            post(new Runnable() {
                @Override
                public void run() {
                    callback.onMapViewStateChange(first, second, third);
                }
            });
        }
    }

    /** IIMSMapLogListener，1 个事务。 */
    public static final class MapLog extends MapApiListenerBinder {
        public interface Callback {
            void onMapLogChange(boolean enabled, int level);
        }

        private final Callback callback;

        public MapLog(Callback callback) {
            super(MAP_LOG, 1);
            if (callback == null) {
                throw new IllegalArgumentException("callback");
            }
            this.callback = callback;
        }

        @Override
        protected void handle(int code, Parcel data) {
            final boolean enabled = data.readInt() != 0;
            final int level = data.readInt();
            post(new Runnable() {
                @Override
                public void run() {
                    callback.onMapLogChange(enabled, level);
                }
            });
        }
    }

    /** IIMSFavoriteListener，1 个事务。MSMapFavorite 未解码。 */
    public static final class Favorite extends MapApiListenerBinder {
        public interface Callback {
            void onFavoriteChange(int changeType, int index);
        }

        private final Callback callback;

        public Favorite(Callback callback) {
            super(FAVORITE, 1);
            if (callback == null) {
                throw new IllegalArgumentException("callback");
            }
            this.callback = callback;
        }

        @Override
        protected void handle(int code, Parcel data) {
            final int changeType = data.readInt();
            final int index = data.readInt();
            post(new Runnable() {
                @Override
                public void run() {
                    callback.onFavoriteChange(changeType, index);
                }
            });
        }
    }

    /** IIMSVMDataListener，1 个事务。载荷是 byte[]。 */
    public static final class VmData extends MapApiListenerBinder {
        public interface Callback {
            void onVmDataChange(byte[] data);
        }

        private final Callback callback;

        public VmData(Callback callback) {
            super(VM_DATA, 1);
            if (callback == null) {
                throw new IllegalArgumentException("callback");
            }
            this.callback = callback;
        }

        @Override
        protected void handle(int code, Parcel data) {
            final byte[] payload = data.createByteArray();
            post(new Runnable() {
                @Override
                public void run() {
                    callback.onVmDataChange(payload);
                }
            });
        }
    }

    /** IIMSShowListener，1 个事务。 */
    public static final class Show extends MapApiListenerBinder {
        public interface Callback {
            void onShowModeErrorMsg(int code, String message);
        }

        private final Callback callback;

        public Show(Callback callback) {
            super(SHOW, 1);
            if (callback == null) {
                throw new IllegalArgumentException("callback");
            }
            this.callback = callback;
        }

        @Override
        protected void handle(int code, Parcel data) {
            final int errorCode = data.readInt();
            final String message = data.readString();
            post(new Runnable() {
                @Override
                public void run() {
                    callback.onShowModeErrorMsg(errorCode, message);
                }
            });
        }
    }

    // ------------------------------------------------------------ 场景 / ANP

    /** IIMSSceneInfoChangedListener，1 个事务。三个 int。 */
    public static final class SceneInfoChanged extends MapApiListenerBinder {
        public interface Callback {
            void onSceneInfoStateChanged(int first, int second, int third);
        }

        private final Callback callback;

        public SceneInfoChanged(Callback callback) {
            super(SCENE_INFO_CHANGED, 1);
            if (callback == null) {
                throw new IllegalArgumentException("callback");
            }
            this.callback = callback;
        }

        @Override
        protected void handle(int code, Parcel data) {
            final int first = data.readInt();
            final int second = data.readInt();
            final int third = data.readInt();
            post(new Runnable() {
                @Override
                public void run() {
                    callback.onSceneInfoStateChanged(first, second, third);
                }
            });
        }
    }

    /**
     * IIMSAnpInfoListener，3 个事务。
     *
     * <p>事务 1 解 String；事务 2 / 3 解 byte[]，后面的 SharedMemoryEx 未解码。
     */
    public static final class AnpInfo extends MapApiListenerBinder {
        public static final int ON_UPDATE_SD_TO_HD_DATA = 1;
        public static final int ON_UPDATE_SD_TO_HD_DATA_2 = 2;
        public static final int ON_UPDATE_NOA_MESSAGE_DATA = 3;

        public interface Callback {
            default void onUpdateSdToHdData(String data) {
            }

            default void onUpdateSdToHdData(byte[] data) {
            }

            default void onUpdateNoaMessageData(byte[] data) {
            }
        }

        private final Callback callback;

        public AnpInfo(Callback callback) {
            super(ANP_INFO, 3);
            if (callback == null) {
                throw new IllegalArgumentException("callback");
            }
            this.callback = callback;
        }

        @Override
        protected void handle(int code, Parcel data) {
            if (code == ON_UPDATE_SD_TO_HD_DATA) {
                final String text = data.readString();
                post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onUpdateSdToHdData(text);
                    }
                });
                return;
            }
            final byte[] payload = data.createByteArray();
            final boolean noa = code == ON_UPDATE_NOA_MESSAGE_DATA;
            post(new Runnable() {
                @Override
                public void run() {
                    if (noa) {
                        callback.onUpdateNoaMessageData(payload);
                    } else {
                        callback.onUpdateSdToHdData(payload);
                    }
                }
            });
        }
    }

    /**
     * IIMSEtaForBatteryListener，3 个事务。
     *
     * <p>MSRouteEtaPoint 未解码，只有事务 3 是无参的。
     */
    public static final class EtaForBattery extends MapApiListenerBinder {
        public static final int ON_DEST_ETA_INFO_UPDATE = 1;
        public static final int ON_WAY_POINT_ETA_INFO_UPDATE = 2;
        public static final int ON_WAY_POINT_ETA_FINISH = 3;

        public interface Callback {
            default void onDestEtaInfoUpdate() {
            }

            default void onWayPointEtaInfoUpdate() {
            }

            default void onWayPointEtaFinish() {
            }
        }

        private final Callback callback;

        public EtaForBattery(Callback callback) {
            super(ETA_FOR_BATTERY, 3);
            if (callback == null) {
                throw new IllegalArgumentException("callback");
            }
            this.callback = callback;
        }

        @Override
        protected void handle(final int code, Parcel data) {
            post(new Runnable() {
                @Override
                public void run() {
                    if (code == ON_DEST_ETA_INFO_UPDATE) {
                        callback.onDestEtaInfoUpdate();
                    } else if (code == ON_WAY_POINT_ETA_INFO_UPDATE) {
                        callback.onWayPointEtaInfoUpdate();
                    } else {
                        callback.onWayPointEtaFinish();
                    }
                }
            });
        }
    }

    // ------------------------------------------------------------ 命令

    /** IIMSCommandListener，1 个事务。完整解码 MSResult。 */
    public static final class Command extends MapApiListenerBinder {
        public interface Callback {
            void onCommandResult(MapApiResult result);
        }

        private final Callback callback;

        public Command(Callback callback) {
            super(COMMAND, 1);
            if (callback == null) {
                throw new IllegalArgumentException("callback");
            }
            this.callback = callback;
        }

        @Override
        protected void handle(int code, Parcel data) {
            final MapApiResult result = MapApiResult.readNullable(data);
            post(new Runnable() {
                @Override
                public void run() {
                    callback.onCommandResult(result);
                }
            });
        }
    }

    // ------------------------------------------------------------ 搜索

    /**
     * IIMSSearchResultListener，6 个事务。
     *
     * <p>每个事务形状都是 {@code (MSBaseError, int requestId, XxxSearchResult)}。
     * 这里解出 error 和 requestId，结果结构未解码——想拿 POI 列表需要自己按
     * {@code MSAreaSearchResult} 等类的 writeToParcel 解析。
     */
    public static final class SearchResult extends MapApiListenerBinder {
        public static final int ON_NEARBY_SEARCH_RESULT = 1;
        public static final int ON_AREA_SEARCH_RESULT = 2;
        public static final int ON_SUGGESTION_SEARCH_RESULT = 3;
        public static final int ON_POI_DETAIL_SEARCH_RESULT = 4;
        public static final int ON_SEARCH_ALONG_ROUTE_RESULT = 5;
        public static final int ON_REVERSE_GEOCODING_RESULT = 6;

        public interface Callback {
            /**
             * @param kind    上面六个常量之一
             * @param error   可能为 null
             * @param requestId {@code asyncSearch*} 返回的请求号
             */
            void onSearchResult(int kind, MapServiceError error, int requestId);
        }

        private final Callback callback;

        public SearchResult(Callback callback) {
            super(SEARCH_RESULT, 6);
            if (callback == null) {
                throw new IllegalArgumentException("callback");
            }
            this.callback = callback;
        }

        @Override
        protected void handle(final int code, Parcel data) {
            final MapServiceError error = MapApiParcel.readNullableError(data);
            final int requestId = data.readInt();
            post(new Runnable() {
                @Override
                public void run() {
                    callback.onSearchResult(code, error, requestId);
                }
            });
        }
    }
}
