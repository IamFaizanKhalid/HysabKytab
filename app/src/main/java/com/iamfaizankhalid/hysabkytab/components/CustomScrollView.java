package com.iamfaizankhalid.hysabkytab.components;

import android.content.Context;
import android.util.AttributeSet;
import androidx.core.widget.NestedScrollView;

public class CustomScrollView extends NestedScrollView {
    private Callback onScrollChangedListener;

    public interface Callback {
        void onCustomScrollChanged(CustomScrollView customScrollView, int scrollX, int scrollY, int oldScrollX, int oldScrollY);
    }

    public CustomScrollView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
    }

    @Override
    protected void onScrollChanged(int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
        super.onScrollChanged(scrollX, scrollY, oldScrollX, oldScrollY);
        Callback scrollCallback = this.onScrollChangedListener;
        if (scrollCallback != null) {
            scrollCallback.onCustomScrollChanged(this, scrollX, scrollY, oldScrollX, oldScrollY);
        }
    }

    public void setOnScrollChangedListener(Callback scrollCallback) {
        this.onScrollChangedListener = scrollCallback;
    }
}
