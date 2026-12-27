package com.iamfaizankhalid.hysabkytab.models;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class DealModel {


    @SerializedName("deal_title")
    @Expose
    private String dealTitle;


    @SerializedName("deal_image_link")
    @Expose
    private String dealImageLink;


    @SerializedName("deal_sale_price")
    @Expose
    private Integer dealSalePrice;


    @SerializedName("deal_price")
    @Expose
    private Integer dealPrice;


    @SerializedName("deal_expiry")
    @Expose
    private long dealExpiry;


    @SerializedName("brand")
    @Expose
    private BrandModel brandModel;

    @SerializedName("impressions")
    @Expose
    private ImpressionsModel impressionsModel;

    public BrandModel getBrandModel() {
        return this.brandModel;
    }

    public long getDealExpiry() {
        return this.dealExpiry;
    }

    public String getDealImageLink() {
        return this.dealImageLink;
    }

    public Integer getDealPrice() {
        return this.dealPrice;
    }

    public Integer getValue() {
        return this.dealSalePrice;
    }

    public String getText() {
        return this.dealTitle;
    }

    public ImpressionsModel getImpressionsModel() {
        return this.impressionsModel;
    }
}
