package com.nibm.mothercare;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Base64;
import android.util.Log;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.nibm.mothercare.midwife.MidwifeDashboardActivity;
import com.nibm.mothercare.pregnantmother.MotherDashboardActivity;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class SessionManager {

    public enum SessionState {
        VALID_MOTHER,
        VALID_MIDWIFE,
        EXPIRED,
        NONE
    }

    private static final String TAG = "SessionManager";
    private static final String LEGACY_PREF_NAME = "session_prefs";
    private static final String PREF_NAME = "secure_session_prefs";

    private static final String KEY_TOKEN = "jwt_token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_MOTHER_ID = "mother_id";
    private static final String KEY_ROLE = "user_role";
    private static final String KEY_NAME = "user_name";
    private static final String KEY_EMAIL = "user_email";
    private static final String KEY_TOKEN_EXPIRES_AT = "token_expires_at";
    private static final String KEY_SESSION_SAVED_AT = "session_saved_at";

    private static final String KEY_STRING_PREFIX = "str_";

    private static SharedPreferences prefs;
    private static Context appContext;

    public static synchronized void init(Context context) {
        if (context == null) {
            return;
        }
        if (appContext == null) {
            appContext = context.getApplicationContext();
        }
        if (prefs != null) {
            return;
        }
        prefs = createEncryptedPrefs(appContext);
        // Remove legacy unencrypted session file so plaintext JWTs never remain on disk
        appContext.deleteSharedPreferences(LEGACY_PREF_NAME);
    }

    @SuppressWarnings("deprecation")
    private static SharedPreferences createEncryptedPrefs(Context appContext) {
        try {
            MasterKey masterKey = new MasterKey.Builder(appContext)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();
            return EncryptedSharedPreferences.create(
                    appContext,
                    PREF_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (Exception firstError) {
            Log.w(TAG, "EncryptedSharedPreferences init failed, attempting recovery", firstError);
            try {
                appContext.deleteSharedPreferences(PREF_NAME);
                MasterKey masterKey = new MasterKey.Builder(appContext)
                        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                        .build();
                return EncryptedSharedPreferences.create(
                        appContext,
                        PREF_NAME,
                        masterKey,
                        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                );
            } catch (Exception secondError) {
                Log.e(TAG, "Falling back to private SharedPreferences for session storage", secondError);
                return appContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            }
        }
    }

    // PERSISTENT AUTH SESSION (Mother & Midwife only)
    public static boolean isMotherRole(String role) {
        if (role == null) {
            return false;
        }
        String normalized = role.trim().toUpperCase(Locale.US);
        return "MOTHER".equals(normalized) || "PREGNANT_MOTHER".equals(normalized);
    }

    public static boolean isMidwifeRole(String role) {
        return role != null && "MIDWIFE".equals(role.trim().toUpperCase(Locale.US));
    }

    public static boolean isPersistentLoginRole(String role) {
        return isMotherRole(role) || isMidwifeRole(role);
    }

    /**
     * Persists an authenticated Mother or Midwife session synchronously to encrypted storage.
     * Never stores passwords.
     */
    public static boolean saveAuthSession(
            String token,
            int userId,
            int motherId,
            String role,
            String name,
            String email
    ) {
        if (prefs == null || token == null || token.trim().isEmpty() || userId <= 0) {
            return false;
        }
        if (!isPersistentLoginRole(role)) {
            return false;
        }
        boolean motherAccount = isMotherRole(role);
        if (motherAccount && motherId <= 0) {
            return false;
        }

        String trimmedToken = token.trim();
        String normalizedRole = role.trim().toUpperCase(Locale.US);
        long expiresAtMillis = extractJwtExpirationMillis(trimmedToken);

        return prefs.edit()
                .putString(KEY_TOKEN, trimmedToken)
                .putInt(KEY_USER_ID, userId)
                .putInt(KEY_MOTHER_ID, motherAccount ? motherId : 0)
                .putString(KEY_ROLE, normalizedRole)
                .putString(KEY_NAME, name != null ? name : "")
                .putString(KEY_EMAIL, email != null ? email : "")
                .putLong(KEY_TOKEN_EXPIRES_AT, expiresAtMillis > 0 ? expiresAtMillis : 0L)
                .putLong(KEY_SESSION_SAVED_AT, System.currentTimeMillis())
                .commit();
    }

    public static SessionState getSessionState() {
        if (prefs == null) {
            return SessionState.NONE;
        }
        String token = prefs.getString(KEY_TOKEN, null);
        String role = prefs.getString(KEY_ROLE, "");
        int userId = prefs.getInt(KEY_USER_ID, -1);
        int motherId = prefs.getInt(KEY_MOTHER_ID, -1);
        long storedExpiresAt = prefs.getLong(KEY_TOKEN_EXPIRES_AT, 0L);

        return evaluateSessionState(
                token,
                role,
                userId,
                motherId,
                storedExpiresAt,
                System.currentTimeMillis()
        );
    }

    public static boolean hasValidSession() {
        SessionState state = getSessionState();
        return state == SessionState.VALID_MOTHER || state == SessionState.VALID_MIDWIFE;
    }

    public static SessionState evaluateSessionState(
            String token,
            String role,
            int userId,
            int motherId,
            long storedExpiresAt,
            long nowMillis
    ) {
        if (token == null || token.trim().isEmpty()) {
            return SessionState.NONE;
        }
        if (!isPersistentLoginRole(role) || userId <= 0) {
            return SessionState.NONE;
        }
        if (!isTokenStructurallyValid(token)) {
            return SessionState.EXPIRED;
        }
        if (isTokenExpired(token, storedExpiresAt, nowMillis)) {
            return SessionState.EXPIRED;
        }
        if (isMotherRole(role)) {
            return motherId > 0 ? SessionState.VALID_MOTHER : SessionState.NONE;
        }
        if (isMidwifeRole(role)) {
            return SessionState.VALID_MIDWIFE;
        }
        return SessionState.NONE;
    }

    public static boolean isTokenStructurallyValid(String token) {
        if (token == null) {
            return false;
        }
        String trimmed = token.trim();
        String[] parts = trimmed.split("\\.", -1);
        if (parts.length != 3 || parts[0].isEmpty() || parts[1].isEmpty() || parts[2].isEmpty()) {
            return false;
        }
        return parseJwtPayload(parts[1]) != null;
    }

    public static long extractJwtExpirationMillis(String token) {
        if (token == null) {
            return -1L;
        }
        String[] parts = token.trim().split("\\.", -1);
        if (parts.length != 3 || parts[1].isEmpty()) {
            return -1L;
        }
        JsonObject payload = parseJwtPayload(parts[1]);
        if (payload == null || !payload.has("exp") || !payload.get("exp").isJsonPrimitive()) {
            return -1L;
        }
        try {
            if (!payload.get("exp").getAsJsonPrimitive().isNumber()) {
                return -1L;
            }
            long expSeconds = payload.get("exp").getAsLong();
            return expSeconds > 0 ? expSeconds * 1000L : -1L;
        } catch (Exception e) {
            return -1L;
        }
    }

    public static boolean isTokenExpired(String token) {
        return isTokenExpired(token, 0L, System.currentTimeMillis());
    }

    public static boolean isTokenExpired(String token, long nowMillis) {
        return isTokenExpired(token, 0L, nowMillis);
    }

    public static boolean isTokenExpired(String token, long storedExpiresAt, long nowMillis) {
        long jwtExpMillis = extractJwtExpirationMillis(token);
        long effectiveExpiry = jwtExpMillis > 0 ? jwtExpMillis : storedExpiresAt;
        return effectiveExpiry > 0 && nowMillis >= effectiveExpiry;
    }

    private static JsonObject parseJwtPayload(String encodedPayload) {
        try {
            byte[] decodedBytes;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O || Build.VERSION.SDK_INT == 0) {
                decodedBytes = java.util.Base64.getUrlDecoder().decode(encodedPayload);
            } else {
                decodedBytes = Base64.decode(
                        encodedPayload,
                        Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING
                );
            }
            String json = new String(decodedBytes, StandardCharsets.UTF_8);
            return JsonParser.parseString(json).getAsJsonObject();
        } catch (Exception e) {
            return null;
        }
    }

    public static Intent createDashboardIntent(Context context) {
        if (context == null) {
            return null;
        }
        SessionState state = getSessionState();
        Intent intent;
        if (state == SessionState.VALID_MOTHER) {
            intent = new Intent(context, MotherDashboardActivity.class);
            intent.putExtra("mother_id", getMotherId());
        } else if (state == SessionState.VALID_MIDWIFE) {
            intent = new Intent(context, MidwifeDashboardActivity.class);
        } else {
            return null;
        }
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        intent.putExtra("user_id", getUserId());
        intent.putExtra("name", getName());
        intent.putExtra("email", getEmail());
        intent.putExtra("role", getRole());
        return intent;
    }

    public static boolean navigateToSavedDashboard(Activity activity) {
        if (activity == null) {
            return false;
        }
        Intent intent = createDashboardIntent(activity);
        if (intent == null) {
            return false;
        }
        activity.startActivity(intent);
        activity.overridePendingTransition(0, 0);
        activity.finish();
        return true;
    }

    // TOKEN
    public static void setToken(String token) {
        if (prefs != null) {
            long exp = extractJwtExpirationMillis(token);
            prefs.edit()
                    .putString(KEY_TOKEN, token)
                    .putLong(KEY_TOKEN_EXPIRES_AT, exp > 0 ? exp : 0L)
                    .apply();
        }
    }

    public static String getToken() {
        return prefs != null
                ? prefs.getString(KEY_TOKEN, null)
                : null;
    }

    // USER ID
    public static void setUserId(int userId) {
        if (prefs != null) {
            prefs.edit().putInt(KEY_USER_ID, userId).apply();
        }
    }

    public static int getUserId() {
        return prefs != null
                ? prefs.getInt(KEY_USER_ID, -1)
                : -1;
    }

    // MOTHER ID
    public static void setMotherId(int motherId) {
        if (prefs != null) {
            prefs.edit().putInt(KEY_MOTHER_ID, motherId).apply();
        }
    }

    public static int getMotherId() {
        return prefs != null
                ? prefs.getInt(KEY_MOTHER_ID, -1)
                : -1;
    }

    // ROLE
    public static void setRole(String role) {
        if (prefs != null) {
            prefs.edit().putString(KEY_ROLE, role).apply();
        }
    }

    public static String getRole() {
        return prefs != null
                ? prefs.getString(KEY_ROLE, "")
                : "";
    }

    // NAME
    public static void setName(String name) {
        if (prefs != null) {
            prefs.edit().putString(KEY_NAME, name).apply();
        }
    }

    public static String getName() {
        return prefs != null
                ? prefs.getString(KEY_NAME, "")
                : "";
    }

    // EMAIL
    public static void setEmail(String email) {
        if (prefs != null) {
            prefs.edit().putString(KEY_EMAIL, email).apply();
        }
    }

    public static String getEmail() {
        return prefs != null
                ? prefs.getString(KEY_EMAIL, "")
                : "";
    }

    // GENERIC STRING STORAGE
    public static void setString(String key, String value) {
        if (prefs != null) {
            prefs.edit()
                    .putString(KEY_STRING_PREFIX + key, value)
                    .apply();
        }
    }

    public static String getString(String key, String defaultValue) {
        return prefs != null
                ? prefs.getString(KEY_STRING_PREFIX + key, defaultValue)
                : defaultValue;
    }

    // CLEAR SESSION (synchronous commit so immediate app exit cannot resurrect session)
    public static void clear() {
        if (prefs != null) {
            prefs.edit().clear().commit();
        }
    }
}
