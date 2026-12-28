package com.example.bulletinboard.data.repository;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.bulletinboard.data.model.User;

public class SessionManager {
    private static final String PREF_NAME = "bulletin_board_prefs";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_LOGIN = "login";
    private static final String KEY_FULL_NAME = "full_name";
    private static final String KEY_ROLE = "role";
    private static final String KEY_DARK_THEME = "dark_theme";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveUser(User user) {
        prefs.edit()
                .putLong(KEY_USER_ID, user.id)
                .putString(KEY_LOGIN, user.login)
                .putString(KEY_FULL_NAME, user.fullName)
                .putString(KEY_ROLE, user.role)
                .apply();
    }

    public User getCurrentUser() {
        long id = prefs.getLong(KEY_USER_ID, -1);
        if (id == -1) return null;
        return new User(
                id,
                prefs.getString(KEY_LOGIN, ""),
                prefs.getString(KEY_FULL_NAME, ""),
                prefs.getString(KEY_ROLE, "client")
        );
    }

    public void clearSession() {
        prefs.edit()
                .remove(KEY_USER_ID)
                .remove(KEY_LOGIN)
                .remove(KEY_FULL_NAME)
                .remove(KEY_ROLE)
                .apply();
    }

    public void setDarkTheme(boolean enabled) {
        prefs.edit().putBoolean(KEY_DARK_THEME, enabled).apply();
    }

    public boolean isDarkTheme() {
        return prefs.getBoolean(KEY_DARK_THEME, false);
    }
}
