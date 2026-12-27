package com.iamfaizankhalid.hysabkytab.database;

import com.orm.SugarRecord;

public class Core_city extends SugarRecord {
    String city_code;
    String city_dailing_code;
    int city_id;
    String city_name;
    int country_id;
    String country_iso_code_2dg;

    public Core_city(int cityId, String cityName, String cityCode, String cityDailingCode, int countryId, String coreCityText) {
        this.city_id = cityId;
        this.city_name = cityName;
        this.city_code = cityCode;
        this.city_dailing_code = cityDailingCode;
        this.country_id = countryId;
        this.country_iso_code_2dg = coreCityText;
    }

    public String getCity_code() {
        return this.city_code;
    }

    public String getCity_dailing_code() {
        return this.city_dailing_code;
    }

    public int getCity_id() {
        return this.city_id;
    }

    public String getCity_name() {
        return this.city_name;
    }

    public int getCountry_id() {
        return this.country_id;
    }

    public String getCountry_iso_code_2dg() {
        return this.country_iso_code_2dg;
    }

    public void setCity_code(String cityCode) {
        this.city_code = cityCode;
    }

    public void setCity_dailing_code(String cityDailingCode) {
        this.city_dailing_code = cityDailingCode;
    }

    public void setCity_id(int cityId) {
        this.city_id = cityId;
    }

    public void setCity_name(String cityName) {
        this.city_name = cityName;
    }

    public void setCountry_id(int countryId) {
        this.country_id = countryId;
    }

    public void setCountry_iso_code_2dg(String countryText) {
        this.country_iso_code_2dg = countryText;
    }
}
