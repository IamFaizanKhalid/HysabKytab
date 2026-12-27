package com.iamfaizankhalid.hysabkytab.models;

public class DescribeModel {


    int typeId;


    String title;


    private String iconName;

    public DescribeModel(int typeId, String title, String unusedDescription, String iconName) {
        this.typeId = typeId;
        this.title = title;
        this.iconName = iconName;
    }

    public String getIconName() {
        return this.iconName;
    }

    public int getValue() {
        return this.typeId;
    }

    public String getText() {
        return this.title;
    }
}
