package com.iamfaizankhalid.hysabkytab.models;

import com.iamfaizankhalid.hysabkytab.database.Hkb_voucher;
import java.util.ArrayList;
import java.util.List;

public class ActivitiesModel {


    List<Hkb_voucher> voucherList;


    double inflowAmount;


    double outflowAmount;


    double openingBalance;

    public ActivitiesModel(List<Hkb_voucher> list, double activitiesModelAmount, double activitiesModelValue) {
        this.voucherList = list;
        this.inflowAmount = activitiesModelAmount;
        this.outflowAmount = activitiesModelValue;
    }

    public List<Hkb_voucher> getVoucherList() {
        return this.voucherList;
    }

    public double getAmount() {
        return this.inflowAmount;
    }

    public double getOpeningBalance() {
        return this.openingBalance;
    }

    public double getOutflowAmount() {
        return this.outflowAmount;
    }

    public void setAmount(double selectedAccountId) {
        this.inflowAmount = selectedAccountId;
    }

    public void setOpeningBalance(double openingBalance) {
        this.openingBalance = openingBalance;
    }

    public void setOutflowAmount(double outflowAmount) {
        this.outflowAmount = outflowAmount;
    }

    public ActivitiesModel() {
        this.inflowAmount = 0.0d;
        this.outflowAmount = 0.0d;
        this.voucherList = new ArrayList<>();
        this.openingBalance = 0.0d;
    }
}
