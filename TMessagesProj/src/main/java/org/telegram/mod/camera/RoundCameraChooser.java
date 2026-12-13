package org.telegram.mod.camera;

import org.telegram.mod.ModText;
import org.telegram.mod.ModFlags;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;

/** Offers the camera when the record button is switched to round video, before recording starts. */
public final class RoundCameraChooser {

    private RoundCameraChooser() {
    }

    public static void onVideoModeSelected(BaseFragment fragment) {
        if (!ModFlags.is(ModFlags.ASK_ROUND_CAMERA) || fragment == null || fragment.getParentActivity() == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(fragment.getParentActivity());
        builder.setTitle(ModText.t("Камера для кружка"));
        builder.setItems(new CharSequence[]{ModText.t("Фронтальная"), ModText.t("Основная")}, (dialog, which) ->
                RoundCameraPreference.set(which == 0 ? RoundCameraPreference.FRONT : RoundCameraPreference.BACK));
        fragment.showDialog(builder.create());
    }
}
