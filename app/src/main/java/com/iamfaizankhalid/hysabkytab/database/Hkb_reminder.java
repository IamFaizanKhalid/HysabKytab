package com.iamfaizankhalid.hysabkytab.database;

import com.orm.SugarRecord;

public class Hkb_reminder extends SugarRecord {
    long accountid;
    double amount;
    long categoryid;
    String createdon;
    String flex;
    String flex1;
    String flex2;
    String flex3;
    int isexpense;
    String recurring;
    String rmdate;
    int rmday;
    int rmhours;
    int rmminutes;
    int rmmonth;
    String rmtime;
    int rmyear;
    String title;
    String vchtype;

    public long getAccountid() {
        return this.accountid;
    }

    public int getActive() {
        return this.isexpense;
    }

    public double getAmount() {
        return this.amount;
    }

    public long getCategoryid() {
        return this.categoryid;
    }

    public String getCreatedon() {
        return this.createdon;
    }

    public String getDate() {
        return this.rmdate;
    }

    public String getFlex() {
        return this.flex;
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

    public int getIsexpense() {
        return this.isexpense;
    }

    public String getRecurring() {
        return this.recurring;
    }

    public String getRmdate() {
        return this.rmdate;
    }

    public int getRmday() {
        return this.rmday;
    }

    public int getRmhours() {
        return this.rmhours;
    }

    public int getRmminutes() {
        return this.rmminutes;
    }

    public int getRmmonth() {
        return this.rmmonth;
    }

    public String getRmtime() {
        return this.rmtime;
    }

    public int getRmyear() {
        return this.rmyear;
    }

    public String getTime() {
        return this.rmtime;
    }

    public String getTitle() {
        return this.title;
    }

    public String getVchtype() {
        return this.vchtype;
    }

    public void setAccountid(long selectedAccountId) {
        this.accountid = selectedAccountId;
    }

    public void setActive(int active) {
        this.isexpense = active;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setCategoryid(long transactionDetailValue) {
        this.categoryid = transactionDetailValue;
    }

    public void setCreatedon(String createdonText) {
        this.createdon = createdonText;
    }

    public void setDate(String date) {
        this.rmdate = date;
    }

    public void setFlex(String value) {
        this.flex = value;
    }

    public void setFlex1(String dismissed) {
        this.flex1 = dismissed;
    }

    public void setFlex2(String value) {
        this.flex2 = value;
    }

    public void setFlex3(String value) {
        this.flex3 = value;
    }

    public void setIsexpense(int isexpenseValue) {
        this.isexpense = isexpenseValue;
    }

    public void setRecurring(String recurringText) {
        this.recurring = recurringText;
    }

    public void setRmdate(String rmdateText) {
        this.rmdate = rmdateText;
    }

    public void setRmday(int rmdayValue) {
        this.rmday = rmdayValue;
    }

    public void setRmhours(int rmhoursValue) {
        this.rmhours = rmhoursValue;
    }

    public void setRmminutes(int rmminutesValue) {
        this.rmminutes = rmminutesValue;
    }

    public void setRmmonth(int rmmonthValue) {
        this.rmmonth = rmmonthValue;
    }

    public void setRmtime(String rmtimeText) {
        this.rmtime = rmtimeText;
    }

    public void setRmyear(int rmyearValue) {
        this.rmyear = rmyearValue;
    }

    public void setTime(String time) {
        this.rmtime = time;
    }

    public void setTitle(String titleText) {
        this.title = titleText;
    }

    public void setVchtype(String expense) {
        this.vchtype = expense;
    }

    public String toString() {
        return "{  rmtime='" + this.rmtime + "', rmdate='" + this.rmdate + "', createdon='" + this.createdon + "', title='" + this.title + "'}\n";
    }

    public String toDisplayString() {
        return "Hkb_reminder{rmtime='" + this.rmtime + "', rmdate='" + this.rmdate + "', createdon='" + this.createdon + "', rmhours=" + this.rmhours + ", rmminutes=" + this.rmminutes + ", rmmonth=" + this.rmmonth + ", rmyear=" + this.rmyear + ", rmday=" + this.rmday + ", title='" + this.title + "', categoryid=" + this.categoryid + ", isexpense=" + this.isexpense + ", recurring='" + this.recurring + "', amount=" + this.amount + ", accountid=" + this.accountid + ", flex='" + this.flex + "', flex1='" + this.flex1 + "', flex2='" + this.flex2 + "', flex3='" + this.flex3 + "', vchtype='" + this.vchtype + "'}";
    }
}
