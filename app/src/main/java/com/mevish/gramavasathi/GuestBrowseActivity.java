package com.mevish.gramavasathi;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

/**
 * GuestBrowseActivity — Screen 5
 * Allows guests to browse, search, and filter rural homestays.
 * Tapping "Book Now" on a card opens BookingActivity.
 * Tapping "🤖 AI" opens the AI assistant for recommendation help.
 *
 * Author: Mevish Fatima | USN: 1VE22CS085
 * Project: Grama-Vasathi (MindMatrix VTU Internship — Project 34)
 */
public class GuestBrowseActivity extends AppCompatActivity {

    RecyclerView recyclerHomestays;
    HomestayAdapter adapter;
    EditText etSearch;
    TextView tvResultCount;
    Button btnFilterAll, btnFilterCow, btnFilterCooking, btnFilterBird, btnFilterTrek, btnFilterPlowing;
    Button btnAiAssist;

    // Master list (never filtered — always complete)
    List<Homestay> allHomestays = new ArrayList<>();
    // Currently displayed list
    List<Homestay> displayList  = new ArrayList<>();

    // Active filter tag (empty = show all)
    String activeFilter = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_guest_browse);

        // ── Bind views ────────────────────────────────────────────────
        etSearch        = findViewById(R.id.etSearch);
        tvResultCount   = findViewById(R.id.tvResultCount);
        recyclerHomestays = findViewById(R.id.recyclerHomestays);
        btnFilterAll    = findViewById(R.id.btnFilterAll);
        btnFilterCow    = findViewById(R.id.btnFilterCow);
        btnFilterCooking = findViewById(R.id.btnFilterCooking);
        btnFilterBird   = findViewById(R.id.btnFilterBird);
        btnFilterTrek   = findViewById(R.id.btnFilterTrek);
        btnFilterPlowing = findViewById(R.id.btnFilterPlowing);
        btnAiAssist     = findViewById(R.id.btnAiAssist);

        // ── Seed sample data (replace with Firebase later) ────────────
        loadSampleData();

        // ── RecyclerView setup ────────────────────────────────────────
        adapter = new HomestayAdapter(this, displayList);
        recyclerHomestays.setLayoutManager(new LinearLayoutManager(this));
        recyclerHomestays.setAdapter(adapter);
        updateCount();

        // ── Search bar live filtering ─────────────────────────────────
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int st, int b, int c) {
                applyFilters(s.toString().trim());
            }
        });

        // ── Filter button clicks ──────────────────────────────────────
        btnFilterAll.setOnClickListener(v -> {
            activeFilter = "";
            applyFilters(etSearch.getText().toString().trim());
            highlightFilter(btnFilterAll);
        });
        btnFilterCow.setOnClickListener(v -> {
            activeFilter = "Cow Milking";
            applyFilters(etSearch.getText().toString().trim());
            highlightFilter(btnFilterCow);
        });
        btnFilterCooking.setOnClickListener(v -> {
            activeFilter = "Cooking";
            applyFilters(etSearch.getText().toString().trim());
            highlightFilter(btnFilterCooking);
        });
        btnFilterBird.setOnClickListener(v -> {
            activeFilter = "Birdwatching";
            applyFilters(etSearch.getText().toString().trim());
            highlightFilter(btnFilterBird);
        });
        btnFilterTrek.setOnClickListener(v -> {
            activeFilter = "Trek";
            applyFilters(etSearch.getText().toString().trim());
            highlightFilter(btnFilterTrek);
        });
        btnFilterPlowing.setOnClickListener(v -> {
            activeFilter = "Field Plowing";
            applyFilters(etSearch.getText().toString().trim());
            highlightFilter(btnFilterPlowing);
        });

        // ── AI Assistant ──────────────────────────────────────────────
        btnAiAssist.setOnClickListener(v -> {
            startActivity(new Intent(this, AiAssistantActivity.class));
        });
    }

    /**
     * Applies both the search text and the active category filter together.
     * A homestay passes if:
     *   • its name or location contains the search query (case-insensitive), AND
     *   • its activities contain the active filter keyword (if one is set).
     */
    private void applyFilters(String query) {
        displayList.clear();
        for (Homestay h : allHomestays) {
            boolean matchesSearch = query.isEmpty()
                    || h.getName().toLowerCase().contains(query.toLowerCase())
                    || h.getLocation().toLowerCase().contains(query.toLowerCase())
                    || h.getActivities().toLowerCase().contains(query.toLowerCase());

            boolean matchesFilter = activeFilter.isEmpty()
                    || h.getActivities().toLowerCase().contains(activeFilter.toLowerCase());

            if (matchesSearch && matchesFilter) {
                displayList.add(h);
            }
        }
        adapter.updateList(displayList);
        updateCount();
    }

    private void updateCount() {
        tvResultCount.setText("Showing " + displayList.size() + " homestay"
                + (displayList.size() == 1 ? "" : "s"));
    }

    /** Highlights the active filter button (purple) and resets others (light purple) */
    private void highlightFilter(Button selected) {
        Button[] all = {btnFilterAll, btnFilterCow, btnFilterCooking,
                         btnFilterBird, btnFilterTrek, btnFilterPlowing};
        for (Button b : all) {
            b.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            b == selected ? 0xFF4A235A : 0xFFE8D5F5));
            b.setTextColor(b == selected ? 0xFFFFFFFF : 0xFF4A235A);
        }
    }

    /** Sample homestay data — will be replaced by Firebase Firestore later */
    private void loadSampleData() {
        allHomestays.add(new Homestay(
                "Sunrise Farmhouse",
                "Kodagu, Karnataka",
                "🐄 Cow Milking  🍳 Local Cooking",
                "₹1,200", 4.5f));

        allHomestays.add(new Homestay(
                "Green Valley Stay",
                "Chikmagalur, Karnataka",
                "🐦 Birdwatching  🥾 Nature Trek",
                "₹950", 4.2f));

        allHomestays.add(new Homestay(
                "Namma Ooru Homestay",
                "Hassan, Karnataka",
                "🌾 Field Plowing  🍳 Local Cooking",
                "₹800", 4.0f));

        allHomestays.add(new Homestay(
                "Misty Meadows",
                "Wayanad, Kerala",
                "🐄 Cow Milking  🐦 Birdwatching  🥾 Nature Trek",
                "₹1,500", 4.8f));

        allHomestays.add(new Homestay(
                "Paddy Fields Retreat",
                "Mandya, Karnataka",
                "🌾 Field Plowing  🐄 Cow Milking",
                "₹700", 3.9f));

        allHomestays.add(new Homestay(
                "Areca Shade Villa",
                "Shimoga, Karnataka",
                "🍳 Local Cooking  🥾 Nature Trek",
                "₹1,100", 4.3f));

        // Copy all to display list
        displayList.addAll(allHomestays);
    }
}