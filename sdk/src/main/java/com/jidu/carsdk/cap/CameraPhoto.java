package com.jidu.carsdk.cap;

import com.jidu.carsdk.JiduCallException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Arrays;
import java.util.Locale;

/**
 * 获取指定摄像头的一张照片。路由是 carsettings / sensorCalibrate。
 * 先记下当前图，再让车机按镜头编号拍照，轮询到类型相符且字节变化后，
 * 用返回的 http 地址把 JPEG 取回来，最后用编号 0 结束这次拍照。
 * 这些方法会等待车机返回，不要在主线程调用。
 */
public final class CameraPhoto {
    public static final String DOMAIN = "carsettings";
    public static final String SUBDOMAIN = "sensorCalibrate";
    public static final String GET_PICTURE = "getSeCalPreCalibCameraCapturePic";
    public static final String SET_CAPTURE = "setSeCalPreCalibCameraToCapture";
    public static final String STOP_CODE = "0";
    public static final String KEY_URL = "MWSeCalPreCalibCameraCapturePicUrl";
    public static final String KEY_PICTURE = "MWSeCalPreCalibCameraCapturePic";
    public static final String KEY_TYPE = "MWSeCalPreCalibCameraCapturePicType";
    /** 等新图的最长时间。单次 CAP 调用仍受 CapClient 的超时约束。 */
    public static final long DEFAULT_WAIT_MS = 8000L;
    public static final int MAX_IMAGE_BYTES = 8 * 1024 * 1024;
    static final long POLL_MS = 200L;
    private static final int CONNECT_TIMEOUT_MS = 3000;
    private static final int READ_TIMEOUT_MS = 8000;

    private final CapSession session;

    public CameraPhoto(CapSession session) {
        if (session == null) {
            throw new IllegalArgumentException("session");
        }
        this.session = session;
    }

    /** 当前这张摄像头照片的地址和类型。没有参数。 */
    public CapResponse picture() {
        return session.call(DOMAIN, SUBDOMAIN, GET_PICTURE);
    }

    /** data 只有一个镜头编号。停拍用 {@link #STOP_CODE}。 */
    public CapResponse request(String code) {
        String normalized = requireCode(code);
        return session.call(DOMAIN, SUBDOMAIN, SET_CAPTURE, normalized);
    }

    public CapResponse stop() {
        return session.call(DOMAIN, SUBDOMAIN, SET_CAPTURE, STOP_CODE);
    }

    public CameraPicture capture(Lens lens) {
        if (lens == null) {
            throw new IllegalArgumentException("lens");
        }
        return capture(lens.code, DEFAULT_WAIT_MS);
    }

    /**
     * 等到新照片的类型等于 code，且内容和拍照前不同，再下载 JPEG。
     * 无论成功与否，只要已经下发过拍照，都会再发一次编号 0。
     */
    public CameraPicture capture(String code, long waitMs) {
        String normalized = requireCode(code);
        if (waitMs <= 0L) {
            throw new IllegalArgumentException("waitMs");
        }
        CapResponse baseline = picture();
        byte[] before = null;
        String baselineUrl = urlOf(baseline);
        if (baselineUrl != null && rejectUrl(baselineUrl) == null) {
            try {
                before = download(baselineUrl).bytes;
            } catch (JiduCallException ignored) {
                before = null;
            }
        }
        boolean requested = false;
        try {
            CapResponse accepted = request(normalized);
            requested = true;
            if (!accepted.success()) {
                throw new JiduCallException(JiduCallException.CAMERA_PHOTO_FAILED,
                        DOMAIN + "/" + SUBDOMAIN + "/" + SET_CAPTURE + " 拍照未受理 " + normalized, null);
            }
            long deadline = System.currentTimeMillis() + waitMs;
            while (System.currentTimeMillis() < deadline) {
                CapResponse current = picture();
                if (!current.success()) {
                    sleep();
                    continue;
                }
                String type = typeOf(current);
                String url = urlOf(current);
                if (!normalized.equals(type) || url == null) {
                    sleep();
                    continue;
                }
                String rejected = rejectUrl(url);
                if (rejected != null) {
                    throw new JiduCallException(JiduCallException.CAMERA_PHOTO_FAILED,
                            "照片地址不可用: " + rejected, null);
                }
                Fetched fetched;
                try {
                    fetched = download(url);
                } catch (JiduCallException e) {
                    if (e.code() != JiduCallException.CAMERA_PHOTO_FAILED) {
                        throw e;
                    }
                    sleep();
                    continue;
                }
                if (fetched.bytes.length > 0 && !Arrays.equals(before, fetched.bytes)) {
                    return new CameraPicture(normalized, type, url, fetched.contentType, fetched.bytes);
                }
                sleep();
            }
            throw new JiduCallException(JiduCallException.TIMEOUT,
                    "摄像头拍照在 " + waitMs + "ms 内没有新图 " + normalized, null);
        } finally {
            if (requested) {
                try {
                    stop();
                } catch (RuntimeException ignored) {
                }
            }
        }
    }

