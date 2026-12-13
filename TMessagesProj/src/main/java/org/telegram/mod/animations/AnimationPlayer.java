package org.telegram.mod.animations;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Sends the first frame, then edits that message once through the remaining frames. */
public final class AnimationPlayer implements NotificationCenter.NotificationCenterDelegate {
    private static final long FRAME_DELAY = 1200;
    private static final Set<String> playing = new HashSet<>();

    private final int account;
    private final long dialogId;
    private final List<String> frames;
    private final String key;
    private boolean sent;
    private final Runnable giveUp = this::finish;

    private AnimationPlayer(int account, long dialogId, List<String> frames) {
        this.account = account;
        this.dialogId = dialogId;
        this.frames = frames;
        this.key = account + "_" + dialogId;
    }

    /** False when an animation is already running in this chat. Call on the UI thread. */
    public static boolean play(int account, long dialogId, List<String> frames) {
        AnimationPlayer player = new AnimationPlayer(account, dialogId, frames);
        if (!playing.add(player.key)) return false;
        NotificationCenter.getInstance(account).addObserver(player, NotificationCenter.messageReceivedByServer);
        AndroidUtilities.runOnUIThread(player.giveUp, 30_000);
        SendMessagesHelper.getInstance(account).sendMessage(SendMessagesHelper.SendMessageParams.of(frames.get(0), dialogId));
        return true;
    }

    @Override
    public void didReceivedNotification(int id, int currentAccount, Object... args) {
        if (sent || id != NotificationCenter.messageReceivedByServer || !(args[2] instanceof TLRPC.Message)) return;
        TLRPC.Message message = (TLRPC.Message) args[2];
        if ((Long) args[3] != dialogId || !frames.get(0).equals(message.message)) return;
        sent = true;
        NotificationCenter.getInstance(account).removeObserver(this, NotificationCenter.messageReceivedByServer);
        AndroidUtilities.cancelRunOnUIThread(giveUp);
        next((Integer) args[1], 1);
    }

    private void next(int messageId, int index) {
        if (index >= frames.size()) {
            finish();
            return;
        }
        AndroidUtilities.runOnUIThread(() -> {
            TLRPC.TL_messages_editMessage request = new TLRPC.TL_messages_editMessage();
            request.peer = MessagesController.getInstance(account).getInputPeer(dialogId);
            request.id = messageId;
            request.message = frames.get(index);
            request.flags |= 2048;
            ConnectionsManager.getInstance(account).sendRequest(request, (response, error) -> {
                if (error == null && response instanceof TLRPC.Updates) {
                    MessagesController.getInstance(account).processUpdates((TLRPC.Updates) response, false);
                }
                AndroidUtilities.runOnUIThread(() -> {
                    if (error == null) {
                        next(messageId, index + 1);
                    } else {
                        finish();
                    }
                });
            });
        }, FRAME_DELAY);
    }

    private void finish() {
        NotificationCenter.getInstance(account).removeObserver(this, NotificationCenter.messageReceivedByServer);
        AndroidUtilities.cancelRunOnUIThread(giveUp);
        playing.remove(key);
    }
}
