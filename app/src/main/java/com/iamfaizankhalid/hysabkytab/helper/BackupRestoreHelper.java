package com.iamfaizankhalid.hysabkytab.helper;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import com.iamfaizankhalid.hysabkytab.app.MyApplication;
import com.iamfaizankhalid.hysabkytab.utilities.DateUtils;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/** File and database operations for local device backup and restore. */
public final class BackupRestoreHelper {
    private static final String BACKUP_PREFIX = "HK Backup ";
    private static final String BACKUP_FOLDER = "HysabKytab/Backup";

    private BackupRestoreHelper() {
    }

    public static String backupFileName() {
        return BACKUP_PREFIX + DateUtils.formatDate(DateUtils.getDate()) + ".db";
    }

    public static String backup(Activity activity) throws Exception {
        File source = databaseFile(activity);
        if (!source.exists()) {
            throw new IOException("Database file not found");
        }
        String name = backupFileName();
        String savedPath;
        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver resolver = activity.getContentResolver();
            ContentValues contentValues = new ContentValues();
            contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
            contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "application/octet-stream");
            contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/" + BACKUP_FOLDER);
            Uri target = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues);
            if (target == null) {
                throw new IOException("Could not create backup file");
            }
            OutputStream out = resolver.openOutputStream(target);
            if (out == null) {
                throw new IOException("Could not open backup file");
            }
            try (InputStream in = new FileInputStream(source); OutputStream output = out) {
                copyStream(in, output);
            }
            savedPath = Environment.DIRECTORY_DOWNLOADS + "/" + BACKUP_FOLDER + "/" + name;
        } else {
            File dir = new File(Environment.getExternalStorageDirectory(), "HysabKytab");
            File target = new File(dir, name);
            copyFile(source, target);
            savedPath = target.getAbsolutePath();
        }
        return savedPath;
    }

    public static Long lastBackupTimestamp(Context context) {
        Long lastBackup = null;
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                String selection = MediaStore.MediaColumns.RELATIVE_PATH + "=? AND " + MediaStore.MediaColumns.DISPLAY_NAME + " LIKE ?";
                String[] refreshTextArray = new String[]{
                        Environment.DIRECTORY_DOWNLOADS + "/" + BACKUP_FOLDER + "/",
                        BACKUP_PREFIX + "%.db"
                };
                try (Cursor cursor = context.getContentResolver().query(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                        new String[]{MediaStore.MediaColumns.DATE_MODIFIED},
                        selection,
                        refreshTextArray,
                        MediaStore.MediaColumns.DATE_MODIFIED + " DESC")) {
                    if (cursor != null && cursor.moveToFirst()) {
                        lastBackup = Long.valueOf(cursor.getLong(0) * 1000L);
                    }
                }
            } else {
                File dir = new File(Environment.getExternalStorageDirectory(), "HysabKytab");
                File[] files = dir.listFiles();
                if (files != null) {
                    for (File file : files) {
                        if (file.isFile() && file.getName().startsWith(BACKUP_PREFIX) && file.getName().endsWith(".db")) {
                            if (lastBackup == null || file.lastModified() > lastBackup.longValue()) {
                                lastBackup = Long.valueOf(file.lastModified());
                            }
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return lastBackup;
    }

    public static String displayName(Context context, Uri uri) {
        if (uri == null || context == null) {
            return null;
        }
        try (Cursor cursor = context.getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getString(0);
            }
        } catch (Exception ignored) {
        }
        String path = uri.getLastPathSegment();
        return path == null ? null : path.substring(path.lastIndexOf('/') + 1);
    }

    public static void restore(Activity activity, Uri uri) throws Exception {
        MyApplication.getSugarDb().getDB().close();
        File target = databaseFile(activity);
        copyUri(activity, uri, target);
        new File(target.getPath() + "-journal").delete();
        new File(target.getPath() + "-wal").delete();
        new File(target.getPath() + "-shm").delete();
        SQLiteDatabase restored = SQLiteDatabase.openDatabase(target.getPath(), null, SQLiteDatabase.OPEN_READWRITE);
        try {
            if (restored.getVersion() != 1) {
                // Let Sugar ORM upgrade older backups to the consolidated first migration.
                restored.setVersion(0);
            }
        } finally {
            restored.close();
        }
    }

    private static File databaseFile(Context context) {
        return context.getDatabasePath("hk_db_250.db");
    }

    private static void copyFile(File source, File destination) throws IOException {
        File parent = destination.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (InputStream in = new FileInputStream(source); OutputStream out = new FileOutputStream(destination)) {
            copyStream(in, out);
        }
    }

    private static void copyUri(Activity activity, Uri source, File destination) throws IOException {
        File parent = destination.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        InputStream in = activity.getContentResolver().openInputStream(source);
        if (in == null) {
            throw new IOException("Cannot open selected backup");
        }
        try (InputStream input = in; OutputStream out = new FileOutputStream(destination)) {
            copyStream(input, out);
        }
    }

    private static void copyStream(InputStream in, OutputStream out) throws IOException {
        byte[] buffer = new byte[8192];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
        out.flush();
    }
}
