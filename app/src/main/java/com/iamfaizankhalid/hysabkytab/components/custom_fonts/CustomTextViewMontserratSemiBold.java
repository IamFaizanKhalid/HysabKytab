package com.iamfaizankhalid.hysabkytab.components.custom_fonts;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatTextView;

public class CustomTextViewMontserratSemiBold extends AppCompatTextView {
    private static Typeface typeface;

    public CustomTextViewMontserratSemiBold(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public CustomTextViewMontserratSemiBold(Context context, AttributeSet attributeSet, int textViewMontserratSemiBoldValue) {
        super(context, attributeSet, textViewMontserratSemiBoldValue);
        if (typeface == null) {
            typeface = Typeface.createFromAsset(context.getAssets(), "fonts/Poppins-SemiBold.otf");
        }
        setTypeface(typeface);
        setAllCaps(true);
    }
}
