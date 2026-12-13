package org.telegram.mod;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;

/** Simple on/off mod features; all are off until the user turns them on. */
public final class ModFlags {
    public static final String ASK_ROUND_CAMERA = "ask_round_camera";
    public static final String HIDE_NOTIFICATION_TEXT = "hide_notification_text";

    public static final String COMMANDS = "chat_commands";
    public static final String LINK_CHECK = "link_check";

    private ModFlags() {
    }

    public static boolean is(String key) {
        return preferences().getBoolean(key, false);
    }

    public static void set(String key, boolean value) {
        preferences().edit().putBoolean(key, value).apply();
    }

    public static void reset() {
        preferences().edit().remove(ASK_ROUND_CAMERA).remove(HIDE_NOTIFICATION_TEXT).remove(COMMANDS).remove(LINK_CHECK).apply();
    }

    private static SharedPreferences preferences() {
        return ApplicationLoader.applicationContext.getSharedPreferences("telegram_mod", Context.MODE_PRIVATE);
    }
}
