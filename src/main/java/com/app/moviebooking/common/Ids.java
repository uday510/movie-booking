package com.app.moviebooking.common;

import com.github.f4b6a3.ulid.UlidCreator;

public final class Ids {

    public static String booking() { return withPrefix("bkg"); }
    public static String payment() { return withPrefix("pay"); }

    private static String withPrefix(String prefix) {
        return prefix + "_" + UlidCreator.getMonotonicUlid();
    }

    private Ids() {}
}