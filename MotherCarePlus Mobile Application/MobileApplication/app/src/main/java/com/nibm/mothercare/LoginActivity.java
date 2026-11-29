package com.nibm.mothercare;

import com.nibm.mothercare.midwife.MidwifeDashboardActivity;
import com.nibm.mothercare.pregnantmother.MotherDashboardActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "MOTHER_LOGIN";

    private TextInputEditText edtEmail;
    private TextInputEditText edtPassword;

    private MaterialButton btnLogin;

    private TextView txtSignUp;
    private TextView txtForgotPassword;

    private SharedPreferences profilePrefs;
    private boolean isLoginInProgress = false;
    private Call<LoginResponse> activeLoginCall;

    private final ActivityResultLauncher<Intent> forgotPasswordLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String resetEmail = result.getData().getStringExtra("reset_email");
                    if (resetEmail != null && !resetEmail.trim().isEmpty()) {
                        edtEmail.setText(resetEmail.trim());
                        edtPassword.setText("");
                        edtPassword.requestFocus();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager.init(this);
        SessionManager.SessionState sessionState = SessionManager.getSessionState();
        if (sessionState == SessionManager.SessionState.VALID_MOTHER
                || sessionState == SessionManager.SessionState.VALID_MIDWIFE) {
            if (SessionManager.navigateToSavedDashboard(this)) {
                return;
            }
        } else if (sessionState == SessionManager.SessionState.EXPIRED) {
            SessionManager.clear();
            Toast.makeText(
                    this,
                    "Session expired. Please sign in again.",
                    Toast.LENGTH_LONG
            ).show();
        } else if (getIntent().getBooleanExtra("session_expired", false)) {
            Toast.makeText(
                    this,
                    "Session expired. Please sign in again.",
                    Toast.LENGTH_LONG
            ).show();
        }

        setContentView(R.layout.activity_login);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        profilePrefs = getSharedPreferences(
                "mothercare_mother_profile",
                MODE_PRIVATE
        );

        // View bindings
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);

        btnLogin = findViewById(R.id.btnLogin);

        txtSignUp = findViewById(R.id.txtSignUp);
        txtForgotPassword = findViewById(R.id.txtForgotPassword);

        View logoBadge = findViewById(R.id.logoBadge);

        TextView txtWelcome = findViewById(R.id.txtWelcome);
        TextView txtSubtitle = findViewById(R.id.txtSubtitleNew);

        LinearLayout loginCard = findViewById(R.id.loginCard);

        View orbTopRight = findViewById(R.id.orbTopRight);
        View orbBottomLeft = findViewById(R.id.orbBottomLeft);
        View orbMidRight = findViewById(R.id.orbMidRight);

        // Animations
        Animation logoPop = AnimationUtils.loadAnimation(
                this, R.anim.login_logo_pop
        );

        Animation textEnter = AnimationUtils.loadAnimation(
                this, R.anim.login_text_enter
        );

        Animation cardEnter = AnimationUtils.loadAnimation(
                this, R.anim.login_card_enter
        );

        Animation orbPulse = AnimationUtils.loadAnimation(
                this, R.anim.login_orb_pulse
        );

        Animation orbPulse2 = AnimationUtils.loadAnimation(
                this, R.anim.login_orb_pulse
        );

        Animation orbPulse3 = AnimationUtils.loadAnimation(
                this, R.anim.login_orb_pulse
        );

        orbPulse2.setStartOffset(600);
        orbPulse3.setStartOffset(1200);

        logoBadge.startAnimation(logoPop);

        txtWelcome.startAnimation(textEnter);
        txtSubtitle.startAnimation(textEnter);

        loginCard.startAnimation(cardEnter);

        orbTopRight.startAnimation(orbPulse);
        orbBottomLeft.startAnimation(orbPulse2);
        orbMidRight.startAnimation(orbPulse3);

        // Login button
        btnLogin.setOnClickListener(v -> {
            if (isLoginInProgress) {
                return;
            }

            v.animate()
                    .scaleX(0.96f)
                    .scaleY(0.96f)
                    .setDuration(80)
                    .withEndAction(() ->
                            v.animate()
                                    .scaleX(1f)
                                    .scaleY(1f)
                                    .setDuration(80)
                                    .start()
                    )
                    .start();

            Log.d(TAG, "Login button clicked");

            loginUser();
        });

        // Only a Midwife or Admin can register a mother
        txtSignUp.setOnClickListener(v -> Toast.makeText(
                LoginActivity.this,
                "Self-signup is not allowed. A Midwife or Admin must register a mother account.",
                Toast.LENGTH_LONG
        ).show());

        // Forgot password
        txtForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            if (edtEmail.getText() != null) {
                String currentEmail = edtEmail.getText().toString().trim();
                if (!currentEmail.isEmpty()) {
                    intent.putExtra("email", currentEmail);
                }
            }
            forgotPasswordLauncher.launch(intent);
        });
    }

    // --------------------------------------------------
    // LOGIN
    // --------------------------------------------------

    private void loginUser() {
        if (isLoginInProgress) {
            return;
        }

        String email = edtEmail.getText() == null
                ? ""
                : edtEmail.getText().toString().trim();

        String password = edtPassword.getText() == null
                ? ""
                : edtPassword.getText().toString();

        if (TextUtils.isEmpty(email)) {

            edtEmail.setError("Please enter your email");
            edtEmail.requestFocus();

            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

            edtEmail.setError("Please enter a valid email address");
            edtEmail.requestFocus();

            return;
        }

        if (TextUtils.isEmpty(password)) {

            edtPassword.setError("Please enter your password");
            edtPassword.requestFocus();

            return;
        }

        isLoginInProgress = true;
        btnLogin.setEnabled(false);
        btnLogin.setText("Signing in...");

        LoginRequest request = new LoginRequest(email, password);

        Log.d(TAG, "Login request started");
        Log.d(TAG, "Login email: " + email);

        activeLoginCall =
                RetrofitClient.getApiService().login(request);

        activeLoginCall.enqueue(new Callback<LoginResponse>() {

            @Override
            public void onResponse(
                    Call<LoginResponse> call,
                    Response<LoginResponse> response
            ) {
                isLoginInProgress = false;
                activeLoginCall = null;
                btnLogin.setEnabled(true);
                btnLogin.setText("Sign In");

                Log.d(TAG, "HTTP Status: " + response.code());

                if (response.isSuccessful() && response.body() != null) {

                    LoginResponse result = response.body();

                    // Debug login response
                    Log.d(TAG, "Login Success: " + result.isSuccess());
                    Log.d(TAG, "Login Message: " + result.getMessage());

                    if (result.getUser() != null) {

                        Log.d(TAG, "User ID: " +
                                result.getUser().getUserId());

                        Log.d(TAG, "User Role: " +
                                result.getUser().getRole());

                    } else {

                        Log.e(TAG, "User object is NULL");
                    }

                    Log.d(TAG, "Mother ID: " + result.getMotherId());

                    if (result.isSuccess() && result.getUser() != null) {

                        User user = result.getUser();

                        String role = user.getRole();

                        boolean isMother = SessionManager.isMotherRole(role);
                        boolean isMidwife = SessionManager.isMidwifeRole(role);

                        Integer motherId = result.getMotherId();

                        Log.d(TAG, "Is Mother Account: " + isMother);

                        // Persistent login applies only to Mother and Midwife accounts
                        if (!isMother && !isMidwife) {
                            openDashboard(user, motherId);
                            return;
                        }

                        // Check Mother ID
                        if (isMother &&
                                (motherId == null || motherId <= 0)) {

                            Log.e(TAG,
                                    "Mother ID is missing from backend response");

                            Toast.makeText(
                                    LoginActivity.this,
                                    "Mother ID not found. Please contact administrator.",
                                    Toast.LENGTH_LONG
                            ).show();

                            return;
                        }

                        // Save authentication session securely for Mother or Midwife
                        String token = result.getToken();
                        if (token == null || token.trim().isEmpty()) {
                            Log.e(TAG, "Token missing from login response");
                            Toast.makeText(
                                    LoginActivity.this,
                                    "Authentication token missing. Please try again.",
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        boolean saved = SessionManager.saveAuthSession(
                                token,
                                user.getUserId(),
                                isMother ? motherId : 0,
                                role,
                                user.getName(),
                                user.getEmail()
                        );
                        if (saved) {
                            Log.d(TAG, "Encrypted auth session saved successfully");
                        } else {
                            Log.e(TAG, "Failed to persist auth session");
                        }

                        // Save profile details
                        saveUserProfile(user, motherId);

                        Log.d(TAG, "Profile saved successfully");
                        Log.d(TAG, "Saved User ID: " + user.getUserId());
                        Log.d(TAG, "Saved Mother ID: " + motherId);

                        Toast.makeText(
                                LoginActivity.this,
                                "Welcome " + user.getName(),
                                Toast.LENGTH_SHORT
                        ).show();

                        // Open dashboard
                        openDashboard(user, motherId);

                    } else {

                        String message = result.getMessage();

                        if (message == null || message.isEmpty()) {
                            message = "Login failed";
                        }

                        Log.e(TAG, "Login failed: " + message);

                        Toast.makeText(
                                LoginActivity.this,
                                message,
                                Toast.LENGTH_LONG
                        ).show();
                    }

                } else {

                    String message =
                            "Server error: HTTP " + response.code();

                    try {

                        if (response.errorBody() != null) {

                            String errorJson =
                                    response.errorBody().string();

                            Log.e(TAG, "Error response: " + errorJson);

                            LoginResponse errorResponse =
                                    new com.google.gson.Gson().fromJson(
                                            errorJson,
                                            LoginResponse.class
                                    );

                            if (errorResponse != null &&
                                    errorResponse.getMessage() != null &&
                                    !errorResponse.getMessage().isEmpty()) {

                                message = errorResponse.getMessage();
                            }
                        }

                    } catch (Exception e) {

                        Log.e(TAG, "Error reading server response", e);
                    }

                    Toast.makeText(
                            LoginActivity.this,
                            message,
                            Toast.LENGTH_LONG
                    ).show();
                }
            }

            @Override
            public void onFailure(
                    Call<LoginResponse> call,
                    Throwable t
            ) {
                isLoginInProgress = false;
                activeLoginCall = null;
                btnLogin.setEnabled(true);
                btnLogin.setText("Sign In");

                if (call.isCanceled()) {
                    return;
                }

                Log.e(TAG, "Login API connection failed", t);

                ConnectionErrorDialog.show(
                        LoginActivity.this,
                        t.getMessage(),
                        () -> loginUser()
                );
            }
        });
    }

    // --------------------------------------------------
    // SAVE USER PROFILE
    // --------------------------------------------------

    private void saveUserProfile(User user, Integer motherId) {

        String userId = String.valueOf(user.getUserId());

        SharedPreferences.Editor editor = profilePrefs.edit();

        // Current logged-in user
        editor.putString("current_user_id", userId);

        // Save actual Mother ID
        if (motherId != null && motherId > 0) {

            editor.putInt("mother_id", motherId);

            editor.putInt(
                    "mother_" + userId + "_mother_id",
                    motherId
            );

        } else {

            editor.remove("mother_id");

            editor.remove(
                    "mother_" + userId + "_mother_id"
            );
        }

        // Save user details
        editor.putString(
                "mother_" + userId + "_name",
                user.getName()
        );

        editor.putString(
                "mother_" + userId + "_email",
                user.getEmail()
        );

        editor.putString(
                "mother_" + userId + "_phone",
                user.getPhone()
        );

        editor.putString(
                "mother_" + userId + "_address",
                user.getAddress()
        );

        editor.putString(
                "mother_" + userId + "_dob",
                user.getDateOfBirth()
        );

        editor.apply();
    }

    // --------------------------------------------------
    // DASHBOARD NAVIGATION
    // --------------------------------------------------

    private void openDashboard(User user, Integer motherId) {

        Intent intent;

        String role = user.getRole();

        if (role == null) {

            Toast.makeText(
                    this,
                    "User role not found",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        switch (role.toUpperCase()) {

            case "MOTHER":
            case "PREGNANT_MOTHER":

                if (motherId == null || motherId <= 0) {

                    Toast.makeText(
                            this,
                            "Mother ID is missing",
                            Toast.LENGTH_LONG
                    ).show();

                    return;
                }

                intent = new Intent(
                        LoginActivity.this,
                        MotherDashboardActivity.class
                );

                // Pass actual Mother ID
                intent.putExtra("mother_id", motherId);

                Log.d(TAG,
                        "Passing Mother ID to Dashboard: " + motherId);

                break;

            case "MIDWIFE":

                intent = new Intent(
                        LoginActivity.this,
                        MidwifeDashboardActivity.class
                );

                break;

            case "DOCTOR":

                Toast.makeText(
                        LoginActivity.this,
                        "Doctor dashboard coming soon",
                        Toast.LENGTH_SHORT
                ).show();

                return;

            case "ADMIN":

                Toast.makeText(
                        LoginActivity.this,
                        "Admin dashboard coming soon",
                        Toast.LENGTH_SHORT
                ).show();

                return;

            default:

                Toast.makeText(
                        LoginActivity.this,
                        "Unknown user role",
                        Toast.LENGTH_SHORT
                ).show();

                return;
        }

        // Pass User details and clear auth back stack so Back from dashboard never returns to Login/GetStarted
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        intent.putExtra("user_id", user.getUserId());
        intent.putExtra("name", user.getName());
        intent.putExtra("email", user.getEmail());
        intent.putExtra("role", user.getRole());

        startActivity(intent);

        overridePendingTransition(
                android.R.anim.fade_in,
                android.R.anim.fade_out
        );

        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (activeLoginCall != null && !activeLoginCall.isCanceled()) {
            activeLoginCall.cancel();
        }
        isLoginInProgress = false;
    }
}