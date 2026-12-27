package com.iamfaizankhalid.hysabkytab.database;

import com.orm.SugarRecord;
import com.orm.dsl.Ignore;

public class Hkb_voucher extends SugarRecord {
    long account_id;
    String accountname;
    int active;
    long category_id;
    String categroryname;
    String created_on;
    String description;
    long eventid;
    String eventname;
    double fcamount;
    String fccurrency;
    String fcrate;
    String flex1;
    String flex10;
    String flex2;
    String flex3;
    String flex4;
    String flex5;
    String flex6;
    String flex7;
    String flex8;
    String flex9;
    int month;
    int no_serial;

    @Ignore
    long parent_category_id;
    int party_id;
    String ref_no;
    int sync = 0;
    String tag;
    int travelmode;
    String travelmodelocation;
    String travelmodeplace;
    String updatedon;
    String use_case;
    int user_id;
    double vch_amount;
    String vch_currency;
    String vch_date;
    String vch_image;
    String vch_no;
    String vch_type;
    int vchday;
    String vchtrxplace;
    int vchyear;

    public Hkb_voucher(int hkbVoucherValue) {
        this.vchday = hkbVoucherValue;
    }

    public long getAccount_id() {
        return this.account_id;
    }

    public String getAccountname() {
        return this.accountname;
    }

    public int getActive() {
        return this.active;
    }

    public long getCategory_id() {
        return this.category_id;
    }

    public String getCategroryname() {
        return this.categroryname;
    }

    public String getCreated_on() {
        return this.created_on;
    }

    public String getDescription() {
        return this.description;
    }

    public long getEventid() {
        return this.eventid;
    }

    public String getEventname() {
        return this.eventname;
    }

    public double getFcamount() {
        return this.fcamount;
    }

    public String getFccurrency() {
        return this.fccurrency;
    }

    public String getFcrate() {
        return this.fcrate;
    }

    public String getFlex1() {
        return this.flex1;
    }

    public String getFlex10() {
        return this.flex10;
    }

    public String getFlex2() {
        return this.flex2;
    }

    public String getFlex3() {
        return this.flex3;
    }

    public String getFlex4() {
        return this.flex4;
    }

    public String getFlex5() {
        return this.flex5;
    }

    public String getFlex6() {
        return this.flex6;
    }

    public String getFlex7() {
        return this.flex7;
    }

    public String getFlex8() {
        return this.flex8;
    }

    public String getFlex9() {
        return this.flex9;
    }

    public int getMonth() {
        return this.month;
    }

    public int getNo_serial() {
        return this.no_serial;
    }

    public long getParent_category_id() {
        return this.parent_category_id;
    }

    public int getParty_id() {
        return this.party_id;
    }

    public String getRef_no() {
        return this.ref_no;
    }

    public int getSync() {
        return this.sync;
    }

    public String getTag() {
        return this.tag;
    }

    public int getTravelmode() {
        return this.travelmode;
    }

    public String getTravelmodelocation() {
        return this.travelmodelocation;
    }

    public String getTravelmodeplace() {
        return this.travelmodeplace;
    }

    public String getUpdatedon() {
        return this.updatedon;
    }

    public String getUse_case() {
        return this.use_case;
    }

    public int getUser_id() {
        return this.user_id;
    }

    public double getVch_amount() {
        return this.vch_amount;
    }

    public String getVch_currency() {
        return this.vch_currency;
    }

    public String getVch_date() {
        return this.vch_date;
    }

    public String getVch_image() {
        return this.vch_image;
    }

    public String getVch_no() {
        return this.vch_no;
    }

    public String getVch_type() {
        return this.vch_type;
    }

    public int getVchday() {
        return this.vchday;
    }

    public String getVchtrxplace() {
        return this.vchtrxplace;
    }

    public int getVchyear() {
        return this.vchyear;
    }

    public void setAccount_id(long accountId) {
        this.account_id = accountId;
    }

    public void setAccountname(String title) {
        this.accountname = title;
    }

    public void setActive(int activeValue) {
        this.active = activeValue;
    }

    public void setCategory_id(long categoryId) {
        this.category_id = categoryId;
    }

