package com.iamfaizankhalid.hysabkytab.models.partner;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class PartnerImage {


    @SerializedName("data")
    @Expose
    private Data partnerData;

    public Data getData() {
        return this.partnerData;
    }

    public void setData(Data partnerImageData) {
        this.partnerData = partnerImageData;
    }

    public String toString() {
        return "PartnerImage{Data=" + this.partnerData + '}';
    }
}
