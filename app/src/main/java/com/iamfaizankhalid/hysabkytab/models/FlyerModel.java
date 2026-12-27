package com.iamfaizankhalid.hysabkytab.models;

import com.google.gson.annotations.SerializedName;

public class FlyerModel {


    @SerializedName("id")
    String flyerText;


    @SerializedName("title")
    String title;


    @SerializedName("img")
    String imageUrl;


    @SerializedName("end_date")
    long endDate;


    @SerializedName("expiry")
    long expiry;

    public long getValue() {
        return this.endDate;
    }

    public long getExpiry() {
        return this.expiry;
    }

    public String getText() {
        return this.flyerText;
    }

    public String getImageUrl() {
        return this.imageUrl;
    }

    public String getTitle() {
        return this.title;
    }
}
