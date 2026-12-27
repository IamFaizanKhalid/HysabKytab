package com.iamfaizankhalid.hysabkytab.models.partner;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Data {


    @SerializedName("id")
    @Expose
    private long id;


    @SerializedName("attributes")
    @Expose
    private ImageAttributes imageAttributes;

    public ImageAttributes getImageAttributes() {
        return this.imageAttributes;
    }

    public void setImageAttributes(ImageAttributes imageAttributes) {
        this.imageAttributes = imageAttributes;
    }

    public void setValue(long id) {
        this.id = id;
    }

    public String toString() {
        return "Data{id=" + this.id + ", attributes=" + this.imageAttributes + '}';
    }
}
