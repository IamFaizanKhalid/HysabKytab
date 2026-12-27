package com.iamfaizankhalid.hysabkytab.utilities;

import android.app.Activity;
import android.view.View;
import android.widget.ProgressBar;

public class ProgressBarUtils {
    public static void hideProgressBar(ProgressBar progressBar, Activity activity) {
        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }
    }

    public static void showProgressBar(ProgressBar progressBar, Activity activity) {
        if (progressBar != null) {
            progressBar.setVisibility(View.VISIBLE);
        }
    }
}
