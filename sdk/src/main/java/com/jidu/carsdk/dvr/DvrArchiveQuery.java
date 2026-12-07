package com.jidu.carsdk.dvr;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** 列举存档时的过滤条件。 */
public final class DvrArchiveQuery {
    private final Set<DvrArchiveKind> kinds;
    private final boolean includeUsb;
    private final boolean includeUfsEmergency;
    private final long modifiedAfterMs;
    private final int maxResults;
    private final List<String> extensions;
    private final int maxDepth;

    private DvrArchiveQuery(Builder builder) {
        this.kinds = Collections.unmodifiableSet(EnumSet.copyOf(builder.kinds));
        this.includeUsb = builder.includeUsb;
        this.includeUfsEmergency = builder.includeUfsEmergency;
        this.modifiedAfterMs = builder.modifiedAfterMs;
        this.maxResults = builder.maxResults;
        this.extensions = Collections.unmodifiableList(builder.extensions);
        this.maxDepth = builder.maxDepth;
    }

    public Set<DvrArchiveKind> kinds() {
        return kinds;
    }

    public boolean includeUsb() {
        return includeUsb;
    }

    public boolean includeUfsEmergency() {
        return includeUfsEmergency;
    }

    public long modifiedAfterMs() {
        return modifiedAfterMs;
    }

    public int maxResults() {
        return maxResults;
    }

    public List<String> extensions() {
        return extensions;
    }

    public int maxDepth() {
        return maxDepth;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static DvrArchiveQuery defaults() {
        return builder().build();
    }

    public static final class Builder {
        private Set<DvrArchiveKind> kinds = EnumSet.of(DvrArchiveKind.ALL);
        private boolean includeUsb = true;
        private boolean includeUfsEmergency = true;
        private long modifiedAfterMs;
        private int maxResults = 500;
        private List<String> extensions = Arrays.asList(".mp4", ".ts", ".TS", ".MP4");
        private int maxDepth = 12;

        public Builder kinds(DvrArchiveKind... values) {
            if (values == null || values.length == 0) {
                this.kinds = EnumSet.of(DvrArchiveKind.ALL);
            } else {
                this.kinds = EnumSet.noneOf(DvrArchiveKind.class);
                Collections.addAll(this.kinds, values);
            }
            return this;
        }

        public Builder includeUsb(boolean includeUsb) {
            this.includeUsb = includeUsb;
            return this;
        }

        public Builder includeUfsEmergency(boolean include) {
            this.includeUfsEmergency = include;
            return this;
        }

        public Builder modifiedAfterMs(long ms) {
            this.modifiedAfterMs = ms;
            return this;
        }

        public Builder maxResults(int maxResults) {
            this.maxResults = maxResults;
            return this;
        }

        public Builder extensions(List<String> extensions) {
            if (extensions == null || extensions.isEmpty()) {
                throw new IllegalArgumentException("extensions");
            }
            this.extensions = extensions;
            return this;
        }

        public Builder maxDepth(int maxDepth) {
            if (maxDepth < 1) {
                throw new IllegalArgumentException("maxDepth");
            }
            this.maxDepth = maxDepth;
            return this;
        }

        public DvrArchiveQuery build() {
            return new DvrArchiveQuery(this);
        }
    }
}