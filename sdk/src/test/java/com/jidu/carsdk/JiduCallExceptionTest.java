package com.jidu.carsdk;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** 异常码必须可区分，调用方不该解析 message。 */
public class JiduCallExceptionTest {
    @Test
    public void defaultConstructorKeepsBinderFailure() {
        JiduCallException exception = new JiduCallException("x", null);
        assertEquals(JiduCallException.BINDER_FAILURE, exception.code());
    }

    @Test
    public void codesAreDistinct() {
        assertEquals(1, JiduCallException.BINDER_FAILURE);
        assertEquals(2, JiduCallException.TIMEOUT);
        assertEquals(3, JiduCallException.EMPTY_RESULT);
        assertEquals(4, JiduCallException.CAMERA_PHOTO_FAILED);
    }
}