    public void setCategroryname(String categoryName) {
        this.categroryname = categoryName;
    }

    public void setCreated_on(String createdOn) {
        this.created_on = createdOn;
    }

    public void setDescription(String descriptionText) {
        this.description = descriptionText;
    }

    public void setEventid(long eventidValue) {
        this.eventid = eventidValue;
    }

    public void setEventname(String eventNameText) {
        this.eventname = eventNameText;
    }

    public void setFcamount(double amount) {
        this.fcamount = amount;
    }

    public void setFccurrency(String toCurrency) {
        this.fccurrency = toCurrency;
    }

    public void setFcrate(String conversionRateText) {
        this.fcrate = conversionRateText;
    }

    public void setFlex1(String place) {
        this.flex1 = place;
    }

    public void setFlex10(String value) {
        this.flex10 = value;
    }

    public void setFlex2(String value) {
        this.flex2 = value;
    }

    public void setFlex3(String value) {
        this.flex3 = value;
    }

    public void setFlex4(String value) {
        this.flex4 = value;
    }

    public void setFlex5(String value) {
        this.flex5 = value;
    }

    public void setFlex6(String value) {
        this.flex6 = value;
    }

    public void setFlex7(String value) {
        this.flex7 = value;
    }

    public void setFlex8(String value) {
        this.flex8 = value;
    }

    public void setFlex9(String value) {
        this.flex9 = value;
    }

    public void setMonth(int monthValue) {
        this.month = monthValue;
    }

    public void setNo_serial(int noSerial) {
        this.no_serial = noSerial;
    }

    public void setParent_category_id(long parentCategoryId) {
        this.parent_category_id = parentCategoryId;
    }

    public void setParty_id(int partyId) {
        this.party_id = partyId;
    }

    public void setRef_no(String refNo) {
        this.ref_no = refNo;
    }

    public void setSync(int syncValue) {
        this.sync = syncValue;
    }

    public void setTag(String recurring) {
        this.tag = recurring;
    }

    public void setTravelmode(int travelmodeValue) {
        this.travelmode = travelmodeValue;
    }

    public void setTravelmodelocation(String travelmodelocationText) {
        this.travelmodelocation = travelmodelocationText;
    }

    public void setTravelmodeplace(String place) {
        this.travelmodeplace = place;
    }

    public void setUpdatedon(String updatedonText) {
        this.updatedon = updatedonText;
    }

    public void setUse_case(String useCase) {
        this.use_case = useCase;
    }

    public void setUser_id(int userId) {
        this.user_id = userId;
    }

    public void setVch_amount(double vchAmount) {
        this.vch_amount = vchAmount;
    }

    public void setVch_currency(String vchCurrency) {
        this.vch_currency = vchCurrency;
    }

    public void setVch_date(String vchDate) {
        this.vch_date = vchDate;
    }

    public void setVch_image(String vchImage) {
        this.vch_image = vchImage;
    }

    public void setVch_no(String vchNo) {
        this.vch_no = vchNo;
    }

    public void setVch_type(String vchType) {
        this.vch_type = vchType;
    }

    public void setVchday(int incomeText) {
        this.vchday = incomeText;
    }

    public void setVchtrxplace(String contentDescriptionText) {
        this.vchtrxplace = contentDescriptionText;
    }

    public void setVchyear(int incomeText) {
        this.vchyear = incomeText;
    }

    public String toString() {
        return "Hkb_voucher{  vch_type='" + this.vch_type + "', vch_amount=" + this.vch_amount + ", categroryname='" + this.categroryname + "'}\n";
    }

