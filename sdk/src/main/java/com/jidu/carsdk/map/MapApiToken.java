package com.jidu.carsdk.map;

import android.os.Parcel;

/**
 * mapservice 的 MSToken，MapAPIService 里绝大多数方法的首个参数。
 *
 * <p>写入形状来自 {@code MSToken.writeToParcel}：
 *
 * <pre>
 * long time, int mapId,
 * [版本 >= 1.1.18 时] int currentCode, int commandCode, String commandString
 * </pre>
 *
 * <p><b>后半段是否读取由服务端决定。</b>服务端 {@code MSToken(Parcel)} 用
 * {@code VersionCmp.supportCurrentVersion("1.1.17-2023.8.30")} 判断，而
 * {@code VersionCmp} 是按 {@code Binder.getCallingPid()} 去 {@code vdMap} 查调用方版本：
 *
 * <ul>
 *   <li>调用方没登记过版本 → 回退到 {@code VersionNote.currentVersion}（本 APK 为
 *       {@link #CURRENT_VERSION}），大于 1.1.18，<b>读全部 5 个字段</b>；</li>
 *   <li>调用方用 {@code IMSMapAPIProxy.saveVersion} 登记了更老的版本 → 只读前 2 个字段，
 *       多写的 3 个字段会留给下一个读操作，造成 Parcel 错位。</li>
 * </ul>
 *
 * <p>所以 SDK 一律写完整的 5 个字段，并且应当先调用
 * {@link MapApiClient#saveVersion(String, String)} 把自己的版本登记成
 * {@link #CURRENT_VERSION}，让两端形状确定。
 *
 * <p>已核对的实现里，Token 只用于日志和 {@code Ex} 包装，<b>没有调用方校验</b>，
 * 传 {@link #DEFAULT} 即可。
 */
public final class MapApiToken {
    /** 本 APK 的 VersionNote.currentCode。 */
    public static final int CURRENT_CODE = 520;
    /** 本 APK 的 VersionNote.currentVersion。登记版本时用这个字符串。 */
    public static final String CURRENT_VERSION = "1.1.52-2024.9.10";
    /** MSToken 的 commandCode 默认值。 */
    public static final int COMMAND_CODE_DEFAULT = -100;

    /** 只带时间和 mapId 的默认 Token，足够通过所有已核对的实现。 */
    public static final MapApiToken DEFAULT = new MapApiToken(
            System.currentTimeMillis(), 0, CURRENT_CODE, COMMAND_CODE_DEFAULT, null);

    public final long time;
    public final int mapId;
    public final int currentCode;
    public final int commandCode;
    public final String commandString;

    public MapApiToken(long time, int mapId, int currentCode, int commandCode, String commandString) {
        this.time = time;
        this.mapId = mapId;
        this.currentCode = currentCode;
        this.commandCode = commandCode;
        this.commandString = commandString;
    }

    /** 带命令码的 Token，用于 sendCommand / startGuidance 这类命令通道。 */
    public static MapApiToken command(int commandCode, String commandString) {
        return new MapApiToken(System.currentTimeMillis(), 0, CURRENT_CODE, commandCode, commandString);
    }

    /** 只写 body，不含外层的可空标记。 */
    void writeBody(Parcel out) {
        out.writeLong(time);
        out.writeInt(mapId);
        out.writeInt(currentCode);
        out.writeInt(commandCode);
        out.writeString(commandString);
    }

    /** 按服务端 MSToken(Parcel) 的完整形状读。 */
    static MapApiToken readBody(Parcel in) {
        long time = in.readLong();
        int mapId = in.readInt();
        int currentCode = in.readInt();
        int commandCode = in.readInt();
        String commandString = in.readString();
        return new MapApiToken(time, mapId, currentCode, commandCode, commandString);
    }

    @Override
    public String toString() {
        return "MapApiToken{time=" + time + ", mapId=" + mapId + ", currentCode=" + currentCode
                + ", commandCode=" + commandCode + ", commandString=" + commandString + "}";
    }
}
