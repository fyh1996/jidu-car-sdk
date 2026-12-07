package com.jidu.carsdk.dvr;

/**
 * 行车记录仪录像在磁盘上的根路径与目录名（来自 {@code com.jidu.album.service} 存储模块）。
 * 只读扫描时先判断目录是否存在；U 盘未插入时 {@link #USB_MOUNT} 通常不可访问。
 */
public final class DvrStorage {
    public static final String VOLUME_LABEL = "ROBOCAM";
    public static final String USB_MOUNT = "/mnt/media_rw/ROBOCAM";
    public static final String UFS_EMERGENCY = "/mnt/vendor/la_urgentmedia";

    public static final String EN_DVR = "DrivingRecords";
    public static final String ZH_DVR = "行车记录";
    public static final String EN_LOOP = "LoopVideo";
    public static final String ZH_LOOP = "循环视频";
    public static final String EN_ACCIDENT = "AccidentVideo";
    public static final String ZH_ACCIDENT = "事故视频";

    private DvrStorage() {
    }

    /** U 盘循环录像目录（中英各一条，存在则用）。 */
    public static String[] usbLoopDirs() {
        return new String[] {
                USB_MOUNT + "/" + EN_DVR + "/" + EN_LOOP,
                USB_MOUNT + "/" + ZH_DVR + "/" + ZH_LOOP,
        };
    }

    /** U 盘事故/紧急录像目录。 */
    public static String[] usbAccidentDirs() {
        return new String[] {
                USB_MOUNT + "/" + EN_DVR + "/" + EN_ACCIDENT,
                USB_MOUNT + "/" + ZH_DVR + "/" + ZH_ACCIDENT,
        };
    }

    /** 车机 UFS 紧急缓存（部分 .ts 经相册服务加密，未必能直接播放）。 */
    public static String[] ufsEmergencyDirs() {
        return new String[] {
                UFS_EMERGENCY + "/" + EN_DVR + "/" + EN_LOOP,
                UFS_EMERGENCY + "/" + ZH_DVR + "/" + ZH_LOOP,
                UFS_EMERGENCY + "/" + EN_DVR + "/" + EN_ACCIDENT,
                UFS_EMERGENCY + "/" + ZH_DVR + "/" + ZH_ACCIDENT,
                UFS_EMERGENCY,
        };
    }
}