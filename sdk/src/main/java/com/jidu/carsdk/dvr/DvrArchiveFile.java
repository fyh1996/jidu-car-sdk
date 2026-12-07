package com.jidu.carsdk.dvr;

/** 磁盘上的一条行车记录仪媒体文件（只读元数据，不含解密或播放）。 */
public final class DvrArchiveFile {
    public final String absolutePath;
    public final DvrArchiveKind kind;
    /** {@link DvrStorage#USB_MOUNT} 或 {@link DvrStorage#UFS_EMERGENCY} 等逻辑根。 */
    public final String storageRoot;
    public final long sizeBytes;
    public final long lastModifiedMs;

    public DvrArchiveFile(String absolutePath, DvrArchiveKind kind, String storageRoot,
                          long sizeBytes, long lastModifiedMs) {
        this.absolutePath = absolutePath;
        this.kind = kind;
        this.storageRoot = storageRoot;
        this.sizeBytes = sizeBytes;
        this.lastModifiedMs = lastModifiedMs;
    }

    public boolean underUsb() {
        return absolutePath != null && absolutePath.startsWith(DvrStorage.USB_MOUNT);
    }

    public boolean likelyEncryptedSegment() {
        if (absolutePath == null) {
            return false;
        }
        String lower = absolutePath.toLowerCase();
        return lower.endsWith(".ts") && absolutePath.startsWith(DvrStorage.UFS_EMERGENCY);
    }
}