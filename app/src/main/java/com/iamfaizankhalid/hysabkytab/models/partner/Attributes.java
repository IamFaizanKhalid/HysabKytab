package com.iamfaizankhalid.hysabkytab.models.partner;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Attributes {


    @SerializedName("Name")
    @Expose
    private String name;


    @SerializedName("PartnerImage")
    @Expose
    private PartnerImage partnerImage;

    public String getText() {
        return this.name;
    }

    public PartnerImage getPartnerImage() {
        return this.partnerImage;
    }

    public void setText(String attributesText) {
        this.name = attributesText;
    }

    public void setPartnerImage(PartnerImage partnerImage) {
        this.partnerImage = partnerImage;
    }

    public String toString() {
        return "Attributes{Name='" + this.name + "', PartnerImage=" + this.partnerImage + '}';
    }
}
