package com.mevish.gramavasathi;

/**
 * Homestay — data model representing one rural homestay listing.
 * Used by GuestBrowseActivity and HomestayAdapter.
 *
 * Author: Mevish Fatima | USN: 1VE22CS085
 * Project: Grama-Vasathi (MindMatrix VTU Internship — Project 34)
 */
public class Homestay {

    private String name;        // e.g. "Sunrise Farmhouse"
    private String location;    // e.g. "Kodagu, Karnataka"
    private String activities;  // e.g. "Cow Milking, Local Cooking"
    private String price;       // e.g. "₹1,200"
    private float rating;       // e.g. 4.5f

    public Homestay(String name, String location, String activities, String price, float rating) {
        this.name = name;
        this.location = location;
        this.activities = activities;
        this.price = price;
        this.rating = rating;
    }

    public String getName()       { return name; }
    public String getLocation()   { return location; }
    public String getActivities() { return activities; }
    public String getPrice()      { return price; }
    public float  getRating()     { return rating; }
}
