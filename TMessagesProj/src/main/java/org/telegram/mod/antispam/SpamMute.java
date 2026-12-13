package org.telegram.mod.antispam;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.tgnet.ConnectionsManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * For a limited time silences one private chat and deletes the other side's messages
 * of any kind for BOTH participants, the way Telegram's own «delete for everyone» does.
 */
public final class SpamMute {
    /** Messages that arrived this many seconds before the command are removed too. */
    public static final int LOOK_BACK_SECONDS = 60;
    private static final long FLUSH_DELAY = 700;
    private static final Map<String, SpamBatch> batches = new HashMap<>();

    private SpamMute() {
    }

    /** Call on the UI thread. {@code recent} are the messages already shown in the chat. */
    public static void start(int account, long dialogId, int seconds, List<MessageObject> recent) {
        preferences().edit().putLong(account + "_" + dialogId, System.currentTimeMillis() + seconds * 1000L).apply();
        int since = ConnectionsManager.getInstance(account).getCurrentTime() - LOOK_BACK_SECONDS;
        for (MessageObject message : new ArrayList<>(recent)) {
            if (message.messageOwner != null && message.messageOwner.date >= since && message.getDialogId() == dialogId) {
                queue(account, dialogId, message);
            }
        }
    }

    public static boolean isMuted(int account, long dialogId) {
        return System.currentTimeMillis() < preferences().getLong(account + "_" + dialogId, 0);
    }

    /** Called by MessagesController for every batch of new messages. */
    public static void onNewMessages(int account, long dialogId, List<MessageObject> messages) {
        if (dialogId <= 0 || !isMuted(account, dialogId)) return;
        for (MessageObject message : messages) {
            queue(account, dialogId, message);
        }
    }

    /** Only the other side's ordinary messages: service entries such as calls and gifts stay. */
    private static void queue(int account, long dialogId, MessageObject message) {
        if (message.isOut() || message.messageOwner == null || message.messageOwner.action != null) return;
        String key = account + "_" + dialogId;
        SpamBatch batch = batches.get(key);
        if (batch == null) {
            batch = new SpamBatch();
            batches.put(key, batch);
        }
        SpamBatch pending = batch;
        if (pending.add(message.getId())) {
            // The pause also lets the open chat finish showing the messages before they are removed.
            AndroidUtilities.runOnUIThread(() -> {
                for (ArrayList<Integer> ids : pending.drain()) {
                    MessagesController.getInstance(account).deleteMessages(ids, null, null, dialogId, 0, true, 0);
                }
            }, FLUSH_DELAY);
        }
    }

    private static SharedPreferences preferences() {
        return ApplicationLoader.applicationContext.getSharedPreferences("telegram_mod_mute", Context.MODE_PRIVATE);
    }
}
