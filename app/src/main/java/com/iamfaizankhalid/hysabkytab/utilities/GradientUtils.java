package com.iamfaizankhalid.hysabkytab.utilities;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import com.iamfaizankhalid.hysabkytab.R;

public class GradientUtils {
    public static void applyVerticalGradient(Context context, LinearLayout linearLayout, int linearValue) {
        linearLayout.setBackgroundColor(ContextCompat.getColor(context, R.color.colorPrimaryDark));
    }

    public static void applyHorizontalGradient(Context context, TextView textView, int gradientValue) {
        GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.RIGHT_LEFT, new int[]{ContextCompat.getColor(context, R.color.start_gradient_color), ContextCompat.getColor(context, R.color.end_gradient_color)});
        gradientDrawable.setCornerRadius(gradientValue);
        textView.setBackground(gradientDrawable);
    }
}
