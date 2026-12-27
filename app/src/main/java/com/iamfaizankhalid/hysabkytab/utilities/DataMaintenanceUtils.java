package com.iamfaizankhalid.hysabkytab.utilities;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.database.Hkb_budget;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.database.Hkb_event;
import com.iamfaizankhalid.hysabkytab.database.Hkb_goal;
import com.iamfaizankhalid.hysabkytab.database.Hkb_goal_trx;
import com.iamfaizankhalid.hysabkytab.database.Hkb_notifications;
import com.iamfaizankhalid.hysabkytab.database.Hkb_reminder;
import com.iamfaizankhalid.hysabkytab.database.Hkb_voucher;
import com.orm.SugarRecord;
import io.reactivex.Observable;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.concurrent.Callable;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Clears local records and seeds the bundled default categories and accounts. */
public final class DataMaintenanceUtils {
    private DataMaintenanceUtils() {
    }

    public static void resetAllData(int resetOption, Activity activity) {
        Observable.fromCallable(new CallableTask(activity))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new DataResetObserver(activity));
    }

    public static void deleteAllRecords(Context context) {
        SugarRecord.deleteAll(Hkb_account.class);
        SugarRecord.deleteAll(Hkb_category.class);
        SugarRecord.deleteAll(Hkb_voucher.class);
        SugarRecord.deleteAll(Hkb_goal.class);
        SugarRecord.deleteAll(Hkb_goal_trx.class);
        SugarRecord.deleteAll(Hkb_budget.class);
        SugarRecord.deleteAll(Hkb_notifications.class);
        SugarRecord.deleteAll(Hkb_event.class);
        AlarmUtils.cancelAllExpenseReminders(context);
        SugarRecord.deleteAll(Hkb_reminder.class);
    }

    public static void seedDefaultsIfEmpty(Context context) {
        try {
            if (SugarRecord.count(Hkb_category.class) == 0 && SugarRecord.count(Hkb_account.class) == 0) {
                seedDefaultData(
                        context.getAssets().open("core/hkb_category.json"),
                        context.getAssets().open("core/hkb_account.json"),
                        context.getAssets().open("core/core_country.json"),
                        context.getAssets().open("core/core_city.json"),
                        context.getAssets().open("core/core_area.json"));
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public static void seedDefaultData(
            InputStream categoryStream,
            InputStream accountStream,
            InputStream countryStream,
            InputStream cityStream,
            InputStream areaStream) {
        ArrayList<Hkb_category> categories = new ArrayList<>();
        ArrayList<Hkb_account> accounts = new ArrayList<>();
        try {
            JSONArray categoryJson = new JSONArray(FileUtils.readUtf8(categoryStream));
            for (int index = 0; index < categoryJson.length(); index++) {
                JSONObject item = categoryJson.getJSONObject(index);
                Hkb_category category = new Hkb_category(
                        item.getDouble("budget_amount"),
                        item.getString("title"),
                        item.getString("box_icon"),
                        item.getString("box_color"),
                        Double.parseDouble(item.getString("balance_amount")),
                        item.getInt("is_expense"),
                        Integer.parseInt(item.getString("user_id")));
                category.setFlex3(item.getString("tags"));
                category.setId(item.getLong("category_id"));
                category.setSync(1);
                categories.add(category);
            }
            SugarRecord.saveInTx(categories);

            JSONArray accountJson = new JSONArray(FileUtils.readUtf8(accountStream));
            for (int index = 0; index < accountJson.length(); index++) {
                JSONObject item = accountJson.getJSONObject(index);
                Hkb_account account = new Hkb_account(
                        item.getString("title"),
                        Double.parseDouble(item.getString("balance_amount")),
                        Integer.parseInt(item.getString("user_id")),
                        item.getString("box_color"),
                        item.getString("box_icon"),
                        1);
                account.setFlex1("1");
                account.setId(item.getLong("account_id"));
                account.setAcctype(item.getString("acc_type"));
                account.setSync(1);
                accounts.add(account);
            }
            SugarRecord.saveInTx(accounts);
        } catch (JSONException exception) {
            exception.printStackTrace();
        }
    }

    private static class DataResetObserver implements Observer<Integer> {
        final Activity resetActivity;

        DataResetObserver(Activity activity) {
            this.resetActivity = activity;
        }

        @Override
        public void onComplete() {
        }

        @Override
        public void onSubscribe(Disposable disposable) {
        }

        @Override
        public void onError(Throwable exception) {
        }

        @Override
        public void onNext(Integer value) {
            try {
                seedDefaultData(
                        this.resetActivity.getResources().getAssets().open("core/hkb_category.json"),
                        this.resetActivity.getResources().getAssets().open("core/hkb_account.json"),
                        this.resetActivity.getResources().getAssets().open("core/core_country.json"),
                        this.resetActivity.getResources().getAssets().open("core/core_city.json"),
                        this.resetActivity.getResources().getAssets().open("core/core_area.json"));
                Intent intent = this.resetActivity.getIntent();
                this.resetActivity.finish();
                this.resetActivity.startActivity(intent);
            } catch (IOException exception) {
                exception.printStackTrace();
            }
        }
    }

    private static class CallableTask implements Callable<Integer> {
        final Activity activity;

        CallableTask(Activity activity) {
            this.activity = activity;
        }

        @Override
        public Integer call() {
            deleteAllRecords(this.activity);
            return 0;
        }
    }
}
