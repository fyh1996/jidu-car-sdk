package com.jidu.carsdk.cap;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class CameraPhotoTest {
    @Test
    public void rejectsUrlsThatAreNotPlainHttp() {
        assertEquals("empty url", CameraPhoto.rejectUrl("  "));
        assertEquals("not plain http", CameraPhoto.rejectUrl("https://192.168.1.1/a.jpg"));
        assertEquals("credentials in url", CameraPhoto.rejectUrl("http://user:pass@192.168.1.1/a.jpg"));
        assertEquals("fragment in url", CameraPhoto.rejectUrl("http://192.168.1.1/a.jpg#x"));
        assertEquals("missing host", CameraPhoto.rejectUrl("http:///a.jpg"));
        assertNull(CameraPhoto.rejectUrl("http://192.168.1.1/calib.jpg"));
    }

    @Test
    public void normalizesWholeNumberTypes() {
        assertEquals("9", CameraPhoto.normalizeType("9"));
        assertEquals("9", CameraPhoto.normalizeType(" 9.0 "));
        assertEquals("front", CameraPhoto.normalizeType("front"));
        assertNull(CameraPhoto.normalizeType(" "));
    }

    @Test
    public void lensCodesMatchTheSnapshotCatalog() {
        assertEquals("1", CameraPhoto.Lens.WIDE_ANGLE.code);
        assertEquals("12", CameraPhoto.Lens.RIGHT_AVM.code);
        assertEquals(CameraPhoto.Lens.FRONT_AVM, CameraPhoto.Lens.fromCode("9.0"));
        assertNull(CameraPhoto.Lens.fromCode("0"));
        assertNull(CameraPhoto.Lens.fromCode("8"));
    }
}