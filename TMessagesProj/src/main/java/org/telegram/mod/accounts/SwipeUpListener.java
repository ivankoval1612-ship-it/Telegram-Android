package org.telegram.mod.accounts;

import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;

/** Swipe up on a view; taps and long presses keep working as before. */
public final class SwipeUpListener implements View.OnTouchListener {
    private float startX, startY;

    @Override
    public boolean onTouch(View view, MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            startX = event.getRawX();
            startY = event.getRawY();
        } else if (event.getActionMasked() == MotionEvent.ACTION_UP) {
            float up = startY - event.getRawY();
            if (up > AndroidUtilities.dp(24) && up > Math.abs(event.getRawX() - startX) && AccountSwitcher.next()) {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                view.cancelLongPress();
                view.setPressed(false);
                return true;
            }
        }
        return false;
    }
}
