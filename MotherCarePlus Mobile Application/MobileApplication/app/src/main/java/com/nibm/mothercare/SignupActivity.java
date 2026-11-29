package com.nibm.mothercare;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SignupActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Only a Midwife or Admin can register a mother account
        Toast.makeText(
                this,
                "Self-signup is not allowed. A Midwife or Admin must register a mother account.",
                Toast.LENGTH_LONG
        ).show();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}