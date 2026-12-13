package org.telegram.mod.ui;

import org.telegram.mod.ModText;
import android.view.View;

import org.telegram.mod.ChatTypes;
import org.telegram.mod.bookmarks.BookmarkStore;
import org.telegram.mod.folders.FolderStore;
import org.telegram.mod.folders.FolderTree;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

/** Counted on the spot from the chat list on this device; nothing is collected or sent. */
public class StatsActivity extends UniversalFragment {

    @Override
    protected CharSequence getTitle() {
        return ModText.t("Статистика");
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        int people = 0, bots = 0, groups = 0, channels = 0, unreadChats = 0;
        long unreadMessages = 0;
        for (TLRPC.Dialog dialog : getMessagesController().getAllDialogs()) {
            int type = ChatTypes.of(getMessagesController(), dialog.id);
            if (type == FolderTree.AUTO_PRIVATE) people++;
            else if (type == FolderTree.AUTO_BOTS) bots++;
            else if (type == FolderTree.AUTO_GROUPS) groups++;
            else if (type == FolderTree.AUTO_CHANNELS) channels++;
            if (type != 0 && dialog.unread_count > 0) {
                unreadChats++;
                unreadMessages += dialog.unread_count;
            }
        }
        long userId = getUserConfig().getClientUserId();
        items.add(UItem.asHeader(ModText.t("Чаты")));
        row(items, ModText.t("Личные"), people);
        row(items, ModText.t("Боты"), bots);
        row(items, ModText.t("Группы"), groups);
        row(items, ModText.t("Каналы"), channels);
        row(items, ModText.t("Чатов с непрочитанным"), unreadChats);
        row(items, ModText.t("Непрочитанных сообщений"), unreadMessages);
        row(items, ModText.t("Локальных папок"), FolderStore.load(userId).all().size());
        row(items, ModText.t("Закладок"), BookmarkStore.load(userId).items().size());
        items.add(UItem.asShadow(ModText.t("Учитываются только уже загруженные чаты.")));
    }

    private static void row(ArrayList<UItem> items, String title, long value) {
        items.add(UItem.asButton(0, title, String.valueOf(value)));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
