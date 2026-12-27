package com.iamfaizankhalid.hysabkytab.models.partner;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Formats {


    @SerializedName("thumbnail")
    @Expose
    private Thumbnail thumbnail;


    @SerializedName("small")
    @Expose
    private Small small;

    public Thumbnail getThumbnail() {
        return this.thumbnail;
    }

    public void setThumbnail(Thumbnail thumbnail) {
        this.thumbnail = thumbnail;
    }

    public String toString() {
        return "Formats{thumbnail=" + this.thumbnail + ", small=" + this.small + '}';
    }
}
