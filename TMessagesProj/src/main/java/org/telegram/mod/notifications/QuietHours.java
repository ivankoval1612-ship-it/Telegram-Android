package org.telegram.mod.notifications;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;

import java.util.Calendar;

/** During quiet hours message notifications still arrive, but without sound and vibration. */
public final class QuietHours {

    private QuietHours() {
    }

    public static boolean isEnabled() {
        return preferences().getBoolean("quiet_enabled", false);
    }

    public static int start() {
        return preferences().getInt("quiet_start", 23 * 60);
    }

    public static int end() {
        return preferences().getInt("quiet_end", 7 * 60);
    }

    public static void setEnabled(boolean enabled) {
        preferences().edit().putBoolean("quiet_enabled", enabled).apply();
    }

    public static void setStart(int minutes) {
        preferences().edit().putInt("quiet_start", minutes).apply();
    }

    public static void setEnd(int minutes) {
        preferences().edit().putInt("quiet_end", minutes).apply();
    }

    public static void reset() {
        preferences().edit().remove("quiet_enabled").remove("quiet_start").remove("quiet_end").apply();
    }

    public static boolean isQuietNow() {
        if (!isEnabled()) return false;
        Calendar now = Calendar.getInstance();
        int minutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
        return QuietWindow.contains(minutes, start(), end());
    }

    private static SharedPreferences preferences() {
        return ApplicationLoader.applicationContext.getSharedPreferences("telegram_mod", Context.MODE_PRIVATE);
    }
}
