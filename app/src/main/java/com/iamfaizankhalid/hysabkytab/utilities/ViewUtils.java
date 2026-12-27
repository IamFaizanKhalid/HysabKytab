package com.iamfaizankhalid.hysabkytab.utilities;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.SpannableString;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.app.MyApplication;
import com.iamfaizankhalid.hysabkytab.components.custom_fonts.CustomTypefaceSpan;

public final class ViewUtils {

    private ViewUtils() {
    }

    public static int getGridSpanForScreenSize(int utilsValue) {
        if (utilsValue == 1) {
            return 15;
        }
        if (utilsValue == 2) {
            return 20;
        }
        if (utilsValue != 3) {
            return 0;
        }
        return 30;
    }

    public static void hideSoftKeyboard(Context context) {
        try {
            ((Activity) context).getWindow().setSoftInputMode(3);
            if (((Activity) context).getCurrentFocus() == null || ((Activity) context).getCurrentFocus().getWindowToken() == null) {
                return;
            }
            ((InputMethodManager) context.getSystemService("input_method")).hideSoftInputFromWindow(((Activity) context).getCurrentFocus().getWindowToken(), 0);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public static void applyTypefaceToMenuItem(MenuItem menuItem, Typeface typeface) {
        SpannableString spannableString = new SpannableString(menuItem.getTitle());
        spannableString.setSpan(new CustomTypefaceSpan("", typeface, 13), 0, spannableString.length(), 18);
        menuItem.setTitle(spannableString);
    }

    public static void updateBalanceProgress(Context context, int balanceAmount, ProgressBar progressBar, TextView textView) {
        if (balanceAmount > 80 && balanceAmount < 100) {
            textView.setText(balanceAmount + "%");
            progressBar.setProgressDrawable(ContextCompat.getDrawable(context, R.drawable.progressbar_yellow));
        } else if (balanceAmount >= 100) {
            textView.setText("100%");
            progressBar.setProgressDrawable(ContextCompat.getDrawable(context, R.drawable.progressbar_red));
            balanceAmount = 100;
        } else {
            textView.setText(balanceAmount + "%");
            progressBar.setProgressDrawable(ContextCompat.getDrawable(context, R.drawable.progressbar));
        }
        progressBar.setProgress(balanceAmount);
    }

    public static void applyTabTypeface(TabLayout tabLayout) {
        ViewGroup viewGroup = (ViewGroup) tabLayout.getChildAt(0);
        ViewGroup tabViewGroup = (ViewGroup) viewGroup.getChildAt(0);
        int childCount = tabViewGroup.getChildCount();
        for (int index = 0; index < childCount; index++) {
            View childAt = tabViewGroup.getChildAt(index);
            if (childAt instanceof TextView) {
                ((TextView) childAt).setTypeface(MyApplication.getMyApplication().createTypefaceFromValue(1));
            }
        }
        ViewGroup utilsViewGroup = (ViewGroup) viewGroup.getChildAt(1);
        int tabValue = utilsViewGroup.getChildCount();
        for (int utilsValue = 0; utilsValue < tabValue; utilsValue++) {
            View tabView = utilsViewGroup.getChildAt(utilsValue);
            if (tabView instanceof TextView) {
                ((TextView) tabView).setTypeface(MyApplication.getMyApplication().createTypefaceFromValue(1));
            }
        }
    }

    public static void tintRelativeLayoutBackground(RelativeLayout relativeLayout, int accountsContext) {
        Drawable drawableR = DrawableCompat.wrap(relativeLayout.getBackground().mutate());
        drawableR.mutate().setColorFilter(accountsContext, PorterDuff.Mode.SRC_IN);
        relativeLayout.setBackground(drawableR);
    }

    public static void tintFloatingActionButtonBackground(FloatingActionButton floatingActionButton, int floatingValue) {
        if (Build.VERSION.SDK_INT <= 19) {
            Drawable drawableR = DrawableCompat.wrap(floatingActionButton.getBackground().mutate());
            drawableR.mutate().setColorFilter(floatingValue, PorterDuff.Mode.SRC_IN);
            floatingActionButton.setBackground(drawableR);
        }
    }

    public static void tintCardViewBackground(CardView cardView, int host) {
        Drawable drawableR = DrawableCompat.wrap(cardView.getBackground());
        DrawableCompat.setTintList(drawableR, ColorStateList.valueOf(host));
        cardView.setBackground(drawableR);
    }

    public static void setImageViewBackground(ImageView imageView, int utilsValue, int backgroundValue, Context context) {
        try {
            imageView.setBackground(DrawableCompat.wrap(ContextCompat.getDrawable(context, backgroundValue).mutate()));
        } catch (Exception unused) {
            imageView.setBackground(ContextCompat.getDrawable(context, R.drawable.profit_inactive));
        }
    }

    public static void tintLinearLayoutBackground(LinearLayout linearLayout, int accountsContext) {
        try {
            Drawable drawableR = DrawableCompat.wrap(linearLayout.getBackground());
            DrawableCompat.setTintList(drawableR, ColorStateList.valueOf(accountsContext));
            linearLayout.setBackground(drawableR);
        } catch (Exception unused) {
        }
    }

    public static void tintTextViewBackground(TextView textView, int context) {
        Drawable drawableR = DrawableCompat.wrap(textView.getBackground());
        DrawableCompat.setTintList(drawableR, ColorStateList.valueOf(context));
        textView.setBackground(drawableR);
    }

    public static void showSoftKeyboard(Context context) {
        if (context != null) {
            ((InputMethodManager) context.getSystemService("input_method")).toggleSoftInput(2, 1);
        }
    }

    public static int getCompactGridSpanForScreenSize(int utilsValue) {
        if (utilsValue == 1) {
            return 5;
        }
        if (utilsValue == 2) {
            return 9;
        }
        if (utilsValue != 3) {
            return 0;
        }
        return 11;
    }
}
