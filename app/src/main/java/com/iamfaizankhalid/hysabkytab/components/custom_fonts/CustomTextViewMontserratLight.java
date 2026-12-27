package com.iamfaizankhalid.hysabkytab.components.custom_fonts;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatTextView;

public class CustomTextViewMontserratLight extends AppCompatTextView {
    private static Typeface typeface;

    public CustomTextViewMontserratLight(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public CustomTextViewMontserratLight(Context context, AttributeSet attributeSet, int textViewMontserratLightValue) {
        super(context, attributeSet, textViewMontserratLightValue);
        if (typeface == null) {
            typeface = Typeface.createFromAsset(context.getAssets(), "fonts/Poppins-Light.otf");
        }
        setTypeface(typeface);
    }
}
