package com.iamfaizankhalid.hysabkytab.components;

import android.content.Context;
import android.util.AttributeSet;
import com.iamfaizankhalid.hysabkytab.components.custom_fonts.CustomTextViewMontserratRegular;
import com.iamfaizankhalid.hysabkytab.helper.PrefManager;

public class CurrencyTextView extends CustomTextViewMontserratRegular {
    private PrefManager prefManager;

    public CurrencyTextView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.prefManager = new PrefManager(context);
        setText(this.prefManager.getUserCurrecny() + " ");
    }
}
