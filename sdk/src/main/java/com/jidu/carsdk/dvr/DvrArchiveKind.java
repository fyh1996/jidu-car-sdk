package com.jidu.carsdk.dvr;

/** 存档类型：循环片段、事故/紧急片段，或二者都扫。 */
public enum DvrArchiveKind {
    LOOP,
    ACCIDENT,
    /** {@link #LOOP} 与 {@link #ACCIDENT}。 */
    ALL
}