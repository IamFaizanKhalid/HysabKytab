package com.iamfaizankhalid.hysabkytab.components.custom_fonts;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatTextView;

public class CustomTextViewMontserratBold extends AppCompatTextView {
    private static Typeface typeface;

    public CustomTextViewMontserratBold(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public CustomTextViewMontserratBold(Context context, AttributeSet attributeSet, int textViewMontserratBoldValue) {
        super(context, attributeSet, textViewMontserratBoldValue);
        if (typeface == null) {
            typeface = Typeface.createFromAsset(context.getAssets(), "fonts/Poppins-Medium.otf");
        }
        setTypeface(typeface);
    }
}
