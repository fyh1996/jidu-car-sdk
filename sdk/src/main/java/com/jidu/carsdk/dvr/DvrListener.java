package com.jidu.carsdk.dvr;

import com.jidu.carsdk.cap.CapResponse;

/** 行车记录仪 CAP 事件；未关心的事件可忽略（均为 default 空实现）。 */
public interface DvrListener {

    /** 相册服务 {@link DvrSignals#USB_STATE_ALBUM}。 */
    default void onAlbumUsbStateChange(int state, CapResponse response) {
    }

    /** 车机设置 {@link DvrSignals#USB_DEVICE_STATE}。 */
    default void onUsbDeviceStateChange(String payload, CapResponse response) {
    }

    default void onEnableStateChange(String payload, CapResponse response) {
    }

    default void onServiceAvailableChange(String payload, CapResponse response) {
    }

    default void onCameraStateChange(String payload, CapResponse response) {
    }

    default void onRecordingState(String eventId, CapResponse response) {
    }

    default void onEventProcessState(String eventId, CapResponse response) {
    }
}