package com.seg2505.uTaste.utils;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

public class ShakeDetector implements SensorEventListener {

    private static final float SHAKE_THRESHOLD_GRAVITY = 2.7F;
    private int shake_ignore_time_ms = 200;
    private int shake_count_cooldown_ms = 700;

    private OnShakeListener mListener;
    private long mShakeTimestamp;
    private int mShakeCount;

    public void setOnShakeListener(OnShakeListener listener) {
        this.mListener = listener;
    }

    public interface OnShakeListener {
        void onShake(int count);
    }

    public void setShakeCountCooldown(int cooldown_ms) {
        this.shake_count_cooldown_ms = cooldown_ms;
    }
    public int getShakeCountCooldown() {
        return this.shake_count_cooldown_ms;
    }

    public void setShakeIgnoreTime(int ignore_time_ms) {
        this.shake_ignore_time_ms = ignore_time_ms;
    }
    public int getShakeIgnoreTime() {
        return this.shake_ignore_time_ms;
    }


    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // ignore
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        if (mListener != null) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            float gX = x / SensorManager.GRAVITY_EARTH;
            float gY = y / SensorManager.GRAVITY_EARTH;
            float gZ = z / SensorManager.GRAVITY_EARTH;

            float gForce = (float) Math.sqrt(gX * gX + gY * gY + gZ * gZ);

            if (gForce > SHAKE_THRESHOLD_GRAVITY) {
                final long now = System.currentTimeMillis();
                // ignore shake events too close to each other
                if (mShakeTimestamp + shake_ignore_time_ms > now) {
                    return;
                }

                // reset the shake count after some time of no shakes
                if (mShakeTimestamp + shake_count_cooldown_ms < now) {
                    mShakeCount = 0;
                }

                mShakeTimestamp = now;
                mShakeCount++;

                mListener.onShake(mShakeCount);
            }
        }
    }
}
