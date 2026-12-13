package org.telegram.mod.ui;

import org.telegram.mod.ModText;
import android.view.View;

import org.telegram.messenger.DialogObject;
import org.telegram.mod.bookmarks.BookmarkList;
import org.telegram.mod.bookmarks.BookmarkStore;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;
import java.util.List;

public class BookmarksActivity extends UniversalFragment {

    private final List<BookmarkList.Bookmark> shown = new ArrayList<>();

    @Override
    protected CharSequence getTitle() {
        return ModText.t("Закладки");
    }

    @Override
    public void onResume() {
        super.onResume();
        if (listView != null) listView.adapter.update(true);
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        shown.clear();
        shown.addAll(BookmarkStore.load(getUserConfig().getClientUserId()).items());
        for (int i = 0; i < shown.size(); i++) {
            BookmarkList.Bookmark b = shown.get(i);
            String chat = b.dialogId == getUserConfig().getClientUserId() ? ModText.t("Избранное") : DialogObject.getName(currentAccount, b.dialogId);
            String title = b.preview.isEmpty() ? ModText.t("Сообщение без текста") : b.preview;
            items.add(UItem.asButton(i + 1, title, chat));
        }
        items.add(UItem.asShadow(shown.isEmpty()
                ? ModText.t("Пока пусто. Нажмите на сообщение в чате и выберите «В закладки».")
                : ModText.t("Долгое нажатие — удалить закладку.")));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        int index = item.id - 1;
        if (index >= 0 && index < shown.size()) {
            presentFragment(ChatActivity.of(shown.get(index).dialogId, shown.get(index).messageId));
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        int index = item.id - 1;
        if (index < 0 || index >= shown.size()) return false;
        BookmarkList.Bookmark b = shown.get(index);
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(ModText.t("Удалить закладку?"));
        builder.setMessage(ModText.t("Само сообщение останется в чате."));
        builder.setPositiveButton(ModText.t("Удалить"), (dialog, which) -> {
            long userId = getUserConfig().getClientUserId();
            BookmarkList list = BookmarkStore.load(userId);
            list.remove(b.dialogId, b.messageId);
            BookmarkStore.save(userId, list);
            listView.adapter.update(true);
        });
        builder.setNegativeButton(ModText.t("Отмена"), null);
        showDialog(builder.create());
        return true;
    }
}
