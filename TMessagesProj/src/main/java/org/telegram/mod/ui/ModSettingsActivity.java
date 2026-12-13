package org.telegram.mod.ui;

import android.app.TimePickerDialog;
import android.view.View;

import org.telegram.mod.camera.RoundCameraPreference;
import org.telegram.mod.folders.FolderTree;
import org.telegram.mod.notifications.QuietHours;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import org.telegram.ui.RoundVideoSettingsActivity;

import java.util.ArrayList;
import java.util.Locale;

public class ModSettingsActivity extends UniversalFragment {

    private static final int ID_CAMERA = 1;
    private static final int ID_QUALITY = 2;
    private static final int ID_RESET = 3;
    private static final int ID_FOLDERS = 4;
    private static final int ID_QUIET = 5;
    private static final int ID_QUIET_START = 6;
    private static final int ID_QUIET_END = 7;

    private static final String[] CAMERA_NAMES = {"Последняя", "Фронтальная", "Основная"};

    @Override
    protected CharSequence getTitle() {
        return "Настройки мода";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        int mode = RoundCameraPreference.get();
        String name = mode >= 0 && mode < CAMERA_NAMES.length ? CAMERA_NAMES[mode] : CAMERA_NAMES[0];
        items.add(UItem.asHeader("Папки"));
        items.add(UItem.asButton(ID_FOLDERS, "Локальные папки"));
        items.add(UItem.asShadow("Без ограничений по количеству, с вложенностью. Только на этом устройстве."));
        items.add(UItem.asHeader("Уведомления"));
        items.add(UItem.asCheck(ID_QUIET, "Тихие часы").setChecked(QuietHours.isEnabled()));
        items.add(UItem.asButton(ID_QUIET_START, "Начало", time(QuietHours.start())));
        items.add(UItem.asButton(ID_QUIET_END, "Конец", time(QuietHours.end())));
        items.add(UItem.asShadow("В тихие часы сообщения приходят без звука и вибрации. Звонки звонят как обычно."));
        items.add(UItem.asHeader("Кружки"));
        items.add(UItem.asButton(ID_CAMERA, "Камера в начале записи", name));
        items.add(UItem.asButton(ID_QUALITY, "Качество кружков"));
        items.add(UItem.asShadow("«Последняя» — как в обычном Telegram. Камеру по-прежнему можно переключить во время записи."));
        items.add(UItem.asButton(ID_RESET, "Сбросить настройки мода"));
        items.add(UItem.asShadow(null));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_CAMERA) {
            AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
            builder.setTitle("Камера в начале записи");
            builder.setItems(CAMERA_NAMES, (dialog, which) -> {
                RoundCameraPreference.set(which);
                listView.adapter.update(true);
            });
            showDialog(builder.create());
        } else if (item.id == ID_QUALITY) {
            presentFragment(new RoundVideoSettingsActivity());
        } else if (item.id == ID_FOLDERS) {
            presentFragment(new FoldersActivity(FolderTree.ROOT));
        } else if (item.id == ID_QUIET) {
            QuietHours.setEnabled(!QuietHours.isEnabled());
            listView.adapter.update(true);
        } else if (item.id == ID_QUIET_START || item.id == ID_QUIET_END) {
            boolean start = item.id == ID_QUIET_START;
            int minutes = start ? QuietHours.start() : QuietHours.end();
            showDialog(new TimePickerDialog(getParentActivity(), (picker, hour, minute) -> {
                if (start) {
                    QuietHours.setStart(hour * 60 + minute);
                } else {
                    QuietHours.setEnd(hour * 60 + minute);
                }
                listView.adapter.update(true);
            }, minutes / 60, minutes % 60, true));
        } else if (item.id == ID_RESET) {
            RoundCameraPreference.reset();
            QuietHours.reset();
            listView.adapter.update(true);
        }
    }

    private static String time(int minutes) {
        return String.format(Locale.US, "%02d:%02d", minutes / 60, minutes % 60);
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
