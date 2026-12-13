package org.telegram.mod.camera;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.utils.recorder.round.RoundVideoSession;

/** Which camera a round video starts with. LAST keeps Telegram's own behaviour. */
public final class RoundCameraPreference {
    public static final int LAST = 0;
    public static final int FRONT = 1;
    public static final int BACK = 2;

    private static final String FILE = "telegram_mod";
    private static final String KEY = "round_start_camera";

    private RoundCameraPreference() {
    }

    public static int get() {
        return preferences().getInt(KEY, LAST);
    }

    public static void set(int mode) {
        preferences().edit().putInt(KEY, mode).apply();
    }

    public static void reset() {
        preferences().edit().remove(KEY).apply();
    }

    public static RoundVideoSession.CameraFacing resolve(RoundVideoSession.CameraFacing lastUsed) {
        switch (get()) {
            case FRONT:
                return RoundVideoSession.CameraFacing.FRONT;
            case BACK:
                return RoundVideoSession.CameraFacing.BACK;
            default:
                return lastUsed;
        }
    }

    private static SharedPreferences preferences() {
        return ApplicationLoader.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }
}
