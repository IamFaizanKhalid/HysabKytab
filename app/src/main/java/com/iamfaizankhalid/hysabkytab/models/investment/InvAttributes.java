package com.iamfaizankhalid.hysabkytab.models.investment;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class InvAttributes {


    @SerializedName("Title")
    @Expose
    private String title;


    @SerializedName("Content")
    @Expose
    private String content;


    private String invText;

    public String getContent() {
        return this.content;
    }

    public String getInvText() {
        return this.invText;
    }

    public String getText() {
        return this.title;
    }

    public void setContent(String invAttributesText) {
        this.content = invAttributesText;
    }

    public void setInvText(String invAttributesText) {
        this.invText = invAttributesText;
    }

    public void setText(String invAttributesText) {
        this.title = invAttributesText;
    }

    public String toString() {
        return "InvAttributes{title='" + this.title + "', content='" + this.content + "'}";
    }
}
