package com.seg2505.uTaste.activities;

import android.content.Context;
import android.graphics.Rect;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.utils.ShakeDetector;

/**
 * This is the base activity for all activities in the app.
 * It contains the common code for all activities.
 * - Close the keyboard when a user clicks outside of an EditText
 * - Enable EdgeToEdge (so we can draw behind the system bars; for the custom toolbar for example)
 * */
public abstract class BaseActivity extends AppCompatActivity {

    private static final int DEBUG_SHAKE_COUNT = 2;
    private ShakeDetector mShakeDetector;
    private SensorManager mSensorManager;
    private Sensor mAccelerometer;



    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this); // allows to draw behind the system bars

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            int bottomInset = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom;
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), bottomInset);
            return insets;
        });


        mSensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        mAccelerometer = mSensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        mShakeDetector = new ShakeDetector();
        mShakeDetector.setOnShakeListener(count -> {
            if(count==DEBUG_SHAKE_COUNT){
                //TODO make sure this isnt shipped in the release
                // use env var?
                onDebug();
            }
        });
    }
    protected abstract void onDebug();

    @Override
    protected void onResume() {
        super.onResume();
        mSensorManager.registerListener(mShakeDetector, mAccelerometer, SensorManager.SENSOR_DELAY_UI);
    }

    @Override
    protected void onPause() {
        mSensorManager.unregisterListener(mShakeDetector);
        super.onPause();
    }

    /**
    * Dismisses the keyboard when we click outside the focused element.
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

    /**
     * Hides the keyboard.
     * @param view The view that is currently focused.
     */
    protected void hideKeyboard(View view) {
        if (view != null) {
            InputMethodManager inputMethodManager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (inputMethodManager != null) {
                inputMethodManager.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        }
    }

}
