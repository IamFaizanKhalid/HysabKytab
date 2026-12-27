package com.iamfaizankhalid.hysabkytab.models;

import com.google.gson.annotations.SerializedName;

public class BannerModel {


    @SerializedName("type")
    String bannerType;


    @SerializedName("banner_search")
    String bannerSearch;


    @SerializedName("img")
    private String imageUrl;


    @SerializedName("click_url")
    private String clickUrl;

    public String getBannerSearch() {
        return this.bannerSearch;
    }

    public String getClickUrl() {
        return this.clickUrl;
    }

    public String getText() {
        return this.bannerType;
    }

    public String getImageUrl() {
        return this.imageUrl;
    }
}
