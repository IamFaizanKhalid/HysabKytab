package com.iamfaizankhalid.hysabkytab.models;

public class HalfYearlyBudget {


    String halfLabel;


    String halfRange;


    String yearValue;

    public HalfYearlyBudget() {
    }

    public String getHalfRange() {
        return this.halfRange;
    }

    public String getText() {
        return this.halfLabel;
    }

    public String getYearValue() {
        return this.yearValue;
    }

    public HalfYearlyBudget(String halfYearlyBudgetText, String halfYearlyBudgetValue, String yearValue) {
        this.halfLabel = halfYearlyBudgetText;
        this.halfRange = halfYearlyBudgetValue;
        this.yearValue = yearValue;
    }
}
