package com.iamfaizankhalid.hysabkytab.models.partner;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class PartnersResponse {


    @SerializedName("id")
    @Expose
    private long partnersValue;


    @SerializedName("attributes")
    @Expose
    private Attributes attributes;

    public Attributes getAttributes() {
        return this.attributes;
    }

    public long getValue() {
        return this.partnersValue;
    }

    public void setAttributes(Attributes attributes) {
        this.attributes = attributes;
    }

    public void setValue(long partnersResponseValue) {
        this.partnersValue = partnersResponseValue;
    }

    public String toString() {
        return "PartnersResponse{id=" + this.partnersValue + ", attributes=" + this.attributes + '}';
    }
}
