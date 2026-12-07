package com.jidu.carsdk.dvr;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class DvrArchiveScannerTest {
    @Rule
    public TemporaryFolder temp = new TemporaryFolder();

    @Test
    public void matchesVideoExtensions() {
        assertTrue(DvrArchiveScanner.matchesExtension("a.mp4", DvrArchiveQuery.defaults().extensions()));
        assertTrue(DvrArchiveScanner.matchesExtension("b.ts", DvrArchiveQuery.defaults().extensions()));
        assertFalse(DvrArchiveScanner.matchesExtension("c.jpg", DvrArchiveQuery.defaults().extensions()));
    }

    @Test
    public void scanDirectoryOrdersByModifiedDesc() throws IOException {
        File root = temp.newFolder("loop");
        File nested = new File(root, "day1");
        assertTrue(nested.mkdir());
        File older = new File(nested, "old.mp4");
        File newer = new File(nested, "new.mp4");
        Files.write(older.toPath(), "a".getBytes(StandardCharsets.UTF_8));
        Files.write(newer.toPath(), "bbbb".getBytes(StandardCharsets.UTF_8));
        older.setLastModified(1_000L);
        newer.setLastModified(2_000L);

        List<DvrArchiveFile> files = DvrArchiveScanner.scanDirectory(
                root, DvrArchiveKind.LOOP, DvrArchiveQuery.builder().maxResults(10).build());
        assertEquals(2, files.size());
        assertEquals(newer.getAbsolutePath(), files.get(0).absolutePath);
        assertEquals(4L, files.get(0).sizeBytes);
    }

    @Test
    public void usbLoopPathsMatchAlbumServiceLayout() {
        assertTrue(DvrStorage.usbLoopDirs()[0].contains("DrivingRecords/LoopVideo"));
        assertTrue(DvrStorage.usbAccidentDirs()[1].contains("事故视频"));
    }
}