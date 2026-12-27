package com.iamfaizankhalid.hysabkytab.database;

import com.orm.SugarRecord;

public class Hkb_event extends SugarRecord {
    int active;
    String desc;
    String enddate;
    String flex1;
    String name;
    String startdate;
    int sync;

    public int getActive() {
        return this.active;
    }

    public String getDesc() {
        return this.desc;
    }

    public String getEnddate() {
        return this.enddate;
    }

    public String getFlex1() {
        return this.flex1;
    }

    public String getName() {
        return this.name;
    }

    public String getStartdate() {
        return this.startdate;
    }

    public int getSync() {
        return this.sync;
    }

    public void setActive(int activeValue) {
        this.active = activeValue;
    }

    public void setDesc(String descriptionText) {
        this.desc = descriptionText;
    }

    public void setEnddate(String enddateText) {
        this.enddate = enddateText;
    }

    public void setFlex1(String value) {
        this.flex1 = value;
    }

    public void setName(String eventNameText) {
        this.name = eventNameText;
    }

    public void setStartdate(String startdateText) {
        this.startdate = startdateText;
    }

    public void setSync(int syncValue) {
        this.sync = syncValue;
    }

    public String toString() {
        return "Hkb_event{name='" + this.name + "', startdate='" + this.startdate + "', enddate='" + this.enddate + "', active=" + this.active + '}';
    }
}
