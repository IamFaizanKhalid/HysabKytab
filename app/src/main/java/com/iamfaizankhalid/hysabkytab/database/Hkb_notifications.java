package com.iamfaizankhalid.hysabkytab.database;

import com.orm.SugarRecord;

public class Hkb_notifications extends SugarRecord {
    private String buttontext;
    private int codetype;
    private String createdOn;
    private String day;
    private String flex1;
    private String flex2;
    private String flex3;
    private String imageurl;
    private int isRead;
    private String message;
    private String month;
    private String title;
    private String type;
    private String url;
    private String year;

    public Hkb_notifications(int isRead, String createdOn, String day, String month, String year, String message) {
        this.isRead = isRead;
        this.createdOn = createdOn;
        this.day = day;
        this.month = month;
        this.year = year;
        this.message = message;
    }

    public String getButtontext() {
        return this.buttontext;
    }

    public int getCodetype() {
        return this.codetype;
    }

    public String getCreatedOn() {
        return this.createdOn;
    }

    public String getDay() {
        return this.day;
    }

    public String getFlex1() {
        return this.flex1;
    }

    public String getFlex2() {
        return this.flex2;
    }

    public String getFlex3() {
        return this.flex3;
    }

    public String getImageurl() {
        return this.imageurl;
    }

    public int getIsRead() {
        return this.isRead;
    }

    public String getMessage() {
        return this.message;
    }

    public String getMonth() {
        return this.month;
    }

    public int getRead() {
        return this.isRead;
    }

    public String getTitle() {
        return this.title;
    }

    public String getType() {
        return this.type;
    }

    public String getUrl() {
        return this.url;
    }

    public String getYear() {
        return this.year;
    }

    public void setButtontext(String createdOn) {
        this.buttontext = createdOn;
    }

    public void setCodetype(int codetypeValue) {
        this.codetype = codetypeValue;
    }

    public void setCreatedOn(String createdText) {
        this.createdOn = createdText;
    }

    public void setDay(String dayText) {
        this.day = dayText;
    }

    public void setFlex1(String createdOn) {
        this.flex1 = createdOn;
    }

    public void setFlex2(String createdOn) {
        this.flex2 = createdOn;
    }

    public void setFlex3(String createdOn) {
        this.flex3 = createdOn;
    }

    public void setImageurl(String imageurlText) {
        this.imageurl = imageurlText;
    }

    public void setIsRead(int readValue) {
        this.isRead = readValue;
    }

    public void setMessage(String createdOn) {
        this.message = createdOn;
    }

    public void setMonth(String monthText) {
        this.month = monthText;
    }

    public void setRead(int read) {
        this.isRead = read;
    }

    public void setTitle(String createdOn) {
        this.title = createdOn;
    }

    public void setType(String createdOn) {
        this.type = createdOn;
    }

    public void setUrl(String urlText) {
        this.url = urlText;
    }

    public void setYear(String yearText) {
        this.year = yearText;
    }

    public Hkb_notifications() {
    }
}
