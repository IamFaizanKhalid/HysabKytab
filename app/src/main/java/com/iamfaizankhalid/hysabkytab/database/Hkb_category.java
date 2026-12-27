package com.iamfaizankhalid.hysabkytab.database;

import com.orm.SugarRecord;

public class Hkb_category extends SugarRecord {
    int active;
    double balance_amount;
    String box_color;
    String box_icon;
    double budget_amount;
    String cattype;
    String descr;
    String flex1;
    String flex2;
    String flex3;
    String flex4;
    String flex5;
    String flex6;
    String glaccno;
    int is_expense;
    long parentid;
    int sync;
    int system_defined;
    String titile;
    int user_id;

    public Hkb_category() {
    }

    public int getActive() {
        return this.active;
    }

    public double getBalance_amount() {
        return this.balance_amount;
    }

    public String getBox_color() {
        return this.box_color;
    }

    public String getBox_icon() {
        return this.box_icon;
    }

    public double getBudget_amount() {
        return this.budget_amount;
    }

    public String getCattype() {
        return this.cattype;
    }

    public String getDescr() {
        return this.descr;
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

    public String getFlex4() {
        return this.flex4;
    }

    public String getGlaccno() {
        return this.glaccno;
    }

    public int getIs_expense() {
        return this.is_expense;
    }

    public long getParentid() {
        return this.parentid;
    }

    public int getSync() {
        return this.sync;
    }

    public int getSystem_defined() {
        return this.system_defined;
    }

    public String getTitile() {
        return this.titile;
    }

    public int getUser_id() {
        return this.user_id;
    }

    public void setActive(int activeValue) {
        this.active = activeValue;
    }

    public void setBalance_amount(double balanceAmount) {
        this.balance_amount = balanceAmount;
    }

    public void setBox_color(String boxColor) {
        this.box_color = boxColor;
    }

    public void setBox_icon(String boxIcon) {
        this.box_icon = boxIcon;
    }

    public void setBudget_amount(double budgetAmount) {
        this.budget_amount = budgetAmount;
    }

    public void setFlex3(String tags) {
        this.flex3 = tags;
    }

    public void setFlex4(String value) {
        this.flex4 = value;
    }

    public void setIs_expense(int isExpense) {
        this.is_expense = isExpense;
    }

    public void setParentid(long addValue) {
        this.parentid = addValue;
    }

    public void setSync(int syncValue) {
        this.sync = syncValue;
    }

    public void setSystem_defined(int systemDefined) {
        this.system_defined = systemDefined;
    }

    public void setTitile(String categoryNameText) {
        this.titile = categoryNameText;
    }

    public void setUser_id(int userId) {
        this.user_id = userId;
    }

    public String toString() {
        return "Hkb_category{titile='" + this.titile + "', parentid=" + this.parentid + ", cattype='" + this.cattype + '}';
    }

    public Hkb_category(double budgetAmount, String value, String boxIcon, String boxColor, double balanceAmount, int isExpense, int userId) {
        this.titile = value;
        this.box_icon = boxIcon;
        this.box_color = boxColor;
        this.is_expense = isExpense;
        this.user_id = userId;
        this.balance_amount = balanceAmount;
        this.budget_amount = budgetAmount;
        this.active = 1;
    }

    public Hkb_category(double budgetAmount, String value, String boxIcon, String boxColor, double balanceAmount, int isExpense, int userId, long hkbCategoryValue) {
        this.titile = value;
        this.box_icon = boxIcon;
        this.box_color = boxColor;
        this.is_expense = isExpense;
        this.user_id = userId;
        this.balance_amount = balanceAmount;
        this.budget_amount = budgetAmount;
        this.active = 1;
        this.parentid = hkbCategoryValue;
    }

    public Hkb_category(String value, double balanceAmount, String boxIcon, int hkbCategoryValue) {
        this.box_icon = boxIcon;
        setId(Long.valueOf(hkbCategoryValue));
        this.titile = value;
        this.balance_amount = balanceAmount;
    }
}
