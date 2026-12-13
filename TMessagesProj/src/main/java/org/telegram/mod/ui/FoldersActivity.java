package org.telegram.mod.ui;

import org.telegram.mod.ModText;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.FrameLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.DialogObject;
import org.telegram.mod.ChatTypes;
import org.telegram.mod.notifications.KeywordFilter;
import org.telegram.mod.folders.FolderStore;
import org.telegram.mod.folders.FolderTree;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.Components.EditTextBoldCursor;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import org.telegram.ui.DialogsActivity;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** One level of the local folder tree; FolderTree.ROOT is the list of top folders. */
public class FoldersActivity extends UniversalFragment {

    private static final int ID_CREATE = 1;
    private static final int ID_ADD_CHAT = 2;
    private static final int ID_RENAME = 3;
    private static final int ID_COLOR = 4;
    private static final int ID_AUTO = 5;
    private static final int ID_UP = 6;
    private static final int ID_DOWN = 7;
    private static final int ID_DELETE = 8;
    private static final int ID_WORDS = 9;
    private static final int ID_FOLDERS = 1000;
    private static final int ID_CHATS = 1_000_000;

    private static final int[] COLORS = {0xFF3A9BDC, 0xFFE5534B, 0xFFEF8B1C, 0xFF46B450, 0xFF9B59D0, 0xFF7A8794};
    private static final String[] COLOR_NAMES = {"Синий", "Красный", "Оранжевый", "Зелёный", "Фиолетовый", "Серый"};
    private static final int[] AUTO = {FolderTree.AUTO_PRIVATE, FolderTree.AUTO_BOTS, FolderTree.AUTO_GROUPS, FolderTree.AUTO_CHANNELS, FolderTree.ONLY_UNREAD};
    private static final String[] AUTO_NAMES = {"Личные", "Боты", "Группы", "Каналы", "Только непрочитанные"};

    private final int folderId;
    private final List<FolderTree.Folder> shownFolders = new ArrayList<>();
    private final List<Long> shownChats = new ArrayList<>();

    public FoldersActivity(int folderId) {
        this.folderId = folderId;
    }

    private long userId() {
        return getUserConfig().getClientUserId();
    }

    private FolderTree load() {
        return FolderStore.load(userId());
    }

    private void save(FolderTree tree) {
        FolderStore.save(userId(), tree);
        refresh();
    }

