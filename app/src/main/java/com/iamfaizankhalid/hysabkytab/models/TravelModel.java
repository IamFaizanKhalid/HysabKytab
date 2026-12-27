package com.iamfaizankhalid.hysabkytab.models;

import com.google.gson.annotations.SerializedName;

public class TravelModel {


    @SerializedName("a")
    String startDate;


    @SerializedName("b")
    String endDate;


    @SerializedName("c")
    String toCurrency;


    @SerializedName("d")
    String fromCurrency;


    @SerializedName("e")
    double conversionRate;


    @SerializedName("f")
    String place;
    @SerializedName("g")
    String dateDiff;

    public double getAmount() {
        return this.conversionRate;
    }

    public String getToCurrency() {
        return this.toCurrency;
    }

    public String getFromCurrency() {
        return this.fromCurrency;
    }

    public String getEndDate() {
        return this.endDate;
    }

    public String getText() {
        return this.startDate;
    }

    public String getPlace() {
        return this.place;
    }

    public void setAmount(double travelModelAmount) {
        this.conversionRate = travelModelAmount;
    }

    public void setToCurrency(String currencyToText) {
        this.toCurrency = currencyToText;
    }

    public void setFromCurrency(String currencyFromText) {
        this.fromCurrency = currencyFromText;
    }

    public void setDateDiff(String travelModeText) {
        this.dateDiff = travelModeText;
    }

    public void setEndDate(String travelModeText) {
        this.endDate = travelModeText;
    }

    public void setText(String travelText) {
        this.startDate = travelText;
    }

    public void setPlace(String travelValue) {
        this.place = travelValue;
    }

    public String toString() {
        return "TravelModel{start_date='" + this.startDate + "', end_date='" + this.endDate + "', currecny_to='" + this.toCurrency + "', currency_from='" + this.fromCurrency + "', conversion_rate=" + this.conversionRate + ", travel_to='" + this.place + "', date_diff='" + this.dateDiff + "'}";
    }
}
