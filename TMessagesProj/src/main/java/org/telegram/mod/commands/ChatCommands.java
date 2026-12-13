package org.telegram.mod.commands;

import org.telegram.mod.ModText;
import android.widget.Toast;

import org.telegram.messenger.DialogObject;
import org.telegram.mod.ModFlags;
import org.telegram.mod.animations.AnimationPlayer;
import org.telegram.mod.animations.AnimationStore;
import org.telegram.mod.antispam.SpamMute;
import org.telegram.ui.ChatActivity;

import java.util.List;

public final class ChatCommands {

    private ChatCommands() {
    }

    /** True when the text was a mod command and must not be sent as a message. */
    public static boolean handle(ChatActivity chat, long dialogId, CharSequence text) {
        if (!ModFlags.is(ModFlags.COMMANDS) || chat == null || chat.getParentActivity() == null
                || chat.getChatMode() != 0 || chat.isThreadChat() || DialogObject.isEncryptedDialog(dialogId)) {
            return false;
        }
        String value = String.valueOf(text);
        int account = chat.getCurrentAccount();
        int seconds = CommandParser.muteSeconds(value);
        if (seconds > 0) {
            if (dialogId < 0 || dialogId == chat.getUserConfig().getClientUserId()) {
                toast(chat, ModText.t("Команда .mute работает только в личном чате с собеседником"));
            } else {
                SpamMute.start(account, dialogId, seconds, chat.messages);
                toast(chat, ModText.t("Без звука, сообщения удаляются у обоих. Секунд") + ": " + seconds);
            }
            return true;
        }
        String name = CommandParser.animationName(value);
        if (name != null) {
            List<String> frames = AnimationStore.load().frames(name);
            if (frames == null) {
                toast(chat, ModText.t("Нет анимации") + " «" + name + "»");
            } else if (!AnimationPlayer.play(account, dialogId, frames)) {
                toast(chat, ModText.t("В этом чате анимация уже идёт"));
            }
            return true;
        }
        return false;
    }

    private static void toast(ChatActivity chat, String text) {
        Toast.makeText(chat.getParentActivity(), text, Toast.LENGTH_SHORT).show();
    }
}
