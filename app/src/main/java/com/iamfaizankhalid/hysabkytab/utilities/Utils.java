package com.iamfaizankhalid.hysabkytab.utilities;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.widget.EditText;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import com.iamfaizankhalid.hysabkytab.R;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.Date;

public class Utils {

    public static String[] utilsTextArray = {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};

    public static String[] getTexts() {
        return new String[]{"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
    }

    public static int hasDrawable(String boxicon, Context context) {
        if (boxicon == null) {
            return context.getResources().getIdentifier("@drawable/bt_1", null, context.getPackageName());
        }
        if (!boxicon.contains("@drawable")) {
            boxicon = "@drawable/" + boxicon;
        }
        try {
            return context.getResources().getIdentifier(boxicon, null, context.getPackageName());
        } catch (Exception unused) {
            return 0;
        }
    }

    public static String formatContext(Context context, Uri uri) throws Throwable {
        boolean isExternalStorageDocument = UriUtils.isExternalStorageDocument(uri);
        String result = "";
        if (isExternalStorageDocument) {
            String[] textarray = DocumentsContract.getDocumentId(uri).split(":");
            String volumeId = textarray[0];
            if ("primary".equalsIgnoreCase(volumeId)) {
                return Environment.getExternalStorageDirectory() + "/" + textarray[1];
            }
            if (Build.VERSION.SDK_INT <= 20) {
                return "/storage/" + volumeId + "/" + textarray[1];
            }
            File[] externalMediaDirs = context.getExternalMediaDirs();
            if (externalMediaDirs.length <= 1) {
                return "";
            }
            String absolutePath = externalMediaDirs[1].getAbsolutePath();
            return absolutePath.substring(0, absolutePath.indexOf("Android")) + textarray[1];
        }
        Uri externalContentUri = null;
        if (!UriUtils.checkUri(uri)) {
            if (!DocumentsContract.isDocumentUri(context, uri)) {
                Cursor cursorQuery = context.getContentResolver().query(uri, new String[]{"_data"}, null, null, null);
                if (cursorQuery != null) {
                    int columnIndexOrThrow = cursorQuery.getColumnIndexOrThrow("_data");
                    if (cursorQuery.moveToFirst()) {
                        result = cursorQuery.getString(columnIndexOrThrow);
                    }
                    cursorQuery.close();
                }
                return result;
            }
            String[] documentIdParts = DocumentsContract.getDocumentId(uri).split(":");
            String documentId = documentIdParts.length > 1 ? documentIdParts[1] : documentIdParts[0];
            String documentType = documentIdParts[0];
            if ("image".equals(documentType)) {
                externalContentUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
            } else if ("video".equals(documentType)) {
                externalContentUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
            } else if ("audio".equals(documentType)) {
                externalContentUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
            }
            Cursor dataCursor = context.getContentResolver().query(externalContentUri, new String[]{"_data"}, "_id=?", new String[]{documentId}, null);
            if (dataCursor != null) {
                int columnIndex = dataCursor.getColumnIndex("_data");
                if (dataCursor.moveToFirst()) {
                    result = dataCursor.getString(columnIndex);
                }
                dataCursor.close();
            }
            return result;
        }
        try {
            Cursor dataCursor = context.getContentResolver().query(uri, new String[]{"_data"}, null, null, null);
            if (dataCursor != null) {
                try {
                    if (dataCursor.moveToFirst()) {
                        return dataCursor.getString(dataCursor.getColumnIndexOrThrow("_data"));
                    }
                } finally {
                    dataCursor.close();
                }
            }
        } catch (Throwable exception) {
            exception.printStackTrace();
        }
        return null;
    }

    public static String getTransactionTypeLabel(String useCase) {
        if (useCase == null) {
            return "Transfer";
        }
        if (useCase.equalsIgnoreCase("Pay")) {
            return "Money Sent";
        }
        if (useCase.equalsIgnoreCase("Receive")) {
            return "Money Received";
        }
        if (useCase.equalsIgnoreCase("lend")) {
            return "Money Lent";
        }
        if (useCase.equalsIgnoreCase("borrow")) {
            return "Money Borrowed";
        }
        if (useCase.equalsIgnoreCase("atm")) {
            return "ATM Withdrawal";
        }
        return useCase.equalsIgnoreCase("savings") ? "Savings" : "Transfer";
    }

    public static String formatBitmap(Bitmap bitmap) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 40, byteArrayOutputStream);
        return Base64.encodeToString(byteArrayOutputStream.toByteArray(), 0);
    }

    public static String getTransactionModeLabel(int incomeExpenseValue) {
        if (incomeExpenseValue == 1) {
            return "Expense";
        }
        return incomeExpenseValue == 0 ? "Income" : "Transfer";
    }

    public static byte[] createValuesFromText(String userImage) {
        try {
            return Base64.decode(userImage, 0);
        } catch (Exception exception) {
            return null;
        }
    }

    public static boolean checkContext(Context context) {
        /* Offline build: connectivity checks are disabled. */
        return false;
    }

    public static boolean checkEditText(EditText editText) {
        if (!editText.getText().toString().trim().matches("")) {
            return true;
        }
        editText.setError("Required field");
        return false;
    }

    @TargetApi(16)
    public static boolean hasStoragePermission(Context context) {
        if (Build.VERSION.SDK_INT < 23 || ContextCompat.checkSelfPermission(context, "android.permission.READ_EXTERNAL_STORAGE") == 0 || ContextCompat.checkSelfPermission(context, "android.permission.WRITE_EXTERNAL_STORAGE") == 0) {
            return true;
        }
        Activity activity = (Activity) context;
        if (ActivityCompat.shouldShowRequestPermissionRationale(activity, "android.permission.READ_EXTERNAL_STORAGE") && ActivityCompat.shouldShowRequestPermissionRationale(activity, "android.permission.WRITE_EXTERNAL_STORAGE")) {
            return false;
        }
        ActivityCompat.requestPermissions(activity, new String[]{"android.permission.READ_EXTERNAL_STORAGE", "android.permission.WRITE_EXTERNAL_STORAGE"}, androidx.appcompat.R.styleable.AppCompatTheme_windowMinWidthMinor);
        return false;
    }

    public static void shareFileViaEmail(Uri uri, Context context) {
        Intent intent = new Intent("android.intent.action.SEND");
        intent.setType("vnd.android.cursor.dir/email");
        intent.putExtra("android.intent.extra.EMAIL", new String[0]);
        intent.putExtra("android.intent.extra.STREAM", uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        intent.putExtra("android.intent.extra.SUBJECT", "HYSAB KYTAB transaction data ");
        context.startActivity(Intent.createChooser(intent, "Send email..."));
    }

    public static void showReminderNotification(PendingIntent pendingIntent, String messageExtra, Context context) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "channel_reminder")
                .setSmallIcon(R.drawable.hk_icon)
                .setContentTitle("Hysab Kytab")
                .setContentText(messageExtra)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setColor(Color.RED)
                .setVibrate(new long[]{250, 250, 250, 250});
        try {
            RingtoneManager.getRingtone(context, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)).play();
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        NotificationManager notificationManager = (NotificationManager) context.getSystemService("notification");
        if (Build.VERSION.SDK_INT >= 26) {
            notificationManager.createNotificationChannel(new NotificationChannel("channel_reminder", "Reminder", NotificationManager.IMPORTANCE_HIGH));
        }
        notificationManager.notify(0, builder.build());
    }

    public static long generateRecordId() {
        double time = new Date().getTime();
        double offset = Math.floor(Math.random() * 10000);
        return (long) (time + offset + 1);
    }

    public static int calculateContext(Context context, int sliceIndex) {
        return context.getResources().getIntArray(R.array.mdcolor_700)[sliceIndex];
    }

    public static void showReminderHelp(Context context, String reminderHelp, String reminder, View utilsView) {
    }
}

