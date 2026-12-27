package com.iamfaizankhalid.hysabkytab.services;

import android.content.Context;
import com.iamfaizankhalid.hysabkytab.activity.MainActivity;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.database.Hkb_goal;
import com.iamfaizankhalid.hysabkytab.database.Hkb_goal_trx;
import com.iamfaizankhalid.hysabkytab.database.Hkb_voucher;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.iamfaizankhalid.hysabkytab.utilities.QueryUtils;
import com.orm.SugarRecord;
import java.util.List;

public class SavingWebService {

    static class ResponseHandler implements WebServiceResponseInterface {

        final WebServiceResponseInterface webServiceResponseHandler;

        ResponseHandler(WebServiceResponseInterface webServiceResponseInterface) {
            this.webServiceResponseHandler = webServiceResponseInterface;
        }

        @Override
        public void onWebServiceError(String errorMessage) {
            this.webServiceResponseHandler.onWebServiceError("");
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            this.webServiceResponseHandler.onWebServiceResult("");
            return null;
        }
    }

    static class GoalSaveResponseHandler implements WebServiceResponseInterface {

        final List<Hkb_goal_trx> goalList;
        final int goalValue;
        final WebServiceResponseInterface webServiceResponseHandlerWebServiceResponseInterface;

        GoalSaveResponseHandler(List<Hkb_goal_trx> list, int goalSaveResponseValue, WebServiceResponseInterface webServiceResponseInterface) {
            this.goalList = list;
            this.goalValue = goalSaveResponseValue;
            this.webServiceResponseHandlerWebServiceResponseInterface = webServiceResponseInterface;
        }

        @Override
        public void onWebServiceError(String goalSaveResponseText) {
            this.webServiceResponseHandlerWebServiceResponseInterface.onWebServiceError("");
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            if (this.goalList.size() > 0) {
                for (Hkb_goal_trx goalTransaction : this.goalList) {
                    goalTransaction.setActive(0);
                    goalTransaction.save();
                    if (this.goalValue == 0) {
                        goalTransaction.setSync(1);
                        goalTransaction.save();
                        MainActivity.mutableLiveData.setValue(Boolean.TRUE);
                    }
                }
            }
            this.webServiceResponseHandlerWebServiceResponseInterface.onWebServiceResult("");
            return null;
        }
    }

    static class GoalTransactionSaveResponseHandler implements WebServiceResponseInterface {

        final Hkb_voucher[] vouchers;
        final Hkb_goal_trx goal_trx;
        final WebServiceResponseInterface goalWebServiceResponseInterface;
        final Context goalContext;
        final int goalTransactionSaveResponseValue;

        GoalTransactionSaveResponseHandler(Hkb_voucher[] hkb_voucherArr, Hkb_goal_trx hkb_goal_trx, WebServiceResponseInterface webServiceResponseInterface, Context context, int goalTransactionSaveResponseValue) {
            this.vouchers = hkb_voucherArr;
            this.goal_trx = hkb_goal_trx;
            this.goalWebServiceResponseInterface = webServiceResponseInterface;
            this.goalContext = context;
            this.goalTransactionSaveResponseValue = goalTransactionSaveResponseValue;
        }

        @Override
        public void onWebServiceError(String goalTransactionSaveResponseText) {
            this.goalWebServiceResponseInterface.onWebServiceError("");
        }

        @Override
        public <T> T[] onWebServiceResult(T hkbCategory) {
            this.vouchers[0].setSync(1);
            this.vouchers[0].save();
            this.vouchers[1].setSync(1);
            this.vouchers[1].save();
            this.goal_trx.setSync(1);
            this.goal_trx.save();
            this.goalWebServiceResponseInterface.onWebServiceResult("");
            DataSyncService.saveVouchersAndNotify(new PrefManager(this.goalContext), true, this.goalTransactionSaveResponseValue, this.goalWebServiceResponseInterface, this.vouchers);
            return null;
        }
    }

    public static void deleteGoal(Hkb_goal hkb_goal, int sync, Context context, WebServiceResponseInterface goalDeleteResponseHandler) {
        DataSyncService.deleteGoal(hkb_goal, new PrefManager(context), new GoalSaveResponseHandler(SugarRecord.find(Hkb_goal_trx.class, "goalid = ?", String.valueOf(hkb_goal.getId())), sync, goalDeleteResponseHandler));
    }

