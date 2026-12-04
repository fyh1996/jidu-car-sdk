package com.jidu.carsdk.map;

/**
 * mapOperationalHandle（事务 31）的 business 取值。
 *
 * handleParams 是 VoiceActionParams 的 JSON，形如 {"business":"...","params":{...}}。
 * 服务端 ExportNonAtomicHelper.businessDispatch 按 business 字符串分发，
 * 未知取值返回 ExportBaseError，code 为 -1，msg 是 "businessType not found"。
 */
public final class OperationalBusiness {
    /** 发送到车。 */
    public static final String SEND_TO_CAR = "type_business_send_to_car";
    /** 开始导航。 */
    public static final String START_NAVI = "type_business_start_navi";
    /** 自动通勤导航。 */
    public static final String AUTO_NAVI_COMMUTE = "type_business_auto_navi_commute";
    /** 自动通勤播报结束。 */
    public static final String AUTO_NAVI_COMMUTE_TTS_FINISH = "type_business_auto_navi_commute_tts_finish";
    /** 显示 toast。params 里带 toast 文案。 */
    public static final String SHOW_TOAST = "type_business_show_toast";
    /** 处理动作结果。 */
    public static final String ACTION_RESULT = "type_business_action_result";
    /** 客户端就绪通知。 */
    public static final String CLIENT_READY = "type_business_client_ready";
    /** 清空地图。 */
    public static final String SHOW_CLEAR_MAP = "type_business_show_clear_map";
    /** 显示 POI 标记。 */
    public static final String SHOW_POI_MARKER = "type_business_show_poi_marker";

    private OperationalBusiness() {
    }
}
