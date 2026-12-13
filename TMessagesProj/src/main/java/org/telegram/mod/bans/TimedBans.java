package org.telegram.mod.bans;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.UserConfig;

import java.util.Map;

/**
 * An ordinary Telegram block plus a local end time. The server has no timer, so the block is
 * lifted by this app: at the set time while it runs, otherwise the next time it is opened.
 */
public final class TimedBans {
    private static final long CHECK_EVERY = 20_000;
    private static final Runnable tick = TimedBans::check;

    private TimedBans() {
    }

    public static long until(long selfId, long userId) {
        return preferences().getLong(selfId + "_" + userId, 0);
    }

    /** A duration of 0 blocks without an end time. */
    public static void ban(int account, long userId, long durationMillis) {
        String key = UserConfig.getInstance(account).getClientUserId() + "_" + userId;
        MessagesController.getInstance(account).blockPeer(userId);
        if (durationMillis > 0) {
            preferences().edit().putLong(key, System.currentTimeMillis() + durationMillis).apply();
        } else {
            preferences().edit().remove(key).apply();
        }
        start();
    }

    public static void unban(int account, long userId) {
        preferences().edit().remove(UserConfig.getInstance(account).getClientUserId() + "_" + userId).apply();
        MessagesController.getInstance(account).unblockPeer(userId);
    }

    public static void start() {
        AndroidUtilities.cancelRunOnUIThread(tick);
        AndroidUtilities.runOnUIThread(tick, 2_000);
    }

    private static void check() {
        long now = System.currentTimeMillis();
        for (Map.Entry<String, ?> entry : preferences().getAll().entrySet()) {
            String[] key = entry.getKey().split("_");
            if (key.length != 2 || !(entry.getValue() instanceof Long) || (Long) entry.getValue() > now) continue;
            long selfId = Long.parseLong(key[0]);
            for (int account = 0; account < UserConfig.MAX_ACCOUNT_COUNT; account++) {
                UserConfig config = UserConfig.getInstance(account);
                if (config.isClientActivated() && config.getClientUserId() == selfId) {
                    unban(account, Long.parseLong(key[1]));
                }
            }
        }
        if (!preferences().getAll().isEmpty()) AndroidUtilities.runOnUIThread(tick, CHECK_EVERY);
    }

    private static SharedPreferences preferences() {
        return ApplicationLoader.applicationContext.getSharedPreferences("telegram_mod_bans", Context.MODE_PRIVATE);
    }
}