    public static void hasSaving(Hkb_goal_trx hkb_goal_trx, Context context, WebServiceResponseInterface responseHandler) {
        Hkb_voucher[] hkb_voucherArr = new Hkb_voucher[2];
        Hkb_voucher hkb_voucher = (Hkb_voucher) SugarRecord.findById(Hkb_voucher.class, Long.valueOf(hkb_goal_trx.getHkbvchid()));
        hkb_voucher.setActive(0);
        hkb_voucherArr[0] = hkb_voucher;
        hkb_voucherArr[0].save();
        String ref_no = hkb_voucher.getRef_no();
        if (hkb_voucher.getRef_no() != null && hkb_voucher.getRef_no().contains("Saving")) {
            ref_no = hkb_voucher.getRef_no().split("_")[1];
        }
        Hkb_voucher hkbVoucher = (Hkb_voucher) SugarRecord.findById(Hkb_voucher.class, Long.valueOf(Double.valueOf(Double.parseDouble(ref_no)).longValue()));
        hkbVoucher.setActive(0);
        hkb_voucherArr[1] = hkbVoucher;
        hkb_voucherArr[1].save();
        DataSyncService.deleteGoalTransaction(hkb_goal_trx, new PrefManager(context), new GoalTransactionSaveResponseHandler(hkb_voucherArr, hkb_goal_trx, responseHandler, context, hkb_voucherArr[0].getSync()));
    }

    public static void loadGoalTransactionTotal(PrefManager prefManager, int prefValue, long savingWebValue, WebServiceResponseInterface responseHandler) {
        Hkb_goal hkb_goal = (Hkb_goal) SugarRecord.findById(Hkb_goal.class, Long.valueOf(savingWebValue));
        hkb_goal.setFlex1(String.valueOf(QueryUtils.getGoalTransactionSumFromQuery("where active in (1, null)  And goalid =?", new String[]{String.valueOf(savingWebValue)})));
        responseHandler.onWebServiceResult(hkb_goal);
    }

    public static void loadGoalsByType(PrefManager prefManager, int prefValue, WebServiceResponseInterface goalListResponseHandler) {
        List<Hkb_goal> listFind = prefValue == 0 ? SugarRecord.find(Hkb_goal.class, "actualenddate is null AND active = 1", new String[0]) : SugarRecord.find(Hkb_goal.class, "actualenddate is not null And active = 1", new String[0]);
        double prefAmount = 0.0d;
        for (Hkb_goal goal : listFind) {
            prefAmount += goal.getAmount();
            goal.setFlex1(String.valueOf(QueryUtils.getGoalTransactionSumFromQuery("where active = 1 And goalid = ?", new String[]{String.valueOf(goal.getId())}).longValue()));
        }
        Hkb_goal hkb_goal = new Hkb_goal();
        hkb_goal.setAmount(prefAmount);
        hkb_goal.setFlex1(String.valueOf(QueryUtils.getGoalTransactionSumFromQuery("where active = 1", new String[0])));
        listFind.add(0, hkb_goal);
        goalListResponseHandler.onWebServiceResult(listFind);
    }

    public static void loadGoalTransactions(PrefManager prefManager, Long prefValue, WebServiceResponseInterface savingTransactionsResponseHandler) {
        List<Hkb_goal_trx> listFind = SugarRecord.find(Hkb_goal_trx.class, "active = 1 AND goalid = ?", String.valueOf(prefValue));
        for (Hkb_goal_trx goalTransaction : listFind) {
            String title = ((Hkb_account) SugarRecord.findById(Hkb_account.class, Long.valueOf(goalTransaction.getAccount_id()))).getTitle();
            if (title != null) {
                goalTransaction.setDESCRIPTION(title);
            }
        }
        savingTransactionsResponseHandler.onWebServiceResult(listFind);
    }

    public static void completeGoal(PrefManager prefManager, Hkb_goal hkb_goal, WebServiceResponseInterface responseHandler) {
        int sync = hkb_goal.getSync();
        hkb_goal.setActual_end_date(DateUtils.formatDateDayMonthYear(DateUtils.getDate()));
        hkb_goal.setSync(0);
        DataSyncService.saveGoalLocally(hkb_goal, prefManager, true, sync, new ResponseHandler(responseHandler));
    }
}
