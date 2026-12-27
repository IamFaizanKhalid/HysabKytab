package com.iamfaizankhalid.hysabkytab.app;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Build;
import android.os.StrictMode;
import androidx.lifecycle.MutableLiveData;
import androidx.multidex.MultiDex;
import com.google.gson.Gson;
import com.iamfaizankhalid.hysabkytab.components.custom_fonts.TypeFactory;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.models.TravelModel;
import com.iamfaizankhalid.hysabkytab.utilities.DataMaintenanceUtils;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import com.orm.SugarApp;
import com.orm.SugarDb;
import java.util.Calendar;

public class MyApplication extends SugarApp {
    private static MyApplication myApplication;
    private static Context applicationContext;
    public static MutableLiveData<Boolean> mutableLiveData;

    private TypeFactory typeFactory;
    public static final String simpleName = MyApplication.class.getSimpleName();
    public static SugarDb applicationSugarDb = null;

    private void createBackupNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            ((NotificationManager) getSystemService(NotificationManager.class)).createNotificationChannel(new NotificationChannel("backupRecordsId", "backupRecordChannelName", 3));
        }
    }

    public static Context getAppContext() {
        return applicationContext;
    }

    public static synchronized MyApplication getMyApplication() {
        return myApplication;
    }

    public static SugarDb getSugarDb() {
        SugarDb sugarDb = applicationSugarDb;
        return sugarDb == null ? new SugarDb(getAppContext()) : sugarDb;
    }

    @Override
    protected void attachBaseContext(Context context) {
        super.attachBaseContext(context);
        MultiDex.install(this);
    }

    public Typeface createTypefaceFromValue(int customValue) {
        if (this.typeFactory == null) {
            this.typeFactory = new TypeFactory(this);
        }
        if (customValue == 1) {
            return this.typeFactory.getTypeface();
        }
        if (customValue == 2) {
            return this.typeFactory.getMediumTypeface();
        }
        if (customValue != 3) {
            return customValue != 4 ? this.typeFactory.getTypeface() : this.typeFactory.getBlackTypeface();
        }
        return this.typeFactory.getSemiBoldTypeface();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        applicationContext = getApplicationContext();
        myApplication = this;
        mutableLiveData = new MutableLiveData<>();
        DataMaintenanceUtils.seedDefaultsIfEmpty(getApplicationContext());
        createBackupNotificationChannel();
        StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder().build());
        PrefManager prefManager = new PrefManager(getApplicationContext());
        if (prefManager.getTravelMode() != null) {
            TravelModel travelModel = (TravelModel) new Gson().fromJson(prefManager.getTravelMode(), TravelModel.class);
            if (travelModel != null && DateUtils.checkDate(DateUtils.createDateFromText(Calendar.getInstance().get(5) + "/" + (Calendar.getInstance().get(2) + 1) + "/" + Calendar.getInstance().get(1)), DateUtils.createDateFromText(travelModel.getText()), DateUtils.createDateFromText(travelModel.getEndDate()))) {
                return;
            }
            prefManager.resetTravelMode(null, "MyApp");
        }
    }

}
