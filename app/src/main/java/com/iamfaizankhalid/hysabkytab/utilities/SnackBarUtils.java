package com.iamfaizankhalid.hysabkytab.utilities;

import android.content.Context;
import android.view.View;
import android.widget.TextView;
import com.google.android.material.snackbar.Snackbar;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;
import com.iamfaizankhalid.hysabkytab.listeners.AccountRemoveProfileListener;

public class SnackBarUtils {


    public static void showSuccessSnackbar(View content, String snackBarText, int snackBarValue) {
        Snackbar snackbarY = Snackbar.make(content, snackBarText, snackBarValue);
        View viewB = snackbarY.getView();
        TextView textView = (TextView) viewB.findViewById(R.id.snackbar_text);
        textView.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_done_white_24dp, 0, 0, 0);
        textView.setCompoundDrawablePadding(10);
        textView.setGravity(16);
        textView.setPadding(10, 10, 0, 0);
        textView.setCompoundDrawablePadding(10);
        viewB.setBackgroundColor(content.getResources().getColor(R.color.colorPrimaryDark));
        textView.setTextColor(-1);
        snackbarY.show();
    }

    public static Snackbar createSnackbarFromView(View content, String snackbarText, int snackbarValue) {
        Snackbar snackbarY = Snackbar.make(content, snackbarText, -2);
        View viewB = snackbarY.getView();
        TextView textView = (TextView) viewB.findViewById(R.id.snackbar_text);
        textView.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_warning_white_24dp, 0, 0, 0);
        textView.setPadding(10, 10, 0, 0);
        textView.setGravity(16);
        textView.setCompoundDrawablePadding(10);
        viewB.setBackgroundColor(content.getResources().getColor(R.color.hk_black));
        textView.setTextColor(-1);
        snackbarY.setActionTextColor(-1);
        snackbarY.setAction("DISMISS", clickedView -> snackbarY.dismiss());
        snackbarY.show();
        return snackbarY;
    }

    public static void showWarningSnackbar(View content, String snackBarText, int snackBarValue) {
        Snackbar snackbarY = Snackbar.make(content, snackBarText, snackBarValue);
        View viewB = snackbarY.getView();
        TextView textView = (TextView) viewB.findViewById(R.id.snackbar_text);
        textView.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_warning_white_24dp, 0, 0, 0);
        textView.setPadding(10, 10, 0, 0);
        textView.setGravity(16);
        textView.setCompoundDrawablePadding(10);
        viewB.setBackgroundColor(content.getResources().getColor(R.color.red));
        textView.setTextColor(-1);
        snackbarY.show();
    }

    public static void showRetrySnackbar(Context context, View snackBarView, String snackBarText, int snackBarValue) {
        Snackbar snackbarY = Snackbar.make(snackBarView, snackBarText, snackBarValue);
        View viewB = snackbarY.getView();
        TextView textView = (TextView) viewB.findViewById(R.id.snackbar_text);
        textView.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_warning_white_24dp, 0, 0, 0);
        textView.setPadding(10, 10, 0, 0);
        textView.setGravity(16);
        textView.setCompoundDrawablePadding(10);
        viewB.setBackgroundColor(snackBarView.getResources().getColor(R.color.red));
        textView.setTextColor(-1);
        snackbarY.setActionTextColor(context.getResources().getColor(R.color.white));
        snackbarY.setAction("RETRY", clickedView -> {
        });
        snackbarY.show();
    }

    public static void showAccountRemovedSnackbar(Context context, View snackBarView, String snackBarText, int snackBarValue, AccountRemoveProfileListener accountRemoveProfileListener, TextView textView) {
        PrefManager prefManager = new PrefManager(context);
        Snackbar snackbarY = Snackbar.make(snackBarView, snackBarText, snackBarValue);
        View viewB = snackbarY.getView();
        TextView snackbarTextTextView = (TextView) viewB.findViewById(R.id.snackbar_text);
        snackbarTextTextView.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_warning_white_24dp, 0, 0, 0);
        snackbarTextTextView.setPadding(10, 10, 0, 0);
        snackbarTextTextView.setGravity(16);
        snackbarTextTextView.setCompoundDrawablePadding(10);
        viewB.setBackgroundColor(snackBarView.getResources().getColor(R.color.red));
        snackbarTextTextView.setTextColor(-1);
        snackbarY.setActionTextColor(context.getResources().getColor(R.color.white));
        snackbarY.setAction("RETRY", clickedView -> accountRemoveProfileListener.onAccountProfileRemoved(prefManager.getName().get("branch_id")));
        snackbarY.show();
    }
}
