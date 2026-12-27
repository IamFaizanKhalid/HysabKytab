package com.iamfaizankhalid.hysabkytab.database;

import com.orm.SugarRecord;

public class Core_area extends SugarRecord {
    private int area_id;
    private String area_name;
    private String city_code;
    private int city_id;

    public Core_area(int areaId, int cityId, String areaName, String cityCode) {
        this.area_id = areaId;
        this.city_id = cityId;
        this.area_name = areaName;
        this.city_code = cityCode;
    }

    public int getArea_id() {
        return this.area_id;
    }

    public String getArea_name() {
        return this.area_name;
    }

    public String getCity_code() {
        return this.city_code;
    }

    public int getCity_id() {
        return this.city_id;
    }

    public void setArea_id(int areaId) {
        this.area_id = areaId;
    }

    public void setArea_name(String areaName) {
        this.area_name = areaName;
    }

    public void setCity_code(String cityCode) {
        this.city_code = cityCode;
    }

    public void setCity_id(int cityId) {
        this.city_id = cityId;
    }

    public Core_area() {
    }
}
