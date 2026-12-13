package org.telegram.mod.ui;

import android.view.View;

import org.telegram.mod.camera.RoundCameraPreference;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import org.telegram.ui.RoundVideoSettingsActivity;

import java.util.ArrayList;

public class ModSettingsActivity extends UniversalFragment {

    private static final int ID_CAMERA = 1;
    private static final int ID_QUALITY = 2;
    private static final int ID_RESET = 3;

    private static final String[] CAMERA_NAMES = {"Последняя", "Фронтальная", "Основная"};

    @Override
    protected CharSequence getTitle() {
        return "Настройки мода";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        int mode = RoundCameraPreference.get();
        String name = mode >= 0 && mode < CAMERA_NAMES.length ? CAMERA_NAMES[mode] : CAMERA_NAMES[0];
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
        } else if (item.id == ID_RESET) {
            RoundCameraPreference.reset();
            listView.adapter.update(true);
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
