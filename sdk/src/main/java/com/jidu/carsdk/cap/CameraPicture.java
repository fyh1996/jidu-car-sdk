package com.jidu.carsdk.cap;

/** 一次摄像头拍照取回的 JPEG。 */
public final class CameraPicture {
    public final String requestedCode;
    public final String reportedType;
    public final String url;
    public final String contentType;
    public final byte[] jpeg;

    public CameraPicture(String requestedCode, String reportedType, String url,
                           String contentType, byte[] jpeg) {
        this.requestedCode = requestedCode;
        this.reportedType = reportedType;
        this.url = url;
        this.contentType = contentType;
        this.jpeg = jpeg;
    }
}
