package com.iamfaizankhalid.hysabkytab.helper;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import com.iamfaizankhalid.hysabkytab.database.Hkb_account;
import com.iamfaizankhalid.hysabkytab.database.Hkb_budget;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.database.Hkb_event;
import com.iamfaizankhalid.hysabkytab.database.Hkb_goal;
import com.iamfaizankhalid.hysabkytab.database.Hkb_goal_trx;
import com.iamfaizankhalid.hysabkytab.database.Hkb_voucher;
import com.orm.SugarDb;
import com.orm.SugarRecord;
import java.util.List;

public class BackupRestoreQueryUtils {
    public static List<Hkb_account> getTextList(String backupRestoreQueryText, String backupRestoreQueryValue) {
        return SugarRecord.find(Hkb_account.class, "sync = ?", backupRestoreQueryText);
    }

    public static List<Hkb_budget> findBudgetsBySync(String backupRestoreQueryText, String backupRestoreQueryValue) {
        return SugarRecord.find(Hkb_budget.class, "sync = ?", backupRestoreQueryText);
    }

    public static List<Hkb_category> findCategoriesBySync(String backupRestoreQueryText, String backupRestoreQueryValue) {
        return SugarRecord.find(Hkb_category.class, "sync = ?", backupRestoreQueryText);
    }

    public static List<Hkb_event> findEventsBySync(String backupRestoreQueryText, String backupRestoreQueryValue) {
        return SugarRecord.find(Hkb_event.class, "sync = ?", backupRestoreQueryText);
    }

    public static List<Hkb_goal_trx> findGoalTransactionsBySync(String backupRestoreQueryText, String backupRestoreQueryValue) {
        return SugarRecord.find(Hkb_goal_trx.class, "sync = ?", backupRestoreQueryText);
    }

    public static List<Hkb_goal> findGoalsBySync(String backupRestoreQueryText, String backupRestoreQueryValue) {
        return SugarRecord.find(Hkb_goal.class, "sync = ?", backupRestoreQueryText);
    }

    public static List<Hkb_voucher> findVouchersBySync(String backupRestoreQueryText, String backupRestoreQueryValue) {
        return SugarRecord.find(Hkb_voucher.class, "sync = ?", backupRestoreQueryText);
    }

    public static double calculateContext(Context context) {
        SQLiteDatabase sQLiteDatabaseA = new SugarDb(context).getDB();
        String backupRestoreQueryText = "update hkbaccount set sync = 0;update hkbcategory set sync = 0;update hkbevent set sync = 0;update hkbvoucher set sync = 0;";
        sQLiteDatabaseA.execSQL("update hkbaccount set sync = 0;");
        sQLiteDatabaseA.execSQL("update hkbcategory set sync = 0;");
        sQLiteDatabaseA.execSQL("update hkbevent set sync = 0;");
        sQLiteDatabaseA.execSQL("update hkbbudget set sync = 0;");
        sQLiteDatabaseA.execSQL("update hkbgoal set sync = 0;");
        sQLiteDatabaseA.execSQL("update hkbgoaltrx set sync = 0;");
        sQLiteDatabaseA.execSQL("update hkbvoucher set sync = 0;");
        return 1.0d;
    }
}
