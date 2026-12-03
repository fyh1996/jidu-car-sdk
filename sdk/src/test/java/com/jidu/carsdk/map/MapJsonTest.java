package com.jidu.carsdk.map;

import org.json.JSONObject;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/** MapJson 的空串、类型不匹配与哨兵值边界。 */
public class MapJsonTest {
    @Test
    public void emptyStringIsNotJson() {
        assertNull(MapJson.object(null));
        assertNull(MapJson.object(""));
        assertNull(MapJson.value("not json"));
    }

    @Test
    public void coordinateRejectsSentinel() throws Exception {
        JSONObject object = new JSONObject();
        assertNull(MapJson.coordinate(object, "lat"));

        object.put("lat", Double.MIN_VALUE);
        assertNull(MapJson.coordinate(object, "lat"));

        object.put("lat", 31.2);
        assertEquals(Double.valueOf(31.2), MapJson.coordinate(object, "lat"));
    }

    @Test
    public void e6RejectsSentinel() throws Exception {
        JSONObject object = new JSONObject();
        object.put("x", Integer.MIN_VALUE);
        assertNull(MapJson.e6(object, "x"));

        object.put("x", 12345678);
        assertEquals(Integer.valueOf(12345678), MapJson.e6(object, "x"));
    }

    @Test
    public void missingKeyReturnsNull() {
        JSONObject object = new JSONObject();
        assertNull(MapJson.text(object, "missing"));
        assertNull(MapJson.number(object, "missing"));
        assertNull(MapJson.integer(object, "missing"));
        assertNull(MapJson.longer(object, "missing"));
        assertNull(MapJson.bool(object, "missing"));
        assertNull(MapJson.child(object, "missing"));
        assertNull(MapJson.children(object, "missing"));
    }
}
