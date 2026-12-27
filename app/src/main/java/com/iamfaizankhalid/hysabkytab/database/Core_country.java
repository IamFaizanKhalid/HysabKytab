package com.iamfaizankhalid.hysabkytab.database;

import com.orm.SugarRecord;

public class Core_country extends SugarRecord {
    int country_id;
    String country_name;
    int curency_id;
    String dailing_code;
    String description;
    String iso_code_2dg;
    String iso_code_3dg;

    public Core_country() {
    }

    public int getCountry_id() {
        return this.country_id;
    }

    public String getCountry_name() {
        return this.country_name;
    }

    public int getCurency_id() {
        return this.curency_id;
    }

    public String getDailing_code() {
        return this.dailing_code;
    }

    public String getDescription() {
        return this.description;
    }

    public String getIso_code_2dg() {
        return this.iso_code_2dg;
    }

    public String getIso_code_3dg() {
        return this.iso_code_3dg;
    }

    public void setCountry_id(int countryId) {
        this.country_id = countryId;
    }

    public void setCountry_name(String countryName) {
        this.country_name = countryName;
    }

    public void setCurency_id(int curencyId) {
        this.curency_id = curencyId;
    }

    public void setDailing_code(String dailingCode) {
        this.dailing_code = dailingCode;
    }

    public void setDescription(String descriptionText) {
        this.description = descriptionText;
    }

    public void setIso_code_2dg(String isoText) {
        this.iso_code_2dg = isoText;
    }

    public void setIso_code_3dg(String isoText) {
        this.iso_code_3dg = isoText;
    }

    public Core_country(int countryId, String countryName, String coreCountryText, String coreCountryValue, String dailingCode, String description, int curencyId) {
        this.country_id = countryId;
        this.country_name = countryName;
        this.iso_code_2dg = coreCountryText;
        this.iso_code_3dg = coreCountryValue;
        this.dailing_code = dailingCode;
        this.description = description;
        this.curency_id = curencyId;
    }
}
