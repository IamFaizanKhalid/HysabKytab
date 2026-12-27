package com.iamfaizankhalid.hysabkytab.database;

import com.orm.SugarRecord;

public class Hkb_goal_trx extends SugarRecord {
    String DESCRIPTION;
    long account_id;
    int active;
    double amount;
    String flex1;
    String flex2;
    String flex3;
    String flex4;
    long goalid;
    long hkbvchid;
    boolean isdeposit;
    int sync;
    String trx_date;
    String trx_day;
    String trx_month;
    String trx_year;

    public Hkb_goal_trx() {
        this.isdeposit = true;
    }

    public long getAccount_id() {
        return this.account_id;
    }

    public int getActive() {
        return this.active;
    }

    public double getAmount() {
        return this.amount;
    }

    public String getDESCRIPTION() {
        return this.DESCRIPTION;
    }

    public long getGoalid() {
        return this.goalid;
    }

    public long getHkbvchid() {
        return this.hkbvchid;
    }

    public int getSync() {
        return this.sync;
    }

    public String getTrx_date() {
        return this.trx_date;
    }

    public String getTrx_day() {
        return this.trx_day;
    }

    public String getTrx_month() {
        return this.trx_month;
    }

    public String getTrx_year() {
        return this.trx_year;
    }

    public boolean isdeposit() {
        return this.isdeposit;
    }

    public void setAccount_id(long accountId) {
        this.account_id = accountId;
    }

    public void setActive(int activeValue) {
        this.active = activeValue;
    }

    public void setAmount(double hkbGoalTrxAmount) {
        this.amount = hkbGoalTrxAmount;
    }

    public void setDESCRIPTION(String description) {
        this.DESCRIPTION = description;
    }

    public void setGoalid(long id) {
        this.goalid = id;
    }

    public void setHkbvchid(long savingValue) {
        this.hkbvchid = savingValue;
    }

    public void setIsdeposit(boolean isdepositFlag) {
        this.isdeposit = isdepositFlag;
    }

    public void setSync(int syncValue) {
        this.sync = syncValue;
    }

    public void setTrx_date(String trxDate) {
        this.trx_date = trxDate;
    }

    public void setTrx_day(String trxDay) {
        this.trx_day = trxDay;
    }

    public void setTrx_month(String trxMonth) {
        this.trx_month = trxMonth;
    }

    public void setTrx_year(String trxYear) {
        this.trx_year = trxYear;
    }

    public Hkb_goal_trx(long hkbGoalTrxValue, boolean hkbGoalTrxFlag, double hkbGoalTrxAmount, long hkbvchid, long accountId, String trxDate, String trxYear, String trxDay, String trxMonth) {
        this.isdeposit = true;
        this.goalid = hkbGoalTrxValue;
        this.isdeposit = hkbGoalTrxFlag;
        this.amount = hkbGoalTrxAmount;
        this.hkbvchid = hkbvchid;
        this.account_id = accountId;
        this.trx_date = trxDate;
        this.trx_year = trxYear;
        this.trx_day = trxDay;
        this.trx_month = trxMonth;
    }
}
