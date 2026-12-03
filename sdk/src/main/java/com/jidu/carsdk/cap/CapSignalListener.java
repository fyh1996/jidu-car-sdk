package com.jidu.carsdk.cap;

/** 某个信号变化时的回调。回调在主线程。 */
public interface CapSignalListener {
    void onSignal(String signal, String value, CapResponse response);
}
