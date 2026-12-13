package org.telegram.mod.animations;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;

public final class AnimationStore {

    private AnimationStore() {
    }

    public static AnimationList load() {
        String data = preferences().getString("list", null);
        return data == null ? AnimationList.presets() : AnimationList.parse(data);
    }

    public static void save(AnimationList list) {
        preferences().edit().putString("list", list.serialize()).apply();
    }

    private static SharedPreferences preferences() {
        return ApplicationLoader.applicationContext.getSharedPreferences("telegram_mod_animations", Context.MODE_PRIVATE);
    }
}
