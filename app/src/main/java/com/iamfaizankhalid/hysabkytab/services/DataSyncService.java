package com.iamfaizankhalid.hysabkytab.services;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.iamfaizankhalid.hysabkytab.MyApplicationCompat;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.database.Hkb_budget;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.database.Hkb_event;
import com.iamfaizankhalid.hysabkytab.database.Hkb_goal;
import com.iamfaizankhalid.hysabkytab.database.Hkb_goal_trx;
import com.iamfaizankhalid.hysabkytab.database.Hkb_voucher;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.WebServiceResponseInterface;
import com.iamfaizankhalid.hysabkytab.models.ActivitiesModel;
import com.iamfaizankhalid.hysabkytab.utilities.QueryUtils;
import com.orm.SugarRecord;
import java.util.ArrayList;
import java.util.List;

/**
 * Local data service. The legacy implementation synchronised records with remote
 * endpoints through Volley/Retrofit; those calls were removed and this class now
 * performs the same local database work only.
 */
public class DataSyncService {

    public DataSyncService() {
    }

    public static void validateDevice(PrefManager prefManager, WebServiceResponseInterface webServiceResponseInterface) {
        // Remote device validation removed.
    }

    public static void wipeAllData(PrefManager prefManager, String prefText, WebServiceResponseInterface responseHandler) {
        // Remote wipe disabled: local data is only deleted through the app's own UI.
    }

    public static void cancelPendingRequests() {
        // No in-flight network requests to cancel.
    }

    public static void deleteGoal(Hkb_goal hkb_goal, PrefManager prefManager, WebServiceResponseInterface goalSaveResponseHandler) {
        // Remote goal delete removed.
    }

    public static void deleteGoalTransaction(Hkb_goal_trx hkb_goal_trx, PrefManager prefManager, WebServiceResponseInterface goalTransactionSaveResponseHandler) {
        // Remote goal transaction delete removed.
    }

    public static void loadActivitiesModel(PrefManager prefManager, String monthlyMonth, String monthlyYear, String budgetInterval, String detailsValueText, long selectedEventId, long selectedAccountId, long selectedCategoryId, String prefText, String dataSyncText, String detailsTextData, String detailsTextState, WebServiceResponseInterface webServiceResponseHandler) {
        ActivitiesModel activitiesModel = new ActivitiesModel(QueryUtils.getTextList("", selectedAccountId, selectedCategoryId, selectedEventId, Integer.parseInt(detailsValueText), budgetInterval, monthlyYear, monthlyMonth, monthlyYear, monthlyMonth, monthlyYear, monthlyMonth, monthlyYear, dataSyncText, detailsTextData, detailsTextState), 0.0d, 0.0d);
        activitiesModel.setAmount(QueryUtils.calculateIncomeForPeriod(selectedAccountId, selectedCategoryId, Integer.parseInt(detailsValueText), budgetInterval, monthlyYear, monthlyMonth, monthlyYear, monthlyMonth, monthlyYear, monthlyMonth, monthlyYear));
        activitiesModel.setOutflowAmount(QueryUtils.calculateExpenseForPeriod(selectedAccountId, selectedCategoryId, Integer.parseInt(detailsValueText), budgetInterval, monthlyYear, monthlyMonth, monthlyYear, monthlyMonth, monthlyYear, monthlyMonth, monthlyYear));
        activitiesModel.setOpeningBalance(QueryUtils.calculateCarryOverBalance(selectedAccountId, selectedCategoryId, Integer.parseInt(detailsValueText), budgetInterval, monthlyYear, monthlyMonth, monthlyYear, monthlyMonth, monthlyYear, monthlyMonth, monthlyYear));
        webServiceResponseHandler.onWebServiceResult(activitiesModel);
    }

    public static ActivitiesModel createActivitiesModelFromPrefManager(PrefManager prefManager, String monthText, String yearText, String intervalType, String voucherTypeText, long eventId, long accountId, long categoryId, String unusedTransactionType, String limitClause, String voucherTypeFilter, String sortColumn) {
        ActivitiesModel activitiesModel = new ActivitiesModel(QueryUtils.getTextList("", accountId, categoryId, eventId, Integer.parseInt(voucherTypeText), intervalType, yearText, monthText, yearText, monthText, yearText, monthText, yearText, limitClause, voucherTypeFilter, sortColumn), 0.0d, 0.0d);
        activitiesModel.setAmount(QueryUtils.calculateIncomeForPeriod(accountId, categoryId, Integer.parseInt(voucherTypeText), intervalType, yearText, monthText, yearText, monthText, yearText, monthText, yearText));
        activitiesModel.setOutflowAmount(QueryUtils.calculateExpenseForPeriod(accountId, categoryId, Integer.parseInt(voucherTypeText), intervalType, yearText, monthText, yearText, monthText, yearText, monthText, yearText));
        activitiesModel.setOpeningBalance(QueryUtils.calculateCarryOverBalance(accountId, categoryId, Integer.parseInt(voucherTypeText), intervalType, yearText, monthText, yearText, monthText, yearText, monthText, yearText));
        return activitiesModel;
    }

