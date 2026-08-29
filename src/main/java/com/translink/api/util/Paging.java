package com.translink.api.util;

import org.springframework.data.domain.PageRequest;

/**
 * Builds page requests from untrusted query parameters.
 *
 * The client caps rows-per-page at {@link #MAX_SIZE}, but the cap has to live
 * here too — a hand-written URL like ?size=100000 would otherwise load an entire
 * table into memory and serialize it.
 */
public final class Paging {

    public static final int DEFAULT_SIZE = 10;
    public static final int MAX_SIZE = 100;

    private Paging() {}

    /** 1-based page number and a requested size, clamped to [1, MAX_SIZE]. */
    public static PageRequest of(int page, int size) {
        return PageRequest.of(Math.max(0, page - 1), clampSize(size));
    }

    public static int clampSize(int size) {
        if (size < 1) return DEFAULT_SIZE;
        return Math.min(size, MAX_SIZE);
    }

    /** The size actually applied — use when echoing it back in the meta block. */
    public static int effectiveSize(int size) {
        return clampSize(size);
    }
}
