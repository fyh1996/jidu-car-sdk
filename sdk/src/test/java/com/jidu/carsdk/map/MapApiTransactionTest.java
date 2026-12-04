package com.jidu.carsdk.map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Set;
import java.util.TreeSet;

/**
 * MapAPIService 八个模块的事务号必须与 APK 的 AIDL Stub 完全一致。
 *
 * <p>期望值来自 JiduMap_23.210.12021312.1733145156 的
 * {@code com.jidu.map.mapapi.*} Stub 常量，逐个核对过。事务号错位会直接读错
 * Parcel 字段，所以这里锁死数量和连续性。
 */
public class MapApiTransactionTest {
    private static void assertContiguous(Class<?> type, int expectedCount) {
        Set<Integer> codes = new TreeSet<Integer>();
        for (Field field : type.getFields()) {
            if (!field.getName().startsWith("TRANSACTION_")) {
                continue;
            }
            if (!Modifier.isStatic(field.getModifiers()) || field.getType() != int.class) {
                continue;
            }
            try {
                codes.add(Integer.valueOf(field.getInt(null)));
            } catch (IllegalAccessException e) {
                throw new AssertionError(field.getName(), e);
            }
        }
        assertEquals(type.getSimpleName() + " 事务数量", expectedCount, codes.size());
        int max = ((TreeSet<Integer>) codes).last();
        for (int code = 1; code <= max; code++) {
            assertTrue(type.getSimpleName() + " 缺少事务 " + code, codes.contains(Integer.valueOf(code)));
        }
        assertEquals(type.getSimpleName() + " 最大事务号", expectedCount, max);
    }

    @Test
    public void proxyMatchesTheApk() {
        assertContiguous(MapApiClient.class, 9);
    }

    @Test
    public void mapInitMatchesTheApk() {
        assertContiguous(MapInitClient.class, 2);
    }

    @Test
    public void mapViewMatchesTheApk() {
        assertContiguous(MapViewClient.class, 13);
    }

    @Test
    public void noaMatchesTheApk() {
        assertContiguous(NoaClient.class, 2);
    }

    @Test
    public void searchMatchesTheApk() {
        assertContiguous(SearchClient.class, 17);
    }

    @Test
    public void locationMatchesTheApk() {
        assertContiguous(LocationClient.class, 8);
    }

    @Test
    public void eventManagerMatchesTheApk() {
        assertContiguous(EventManagerClient.class, 11);
    }

    @Test
    public void guidanceMatchesTheApk() {
        assertContiguous(GuidanceServiceClient.class, 47);
    }

    @Test
    public void cameraBinderKeepsTheThreeCameraTransactions() {
        assertEquals(7, CameraBinder.TRANSACTION_INTERVAL_IN_SPEED_LIMIT);
        assertEquals(8, CameraBinder.TRANSACTION_INTERVAL_OUT_SPEED_LIMIT);
        assertEquals(20, CameraBinder.TRANSACTION_FORWARD_CAMERAS);
    }
}