    public static void loadCategoriesByType(PrefManager prefManager, int incomeExpenseValue, WebServiceResponseInterface responseHandler) {
        ArrayList<Hkb_category> arrayList = new ArrayList<>();
        SQLiteDatabase sQLiteDatabase = MyApplicationCompat.db();
        if (sQLiteDatabase != null) {
            Cursor cursorRawQuery = sQLiteDatabase.rawQuery("Select *,hkbcategory.id as id1,ifnull(sum(abs(hkbvoucher.vchamount)),0) as s from hkbcategory left join hkbvoucher on hkbcategory.id = hkbvoucher.categoryid where  hkbcategory.active = 1  and hkbcategory.isexpense = ? group by hkbcategory.id   order by s desc", new String[]{String.valueOf(incomeExpenseValue)});
            if (cursorRawQuery.moveToFirst()) {
                do {
                    Hkb_category hkb_category = new Hkb_category(cursorRawQuery.getDouble(cursorRawQuery.getColumnIndex("BUDGETAMOUNT")), cursorRawQuery.getString(cursorRawQuery.getColumnIndex("TITILE")), cursorRawQuery.getString(cursorRawQuery.getColumnIndex("BOXICON")), cursorRawQuery.getString(cursorRawQuery.getColumnIndex("BOXCOLOR")), cursorRawQuery.getDouble(cursorRawQuery.getColumnIndex("BALANCEAMOUNT")), cursorRawQuery.getInt(cursorRawQuery.getColumnIndex("ISEXPENSE")), cursorRawQuery.getInt(cursorRawQuery.getColumnIndex("USERID")), cursorRawQuery.getLong(cursorRawQuery.getColumnIndex("PARENTID")));
                    hkb_category.setId(Long.valueOf(cursorRawQuery.getLong(cursorRawQuery.getColumnIndex("id1"))));
                    arrayList.add(hkb_category);
                } while (cursorRawQuery.moveToNext());
            }
            cursorRawQuery.close();
        }
        responseHandler.onWebServiceResult(arrayList);
    }

    public static Hkb_category createCategoryFromValue(long categoryId) {
        return (Hkb_category) SugarRecord.findById(Hkb_category.class, Long.valueOf(categoryId));
    }

    public static void saveAccountLocally(Hkb_account hkb_account, PrefManager accountPrefManager, boolean receiveableFlag, int sync, WebServiceResponseInterface responseHandler) {
        if (receiveableFlag) {
            if (SugarRecord.count(Hkb_account.class, "UPPER(title) = ? and id != ?", new String[]{hkb_account.getTitle().toUpperCase(), String.valueOf(hkb_account.getId())}) != 0) {
                responseHandler.onWebServiceError("Account Already Exist");
                return;
            }
            responseHandler.onWebServiceResult(Long.valueOf(hkb_account.save()));
            return;
        }
        List<Hkb_account> listFind = SugarRecord.find(Hkb_account.class, "UPPER(title) = ?", hkb_account.getTitle().toUpperCase());
        if (listFind.size() != 0) {
            if (listFind.get(0).getActive() == 1) {
                responseHandler.onWebServiceResult(Long.valueOf(hkb_account.save()));
                return;
            }
            responseHandler.onWebServiceError("Account Already Exist");
            return;
        }
        responseHandler.onWebServiceResult(Long.valueOf(hkb_account.save()));
    }

    public static void updateAccount(Context context, Hkb_account hkb_account, PrefManager prefManager, boolean accountFlag, WebServiceResponseInterface webServiceResponseInterface) {
        // Sync-only update removed; the caller has already saved the account locally.
    }

    public static void saveBudgetsLocally(ArrayList<Hkb_budget> arrayList, PrefManager prefManager, boolean arrayFlag, int sync, boolean dataSyncFlag, WebServiceResponseInterface webServiceResponseHandler) {
        for (int index = 0; index < arrayList.size(); index++) {
            if (dataSyncFlag && index == 0) {
                arrayList.get(index).setActive(0);
            }
            arrayList.get(index).save();
        }
        webServiceResponseHandler.onWebServiceResult("");
    }

