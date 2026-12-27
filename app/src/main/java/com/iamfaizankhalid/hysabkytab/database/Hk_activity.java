package com.iamfaizankhalid.hysabkytab.database;

import com.orm.SugarRecord;

public class Hk_activity extends SugarRecord {
    String activitydatetime;
    String androidversion;
    String apilevel;
    String appversion;
    String branchid;
    String devicemodel;
    String devicename;
    String deviceversion;
    String firebasekey;
    String hkappcodeversion;
    String latitude;
    String longitude;

    public String getActivitydatetime() {
        return this.activitydatetime;
    }

    public String getAndroidversion() {
        return this.androidversion;
    }

    public String getApilevel() {
        return this.apilevel;
    }

    public String getAppversion() {
        return this.appversion;
    }

    public String getBranchid() {
        return this.branchid;
    }

    public String getDevicemodel() {
        return this.devicemodel;
    }

    public String getDevicename() {
        return this.devicename;
    }

    public String getDeviceversion() {
        return this.deviceversion;
    }

    public String getFirebasekey() {
        return this.firebasekey;
    }

    public String getHkappcodeversion() {
        return this.hkappcodeversion;
    }

    public String getLatitude() {
        return this.latitude;
    }

    public String getLongitude() {
        return this.longitude;
    }

    public void setActivitydatetime(String activitydatetimeText) {
        this.activitydatetime = activitydatetimeText;
    }

    public void setAndroidversion(String androidversionText) {
        this.androidversion = androidversionText;
    }

    public void setApilevel(String apilevelText) {
        this.apilevel = apilevelText;
    }

    public void setAppversion(String appversionText) {
        this.appversion = appversionText;
    }

    public void setBranchid(String branchidText) {
        this.branchid = branchidText;
    }

    public void setDevicemodel(String devicemodelText) {
        this.devicemodel = devicemodelText;
    }

    public void setDevicename(String devicenameText) {
        this.devicename = devicenameText;
    }

    public void setDeviceversion(String deviceversionText) {
        this.deviceversion = deviceversionText;
    }

    public void setFirebasekey(String firebasekeyText) {
        this.firebasekey = firebasekeyText;
    }

    public void setHkappcodeversion(String hkappcodeversionText) {
        this.hkappcodeversion = hkappcodeversionText;
    }

    public void setLatitude(String latitudeText) {
        this.latitude = latitudeText;
    }

    public void setLongitude(String longitudeText) {
        this.longitude = longitudeText;
    }
}
