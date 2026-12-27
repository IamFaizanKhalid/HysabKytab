package com.iamfaizankhalid.hysabkytab;

import android.database.sqlite.SQLiteDatabase;
import com.iamfaizankhalid.hysabkytab.app.MyApplication;
import com.orm.SugarDb;

/** Small accessor for the app's Sugar ORM database that does not depend on Activity state. */
public final class MyApplicationCompat {
    private MyApplicationCompat() {
    }

    public static SQLiteDatabase db() {
        try {
            SugarDb sugarDb = MyApplication.getSugarDb();
            if (sugarDb == null) {
                return null;
            }
            return sugarDb.getDB();
        } catch (Throwable exception) {
            return null;
        }
    }
}
