package com.iamfaizankhalid.hysabkytab.models.partner;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Thumbnail {


    @SerializedName("url")
    @Expose
    private String url;

    public String getText() {
        return this.url;
    }

    public void setText(String thumbnailText) {
        this.url = thumbnailText;
    }

    public String toString() {
        return "Thumbnail{Url='" + this.url + "'}";
    }
}
