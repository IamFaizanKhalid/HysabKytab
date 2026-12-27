package com.iamfaizankhalid.hysabkytab.models;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class WishlistDealModel {


    @SerializedName("offer_meta")
    @Expose
    private DealModel dealModel;

    public DealModel getDealModel() {
        return this.dealModel;
    }
}