    public String toDisplayString() {
        return "Hkb_voucher{vch_type='" + this.vch_type + "', vch_no='" + this.vch_no + "', no_serial=" + this.no_serial + ", vch_date='" + this.vch_date + "', vch_amount=" + this.vch_amount + ", description='" + this.description + "', ref_no='" + this.ref_no + "', category_id=" + this.category_id + ", account_id=" + this.account_id + ", party_id=" + this.party_id + ", vch_image='" + this.vch_image + "', updatedon='" + this.updatedon + "', vch_currency='" + this.vch_currency + "', sync=" + this.sync + ", use_case='" + this.use_case + "', vchyear=" + this.vchyear + ", vchday=" + this.vchday + ", flex1='" + this.flex1 + "', flex2='" + this.flex2 + "', flex3='" + this.flex3 + "', flex4='" + this.flex4 + "', flex5='" + this.flex5 + "', flex6='" + this.flex6 + "', flex7='" + this.flex7 + "', flex8='" + this.flex8 + "', flex9='" + this.flex9 + "', flex10='" + this.flex10 + "', fccurrency='" + this.fccurrency + "', fcamount=" + this.fcamount + ", fcrate='" + this.fcrate + "', tag='" + this.tag + "', travelmode=" + this.travelmode + ", travelmodeplace='" + this.travelmodeplace + "', categroryname='" + this.categroryname + "', accountname='" + this.accountname + "', vchtrxplace='" + this.vchtrxplace + "', travelmodelocation='" + this.travelmodelocation + "', active=" + this.active + ", created_on='" + this.created_on + "', user_id=" + this.user_id + ", month=" + this.month + ", eventid=" + this.eventid + ", eventname='" + this.eventname + "', parent_category_id=" + this.parent_category_id + '}';
    }

    public Hkb_voucher(String vchType, String vchNo, int noSerial, String vchDate, double vchAmount, String value, String refNo, long categoryId, long accountId, int partyId, String vchImage, int hkbVoucherValue, String createdOn, int userId, int month, int vchyear, int vchday, String flex1) {
        this.vch_type = vchType;
        this.vch_no = vchNo;
        this.no_serial = noSerial;
        this.vch_date = vchDate;
        this.vch_amount = vchAmount;
        this.description = value;
        this.ref_no = refNo;
        this.category_id = categoryId;
        this.account_id = accountId;
        this.party_id = partyId;
        this.vch_image = vchImage;
        this.active = hkbVoucherValue;
        this.created_on = createdOn;
        this.user_id = userId;
        this.month = month;
        this.vchyear = vchyear;
        this.vchday = vchday;
        this.flex1 = flex1;
    }

    public Hkb_voucher(String vchType, String vchNo, int noSerial, String vchDate, double vchAmount, String value, String refNo, long categoryId, long accountId, int partyId, String vchImage, int hkbVoucherValue, String createdOn, int userId, int month, int vchyear, int vchday, String flex1, long parentCategoryId) {
        this.vch_type = vchType;
        this.vch_no = vchNo;
        this.no_serial = noSerial;
        this.vch_date = vchDate;
        this.vch_amount = vchAmount;
        this.description = value;
        this.ref_no = refNo;
        this.category_id = categoryId;
        this.account_id = accountId;
        this.party_id = partyId;
        this.vch_image = vchImage;
        this.active = hkbVoucherValue;
        this.created_on = createdOn;
        this.user_id = userId;
        this.month = month;
        this.vchyear = vchyear;
        this.vchday = vchday;
        this.flex1 = flex1;
        this.parent_category_id = parentCategoryId;
    }

    public Hkb_voucher(String vchType, String vchNo, String vchDate, double vchAmount, String value, String refNo, long accountId, int hkbVoucherValue, int vchday, int active, String createdOn, int month) {
        this.vch_type = vchType;
        this.vch_no = vchNo;
        this.vch_date = vchDate;
        this.vch_amount = vchAmount;
        this.description = value;
        this.ref_no = refNo;
        this.account_id = accountId;
        this.vchyear = hkbVoucherValue;
        this.vchday = vchday;
        this.active = active;
        this.created_on = createdOn;
        this.month = month;
    }

    public Hkb_voucher(String vchType, String vchNo, String vchDate, double vchAmount, String value, String refNo, long accountId, int hkbVoucherValue, int vchday, int active, String createdOn, int month, String flex1) {
        this.vch_type = vchType;
        this.vch_no = vchNo;
        this.vch_date = vchDate;
        this.vch_amount = vchAmount;
        this.description = value;
        this.ref_no = refNo;
        this.account_id = accountId;
        this.vchyear = hkbVoucherValue;
        this.vchday = vchday;
        this.active = active;
        this.created_on = createdOn;
        this.month = month;
        this.flex1 = flex1;
    }

    public Hkb_voucher() {
    }
}
