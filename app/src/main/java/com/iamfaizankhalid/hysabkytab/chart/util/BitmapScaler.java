package com.iamfaizankhalid.hysabkytab.chart.util;

import android.graphics.Bitmap;

public class BitmapScaler {
    public static Bitmap createBitmapFromBitmap(Bitmap bitmap, int width, int height) {
        return Bitmap.createScaledBitmap(bitmap, width, height, true);
    }
}
