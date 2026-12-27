package com.iamfaizankhalid.hysabkytab.models;

public class CurrencyModel {


    private int precision;


    private String countryName;


    private String currencyCode;


    private String countryCode;


    private String currencyName;


    private String currencySymbol;

    public CurrencyModel(String countryName, String currencyCode, String countryCode, String currencyName, String currencySymbol, int precision) {
        this.countryName = countryName;
        this.currencyCode = currencyCode;
        this.countryCode = countryCode;
        this.currencyName = currencyName;
        this.currencySymbol = currencySymbol;
        this.precision = precision;
    }

    public String getCountryCode() {
        return this.countryCode;
    }

    public String getText() {
        return this.countryName;
    }

    public String getCurrencySymbol() {
        return this.currencySymbol;
    }

    public String getCurrencyCode() {
        return this.currencyCode;
    }

    public int getValue() {
        return this.precision;
    }

    public String getCurrencyName() {
        return this.currencyName;
    }

    public CurrencyModel() {
    }

    public CurrencyModel(String countryName, String countryCode, String currencyCode, String unusedCurrencyName) {
        this.countryName = countryName;
        this.currencyCode = currencyCode;
        this.countryCode = countryCode;
    }
}
