package com.iamfaizankhalid.hysabkytab.models;

public class QuarterlyBudget {


    String quarterRange;


    String quarterLabel;


    String yearValue;

    public QuarterlyBudget(String quarterlyBudgetText, String quarterlyBudgetValue, String yearValue) {
        this.quarterRange = quarterlyBudgetText;
        this.quarterLabel = quarterlyBudgetValue;
        this.yearValue = yearValue;
    }

    public String getText() {
        return this.quarterRange;
    }

    public String getQuarterLabel() {
        return this.quarterLabel;
    }

    public String getYearValue() {
        return this.yearValue;
    }

    public String toString() {
        return this.quarterLabel + " ";
    }
}
