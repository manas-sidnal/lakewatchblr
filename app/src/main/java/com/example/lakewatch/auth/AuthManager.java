package com.example.lakewatch.auth;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/** One place for everything about who is using the app. */
public class AuthManager {
    private static final String PREFS = "lakewatch_auth";
    private static final String KEY_GUEST = "guest";

    private AuthManager() {}

    /** False when google-services.json has not been added. The app then works without login. */
    public static boolean isConfigured(Context context) {
        return !FirebaseApp.getApps(context).isEmpty();
    }

    @Nullable
    public static FirebaseUser getUser(Context context) {
        return isConfigured(context) ? FirebaseAuth.getInstance().getCurrentUser() : null;
    }

    public static boolean needsLogin(Context context) {
        return isConfigured(context) && getUser(context) == null && !isGuest(context);
    }

    public static boolean isGuest(Context context) {
        return prefs(context).getBoolean(KEY_GUEST, false);
    }

    public static void setGuest(Context context, boolean guest) {
        prefs(context).edit().putBoolean(KEY_GUEST, guest).apply();
    }

    public static void signOut(Context context) {
        setGuest(context, false);
        if (isConfigured(context)) FirebaseAuth.getInstance().signOut();
    }

    /** Name saved with a report: the part of the email before "@", or "You" for guests. */
    public static String getReporterName(Context context) {
        FirebaseUser user = getUser(context);
        if (user == null || user.getEmail() == null) return "You";
        return user.getEmail().split("@")[0];
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
