package com.flowershop.common;

/** Small helpers for text from forms. */
public final class Texts {
    private Texts() {}

    /** Removes spaces at both ends. Empty text becomes null. */
    public static String clean(String text) {
        return text == null || text.isBlank() ? null : text.strip();
    }
}
