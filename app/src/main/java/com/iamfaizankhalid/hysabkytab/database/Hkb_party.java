package com.iamfaizankhalid.hysabkytab.database;

import com.orm.SugarRecord;

public class Hkb_party extends SugarRecord {
    int active;
    double balance_amount;
    String boxcolor;
    String boxicon;
    String descr;
    String flex1;
    String flex2;
    String glaccno;
    String ptytype;
    String title;
    int user_id;

    public Hkb_party(int hkbPartyValue, String hkbPartyText, double balanceAmount, int userId) {
        this.title = hkbPartyText;
        this.balance_amount = balanceAmount;
        this.user_id = userId;
    }

    public double getBalance_amount() {
        return this.balance_amount;
    }

    public String getTitle() {
        return this.title;
    }

    public int getUser_id() {
        return this.user_id;
    }

    public void setBalance_amount(double balanceAmount) {
        this.balance_amount = balanceAmount;
    }

    public void setTitle(String hkbPartyText) {
        this.title = hkbPartyText;
    }

    public void setUser_id(int userId) {
        this.user_id = userId;
    }

    public Hkb_party() {
    }
}
