package com.nibm.mothercare;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicBoolean;

// App class to initialize session on startup and enforce global auth state across protected screens
public class MyApplication extends Application {

    private static volatile MyApplication instance;
    private static final AtomicBoolean sessionActiveInMemory = new AtomicBoolean(true);
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final AtomicBoolean isRedirectingToLogin = new AtomicBoolean(false);
    private WeakReference<Activity> activeActivityRef = new WeakReference<>(null);

    public static MyApplication getInstance() {
        return instance;
    }

    public static void setSessionActiveInMemory(boolean active) {
        sessionActiveInMemory.set(active);
    }

    public static boolean isSessionActiveInMemory() {
        return sessionActiveInMemory.get();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        SessionManager.init(this);

        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
                activeActivityRef = new WeakReference<>(activity);
                if (isPublicActivity(activity)) {
                    if (activity instanceof LoginActivity) {
                        isRedirectingToLogin.set(false);
                    }
                    return;
                }
                enforceProtectedAccess(activity);
            }

            @Override
            public void onActivityStarted(@NonNull Activity activity) {
                activeActivityRef = new WeakReference<>(activity);
                if (!isPublicActivity(activity)) {
                    enforceProtectedAccess(activity);
                }
            }

            @Override
            public void onActivityResumed(@NonNull Activity activity) {
                activeActivityRef = new WeakReference<>(activity);
                if (activity instanceof LoginActivity) {
                    isRedirectingToLogin.set(false);
                }
            }

            @Override
            public void onActivityPaused(@NonNull Activity activity) {
            }

            @Override
            public void onActivityStopped(@NonNull Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(@NonNull Activity activity) {
                Activity current = activeActivityRef.get();
                if (current == activity) {
                    activeActivityRef.clear();
                }
            }
        });
    }

    public static void onUnauthorizedResponse() {
        MyApplication app = instance;
        if (app == null) {
            return;
        }
        app.handleUnauthorizedFromApi();
    }

    private void handleUnauthorizedFromApi() {
        String currentToken = SessionManager.getToken();
        if (currentToken == null || currentToken.trim().isEmpty()) {
            return;
        }
        if (!isRedirectingToLogin.compareAndSet(false, true)) {
            return;
        }
        SessionManager.clear();
        mainHandler.post(() -> {
            Activity current = activeActivityRef.get();
            if (current != null && (current instanceof LoginActivity || current instanceof GetStartedActivity)) {
                isRedirectingToLogin.set(false);
                return;
            }
            if (current != null && !current.isFinishing() && !current.isDestroyed()) {
                Toast.makeText(
                        current,
                        "Session expired. Please sign in again.",
                        Toast.LENGTH_LONG
                ).show();
                Intent loginIntent = new Intent(current, LoginActivity.class);
                loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                loginIntent.putExtra("session_expired", true);
                current.startActivity(loginIntent);
                current.finish();
            } else {
                Intent loginIntent = new Intent(this, LoginActivity.class);
                loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                loginIntent.putExtra("session_expired", true);
                startActivity(loginIntent);
            }
        });
    }

    private boolean isPublicActivity(Activity activity) {
        return activity instanceof GetStartedActivity
                || activity instanceof LoginActivity
                || activity instanceof ForgotPasswordActivity
                || activity instanceof SignupActivity;
    }

    private void enforceProtectedAccess(Activity activity) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        SessionManager.init(activity);
        SessionManager.SessionState state = SessionManager.getSessionState();

        String className = activity.getClass().getName();
        boolean isMotherScreen = className.startsWith("com.nibm.mothercare.pregnantmother.");
        boolean isMidwifeScreen = className.startsWith("com.nibm.mothercare.midwife.");

        boolean authorized;
        if (isMotherScreen) {
            authorized = (state == SessionManager.SessionState.VALID_MOTHER);
        } else if (isMidwifeScreen) {
            authorized = (state == SessionManager.SessionState.VALID_MIDWIFE);
        } else {
            authorized = (state == SessionManager.SessionState.VALID_MOTHER
                    || state == SessionManager.SessionState.VALID_MIDWIFE);
        }

        if (authorized) {
            return;
        }

        if (state == SessionManager.SessionState.EXPIRED) {
            SessionManager.clear();
        }

        if (!isRedirectingToLogin.compareAndSet(false, true)) {
            activity.finish();
            return;
        }

        String message = (state == SessionManager.SessionState.EXPIRED)
                ? "Session expired. Please sign in again."
                : "Please sign in to continue.";
        Toast.makeText(activity, message, Toast.LENGTH_LONG).show();

        Intent loginIntent = new Intent(activity, LoginActivity.class);
        loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        if (state == SessionManager.SessionState.EXPIRED) {
            loginIntent.putExtra("session_expired", true);
        }
        activity.startActivity(loginIntent);
        activity.finish();
    }
}
