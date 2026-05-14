package com.mevish.gramavasathi;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.ai.client.generativeai.GenerativeModel;
import com.google.ai.client.generativeai.java.GenerativeModelFutures;
import com.google.ai.client.generativeai.type.Content;
import com.google.ai.client.generativeai.type.GenerateContentResponse;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;

public class HostChecklistActivity extends AppCompatActivity {

    CheckBox cbSheets, cbWater, cbToilet, cbFood, cbWifi, cbParking, cbActivities, cbGuide;
    TextView tvScore, tvAiSuggestion;
    Button btnSaveScore, btnAddHomestay, btnGetAiTips;

    private static final String API_KEY = "AIzaSyCKpVpQ4Frl-O3lDdYVLvWihpAUxzNa1Ec";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_host_checklist);

        cbSheets = findViewById(R.id.cbSheets);
        cbWater = findViewById(R.id.cbWater);
        cbToilet = findViewById(R.id.cbToilet);
        cbFood = findViewById(R.id.cbFood);
        cbWifi = findViewById(R.id.cbWifi);
        cbParking = findViewById(R.id.cbParking);
        cbActivities = findViewById(R.id.cbActivities);
        cbGuide = findViewById(R.id.cbGuide);
        tvScore = findViewById(R.id.tvScore);
        tvAiSuggestion = findViewById(R.id.tvAiSuggestion);
        btnSaveScore = findViewById(R.id.btnSaveScore);
        btnAddHomestay = findViewById(R.id.btnAddHomestay);
        btnGetAiTips = findViewById(R.id.btnGetAiTips);

        btnSaveScore.setOnClickListener(v -> {
            int total = 8;
            int checked = 0;
            if (cbSheets.isChecked()) checked++;
            if (cbWater.isChecked()) checked++;
            if (cbToilet.isChecked()) checked++;
            if (cbFood.isChecked()) checked++;
            if (cbWifi.isChecked()) checked++;
            if (cbParking.isChecked()) checked++;
            if (cbActivities.isChecked()) checked++;
            if (cbGuide.isChecked()) checked++;

            int score = (checked * 100) / total;
            tvScore.setText("Readiness Score: " + score + "%");

            if (score == 100) {
                Toast.makeText(this, "Perfect! You are fully Guest Ready!", Toast.LENGTH_LONG).show();
            } else if (score >= 50) {
                Toast.makeText(this, "Good! Complete remaining items.", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Please complete more items.", Toast.LENGTH_LONG).show();
            }
        });

        btnAddHomestay.setOnClickListener(v -> {
            startActivity(new Intent(this, addhomestayActivity.class));
        });

        btnGetAiTips.setOnClickListener(v -> {
            getAiSuggestions();
        });
    }

    private void getAiSuggestions() {
        String unchecked = "";
        if (!cbSheets.isChecked()) unchecked += "Clean bed sheets, ";
        if (!cbWater.isChecked()) unchecked += "Safe drinking water, ";
        if (!cbToilet.isChecked()) unchecked += "Western toilet, ";
        if (!cbFood.isChecked()) unchecked += "Hygienic food, ";
        if (!cbWifi.isChecked()) unchecked += "WiFi, ";
        if (!cbParking.isChecked()) unchecked += "Parking, ";
        if (!cbActivities.isChecked()) unchecked += "Farm activities, ";
        if (!cbGuide.isChecked()) unchecked += "Cultural guide, ";

        if (unchecked.isEmpty()) {
            tvAiSuggestion.setText("You are fully ready!");
            return;
        }

        tvAiSuggestion.setText("Getting AI suggestions...");

        String prompt = "I am a rural homestay host in India. I have not yet arranged: "
                + unchecked
                + ". Give me 3 simple practical tips. Keep it short.";

        GenerativeModel gm = new GenerativeModel("gemini-2.0-flash", API_KEY);
        GenerativeModelFutures model = GenerativeModelFutures.from(gm);
        Content content = new Content.Builder().addText(prompt).build();

        ListenableFuture<GenerateContentResponse> response = model.generateContent(content);
        Futures.addCallback(response, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                String text = result.getText();
                runOnUiThread(() -> tvAiSuggestion.setText("AI Tips:\n\n" + text));
            }

            @Override
            public void onFailure(Throwable t) {
                runOnUiThread(() -> tvAiSuggestion.setText("Error: " + t.getMessage()));
            }
        }, command -> runOnUiThread(command));
    }
}