package com.iamfaizankhalid.hysabkytab.database;

import com.orm.SugarRecord;

public class Hkb_goal extends SugarRecord {
    int active;
    String actual_end_date;
    double amount;
    String created_on;
    String currency;
    String description;
    String flex1;
    String flex2;
    String flex3;
    String flex4;
    String flex5;
    String flex6;
    String goaltype;
    String icon;
    int sync;
    String tags;
    String target_end_date;
    String title;

    public Hkb_goal(String value, String hkbGoalValue, double hkbGoalAmount, String currency, String targetEndDate, String createdOn) {
        this.goaltype = value;
        this.title = hkbGoalValue;
        this.amount = hkbGoalAmount;
        this.currency = currency;
        this.target_end_date = targetEndDate;
        this.created_on = createdOn;
    }

    public int getActive() {
        return this.active;
    }

    public String getActual_end_date() {
        return this.actual_end_date;
    }

    public double getAmount() {
        return this.amount;
    }

    public String getCreated_on() {
        return this.created_on;
    }

    public String getCurrency() {
        return this.currency;
    }

    public String getDescription() {
        return this.description;
    }

    public String getFlex1() {
        return this.flex1;
    }

    public String getFlex2() {
        return this.flex2;
    }

    public String getGoaltype() {
        return this.goaltype;
    }

    public String getIcon() {
        return this.icon;
    }

    public int getSync() {
        return this.sync;
    }

    public String getTags() {
        return this.tags;
    }

    public String getTarget_end_date() {
        return this.target_end_date;
    }

    public String getTitle() {
        return this.title;
    }

    public void setActive(int activeValue) {
        this.active = activeValue;
    }

    public void setActual_end_date(String actualEndDate) {
        this.actual_end_date = actualEndDate;
    }

    public void setAmount(double hkbGoalAmount) {
        this.amount = hkbGoalAmount;
    }

    public void setCreated_on(String createdOn) {
        this.created_on = createdOn;
    }

    public void setCurrency(String userCurrecny) {
        this.currency = userCurrecny;
    }

    public void setDescription(String descriptionText) {
        this.description = descriptionText;
    }

    public void setFlex1(String value) {
        this.flex1 = value;
    }

    public void setFlex2(String value) {
        this.flex2 = value;
    }

    public void setGoaltype(String goaltypeText) {
        this.goaltype = goaltypeText;
    }

    public void setIcon(String personalInactive) {
        this.icon = personalInactive;
    }

    public void setSync(int syncValue) {
        this.sync = syncValue;
    }

    public void setTags(String tagsText) {
        this.tags = tagsText;
    }

    public void setTarget_end_date(String targetEndDate) {
        this.target_end_date = targetEndDate;
    }

    public void setTitle(String goalNameText) {
        this.title = goalNameText;
    }

    public String toString() {
        return "Hkb_goal{title='" + this.title + "', amount=" + this.amount + ", flex1='" + this.flex1 + "', flex2='" + this.flex2 + "', flex3='" + this.flex3 + "', flex4='" + this.flex4 + "', flex5='" + this.flex5 + "', flex6='" + this.flex6 + "'}";
    }

    public Hkb_goal() {
    }
}
