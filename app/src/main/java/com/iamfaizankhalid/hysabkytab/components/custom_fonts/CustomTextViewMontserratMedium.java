package com.iamfaizankhalid.hysabkytab.components.custom_fonts;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatTextView;

public class CustomTextViewMontserratMedium extends AppCompatTextView {
    private static Typeface typeface;

    public CustomTextViewMontserratMedium(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public CustomTextViewMontserratMedium(Context context, AttributeSet attributeSet, int textViewMontserratMediumValue) {
        super(context, attributeSet, textViewMontserratMediumValue);
        if (typeface == null) {
            typeface = Typeface.createFromAsset(context.getAssets(), "fonts/Poppins-Medium.otf");
        }
        setTypeface(typeface);
    }
}
