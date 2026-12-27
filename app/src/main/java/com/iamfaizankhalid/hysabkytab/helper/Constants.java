package com.iamfaizankhalid.hysabkytab.helper;

import android.os.Environment;

public class Constants {


    public static String databasePath = Environment.getDataDirectory().getPath() + "/data/com.iamfaizankhalid.hysabkytab/databases/hk_db_250.db";


    public static String databaseDirectory = Environment.getDataDirectory().getPath() + "/data/com.iamfaizankhalid.hysabkytab/databases";


    public static String storageDirectory = Environment.getExternalStorageDirectory().getAbsolutePath() + "/HysabKytab/";


    public static String excelDirectory = Environment.getExternalStorageDirectory().getAbsolutePath() + "/HysabKytab/Excel/";


    public static String noBackupLabel = "No Backup";


    public static String databaseName = "hk_db_250";
}
