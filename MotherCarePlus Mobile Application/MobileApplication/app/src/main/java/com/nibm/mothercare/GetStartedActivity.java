package com.nibm.mothercare;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class GetStartedActivity extends AppCompatActivity {

    MaterialButton btnGetStarted;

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
            Intent loginIntent = new Intent(
                    GetStartedActivity.this,
                    LoginActivity.class
            );
            loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            loginIntent.putExtra("session_expired", true);
            startActivity(loginIntent);
            overridePendingTransition(0, 0);
            finish();
            return;
        }

        setContentView(R.layout.activity_get_started);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        btnGetStarted = findViewById(R.id.btnGetStarted);

        btnGetStarted.setOnClickListener(v -> {

            Intent intent = new Intent(
                    GetStartedActivity.this,
                    LoginActivity.class
            );

            startActivity(intent);
        });
    }
}