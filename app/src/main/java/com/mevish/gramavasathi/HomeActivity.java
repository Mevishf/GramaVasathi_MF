package com.mevish.gramavasathi;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    Button btnHost, btnGuest;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        btnHost = findViewById(R.id.btnHost);
        btnGuest = findViewById(R.id.btnGuest);

        // Host flow: Checklist → Add Homestay
        btnHost.setOnClickListener(v -> {
            startActivity(new Intent(this, HostChecklistActivity.class));
        });

        // Guest flow: Browse & Book
        btnGuest.setOnClickListener(v -> {
            startActivity(new Intent(this, GuestBrowseActivity.class));
        });
    }
}