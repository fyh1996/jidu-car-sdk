package com.jidu.carsdk.cap;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** 同一 signal+type 只有第一条向车机订阅；别的信号不能挡住它。 */
public class CapSessionSubscribeOrderTest {
    @Test
    public void secondSignalStillCountsAsFirstOfItsKind() {
        assertTrue(CapSession.isFirstOf(
                Arrays.asList("MWCarSpeed", "MWHVSOCDisplaySoc"),
                Arrays.asList(Integer.valueOf(0), Integer.valueOf(0)),
                1));
    }

    @Test
    public void duplicateSignalDoesNotSubscribeAgain() {
        assertFalse(CapSession.isFirstOf(
                Arrays.asList("MWCarSpeed", "MWCarSpeed"),
                Arrays.asList(Integer.valueOf(0), Integer.valueOf(0)),
                1));
    }

    @Test
    public void sameSignalDifferentTypeIsIndependent() {
        assertTrue(CapSession.isFirstOf(
                Arrays.asList("MWCarSpeed", "MWCarSpeed"),
                Arrays.asList(Integer.valueOf(0), Integer.valueOf(-1)),
                1));
    }

    @Test
    public void missingIndexIsNotSubscribed() {
        assertFalse(CapSession.isFirstOf(
                Collections.singletonList("MWCarSpeed"),
                Collections.singletonList(Integer.valueOf(0)),
                -1));
    }
}
