package com.iamfaizankhalid.hysabkytab.database;

import com.orm.SugarRecord;

public class Hkb_budget extends SugarRecord {
    int active = 1;
    int budgetmonth;
    double budgetvalue;
    int budgetyear;
    long categoryid;
    String flex1;
    String flex2;
    String flex3;
    String flex4;
    String flex5;
    String flex6;
    String flex7;
    int sync;

    public Hkb_budget() {
    }

    public int getActive() {
        return this.active;
    }

    public int getBudgetmonth() {
        return this.budgetmonth;
    }

    public double getBudgetvalue() {
        return this.budgetvalue;
    }

    public int getBudgetyear() {
        return this.budgetyear;
    }

    public long getCategoryid() {
        return this.categoryid;
    }

    public int getSync() {
        return this.sync;
    }

    public void setActive(int activeValue) {
        this.active = activeValue;
    }

    public void setBudgetmonth(int budgetmonthValue) {
        this.budgetmonth = budgetmonthValue;
    }

    public void setBudgetvalue(double budgetvalueAmount) {
        this.budgetvalue = budgetvalueAmount;
    }

    public void setBudgetyear(int budgetyearValue) {
        this.budgetyear = budgetyearValue;
    }

    public void setCategoryid(int categoryidValue) {
        this.categoryid = categoryidValue;
    }

    public void setSync(int syncValue) {
        this.sync = syncValue;
    }

    public String toString() {
        return "Hkb_budget{categoryid=" + this.categoryid + ", budgetvalue=" + this.budgetvalue + ", budgetmonth=" + this.budgetmonth + ", budgetyear=" + this.budgetyear + ", sync=" + this.sync + ", active=" + this.active + '}';
    }

    public Hkb_budget(long hkbBudgetValue, double hkbBudgetAmount, int budgetmonth, int budgetyear) {
        this.categoryid = hkbBudgetValue;
        this.budgetvalue = hkbBudgetAmount;
        this.budgetmonth = budgetmonth;
        this.budgetyear = budgetyear;
    }
}
