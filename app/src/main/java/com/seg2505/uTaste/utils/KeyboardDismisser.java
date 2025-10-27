package com.seg2505.uTaste.utils;

import android.app.Activity;
import android.graphics.Rect;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.Toast;

import java.util.List;

public class KeyboardDismisser {
    //TODO find a scalable solution for dialogs

    private final Activity activity;
    private final List<View> dismissTargets;

    public KeyboardDismisser(Activity activity, List<View> dismissTargets) {
        this.activity = activity;
        this.dismissTargets = dismissTargets;
        setupDismissListeners();
    }

    private void setupDismissListeners() {
        for (View target : dismissTargets) {
            target.setClickable(true);
            target.setFocusable(true);
            target.setOnTouchListener((v, event) -> {

                if (event.getAction() == MotionEvent.ACTION_UP) {
                    hideKeyboardIfFocusOutside(v, (int) event.getRawX(), (int) event.getRawY());
                    v.performClick();
                }
                return false;
            });
        }
    }


    private void hideKeyboardIfFocusOutside(View t, int rawX, int rawY) {
        View focused = activity.getCurrentFocus();
        if (focused instanceof EditText) {
            Rect rect = new Rect();
            focused.getGlobalVisibleRect(rect);

            // hide if touch is outside
            if (!rect.contains(rawX, rawY)) {
                hideKeyboard(focused);
                focused.clearFocus();
            }
        }
    }

    private void hideKeyboard(View view) {
        if (view == null) return;
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
}
