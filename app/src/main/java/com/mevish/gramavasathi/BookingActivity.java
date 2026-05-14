package com.mevish.gramavasathi;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * BookingActivity — Screen 6
 * Collects guest details, check-in/check-out dates, and special requests.
 * Calculates the total price and confirms the booking.
 * Will integrate with Firebase Firestore for actual booking storage.
 *
 * Author: Mevish Fatima | USN: 1VE22CS085
 * Project: Grama-Vasathi (MindMatrix VTU Internship — Project 34)
 */
public class BookingActivity extends AppCompatActivity {

    // Views
    TextView tvBookingHomestayName, tvBookingLocation, tvBookingRating;
    TextView tvBookingPrice, tvNights, tvSummaryPerNight, tvSummaryNights, tvSummaryTotal;
    EditText etGuestName, etGuestPhone, etGuestEmail, etGuests, etSpecialRequests;
    Button btnCheckIn, btnCheckOut, btnConfirmBooking;

    // Homestay data passed via Intent
    String homestayName, homestayLocation, homestayPrice;
    float  homestayRating;

    // Date tracking
    Calendar checkInDate  = null;
    Calendar checkOutDate = null;
    SimpleDateFormat sdf  = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

    // Numeric price (extracted from string like "₹1,200")
    int pricePerNight = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        // ── Receive homestay details from GuestBrowseActivity ─────────
        homestayName     = getIntent().getStringExtra("HOMESTAY_NAME");
        homestayLocation = getIntent().getStringExtra("HOMESTAY_LOCATION");
        homestayPrice    = getIntent().getStringExtra("HOMESTAY_PRICE");
        homestayRating   = getIntent().getFloatExtra("HOMESTAY_RATING", 0f);

        // ── Bind views ────────────────────────────────────────────────
        tvBookingHomestayName = findViewById(R.id.tvBookingHomestayName);
        tvBookingLocation     = findViewById(R.id.tvBookingLocation);
        tvBookingRating       = findViewById(R.id.tvBookingRating);
        tvBookingPrice        = findViewById(R.id.tvBookingPrice);
        tvNights              = findViewById(R.id.tvNights);
        tvSummaryPerNight     = findViewById(R.id.tvSummaryPerNight);
        tvSummaryNights       = findViewById(R.id.tvSummaryNights);
        tvSummaryTotal        = findViewById(R.id.tvSummaryTotal);

        etGuestName         = findViewById(R.id.etGuestName);
        etGuestPhone        = findViewById(R.id.etGuestPhone);
        etGuestEmail        = findViewById(R.id.etGuestEmail);
        etGuests            = findViewById(R.id.etGuests);
        etSpecialRequests   = findViewById(R.id.etSpecialRequests);

        btnCheckIn          = findViewById(R.id.btnCheckIn);
        btnCheckOut         = findViewById(R.id.btnCheckOut);
        btnConfirmBooking   = findViewById(R.id.btnConfirmBooking);

        // ── Populate homestay summary ─────────────────────────────────
        if (homestayName != null) {
            tvBookingHomestayName.setText(homestayName);
            tvBookingLocation.setText("📍 " + homestayLocation);
            tvBookingRating.setText("⭐ " + homestayRating + " Rating");
            tvBookingPrice.setText(homestayPrice + "/night");
            tvSummaryPerNight.setText(homestayPrice);

            // Parse numeric price from "₹1,200" → 1200
            try {
                String numericStr = homestayPrice.replace("₹", "").replace(",", "").trim();
                pricePerNight = Integer.parseInt(numericStr);
            } catch (NumberFormatException e) {
                pricePerNight = 0;
            }
        }

        // ── Date Pickers ──────────────────────────────────────────────
        btnCheckIn.setOnClickListener(v -> showDatePicker(true));
        btnCheckOut.setOnClickListener(v -> showDatePicker(false));

