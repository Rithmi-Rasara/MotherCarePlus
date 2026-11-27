package com.nibm.mothercare.pregnantmother;

import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;

import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PregnancyGuideActivity extends AppCompatActivity {

 private final int PURPLE = Color.rgb(152, 90, 181);
 private final int DARK = Color.rgb(61, 48, 69);
 private final int GREY = Color.rgb(117, 106, 125);

 private LinearLayout content;

 @Override
 protected void onCreate(Bundle savedInstanceState) {
  super.onCreate(savedInstanceState);

  if (getSupportActionBar() != null) {
   getSupportActionBar().hide();
  }

  setContentView(R.layout.activity_pregnancy_guide);

  // Get guide type
  String type = getIntent().getStringExtra("guide_type");

  boolean nutrition = "nutrition".equals(type);

  // Header
  ImageView back = findViewById(R.id.btnBack);
  TextView title = findViewById(R.id.txtGuideTitle);

  back.setOnClickListener(v -> finish());

  title.setText(
          nutrition ? "Nutrition Guide" : "Exercise Guide"
  );

  // Content container
  content = findViewById(R.id.guideContent);

  // Load relevant guide from backend DB + fallback tips
  if (nutrition) {
   loadGuideFromApi(true);
  } else {
   loadGuideFromApi(false);
  }
 }

 private void loadGuideFromApi(boolean isNutrition) {
  content.removeAllViews();
  addIntro(
          isNutrition ? "🥗" : "🧘",
          isNutrition ? "Healthy Pregnancy Nutrition" : "Safe Pregnancy Exercise",
          isNutrition
                  ? "Eat a balanced diet to support your health and your baby's growth during pregnancy."
                  : "Gentle physical activity may help you stay active and support your wellbeing during pregnancy."
  );

  Call<ResponseBody> call = isNutrition
          ? RetrofitClient.getApiService().getNutritionGuide()
          : RetrofitClient.getApiService().getExerciseGuide();

  call.enqueue(new Callback<ResponseBody>() {
   @Override
   public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
    if (response.isSuccessful() && response.body() != null) {
     try {
      String raw = response.body().string();
      JSONArray arr = new JSONArray(raw);
      for (int i = 0; i < arr.length(); i++) {
       JSONObject obj = arr.getJSONObject(i);
       String itemTitle = obj.optString("title", "").trim();
       String itemDesc = obj.optString("description", "").trim();
       if (!itemTitle.isEmpty() || !itemDesc.isEmpty()) {
        addSection(
                isNutrition ? "🥑" : "🏃‍♀️",
                itemTitle.isEmpty() ? (isNutrition ? "Nutrition Tip" : "Exercise Plan") : itemTitle,
                itemDesc
        );
       }
      }
     } catch (Exception e) {
      Log.e("PregnancyGuide", "Failed to parse guide JSON", e);
     }
    }
    // Always append general built-in tips & safety notes below
    if (isNutrition) {
     showNutritionGuide();
    } else {
     showExerciseGuide();
    }
   }

   @Override
   public void onFailure(Call<ResponseBody> call, Throwable t) {
    Log.w("PregnancyGuide", "Guide API failed, showing offline tips: " + t.getMessage());
    if (isNutrition) {
     showNutritionGuide();
    } else {
     showExerciseGuide();
    }
   }
  });
 }

 // INTRO CARD
 private void addIntro(
         String emoji,
         String heading,
         String description
 ) {

  LinearLayout card = createCard();

  TextView icon = new TextView(this);
  icon.setText(emoji);
  icon.setTextSize(38);
  icon.setGravity(Gravity.CENTER);

  card.addView(icon);

  TextView title = new TextView(this);
  title.setText(heading);
  title.setTextSize(21);
  title.setTextColor(DARK);
  title.setTypeface(null, Typeface.BOLD);
  title.setGravity(Gravity.CENTER);
  title.setPadding(0, 10, 0, 8);

  card.addView(title);

  TextView desc = new TextView(this);
  desc.setText(description);
  desc.setTextSize(14);
  desc.setTextColor(GREY);
  desc.setGravity(Gravity.CENTER);
  desc.setLineSpacing(5, 1);

  card.addView(desc);

  content.addView(card);
 }

 // SECTION CARD
 private void addSection(
         String emoji,
         String heading,
         String description
 ) {

  LinearLayout card = createCard();

  LinearLayout row = new LinearLayout(this);
  row.setGravity(Gravity.CENTER_VERTICAL);

  TextView icon = new TextView(this);
  icon.setText(emoji);
  icon.setTextSize(25);

  row.addView(icon);

  TextView title = new TextView(this);
  title.setText(heading);
  title.setTextSize(17);
  title.setTextColor(PURPLE);
  title.setTypeface(null, Typeface.BOLD);
  title.setPadding(12, 0, 0, 0);

  row.addView(title);

  card.addView(row);

  TextView desc = new TextView(this);
  desc.setText(description);
  desc.setTextSize(14);
  desc.setTextColor(DARK);
  desc.setLineSpacing(6, 1);
  desc.setPadding(0, 12, 0, 0);

  card.addView(desc);

  content.addView(card);
 }

 // SAFETY NOTE CARD
 private void addSafetyNote(String text) {

  LinearLayout card = createCard();

  card.setBackground(
          roundBackground(0xFFFFF3E0)
  );

  TextView heading = new TextView(this);
  heading.setText("⚠ Important Safety Note");
  heading.setTextColor(0xFFB36B00);
  heading.setTextSize(16);
  heading.setTypeface(null, Typeface.BOLD);

  card.addView(heading);

  TextView message = new TextView(this);
  message.setText(text);
  message.setTextColor(DARK);
  message.setTextSize(13);
  message.setPadding(0, 10, 0, 0);
  message.setLineSpacing(5, 1);

  card.addView(message);

  content.addView(card);
 }

 // CREATE CARD
 private LinearLayout createCard() {

  LinearLayout card = new LinearLayout(this);

  card.setOrientation(LinearLayout.VERTICAL);
  card.setPadding(18, 18, 18, 18);

  card.setBackground(
          roundBackground(Color.WHITE)
  );

  LinearLayout.LayoutParams params =
          new LinearLayout.LayoutParams(
                  -1,
                  -2
          );

  params.bottomMargin = 14;

  card.setLayoutParams(params);
  card.setElevation(3);

  return card;
 }

 // ROUNDED BACKGROUND
 private GradientDrawable roundBackground(int color) {

  GradientDrawable bg = new GradientDrawable();

  bg.setColor(color);
  bg.setCornerRadius(20);

  return bg;
 }

 // NUTRITION GUIDE (built-in tips)
 private void showNutritionGuide() {

  addSection(
          "🍎",
          "Fruits & Vegetables",
          "Include a variety of fresh fruits and vegetables. " +
                  "Wash them thoroughly before eating."
  );

  addSection(
          "🥚",
          "Protein-rich Foods",
          "Choose well-cooked eggs, beans, lentils, fish " +
                  "and lean meat to support your baby's development."
  );

  addSection(
          "🥛",
          "Calcium-rich Foods",
          "Include pasteurized milk, yoghurt and other " +
                  "calcium-rich foods to support healthy bones."
  );

  addSection(
          "🥬",
          "Iron-rich Foods",
          "Eat leafy green vegetables, beans and lean meat. " +
                  "Vitamin C foods can help your body absorb iron."
  );

  addSection(
          "💧",
          "Stay Hydrated",
          "Drink enough clean water throughout the day. " +
                  "Your fluid needs may increase during pregnancy."
  );

  addSection(
          "🍽️",
          "Healthy Eating Habits",
          "Eat regular balanced meals. Include different " +
                  "food groups and avoid skipping meals."
  );

  addSafetyNote(
          "Avoid alcohol, raw or undercooked meat, " +
                  "unpasteurized dairy products and high-mercury fish. " +
                  "Ask your doctor or midwife about foods and " +
                  "supplements suitable for your pregnancy."
  );
 }

 // EXERCISE GUIDE (built-in tips)
 private void showExerciseGuide() {

  addSection(
          "🚶",
          "Walking",
          "Gentle walking is a simple activity. Start slowly " +
                  "and choose a comfortable pace."
  );

  addSection(
          "🧘‍♀️",
          "Prenatal Yoga",
          "Pregnancy-friendly yoga may help with relaxation " +
                  "and flexibility. Choose classes designed for pregnancy."
  );

  addSection(
          "🌬️",
          "Breathing Exercises",
          "Practice gentle breathing and relaxation. " +
                  "Avoid holding your breath during exercises."
  );

  addSection(
          "💗",
          "Pelvic Floor Exercises",
          "Gentle pelvic floor exercises may help strengthen " +
                  "the muscles that support your bladder and pelvis."
  );

  addSection(
          "💧",
          "Stay Comfortable",
          "Drink water, wear comfortable clothing and avoid " +
                  "overheating. Take breaks whenever you need them."
  );

  addSection(
          "⏱️",
          "Listen to Your Body",
          "Begin gently and avoid pushing yourself. " +
                  "Choose activities that feel comfortable."
  );

  addSafetyNote(
          "Ask your doctor or midwife before starting or " +
                  "continuing an exercise programme. Stop exercising " +
                  "and seek medical advice if you experience bleeding, " +
                  "dizziness, chest pain, severe shortness of breath, " +
                  "painful contractions or fluid leakage."
  );
 }
}