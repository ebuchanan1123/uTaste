package com.seg2505.uTaste.utils;

import android.util.Log;

import androidx.annotation.DrawableRes;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.Role;
import com.seg2505.uTaste.data.User;

public class UserHelpers {
    public static final String DEFAULT_ADMIN_PASSWORD  = "admin_pwd";
    public static final String DEFAULT_CHEF_PASSWORD   = "chef_pwd";
    public static final String DEFAULT_WAITER_PASSWORD = "waiter_pwd";
    public static final String DEFAULT_PASSWORD = "default";


    private static final @DrawableRes int[] WAITER_PFP_IMAGES = {
            R.drawable.waiter_girl,
            R.drawable.waiter_guy,
            R.drawable.waiter_girl2,
            R.drawable.waiter_guy2,
            R.drawable.waiter_girl3,
            R.drawable.waiter_guy3,
            R.drawable.waiter_guy4,

    };
    private static final @DrawableRes int[] ADMIN_PFP_IMAGES = {
            R.drawable.king,
            R.drawable.koopatroopa,
            R.drawable.tux,
            R.drawable.duck,

    };
    private static final @DrawableRes int[] CHEF_PFP_IMAGES = {
            R.drawable.chef,
            R.drawable.chef4,
            R.drawable.chef2,
            R.drawable.chef3,

    };

    public static @DrawableRes int getRandomPfp(Role role){

        @DrawableRes int[] pfp_imgs = getProfileImgsOfRole(role);

        return pfp_imgs[(int)(Math.random() * (pfp_imgs.length))];

    }

    public static @DrawableRes int[] getProfileImgsOfRole(Role role){
        switch (role){
            case WAITER:
                return WAITER_PFP_IMAGES;
            case ADMIN:
                return ADMIN_PFP_IMAGES;
            case CHEF:
                return CHEF_PFP_IMAGES;
            default:
                throw new IllegalArgumentException("Unknown role: " + role);
        }
    }

    public static @DrawableRes int getNextPfp(int currentPfpResId , Role role){
        @DrawableRes int[] pfp_imgs = getProfileImgsOfRole(role);


        int index = -1;
        for (int i = 0; i < pfp_imgs.length; i++) {
            if (pfp_imgs[i] == currentPfpResId) {
                index = i;
                break;
            }
        }

        if (index == -1) {
            // shouldnt happen
            Log.e("getNextPfp()","getNextPfp: currentPfpResId not found in pfp_imgs");
            return pfp_imgs[0];
        }

        if (index == pfp_imgs.length - 1) {
            return pfp_imgs[0];
        } else {
            return pfp_imgs[index + 1];
        }


    }

    public static @DrawableRes int getNextPfp(User user){

        @DrawableRes int currentPfpResId = user.getPfpResId();
        Role role = user.getRole();
        return getNextPfp(currentPfpResId, role);

    }

    public static String getDefaultPassword(Role role) {
        switch (role) {
            case ADMIN:  return DEFAULT_ADMIN_PASSWORD;
            case CHEF:   return DEFAULT_CHEF_PASSWORD;
            case WAITER: return DEFAULT_WAITER_PASSWORD;
            default:     return DEFAULT_PASSWORD;
        }
    }
}