    /** 地址必须是不带账号、不带片段的 http。不合规时返回原因，合规返回 null。 */
    public static String rejectUrl(String raw) {
        if (raw == null) {
            return "empty url";
        }
        String value = raw.trim();
        if (value.length() == 0) {
            return "empty url";
        }
        if (!value.regionMatches(true, 0, "http://", 0, 7)) {
            return "not plain http";
        }
        if (value.indexOf('@') >= 0) {
            return "credentials in url";
        }
        if (value.indexOf('#') >= 0) {
            return "fragment in url";
        }
        String rest = value.substring(7);
        int slash = rest.indexOf('/');
        String host = slash < 0 ? rest : rest.substring(0, slash);
        if (host.length() == 0) {
            return "missing host";
        }
        return null;
    }

    /** 优先 URL 键，没有再用图片键。空白当成没有。 */
    public static String urlOf(CapResponse response) {
        if (response == null) {
            return null;
        }
        String url = text(response.get(KEY_URL));
        if (url != null) {
            return url;
        }
        return text(response.get(KEY_PICTURE));
    }

    /** "9" 和 "9.0" 都收成 "9"。无法解析时保留去空白后的原文。 */
    public static String typeOf(CapResponse response) {
        if (response == null) {
            return null;
        }
        return normalizeType(response.get(KEY_TYPE));
    }

    static String normalizeType(String raw) {
        String value = text(raw);
        if (value == null) {
            return null;
        }
        try {
            double number = Double.parseDouble(value);
            if (!Double.isNaN(number) && !Double.isInfinite(number) && number == Math.rint(number)) {
                return Long.toString((long) number);
            }
        } catch (NumberFormatException ignored) {
        }
        return value;
    }

    private static String requireCode(String code) {
        String normalized = normalizeType(code);
        if (normalized == null || STOP_CODE.equals(normalized) || Lens.fromCode(normalized) == null) {
            throw new IllegalArgumentException("code");
        }
        return normalized;
    }

    private static String text(String raw) {
        if (raw == null) {
            return null;
        }
        String value = raw.trim();
        return value.length() == 0 ? null : value;
    }

    private static void sleep() {
        try {
            Thread.sleep(POLL_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new JiduCallException(JiduCallException.TIMEOUT, "摄像头拍照等待被中断", e);
        }
    }

    private static Fetched download(String url) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestMethod("GET");
            connection.setUseCaches(false);
            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                throw new JiduCallException(JiduCallException.CAMERA_PHOTO_FAILED,
                        "照片 HTTP " + status, null);
            }
            String contentType = connection.getContentType();
            if (contentType != null) {
                String lower = contentType.toLowerCase(Locale.US);
                if (!lower.startsWith("image/")) {
                    throw new JiduCallException(JiduCallException.CAMERA_PHOTO_FAILED,
                            "返回的不是图片: " + contentType, null);
                }
            }
            InputStream input = connection.getInputStream();
            try {
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                byte[] buffer = new byte[16384];
                int total = 0;
                int read;
                while ((read = input.read(buffer)) > 0) {
                    total += read;
                    if (total > MAX_IMAGE_BYTES) {
                        throw new JiduCallException(JiduCallException.CAMERA_PHOTO_FAILED,
                                "照片超过 " + MAX_IMAGE_BYTES + " 字节", null);
                    }
                    output.write(buffer, 0, read);
                }
                byte[] bytes = output.toByteArray();
                if (bytes.length == 0) {
                    throw new JiduCallException(JiduCallException.CAMERA_PHOTO_FAILED, "照片是空的", null);
                }
                return new Fetched(contentType, bytes);
            } finally {
                input.close();
            }
        } catch (JiduCallException e) {
            throw e;
        } catch (IOException e) {
            throw new JiduCallException(JiduCallException.CAMERA_PHOTO_FAILED, "照片下载失败", e);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static final class Fetched {
        final String contentType;
        final byte[] bytes;

        Fetched(String contentType, byte[] bytes) {
            this.contentType = contentType;
            this.bytes = bytes;
        }
    }

    /** 可拍照的摄像头。编号 8、13、14 不在这张表里。 */
    public enum Lens {
        WIDE_ANGLE("1"),
        NARROW_ANGLE("2"),
        REAR("3"),
        FSL("4"),
        FSR("5"),
        RSL("6"),
        RSR("7"),
        FRONT_AVM("9"),
        REAR_AVM("10"),
        LEFT_AVM("11"),
        RIGHT_AVM("12");

        public final String code;

        Lens(String code) {
            this.code = code;
        }

        public static Lens fromCode(String code) {
            String normalized = normalizeType(code);
            if (normalized == null) {
                return null;
            }
            for (Lens lens : values()) {
                if (lens.code.equals(normalized)) {
                    return lens;
                }
            }
            return null;
        }
    }
}
