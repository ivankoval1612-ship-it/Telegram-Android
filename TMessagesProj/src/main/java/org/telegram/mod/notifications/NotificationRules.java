package org.telegram.mod.notifications;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.ChatObject;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.mod.antispam.SpamMute;
import org.telegram.tgnet.TLRPC;

/** Decides whether the mod should deliver a notification silently. It never drops notifications. */
public final class NotificationRules {
    public static final int PRIVATE = 0;
    public static final int GROUPS = 1;
    public static final int CHANNELS = 2;

    private NotificationRules() {
    }

    public static long mutedUntil(int category) {
        return preferences().getLong("mute_until_" + category, 0);
    }

    public static void mute(int category, long durationMillis) {
        preferences().edit().putLong("mute_until_" + category,
                durationMillis <= 0 ? 0 : System.currentTimeMillis() + durationMillis).apply();
    }

    public static String keywords() {
        return preferences().getString("mute_words", "");
    }

    public static void setKeywords(String words) {
        preferences().edit().putString("mute_words", words).apply();
    }

    public static void reset() {
        preferences().edit().remove("mute_until_0").remove("mute_until_1").remove("mute_until_2")
                .remove("mute_words").apply();
    }

    public static boolean shouldSilence(int account, MessageObject message) {
        if (QuietHours.isQuietNow()) return true;
        if (message == null || message.messageOwner == null) return false;
        if (KeywordFilter.matches(keywords(), message.messageOwner.message)) return true;
        long dialogId = message.getDialogId();
        if (SpamMute.isMuted(account, dialogId)) return true;
        int category = PRIVATE;
        if (dialogId < 0) {
            TLRPC.Chat chat = MessagesController.getInstance(account).getChat(-dialogId);
            category = ChatObject.isChannelAndNotMegaGroup(chat) ? CHANNELS : GROUPS;
        }
        return System.currentTimeMillis() < mutedUntil(category);
    }

    private static SharedPreferences preferences() {
        return ApplicationLoader.applicationContext.getSharedPreferences("telegram_mod", Context.MODE_PRIVATE);
    }
}
