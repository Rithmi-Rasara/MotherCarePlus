package com.nibm.mothercare.pregnantmother;

import com.nibm.mothercare.ApiService;
import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;
import com.nibm.mothercare.SessionManager;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// Feedback form activity
public class FeedbackActivity extends AppCompatActivity {

    private EditText etComments;
    private RatingBar ratingBar;
    private Button btnSend;
    private ProgressBar progress;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback);

        etComments = findViewById(R.id.etComments);
        ratingBar = findViewById(R.id.ratingBar);
        btnSend = findViewById(R.id.btnSend);
        progress = findViewById(R.id.progressFeedback);

        btnSend.setOnClickListener(v -> sendFeedback());
    }

    private void sendFeedback() {
        String comments = etComments.getText().toString().trim();
        int rating = (int) ratingBar.getRating();

        if (comments.isEmpty()) {
            Toast.makeText(this, "Please write a comment", Toast.LENGTH_SHORT).show();
            return;
        }

        progress.setVisibility(View.VISIBLE);
        Feedback fb = new Feedback(
                0,
                SessionManager.getMotherId(),
                comments,
                rating
        );
        ApiService api = RetrofitClient.getInstance().create(ApiService.class);
        api.submitFeedback(fb).enqueue(new Callback<okhttp3.ResponseBody>() {
            @Override
            public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> resp) {
                progress.setVisibility(View.GONE);
                if (resp.isSuccessful()) {
                    Toast.makeText(FeedbackActivity.this, "Thanks for your feedback!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(FeedbackActivity.this, "Failed to send", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                progress.setVisibility(View.GONE);
                Toast.makeText(FeedbackActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
