package com.iamfaizankhalid.hysabkytab.utilities;

import android.content.Context;
import android.os.Build;
import android.os.Environment;
import com.iamfaizankhalid.hysabkytab.helper.Constants;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class FileUtils {
    public static void copyFile(File file, File localFile) throws Throwable {
        File parent = localFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        if (!localFile.exists()) {
            localFile.createNewFile();
        }
        try (FileInputStream in = new FileInputStream(file); FileOutputStream out = new FileOutputStream(localFile)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            out.flush();
        }
    }

    public static void copyDatabaseBackup(String path, String databaseDirectory, String databaseName) throws Throwable {
        try {
            File file = new File(path);
            File localFile = new File(databaseDirectory, file.getName());
            if (!localFile.exists()) {
                copyFile(file, localFile);
            }
            if (file.isDirectory()) {
                for (String errorMessage : file.list()) {
                    copyDatabaseBackup(new File(file, errorMessage).getPath(), localFile.getPath(), databaseName);
                }
                return;
            }
            copyFile(file, localFile);
            File copyFile = new File(databaseDirectory, databaseName + ".db");
            localFile.setWritable(true);
            localFile.renameTo(copyFile);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public static void restoreDatabaseFromBackup(String errorMessage) throws Throwable {
        StringBuilder builder = new StringBuilder();
        builder.append(Constants.storageDirectory);
        builder.append(errorMessage.trim());
        builder.append(".db");
        copyDatabaseBackup(builder.toString(), Constants.databaseDirectory, Constants.databaseName);
    }

    public static void exportDatabaseBackup(Context context, String errorMessage) throws Throwable {
        if (Build.VERSION.SDK_INT >= 30) {
            copyDatabaseBackup(Constants.databasePath, Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getPath() + "/HysabKytab/Backup", errorMessage);
            return;
        }
        copyDatabaseBackup(Constants.databasePath, Environment.getExternalStorageDirectory().getAbsolutePath() + "/HysabKytab", errorMessage);
    }

    public static String readUtf8(InputStream inputStream) {
        try {
            byte[] inputValueArray = new byte[inputStream.available()];
            inputStream.read(inputValueArray);
            inputStream.close();
            return new String(inputValueArray, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            exception.printStackTrace();
            return null;
        }
    }
}
