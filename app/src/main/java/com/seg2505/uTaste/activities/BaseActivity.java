package com.seg2505.uTaste.activities;

import android.content.Context;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.PersistableBundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

/**
 * This is the base activity for all activities in the app.
 * It contains the common code for all activities.
 * 1) Close the keyboard when a user clicks outside of an EditText
 * 2) Enable EdgeToEdge
 * */
public abstract class BaseActivity extends AppCompatActivity {

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState, @Nullable PersistableBundle persistentState) {
        super.onCreate(savedInstanceState, persistentState);

        EdgeToEdge.enable(this); // allows to draw behind the system bars

    }

    /*
    * This is to dissmis the keyboard when we click outside the focused element.
    * */
    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            View v = getCurrentFocus();
            if (v instanceof EditText) { // Where the user is typwing
                View parent = (View) v.getParent();
                Rect parentGlobalRect = new Rect();
                if (parent != null) {
                    parent.getGlobalVisibleRect(parentGlobalRect);
                }

                // check if touch is outside
                Rect editTextRect = new Rect();
                v.getGlobalVisibleRect(editTextRect);
                if (!editTextRect.contains((int) ev.getRawX(), (int) ev.getRawY())) {
                    hideKeyboard(v);
                    v.clearFocus();
                }
            }
        }
        return super.dispatchTouchEvent(ev);
    }

    protected void hideKeyboard(View view) {
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        }
    }

}
