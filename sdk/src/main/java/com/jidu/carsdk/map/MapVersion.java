package com.jidu.carsdk.map;

import org.json.JSONObject;

/** getMapVersionInfo 的 data。origin、dest 格式是「纬度Y|经度X」。 */
public final class MapVersion {
    public final String versionCode;
    public final String versionName;
    public final String cuid;
    public final String zid;
    public final String origin;
    public final String dest;
    public final String prefer;
    public final String sessionId;
    public final String mrsl;
    public final String curlinkIdIdx;
    public final String isbnNumber;
    public final String adasGSNumber;
    public final String mapGSNumber;

    private MapVersion(String versionCode, String versionName, String cuid, String zid, String origin, String dest,
                       String prefer, String sessionId, String mrsl, String curlinkIdIdx,
                       String isbnNumber, String adasGSNumber, String mapGSNumber) {
        this.versionCode = versionCode;
        this.versionName = versionName;
        this.cuid = cuid;
        this.zid = zid;
        this.origin = origin;
        this.dest = dest;
        this.prefer = prefer;
        this.sessionId = sessionId;
        this.mrsl = mrsl;
        this.curlinkIdIdx = curlinkIdIdx;
        this.isbnNumber = isbnNumber;
        this.adasGSNumber = adasGSNumber;
        this.mapGSNumber = mapGSNumber;
    }

    public static MapVersion from(ExportBody body) {
        if (body == null || !body.ok()) {
            return null;
        }
        JSONObject object = body.object();
        if (object == null) {
            return null;
        }
        JSONObject gs = MapJson.child(object, "gsNumber");
        return new MapVersion(
                MapJson.text(object, "versionCode"),
                MapJson.text(object, "versionName"),
                MapJson.text(object, "cuid"),
                MapJson.text(object, "zid"),
                MapJson.text(object, "origin"),
                MapJson.text(object, "dest"),
                MapJson.text(object, "prefer"),
                MapJson.text(object, "sessionId"),
                MapJson.text(object, "mrsl"),
                MapJson.text(object, "curlinkIdIdx"),
                MapJson.text(gs, "ISBNNumber"),
                MapJson.text(gs, "adasGSNumber"),
                MapJson.text(gs, "mapGSNumber"));
    }

    public Double originLatitude() {
        return head(origin);
    }

    public Double originLongitude() {
        return tail(origin);
    }

    public Double destLatitude() {
        return head(dest);
    }

    public Double destLongitude() {
        return tail(dest);
    }

    private static Double head(String raw) {
        return piece(raw, true);
    }

    private static Double tail(String raw) {
        return piece(raw, false);
    }

    private static Double piece(String raw, boolean head) {
        if (raw == null) {
            return null;
        }
        int bar = raw.indexOf('|');
        if (bar <= 0 || bar >= raw.length() - 1) {
            return null;
        }
        String part = head ? raw.substring(0, bar) : raw.substring(bar + 1);
        try {
            return Double.valueOf(part);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
