package com.iamfaizankhalid.hysabkytab.components.custom_fonts;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatTextView;

public class CustomTextViewMontserratBlack extends AppCompatTextView {
    private static Typeface typeface;

    public CustomTextViewMontserratBlack(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public CustomTextViewMontserratBlack(Context context, AttributeSet attributeSet, int textViewMontserratBlackValue) {
        super(context, attributeSet, textViewMontserratBlackValue);
        if (typeface == null) {
            typeface = Typeface.createFromAsset(context.getAssets(), "fonts/Poppins-Black.otf");
        }
        setTypeface(typeface);
    }
}
