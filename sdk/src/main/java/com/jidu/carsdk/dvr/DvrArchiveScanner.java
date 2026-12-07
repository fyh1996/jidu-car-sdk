package com.jidu.carsdk.dvr;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** 在已知目录下只读列举行车记录仪视频文件。可在非车机环境对临时目录做单元测试。 */
public final class DvrArchiveScanner {

    private DvrArchiveScanner() {
    }

    /**
     * 在单个目录树下列举（不校验是否为 ROBOCAM 路径）。集成测试或自定义挂载点可用。
     */
    public static List<DvrArchiveFile> scanDirectory(File root, DvrArchiveKind kind, DvrArchiveQuery query) {
        if (root == null || kind == null || query == null) {
            throw new IllegalArgumentException("root/kind/query");
        }
        if (!root.isDirectory()) {
            return Collections.emptyList();
        }
        List<DvrArchiveFile> found = new ArrayList<DvrArchiveFile>();
        walk(root, kind, root.getAbsolutePath(), query, 0, found);
        return trimAndSort(found, query);
    }

    public static List<DvrArchiveFile> scan(DvrArchiveQuery query) {
        if (query == null) {
            throw new IllegalArgumentException("query");
        }
        Set<String> roots = rootsFor(query);
        List<DvrArchiveFile> found = new ArrayList<DvrArchiveFile>();
        for (String root : roots) {
            File dir = new File(root);
            if (!dir.isDirectory()) {
                continue;
            }
            DvrArchiveKind kind = kindForRoot(root, query);
            walk(dir, kind, storageRootOf(root), query, 0, found);
            if (query.maxResults() > 0 && found.size() >= query.maxResults()) {
                break;
            }
        }
        return trimAndSort(found, query);
    }

    private static List<DvrArchiveFile> trimAndSort(List<DvrArchiveFile> found, DvrArchiveQuery query) {
        Collections.sort(found, new Comparator<DvrArchiveFile>() {
            @Override
            public int compare(DvrArchiveFile a, DvrArchiveFile b) {
                int cmp = Long.compare(b.lastModifiedMs, a.lastModifiedMs);
                if (cmp != 0) {
                    return cmp;
                }
                return a.absolutePath.compareTo(b.absolutePath);
            }
        });
        if (query.maxResults() > 0 && found.size() > query.maxResults()) {
            return new ArrayList<DvrArchiveFile>(found.subList(0, query.maxResults()));
        }
        return found;
    }

    private static Set<String> rootsFor(DvrArchiveQuery query) {
        LinkedHashSet<String> roots = new LinkedHashSet<String>();
        boolean all = query.kinds().contains(DvrArchiveKind.ALL);
        if (query.includeUsb()) {
            if (all || query.kinds().contains(DvrArchiveKind.LOOP)) {
                Collections.addAll(roots, DvrStorage.usbLoopDirs());
            }
            if (all || query.kinds().contains(DvrArchiveKind.ACCIDENT)) {
                Collections.addAll(roots, DvrStorage.usbAccidentDirs());
            }
        }
        if (query.includeUfsEmergency()) {
            if (all || query.kinds().contains(DvrArchiveKind.LOOP)
                    || query.kinds().contains(DvrArchiveKind.ACCIDENT)) {
                Collections.addAll(roots, DvrStorage.ufsEmergencyDirs());
            }
        }
        return roots;
    }

    private static DvrArchiveKind kindForRoot(String root, DvrArchiveQuery query) {
        String lower = root.toLowerCase(Locale.US);
        if (lower.contains("accident") || root.contains(DvrStorage.ZH_ACCIDENT)) {
            return DvrArchiveKind.ACCIDENT;
        }
        if (lower.contains("loop") || root.contains(DvrStorage.ZH_LOOP)) {
            return DvrArchiveKind.LOOP;
        }
        if (query.kinds().contains(DvrArchiveKind.ACCIDENT) && !query.kinds().contains(DvrArchiveKind.LOOP)) {
            return DvrArchiveKind.ACCIDENT;
        }
        if (query.kinds().contains(DvrArchiveKind.LOOP) && !query.kinds().contains(DvrArchiveKind.ACCIDENT)) {
            return DvrArchiveKind.LOOP;
        }
        return DvrArchiveKind.ALL;
    }

    private static String storageRootOf(String path) {
        if (path.startsWith(DvrStorage.USB_MOUNT)) {
            return DvrStorage.USB_MOUNT;
        }
        if (path.startsWith(DvrStorage.UFS_EMERGENCY)) {
            return DvrStorage.UFS_EMERGENCY;
        }
        return path;
    }

    private static void walk(File dir, DvrArchiveKind inheritedKind, String storageRoot,
                             DvrArchiveQuery query, int depth, List<DvrArchiveFile> out) {
        if (depth > query.maxDepth()) {
            return;
        }
        File[] children = dir.listFiles();
        if (children == null) {
            return;
        }
        for (File child : children) {
            if (query.maxResults() > 0 && out.size() >= query.maxResults()) {
                return;
            }
            if (child.isDirectory()) {
                walk(child, inheritedKind, storageRoot, query, depth + 1, out);
            } else if (child.isFile() && matchesExtension(child.getName(), query.extensions())) {
                long modified = child.lastModified();
                if (query.modifiedAfterMs() > 0L && modified < query.modifiedAfterMs()) {
                    continue;
                }
                DvrArchiveKind kind = inheritedKind == DvrArchiveKind.ALL
                        ? guessKind(child.getAbsolutePath()) : inheritedKind;
                out.add(new DvrArchiveFile(
                        child.getAbsolutePath(),
                        kind,
                        storageRoot,
                        child.length(),
                        modified));
            }
        }
    }

    private static DvrArchiveKind guessKind(String path) {
        String lower = path.toLowerCase(Locale.US);
        if (lower.contains("accident") || path.contains(DvrStorage.ZH_ACCIDENT)) {
            return DvrArchiveKind.ACCIDENT;
        }
        return DvrArchiveKind.LOOP;
    }

    static boolean matchesExtension(String name, List<String> extensions) {
        if (name == null || extensions == null) {
            return false;
        }
        for (String ext : extensions) {
            if (ext != null && name.endsWith(ext)) {
                return true;
            }
        }
        return false;
    }
}