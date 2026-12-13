package org.telegram.mod.notifications;

/** Time window arithmetic in minutes from midnight; the window may cross midnight. */
public final class QuietWindow {

    private QuietWindow() {
    }

    public static boolean contains(int now, int start, int end) {
        if (start == end) return false;
        if (start < end) return now >= start && now < end;
        return now >= start || now < end;
    }
}