        // ── Confirm Booking ───────────────────────────────────────────
        btnConfirmBooking.setOnClickListener(v -> confirmBooking());
    }

    /** Opens a DatePickerDialog for check-in or check-out */
    private void showDatePicker(boolean isCheckIn) {
        Calendar today = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, dayOfMonth);

                    if (isCheckIn) {
                        checkInDate = selected;
                        btnCheckIn.setText(sdf.format(selected.getTime()));
                    } else {
                        // Check-out must be after check-in
                        if (checkInDate != null && selected.before(checkInDate)) {
                            Toast.makeText(this, "⚠️ Check-out must be after check-in",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }
                        checkOutDate = selected;
                        btnCheckOut.setText(sdf.format(selected.getTime()));
                    }

                    calculateNightsAndTotal();
                },
                today.get(Calendar.YEAR),
                today.get(Calendar.MONTH),
                today.get(Calendar.DAY_OF_MONTH));

        // Prevent selecting past dates for check-in
        if (isCheckIn) {
            dialog.getDatePicker().setMinDate(today.getTimeInMillis());
        } else if (checkInDate != null) {
            dialog.getDatePicker().setMinDate(checkInDate.getTimeInMillis());
        } else {
            dialog.getDatePicker().setMinDate(today.getTimeInMillis());
        }

        dialog.show();
    }

    /** Calculates the number of nights and total price when both dates are selected */
    private void calculateNightsAndTotal() {
        if (checkInDate == null || checkOutDate == null) return;

        long diffMs = checkOutDate.getTimeInMillis() - checkInDate.getTimeInMillis();
        int nights  = (int) TimeUnit.MILLISECONDS.toDays(diffMs);

        if (nights <= 0) {
            tvNights.setText("🌙 Please choose a later check-out date");
            tvNights.setVisibility(View.VISIBLE);
            tvSummaryNights.setText("—");
            tvSummaryTotal.setText("—");
            return;
        }

        int total = pricePerNight * nights;
        tvNights.setText("🌙 Nights: " + nights);
        tvNights.setVisibility(View.VISIBLE);
        tvSummaryNights.setText(String.valueOf(nights));
        tvSummaryTotal.setText("₹" + String.format(Locale.getDefault(), "%,d", total));
    }

    /** Validates the form and submits the booking */
    private void confirmBooking() {
        String name    = etGuestName.getText().toString().trim();
        String phone   = etGuestPhone.getText().toString().trim();
        String email   = etGuestEmail.getText().toString().trim();
        String guests  = etGuests.getText().toString().trim();

        // Basic validation
        if (name.isEmpty()) {
            etGuestName.setError("Name is required");
            etGuestName.requestFocus();
            return;
        }
        if (phone.isEmpty()) {
            etGuestPhone.setError("Phone is required");
            etGuestPhone.requestFocus();
            return;
        }
        if (email.isEmpty()) {
            etGuestEmail.setError("Email is required");
            etGuestEmail.requestFocus();
            return;
        }
        if (guests.isEmpty()) {
            etGuests.setError("Number of guests required");
            etGuests.requestFocus();
            return;
        }
        if (checkInDate == null) {
            Toast.makeText(this, "⚠️ Please select a check-in date", Toast.LENGTH_SHORT).show();
            return;
        }
        if (checkOutDate == null) {
            Toast.makeText(this, "⚠️ Please select a check-out date", Toast.LENGTH_SHORT).show();
            return;
        }

        // TODO: Save to Firebase Firestore in the next phase
        // FirebaseFirestore.getInstance().collection("bookings").add(bookingData);

        Toast.makeText(this,
                "🎉 Booking Confirmed!\n" + homestayName
                        + "\nCheck-in: " + sdf.format(checkInDate.getTime())
                        + "\nCheck-out: " + sdf.format(checkOutDate.getTime()),
                Toast.LENGTH_LONG).show();

        finish(); // Go back to Browse screen
    }
}
