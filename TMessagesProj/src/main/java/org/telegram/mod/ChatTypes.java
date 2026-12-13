package org.telegram.mod;

import org.telegram.messenger.ChatObject;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.MessagesController;
import org.telegram.mod.folders.FolderTree;
import org.telegram.tgnet.TLRPC;

/** Classifies a loaded dialog; 0 means secret chat, archive or not loaded. */
public final class ChatTypes {

    private ChatTypes() {
    }

    public static int of(MessagesController controller, long dialogId) {
        if (DialogObject.isEncryptedDialog(dialogId) || DialogObject.isFolderDialogId(dialogId)) return 0;
        if (dialogId > 0) {
            TLRPC.User user = controller.getUser(dialogId);
            if (user == null) return 0;
            return user.bot ? FolderTree.AUTO_BOTS : FolderTree.AUTO_PRIVATE;
        }
        TLRPC.Chat chat = controller.getChat(-dialogId);
        if (chat == null) return 0;
        return ChatObject.isChannelAndNotMegaGroup(chat) ? FolderTree.AUTO_CHANNELS : FolderTree.AUTO_GROUPS;
    }
}
