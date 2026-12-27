package com.iamfaizankhalid.hysabkytab.models.partner;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class ImageAttributes {


    @SerializedName("name")
    @Expose
    private String name;


    @SerializedName("formats")
    @Expose
    private Formats formats;

    public Formats getFormats() {
        return this.formats;
    }

    public void setFormats(Formats formats) {
        this.formats = formats;
    }

    public void setText(String imageAttributesText) {
        this.name = imageAttributesText;
    }

    public String toString() {
        return "ImageAttributes{name='" + this.name + "', formats=" + this.formats + '}';
    }
}
