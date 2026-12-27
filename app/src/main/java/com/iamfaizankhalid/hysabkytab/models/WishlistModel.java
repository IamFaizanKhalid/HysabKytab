package com.iamfaizankhalid.hysabkytab.models;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class WishlistModel {


    @SerializedName("offer_meta")
    @Expose
    private FlyerDealModel flyerDealModel;

    public FlyerDealModel getFlyerDealModel() {
        return this.flyerDealModel;
    }
}
