package com.iamfaizankhalid.hysabkytab.models;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class FlyerDealModel {


    @SerializedName("id")
    @Expose
    private String flyerText;


    @SerializedName("flyer_id")
    @Expose
    private String flyerId;


    @SerializedName("title")
    @Expose
    private String title;


    @SerializedName("img")
    @Expose
    private String imageUrl;


    @SerializedName("original_price")
    @Expose
    private Integer originalPrice;


    @SerializedName("sale_price")
    @Expose
    private Integer salePrice;

    @SerializedName("retailer")
    private RetailerModel retailerModel;

    @SerializedName("total_views")
    private String totalViews;

    @SerializedName("total_rating")
    private String totalRating;

    @SerializedName("flyer")
    private FlyerModel flyerModel;

    @SerializedName("is_in_wishlist")
    private boolean isInWishlist;

    public String getFlyerId() {
        return this.flyerId;
    }

    public FlyerModel getFlyerModel() {
        return this.flyerModel;
    }

    public String getText() {
        return this.flyerText;
    }

    public Integer getValue() {
        return this.originalPrice;
    }

    public String getImageUrl() {
        return this.imageUrl;
    }

    public String getTitle() {
        return this.title;
    }

    public RetailerModel getRetailerModel() {
        return this.retailerModel;
    }

    public Integer getSalePrice() {
        return this.salePrice;
    }

    public String getTotalRating() {
        return this.totalRating;
    }

    public String getTotalViews() {
        return this.totalViews;
    }

    public boolean isFlag() {
        return this.isInWishlist;
    }

    public void setFlag(boolean flyerDealModelFlag) {
        this.isInWishlist = flyerDealModelFlag;
    }
}
