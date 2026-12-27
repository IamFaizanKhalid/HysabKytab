package com.iamfaizankhalid.hysabkytab.utilities;

import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import java.io.IOException;

/* Camera / document URI utilities. */
public class UriUtils {
    public static String formatContext(Context context, Uri uri, String errorMessage, String[] textarray) {
        try (Cursor cursor = context.getContentResolver().query(uri, new String[]{"_data"}, errorMessage, textarray, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex("_data");
                if (index >= 0) {
                    return cursor.getString(index);
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    public static String getPathFromUri(Context context, Uri uri) {
        if (uri == null) {
            return null;
        }
        try {
            if (Build.VERSION.SDK_INT >= 19 && DocumentsContract.isDocumentUri(context, uri)) {
                if (isExternalStorageDocument(uri)) {
                    String[] parts = DocumentsContract.getDocumentId(uri).split(":");
                    if (parts.length > 1 && "primary".equalsIgnoreCase(parts[0])) {
                        return Environment.getExternalStorageDirectory() + "/" + parts[1];
                    }
                } else if (checkUri(uri)) {
                    String id = DocumentsContract.getDocumentId(uri);
                    return formatContext(context, ContentUris.withAppendedId(Uri.parse("content://downloads/public_downloads"), Long.parseLong(id)), null, null);
                } else if (isMediaDocument(uri)) {
                    String[] parts = DocumentsContract.getDocumentId(uri).split(":");
                    if (parts.length > 1) {
                        Uri contentUri = null;
                        if ("image".equals(parts[0])) {
                            contentUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                        } else if ("video".equals(parts[0])) {
                            contentUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
                        } else if ("audio".equals(parts[0])) {
                            contentUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
                        }
                        if (contentUri != null) {
                            return formatContext(context, contentUri, "_id=?", new String[]{parts[1]});
                        }
                    }
                }
            } else if ("content".equalsIgnoreCase(uri.getScheme())) {
                return formatContext(context, uri, null, null);
            } else if ("file".equalsIgnoreCase(uri.getScheme())) {
                return uri.getPath();
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    public static boolean checkUri(Uri uri) {
        return "com.android.providers.downloads.documents".equals(uri.getAuthority());
    }

    public static boolean isExternalStorageDocument(Uri uri) {
        return "com.android.externalstorage.documents".equals(uri.getAuthority());
    }

    public static boolean isMediaDocument(Uri uri) {
        return "com.android.providers.media.documents".equals(uri.getAuthority());
    }

    private static Bitmap rotate(Bitmap bitmap, float degrees) {
        Matrix matrix = new Matrix();
        matrix.postRotate(degrees);
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
    }

    public static Bitmap createBitmapFromContext(Context context, Bitmap bitmap, Uri uri) throws IOException {
        ExifInterface exif = Build.VERSION.SDK_INT > 23 ? new ExifInterface(context.getContentResolver().openInputStream(uri)) : new ExifInterface(uri.getPath());
        int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
        if (orientation == ExifInterface.ORIENTATION_ROTATE_180) {
            return rotate(bitmap, 180);
        }
        if (orientation == ExifInterface.ORIENTATION_ROTATE_90) {
            return rotate(bitmap, 90);
        }
        if (orientation == ExifInterface.ORIENTATION_ROTATE_270) {
            return rotate(bitmap, 270);
        }
        return bitmap;
    }
}