    private void refresh() {
        if (listView != null) listView.adapter.update(true);
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    @Override
    protected CharSequence getTitle() {
        FolderTree.Folder folder = load().get(folderId);
        return folder == null ? ModText.t("Локальные папки") : folder.name();
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        FolderTree tree = load();
        FolderTree.Folder current = tree.get(folderId);
        shownFolders.clear();
        shownFolders.addAll(tree.children(folderId));
        shownChats.clear();

        items.add(UItem.asHeader(ModText.t("Папки")));
        for (int i = 0; i < shownFolders.size(); i++) {
            FolderTree.Folder folder = shownFolders.get(i);
            items.add(UItem.asButton(ID_FOLDERS + i, dot(folder.color()), folder.name()));
        }
        items.add(UItem.asButton(ID_CREATE, ModText.t("+ Создать папку")));
        if (current == null) {
            items.add(UItem.asShadow(ModText.t("Папки хранятся только на этом устройстве. Папки Telegram и сами чаты не меняются.")));
            return;
        }
        items.add(UItem.asShadow(null));

        shownChats.addAll(chatsOf(current));
        items.add(UItem.asHeader(ModText.t("Чаты")));
        for (int i = 0; i < shownChats.size(); i++) {
            items.add(UItem.asButton(ID_CHATS + i, chatName(shownChats.get(i))));
        }
        items.add(UItem.asButton(ID_ADD_CHAT, ModText.t("+ Добавить чат")));
        items.add(UItem.asShadow(ModText.t("Долгое нажатие на чат: убрать или переместить. Автодобавление по типу видит только уже загруженные чаты.")));

        items.add(UItem.asHeader(ModText.t("Папка")));
        items.add(UItem.asButton(ID_RENAME, ModText.t("Переименовать")));
        items.add(UItem.asButton(ID_COLOR, ModText.t("Цвет")));
        items.add(UItem.asButton(ID_AUTO, ModText.t("Автодобавление по типу"), autoLabel(current.autoTypes())));
        items.add(UItem.asButton(ID_WORDS, ModText.t("Добавлять по словам в названии"), current.words().isEmpty() ? ModText.t("Нет") : current.words()));
        items.add(UItem.asButton(ID_UP, ModText.t("Поднять в списке")));
        items.add(UItem.asButton(ID_DOWN, ModText.t("Опустить в списке")));
        items.add(UItem.asButton(ID_DELETE, ModText.t("Удалить папку")).red());
        items.add(UItem.asShadow(null));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id >= ID_CHATS) {
            int index = item.id - ID_CHATS;
            if (index < shownChats.size()) presentFragment(ChatActivity.of(shownChats.get(index)));
        } else if (item.id >= ID_FOLDERS) {
            int index = item.id - ID_FOLDERS;
            if (index < shownFolders.size()) presentFragment(new FoldersActivity(shownFolders.get(index).id));
        } else if (item.id == ID_CREATE) {
            askName(ModText.t("Новая папка"), "", name -> {
                FolderTree tree = load();
                tree.create(folderId, name);
                save(tree);
            });
        } else if (item.id == ID_ADD_CHAT) {
            addChat();
        } else if (item.id == ID_RENAME) {
            askName(ModText.t("Переименовать"), String.valueOf(getTitle()), name -> {
                FolderTree tree = load();
                tree.rename(folderId, name);
                save(tree);
                actionBar.setTitle(getTitle());
            });
        } else if (item.id == ID_COLOR) {
            choose(ModText.t("Цвет папки"), ModText.all(COLOR_NAMES), which -> {
                FolderTree tree = load();
                tree.setColor(folderId, which);
                save(tree);
            });
        } else if (item.id == ID_AUTO) {
            chooseAuto();
        } else if (item.id == ID_WORDS) {
            FolderTree.Folder folder = load().get(folderId);
            if (folder != null) {
                askName(ModText.t("Слова через запятую"), folder.words(), words -> {
                    FolderTree tree = load();
                    tree.setWords(folderId, words);
                    save(tree);
                });
            }
        } else if (item.id == ID_UP || item.id == ID_DOWN) {
            FolderTree tree = load();
            tree.shift(folderId, item.id == ID_UP ? -1 : 1);
            save(tree);
        } else if (item.id == ID_DELETE) {
            AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
            builder.setTitle(ModText.t("Удалить папку?"));
            builder.setMessage(ModText.t("Вложенные папки тоже будут удалены. Чаты и переписка останутся."));
            builder.setPositiveButton(ModText.t("Удалить"), (dialog, which) -> {
                FolderTree tree = load();
                tree.delete(folderId);
                FolderStore.save(userId(), tree);
                finishFragment();
            });
            builder.setNegativeButton(ModText.t("Отмена"), null);
            showDialog(builder.create());
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        int index = item.id - ID_CHATS;
        if (index < 0 || index >= shownChats.size()) return false;
        long chatId = shownChats.get(index);
        FolderTree tree = load();
        List<FolderTree.Folder> targets = tree.all();
        for (int i = targets.size() - 1; i >= 0; i--) {
            if (targets.get(i).id == folderId) targets.remove(i);
        }
        CharSequence[] choices = new CharSequence[targets.size() + 1];
        choices[0] = ModText.t("Убрать из папки");
        for (int i = 0; i < targets.size(); i++) {
            choices[i + 1] = ModText.t("Переместить в") + " «" + targets.get(i).name() + "»";
        }
        choose(chatName(chatId), choices, which -> {
            FolderTree fresh = load();
            if (which == 0) {
                FolderTree.Folder current = fresh.get(folderId);
                if (current != null && !current.chats().contains(chatId)) {
                    showMessage(ModText.t("Этот чат попал сюда автоматически. Отключите «Автодобавление по типу»."));
                    return;
                }
                fresh.removeChat(folderId, chatId);
            } else {
                fresh.moveChat(folderId, targets.get(which - 1).id, chatId);
            }
            save(fresh);
        });
        return true;
    }

    private void addChat() {
        android.os.Bundle args = new android.os.Bundle();
        args.putBoolean("onlySelect", true);
        args.putBoolean("checkCanWrite", false);
        args.putBoolean("allowGlobalSearch", false);
        DialogsActivity picker = new DialogsActivity(args);
        picker.setDelegate((fragment, dids, message, param, notify, scheduleDate, scheduleRepeatPeriod, topicsFragment) -> {
            FolderTree tree = load();
            for (int i = 0; i < dids.size(); i++) {
                long id = dids.get(i).dialogId;
                if (!DialogObject.isEncryptedDialog(id)) tree.addChat(folderId, id);
            }
            FolderStore.save(userId(), tree);
            fragment.finishFragment();
            return true;
        });
        presentFragment(picker);
    }

    /** Chats added by hand plus loaded chats that match the folder's rules. */
    private List<Long> chatsOf(FolderTree.Folder folder) {
        Set<Long> result = new LinkedHashSet<>(folder.chats());
        int types = folder.autoTypes() & ~FolderTree.ONLY_UNREAD;
        if (types != 0 || !folder.words().isEmpty()) {
            boolean onlyUnread = (folder.autoTypes() & FolderTree.ONLY_UNREAD) != 0;
            for (TLRPC.Dialog dialog : getMessagesController().getAllDialogs()) {
                int type = ChatTypes.of(getMessagesController(), dialog.id);
                if (type == 0 || onlyUnread && dialog.unread_count == 0 && !dialog.unread_mark) continue;
                if ((types & type) != 0 || KeywordFilter.matches(folder.words(), DialogObject.getName(currentAccount, dialog.id))) {
                    result.add(dialog.id);
                }
            }
        }
        return new ArrayList<>(result);
    }

    private String chatName(long dialogId) {
        if (dialogId == userId()) return ModText.t("Избранное");
        String name = DialogObject.getName(currentAccount, dialogId);
        return name.isEmpty() ? ModText.t("Чат") + " " + dialogId : name;
    }

    private static String autoLabel(int types) {
        StringBuilder label = new StringBuilder();
        for (int i = 0; i < AUTO.length; i++) {
            if ((types & AUTO[i]) != 0) {
                if (label.length() > 0) label.append(", ");
                label.append(ModText.t(AUTO_NAMES[i]));
            }
        }
        return label.length() == 0 ? ModText.t("Выкл.") : label.toString();
    }

    private void chooseAuto() {
        FolderTree.Folder folder = load().get(folderId);
        if (folder == null) return;
        CharSequence[] choices = new CharSequence[AUTO.length];
        for (int i = 0; i < AUTO.length; i++) {
            choices[i] = ((folder.autoTypes() & AUTO[i]) != 0 ? "✓ " : "") + ModText.t(AUTO_NAMES[i]);
        }
        choose(ModText.t("Автодобавление по типу"), choices, which -> {
            FolderTree tree = load();
            tree.toggleAutoType(folderId, AUTO[which]);
            save(tree);
        });
    }

    private static GradientDrawable dot(int color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.OVAL);
        drawable.setColor(COLORS[Math.abs(color % COLORS.length)]);
        drawable.setSize(AndroidUtilities.dp(20), AndroidUtilities.dp(20));
        return drawable;
    }

    private interface Choice {
        void on(int which);
    }

    private interface Name {
        void on(String value);
    }

    private void choose(CharSequence title, CharSequence[] choices, Choice choice) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(title);
        builder.setItems(choices, (dialog, which) -> choice.on(which));
        showDialog(builder.create());
    }

    private void showMessage(CharSequence message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setMessage(message);
        builder.setPositiveButton("OK", null);
        showDialog(builder.create());
    }

    private void askName(String title, String initial, Name result) {
        EditTextBoldCursor input = new EditTextBoldCursor(getParentActivity());
        input.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        input.setTextSize(16);
        input.setSingleLine(true);
        input.setText(initial);
        input.setSelection(input.length());
        FrameLayout frame = new FrameLayout(getParentActivity());
        frame.addView(input, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 24, 0, 24, 8));
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(title);
        builder.setView(frame);
        builder.setPositiveButton(ModText.t("Сохранить"), (dialog, which) -> result.on(input.getText().toString()));
        builder.setNegativeButton(ModText.t("Отмена"), null);
        showDialog(builder.create());
        input.requestFocus();
        AndroidUtilities.runOnUIThread(() -> AndroidUtilities.showKeyboard(input), 200);
    }
}
