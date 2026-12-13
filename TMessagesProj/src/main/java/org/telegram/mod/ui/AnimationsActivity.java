package org.telegram.mod.ui;

import org.telegram.mod.ModText;
import android.view.View;

import org.telegram.mod.animations.AnimationList;
import org.telegram.mod.animations.AnimationStore;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;
import java.util.List;

public class AnimationsActivity extends UniversalFragment {

    private static final int ID_CREATE = 1;
    private static final int ID_ITEM = 100;

    private final List<String> names = new ArrayList<>();

    @Override
    protected CharSequence getTitle() {
        return ModText.t("Анимации в чате");
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        AnimationList list = AnimationStore.load();
        names.clear();
        names.addAll(list.names());
        for (int i = 0; i < names.size(); i++) {
            items.add(UItem.asButton(ID_ITEM + i, ".anim " + names.get(i), String.valueOf(list.frames(names.get(i)).size())));
        }
        items.add(UItem.asButton(ID_CREATE, ModText.t("+ Создать анимацию")));
        items.add(UItem.asShadow(ModText.t("Напишите в чате «.anim имя». Долгое нажатие здесь удаляет анимацию. Нужны включённые команды.")));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_CREATE) {
            ModDialogs.ask(this, ModText.t("Название анимации"), "", false, name -> {
                if (name.trim().isEmpty()) return;
                ModDialogs.ask(this, ModText.t("Сколько кадров (2–20)"), "4", false, count -> {
                    int frames;
                    try {
                        frames = Integer.parseInt(count.trim());
                    } catch (NumberFormatException e) {
                        frames = 0;
                    }
                    if (frames < AnimationList.MIN_FRAMES || frames > AnimationList.MAX_FRAMES) {
                        ModDialogs.message(this, ModText.t("Нужно число от 2 до 20."));
                        return;
                    }
                    askFrame(name, frames, new ArrayList<>());
                });
            });
        } else if (item.id >= ID_ITEM && item.id - ID_ITEM < names.size()) {
            String name = names.get(item.id - ID_ITEM);
            ModDialogs.message(this, android.text.TextUtils.join("  →  ", AnimationStore.load().frames(name)));
        }
    }

    private void askFrame(String name, int total, List<String> frames) {
        ModDialogs.ask(this, ModText.t("Кадр") + " " + (frames.size() + 1) + " / " + total, "", false, value -> {
            if (value.trim().isEmpty()) {
                ModDialogs.message(this, ModText.t("Пустой кадр. Анимация не сохранена."));
                return;
            }
            frames.add(value.trim());
            if (frames.size() < total) {
                org.telegram.messenger.AndroidUtilities.runOnUIThread(() -> askFrame(name, total, frames), 250);
            } else {
                AnimationList list = AnimationStore.load();
                list.put(name, frames);
                AnimationStore.save(list);
                listView.adapter.update(true);
            }
        });
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        int index = item.id - ID_ITEM;
        if (index < 0 || index >= names.size()) return false;
        String name = names.get(index);
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(ModText.t("Удалить") + " «" + name + "»?");
        builder.setPositiveButton(ModText.t("Удалить"), (dialog, which) -> {
            AnimationList list = AnimationStore.load();
            list.remove(name);
            AnimationStore.save(list);
            listView.adapter.update(true);
        });
        builder.setNegativeButton(ModText.t("Отмена"), null);
        showDialog(builder.create());
        return true;
    }
}
