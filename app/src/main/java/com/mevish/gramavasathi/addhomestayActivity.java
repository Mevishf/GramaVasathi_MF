package com.mevish.gramavasathi;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class addhomestayActivity extends AppCompatActivity {

    EditText etHomestayName, etLocation, etDescription, etPrice;
    CheckBox cbCowMilking, cbFieldPlowing, cbLocalCooking, cbBirdwatching, cbNatureTrek;
    Button btnSubmitHomestay;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_addhomestay);

        db = FirebaseFirestore.getInstance();

        etHomestayName = findViewById(R.id.etHomestayName);
        etLocation = findViewById(R.id.etLocation);
        etDescription = findViewById(R.id.etDescription);
        etPrice = findViewById(R.id.etPrice);
        cbCowMilking = findViewById(R.id.cbCowMilking);
        cbFieldPlowing = findViewById(R.id.cbFieldPlowing);
        cbLocalCooking = findViewById(R.id.cbLocalCooking);
        cbBirdwatching = findViewById(R.id.cbBirdwatching);
        cbNatureTrek = findViewById(R.id.cbNatureTrek);
        btnSubmitHomestay = findViewById(R.id.btnSubmitHomestay);

        btnSubmitHomestay.setOnClickListener(v -> {
            String name = etHomestayName.getText().toString().trim();
            String location = etLocation.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String price = etPrice.getText().toString().trim();

            if (name.isEmpty() || location.isEmpty() || price.isEmpty()) {
                Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
                return;
            }

            String activities = "";
            if (cbCowMilking.isChecked()) activities += "Cow Milking, ";
            if (cbFieldPlowing.isChecked()) activities += "Field Plowing, ";
            if (cbLocalCooking.isChecked()) activities += "Local Cooking, ";
            if (cbBirdwatching.isChecked()) activities += "Birdwatching, ";
            if (cbNatureTrek.isChecked()) activities += "Nature Trek, ";

            if (activities.isEmpty()) {
                Toast.makeText(this, "Please select at least one activity", Toast.LENGTH_SHORT).show();
                return;
            }

            activities = activities.substring(0, activities.length() - 2);

            Map<String, Object> homestay = new HashMap<>();
            homestay.put("name", name);
            homestay.put("location", location);
            homestay.put("description", description);
            homestay.put("price", price);
            homestay.put("activities", activities);

            db.collection("homestays")
                    .add(homestay)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(this, "✅ Homestay Saved to Firebase!", Toast.LENGTH_LONG).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "❌ Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });
    }
}