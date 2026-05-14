package com.mevish.gramavasathi;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

/**
 * HomestayAdapter — RecyclerView adapter for the Guest Browse screen.
 * Binds each Homestay object to item_homestay.xml card.
 *
 * Author: Mevish Fatima | USN: 1VE22CS085
 * Project: Grama-Vasathi (MindMatrix VTU Internship — Project 34)
 */
public class HomestayAdapter extends RecyclerView.Adapter<HomestayAdapter.HomestayViewHolder> {

    private Context context;
    private List<Homestay> homestayList;

    public HomestayAdapter(Context context, List<Homestay> homestayList) {
        this.context = context;
        this.homestayList = homestayList;
    }

    /** Update the list (used when search/filter is applied) */
    public void updateList(List<Homestay> newList) {
        this.homestayList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HomestayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_homestay, parent, false);
        return new HomestayViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HomestayViewHolder holder, int position) {
        Homestay h = homestayList.get(position);

        holder.tvName.setText(h.getName());
        holder.tvLocation.setText("📍 " + h.getLocation());
        holder.tvActivities.setText(h.getActivities());
        holder.tvPrice.setText(h.getPrice() + " / night");
        holder.tvRating.setText("⭐ " + h.getRating());

        // "Book Now" button → opens BookingActivity with homestay details
        holder.btnBook.setOnClickListener(v -> {
            Intent intent = new Intent(context, BookingActivity.class);
            intent.putExtra("HOMESTAY_NAME",     h.getName());
            intent.putExtra("HOMESTAY_LOCATION", h.getLocation());
            intent.putExtra("HOMESTAY_PRICE",    h.getPrice());
            intent.putExtra("HOMESTAY_RATING",   h.getRating());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return homestayList.size();
    }

    /** ViewHolder — caches the card's views to avoid repeated findViewById calls */
    static class HomestayViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvLocation, tvActivities, tvPrice, tvRating;
        Button btnBook;

        HomestayViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName       = itemView.findViewById(R.id.tvHomestayName);
            tvLocation   = itemView.findViewById(R.id.tvLocation);
            tvActivities = itemView.findViewById(R.id.tvActivities);
            tvPrice      = itemView.findViewById(R.id.tvPrice);
            tvRating     = itemView.findViewById(R.id.tvRating);
            btnBook      = itemView.findViewById(R.id.btnBook);
        }
    }
}
