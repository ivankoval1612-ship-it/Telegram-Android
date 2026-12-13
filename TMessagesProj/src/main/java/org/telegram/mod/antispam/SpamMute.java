package org.telegram.mod.antispam;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * For a limited time silences one private chat and removes the other side's new messages
 * from this account only. The other person keeps their copy.
 */
public final class SpamMute implements NotificationCenter.NotificationCenterDelegate {
    private static final Map<String, SpamMute> active = new HashMap<>();

    private final int account;
    private final long dialogId;
    private final Runnable stop = this::stop;

    private SpamMute(int account, long dialogId) {
        this.account = account;
        this.dialogId = dialogId;
    }

    /** Call on the UI thread. */
    public static void start(int account, long dialogId, int seconds) {
        String key = account + "_" + dialogId;
        SpamMute mute = active.get(key);
        if (mute == null) {
            mute = new SpamMute(account, dialogId);
            active.put(key, mute);
            NotificationCenter.getInstance(account).addObserver(mute, NotificationCenter.didReceiveNewMessages);
        }
        preferences().edit().putLong(key, System.currentTimeMillis() + seconds * 1000L).apply();
        AndroidUtilities.cancelRunOnUIThread(mute.stop);
        AndroidUtilities.runOnUIThread(mute.stop, seconds * 1000L);
    }

    public static boolean isMuted(int account, long dialogId) {
        return System.currentTimeMillis() < preferences().getLong(account + "_" + dialogId, 0);
    }

    private void stop() {
        NotificationCenter.getInstance(account).removeObserver(this, NotificationCenter.didReceiveNewMessages);
        active.remove(account + "_" + dialogId);
        preferences().edit().remove(account + "_" + dialogId).apply();
    }

    @Override
    @SuppressWarnings("unchecked")
    public void didReceivedNotification(int id, int currentAccount, Object... args) {
        if (id != NotificationCenter.didReceiveNewMessages || (Long) args[0] != dialogId || (Boolean) args[2]) return;
        ArrayList<Integer> ids = new ArrayList<>();
        for (MessageObject message : (ArrayList<MessageObject>) args[1]) {
            if (!message.isOut() && message.getId() > 0) ids.add(message.getId());
        }
        if (ids.isEmpty()) return;
        // Deleted on the next loop turn, after the chat has finished adding the messages.
        AndroidUtilities.runOnUIThread(() ->
                MessagesController.getInstance(account).deleteMessages(ids, null, null, dialogId, 0, false, 0));
    }

    private static SharedPreferences preferences() {
        return ApplicationLoader.applicationContext.getSharedPreferences("telegram_mod_mute", Context.MODE_PRIVATE);
    }
}
