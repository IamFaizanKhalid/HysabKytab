package com.iamfaizankhalid.hysabkytab.components;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatRadioButton;

public class CustomRadioButton extends AppCompatRadioButton {
    private Typeface typeface;

    public CustomRadioButton(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        if (this.typeface == null) {
            this.typeface = Typeface.createFromAsset(context.getAssets(), "fonts/Poppins-Regular.otf");
        }
        setTypeface(this.typeface);
        setTextColor(-16777216);
    }

    private void applyCheckedTextAppearance(boolean radioButtonFlag) {
        if (Build.VERSION.SDK_INT < 16 || radioButtonFlag) {
            return;
        }
        Color.argb(255, 236, 236, 236);
        Color.argb(255, 0, 0, 0);
    }

    @Override
    public void setChecked(boolean checkedFlag) {
        super.setChecked(checkedFlag);
        applyCheckedTextAppearance(checkedFlag);
    }
}
