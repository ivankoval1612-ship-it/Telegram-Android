package org.telegram.mod.ui;

import org.telegram.mod.ModText;
import android.text.InputType;
import android.widget.FrameLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.EditTextBoldCursor;
import org.telegram.ui.Components.LayoutHelper;

final class ModDialogs {

    interface Text {
        void on(String value);
    }

    private ModDialogs() {
    }

    static void message(BaseFragment fragment, CharSequence text) {
        if (fragment.getParentActivity() == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(fragment.getParentActivity());
        builder.setMessage(text);
        builder.setPositiveButton("OK", null);
        fragment.showDialog(builder.create());
    }

    static void ask(BaseFragment fragment, String title, String initial, boolean password, Text result) {
        EditTextBoldCursor input = new EditTextBoldCursor(fragment.getParentActivity());
        input.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        input.setTextSize(16);
        input.setSingleLine(true);
        if (password) input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        input.setText(initial);
        input.setSelection(input.length());
        FrameLayout frame = new FrameLayout(fragment.getParentActivity());
        frame.addView(input, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 24, 0, 24, 8));
        AlertDialog.Builder builder = new AlertDialog.Builder(fragment.getParentActivity());
        builder.setTitle(title);
        builder.setView(frame);
        builder.setPositiveButton("OK", (dialog, which) -> result.on(input.getText().toString()));
        builder.setNegativeButton(ModText.t("Отмена"), null);
        fragment.showDialog(builder.create());
        input.requestFocus();
        AndroidUtilities.runOnUIThread(() -> AndroidUtilities.showKeyboard(input), 200);
    }
}
