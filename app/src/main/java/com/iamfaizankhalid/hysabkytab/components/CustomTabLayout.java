package com.iamfaizankhalid.hysabkytab.components;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.google.android.material.tabs.TabLayout;

public class CustomTabLayout extends TabLayout {
    private Typeface typeface;

    public CustomTabLayout(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.typeface = Typeface.createFromAsset(getContext().getAssets(), "fonts/Poppins-Regular.otf");
    }

    @Override
    public void addTab(Tab tab) {
        super.addTab(tab);
        applyTypeface(tab);
    }

    private void applyTypeface(Tab tab) {
        if (this.typeface == null || tab == null || getChildCount() == 0) {
            return;
        }
        View tabView = tab.view;
        if (tabView instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) tabView;
            for (int index = 0; index < group.getChildCount(); index++) {
                View child = group.getChildAt(index);
                if (child instanceof TextView) {
                    ((TextView) child).setTypeface(this.typeface);
                }
            }
        }
    }
}
