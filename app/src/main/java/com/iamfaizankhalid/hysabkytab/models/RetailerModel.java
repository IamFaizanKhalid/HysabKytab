package com.iamfaizankhalid.hysabkytab.models;

import com.google.gson.annotations.SerializedName;

public class RetailerModel {


    @SerializedName("id")
    String retailerText;


    @SerializedName("title")
    String title;


    @SerializedName("img")
    String imageUrl;


    @SerializedName("address")
    String address;


    @SerializedName("phone")
    String phone;


    @SerializedName("flyers_count")
    String flyersCount;

    public String getAddress() {
        return this.address;
    }

    public String getFlyersCount() {
        return this.flyersCount;
    }

    public String getText() {
        return this.retailerText;
    }

    public String getImageUrl() {
        return this.imageUrl;
    }

    public String getTitle() {
        return this.title;
    }

    public String getPhone() {
        return this.phone;
    }
}
