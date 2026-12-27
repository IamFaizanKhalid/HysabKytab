package com.iamfaizankhalid.hysabkytab.components.custom_fonts;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatTextView;
import com.iamfaizankhalid.hysabkytab.FontStyleable;
import com.iamfaizankhalid.hysabkytab.app.MyApplication;

public class CustomTextViewMontserratRegular extends AppCompatTextView {
    private int customValue;

    public CustomTextViewMontserratRegular(Context context) {
        this(context, null);
    }

    public CustomTextViewMontserratRegular(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public CustomTextViewMontserratRegular(Context context, AttributeSet attributeSet, int textViewMontserratRegularValue) {
        super(context, attributeSet, textViewMontserratRegularValue);
        TypedArray typedArrayObtainStyledAttributes = context.getTheme().obtainStyledAttributes(attributeSet, FontStyleable.fontValueArray, 0, 0);
        try {
            this.customValue = typedArrayObtainStyledAttributes.getInteger(0, 0);
            typedArrayObtainStyledAttributes.recycle();
            if (isInEditMode()) {
                return;
            }
            setTypeface(MyApplication.getMyApplication().createTypefaceFromValue(this.customValue));
        } catch (Throwable exception) {
            typedArrayObtainStyledAttributes.recycle();
            throw exception;
        }
    }
}