    public static void updateBudget(Context context, Hkb_budget hkb_budget, PrefManager prefManager, boolean budgetFlag, WebServiceResponseInterface webServiceResponseInterface) {
        // Sync-only update removed.
    }

    public static void saveCategoryLocally(Hkb_category hkb_category, PrefManager prefManager, boolean categoryFlag, int sync, WebServiceResponseInterface responseHandler) {
        if (categoryFlag) {
            if (SugarRecord.count(Hkb_category.class, "UPPER(titile) = ? and id != ?", new String[]{hkb_category.getTitile().toUpperCase(), String.valueOf(hkb_category.getId())}) != 0) {
                responseHandler.onWebServiceError("Category Already Exist");
                return;
            }
            hkb_category.save();
            responseHandler.onWebServiceResult("");
            return;
        }
        List<Hkb_category> listFind = SugarRecord.find(Hkb_category.class, "UPPER(titile) = ?", hkb_category.getTitile().toUpperCase());
        if (listFind.size() != 0) {
            if (listFind.get(0).getActive() != 2) {
                responseHandler.onWebServiceError("Category Already Exist");
                return;
            }
            Hkb_category hkbCategory = listFind.get(0);
            hkbCategory.setActive(1);
            responseHandler.onWebServiceResult(Long.valueOf(hkbCategory.save()));
            return;
        }
        hkb_category.save();
        responseHandler.onWebServiceResult("");
    }

    public static void updateCategory(Context context, Hkb_category hkb_category, PrefManager prefManager, boolean categoryFlag, WebServiceResponseInterface webServiceResponseInterface) {
        // Sync-only update removed.
    }

    public static void saveEventLocally(Hkb_event hkb_event, PrefManager prefManager, boolean eventFlag, int sync, WebServiceResponseInterface webServiceResponseHandler) {
        hkb_event.save();
        webServiceResponseHandler.onWebServiceResult(hkb_event);
    }

    public static void updateEvent(Context context, Hkb_event hkb_event, PrefManager prefManager, boolean eventFlag, WebServiceResponseInterface webServiceResponseInterface) {
        // Sync-only update removed.
    }

    public static void saveGoalLocally(Hkb_goal hkb_goal, PrefManager prefManager, boolean goalFlag, int sync, WebServiceResponseInterface webServiceResponseHandler) {
        hkb_goal.save();
        webServiceResponseHandler.onWebServiceResult("");
    }

    public static void updateGoal(Context context, Hkb_goal hkb_goal, PrefManager prefManager, boolean goalFlag, WebServiceResponseInterface webServiceResponseInterface) {
        // Sync-only update removed.
    }

    public static void saveGoalTransactionLocally(Hkb_goal_trx hkb_goal_trx, PrefManager prefManager, boolean goalFlag, int sync, WebServiceResponseInterface webServiceResponseHandler) {
        hkb_goal_trx.save();
        webServiceResponseHandler.onWebServiceResult("");
    }

    public static void updateGoalTransaction(Context context, Hkb_goal_trx hkb_goal_trx, PrefManager prefManager, boolean goalFlag, WebServiceResponseInterface webServiceResponseInterface) {
        // Sync-only update removed.
    }

    public static void saveVouchersAndNotify(PrefManager prefManager, boolean prefFlag, int sync, WebServiceResponseInterface deleteAccountSyncResponseHandler, Hkb_voucher... hkb_voucherArr) {
        long prefValue = 0;
        for (int index = 0; index < hkb_voucherArr.length; index++) {
            prefValue = hkb_voucherArr[index].save();
        }
        deleteAccountSyncResponseHandler.onWebServiceResult(Long.valueOf(prefValue));
    }

    public static void saveVouchers(Context context, PrefManager prefManager, boolean prefFlag, WebServiceResponseInterface webServiceResponseInterface, Hkb_voucher... hkb_voucherArr) {
        long prefValue = 0;
        for (int index = 0; index < hkb_voucherArr.length; index++) {
            prefValue = hkb_voucherArr[index].save();
        }
        webServiceResponseInterface.onWebServiceResult(Long.valueOf(prefValue));
    }

    public void loadFlyers(int webValue, WebServiceResponseInterface responseHandler) {
        // Remote flyer list removed.
    }

    public void loadDeals(WebServiceResponseInterface webServiceResponseInterface) {
        // Remote deals list removed.
    }

    public void loadDealsForPartner(WebServiceResponseInterface responseHandler, int webValue) {
        // Remote deals list removed.
    }
}
