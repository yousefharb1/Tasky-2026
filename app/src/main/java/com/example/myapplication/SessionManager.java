package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "HomeCareSession";

    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_REMEMBER_ME = "remember_me";
    private static final String KEY_LOGGED_IN = "logged_in";

    private SessionManager() {
    }

    public static void saveLogin(Context context,int userId,boolean rememberMe
    ) {
        SharedPreferences preferences =context.getSharedPreferences(PREF_NAME,Context.MODE_PRIVATE);

        preferences.edit().putInt(KEY_USER_ID, userId).putBoolean(KEY_REMEMBER_ME, rememberMe).putBoolean(KEY_LOGGED_IN, true).apply();
    }

    public static int getUserId(Context context) {
        SharedPreferences preferences =
                context.getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );

        return preferences.getInt(KEY_USER_ID, -1);
    }

    public static boolean isRememberMe(Context context) {
        SharedPreferences preferences =
                context.getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );

        return preferences.getBoolean(KEY_REMEMBER_ME, false);
    }

    public static boolean isLoggedIn(Context context) {
        SharedPreferences preferences =
                context.getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );

        return preferences.getBoolean(KEY_LOGGED_IN, false)
                && getUserId(context) != -1;
    }

    public static boolean shouldAutoLogin(Context context) {
        return isLoggedIn(context) && isRememberMe(context);
    }

    public static void logout(Context context) {
        SharedPreferences preferences =
                context.getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );

        preferences.edit().clear().apply();
    }
}