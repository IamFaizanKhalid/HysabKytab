package com.iamfaizankhalid.hysabkytab.components;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatTextView;
import com.iamfaizankhalid.hysabkytab.utilities.GradientUtils;

public class GradientButton extends AppCompatTextView {
    private static Typeface typeface;

    public GradientButton(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public GradientButton(Context context, AttributeSet attributeSet, int gradientButtonValue) {
        super(context, attributeSet, gradientButtonValue);
        if (typeface == null) {
            typeface = Typeface.createFromAsset(context.getAssets(), "fonts/Lato-Regular.ttf");
        }
        if (gradientButtonValue == 1) {
            typeface = Typeface.createFromAsset(context.getAssets(), "fonts/Lato-Bold.ttf");
        }
        setTypeface(typeface);
        GradientUtils.applyHorizontalGradient(context, this, 5);
    }
}
