package com.iamfaizankhalid.hysabkytab.models;

import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.database.Hkb_budget;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.database.Hkb_event;
import com.iamfaizankhalid.hysabkytab.database.Hkb_goal;
import com.iamfaizankhalid.hysabkytab.database.Hkb_goal_trx;
import com.iamfaizankhalid.hysabkytab.database.Hkb_voucher;
import com.iamfaizankhalid.hysabkytab.helper.BackupRestoreQueryUtils;
import java.util.List;

public class UnsyncedRecordListModel {
    private static UnsyncedRecordListModel unsyncedRecordListModel;


    public List<Hkb_voucher> voucherList;


    public List<Hkb_account> accountList;


    public List<Hkb_goal> goalList;


    public List<Hkb_goal_trx> goal_trxList;


    public List<Hkb_event> eventList;


    public List<Hkb_budget> budgetList;
    public List<Hkb_category> categoryList;
    private int pendingRecordCount = 0;

    public static UnsyncedRecordListModel getUnsyncedRecordListModel() {
        if (unsyncedRecordListModel == null) {
            unsyncedRecordListModel = new UnsyncedRecordListModel();
        }
        return unsyncedRecordListModel;
    }

    private void setValue(int unsyncedRecordListModelValue) {
        this.pendingRecordCount = unsyncedRecordListModelValue;
    }

    public synchronized void decrementPendingRecordCount() {
        this.pendingRecordCount--;
    }

    public List<Hkb_account> getAccountList() {
        return this.accountList;
    }

    public List<Hkb_budget> getBudgetList() {
        return this.budgetList;
    }

    public List<Hkb_category> getCategoryList() {
        return this.categoryList;
    }

    public List<Hkb_event> getEventList() {
        return this.eventList;
    }

    public List<Hkb_goal_trx> getGoal_trxList() {
        return this.goal_trxList;
    }

    public List<Hkb_goal> getGoalList() {
        return this.goalList;
    }

    public synchronized int getValue() {
        return this.pendingRecordCount;
    }

    public List<Hkb_voucher> getVoucherList() {
        return this.voucherList;
    }

    public int getPendingRecordCount() {
        this.accountList = BackupRestoreQueryUtils.getTextList(String.valueOf(0), String.valueOf(2));
        this.categoryList = BackupRestoreQueryUtils.findCategoriesBySync(String.valueOf(0), String.valueOf(2));
        this.eventList = BackupRestoreQueryUtils.findEventsBySync(String.valueOf(0), String.valueOf(2));
        this.budgetList = BackupRestoreQueryUtils.findBudgetsBySync(String.valueOf(0), String.valueOf(2));
        this.goalList = BackupRestoreQueryUtils.findGoalsBySync(String.valueOf(0), String.valueOf(2));
        this.goal_trxList = BackupRestoreQueryUtils.findGoalTransactionsBySync(String.valueOf(0), String.valueOf(2));
        List<Hkb_voucher> listG = BackupRestoreQueryUtils.findVouchersBySync(String.valueOf(0), String.valueOf(2));
        this.voucherList = listG;
        setValue(listG.size() + this.accountList.size() + this.goalList.size() + this.goal_trxList.size() + this.categoryList.size() + this.eventList.size() + this.budgetList.size());
        return this.pendingRecordCount;
    }
}
