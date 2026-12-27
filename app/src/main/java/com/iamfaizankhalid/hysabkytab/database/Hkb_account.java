package com.iamfaizankhalid.hysabkytab.database;

import com.orm.SugarRecord;

public class Hkb_account extends SugarRecord {
    String accnature;
    String account_currency;
    String acctype;
    int active;
    double balance_amount;
    String bank_name;
    String boxcolor;
    String boxicon;
    String descr;
    String flex1;
    String flex2;
    String flex3;
    String flex4;
    String flex5;
    String flex6;
    String glaccno;
    double openingbalance;
    int sync;
    int system_defined;
    String title;
    int user_id;

    public Hkb_account(String title, double balanceAmount, int userId) {
        this.title = title;
        this.balance_amount = balanceAmount;
        this.user_id = userId;
        this.active = 1;
    }

    public String getAccnature() {
        return this.accnature;
    }

    public String getAccount_currency() {
        return this.account_currency;
    }

    public String getAcctype() {
        return this.acctype;
    }

    public int getActive() {
        return this.active;
    }

    public double getBalance_amount() {
        return this.balance_amount;
    }

    public String getBank_name() {
        return this.bank_name;
    }

    public String getBoxcolor() {
        return this.boxcolor;
    }

    public String getBoxicon() {
        return this.boxicon;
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

    public String getGlaccno() {
        return this.glaccno;
    }

    public double getOpeningbalance() {
        return this.openingbalance;
    }

    public int getSync() {
        return this.sync;
    }

    public int getSystem_defined() {
        return this.system_defined;
    }

    public String getTitle() {
        return this.title;
    }

    public int getUser_id() {
        return this.user_id;
    }

    public void setAccnature(String accnatureText) {
        this.accnature = accnatureText;
    }

    public void setAccount_currency(String accountCurrency) {
        this.account_currency = accountCurrency;
    }

    public void setAcctype(String savings) {
        this.acctype = savings;
    }

    public void setActive(int activeValue) {
        this.active = activeValue;
    }

    public void setBalance_amount(double balanceAmount) {
        this.balance_amount = balanceAmount;
    }

    public void setBank_name(String bankName) {
        this.bank_name = bankName;
    }

    public void setBoxcolor(String boxcolorText) {
        this.boxcolor = boxcolorText;
    }

    public void setBoxicon(String boxIcon) {
        this.boxicon = boxIcon;
    }

    public void setDescr(String descrText) {
        this.descr = descrText;
    }

    public void setFlex1(String title) {
        this.flex1 = title;
    }

    public void setFlex2(String title) {
        this.flex2 = title;
    }

    public void setGlaccno(String glaccnoText) {
        this.glaccno = glaccnoText;
    }

    public void setOpeningbalance(double openingbalanceAmount) {
        this.openingbalance = openingbalanceAmount;
    }

    public void setSync(int syncValue) {
        this.sync = syncValue;
    }

    public void setSystem_defined(int systemDefined) {
        this.system_defined = systemDefined;
    }

    public void setTitle(String category) {
        this.title = category;
    }

    public void setUser_id(int userId) {
        this.user_id = userId;
    }

    public String toString() {
        return "Hkb_account{title='" + this.title + "', balance_amount=" + this.balance_amount + ", user_id=" + this.user_id + ", active=" + this.active + ", sync=" + this.sync + ", bank_name='" + this.bank_name + "', account_currency='" + this.account_currency + "', system_defined=" + this.system_defined + ", acctype='" + this.acctype + "', glaccno='" + this.glaccno + "', accnature='" + this.accnature + "', descr='" + this.descr + "', boxicon='" + this.boxicon + "', flex1='" + this.flex1 + "', flex2='" + this.flex2 + "', boxcolor='" + this.boxcolor + "', openingbalance=" + this.openingbalance + ", flex3='" + this.flex3 + "', flex4='" + this.flex4 + "', flex5='" + this.flex5 + "', flex6='" + this.flex6 + "'}";
    }

    public Hkb_account(String title, double balanceAmount, int userId, String boxColor, String boxIcon, int active) {
        this.title = title;
        this.balance_amount = balanceAmount;
        this.user_id = userId;
        this.boxcolor = boxColor;
        this.boxicon = boxIcon;
        this.active = active;
    }

    public Hkb_account(String title, double balanceAmount, int userId, String boxColor, String boxIcon, int active, double openingBalance) {
        this.title = title;
        this.balance_amount = balanceAmount;
        this.user_id = userId;
        this.boxcolor = boxColor;
        this.boxicon = boxIcon;
        this.active = active;
        this.openingbalance = openingBalance;
    }

    public Hkb_account() {
    }
}
