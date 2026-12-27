package com.iamfaizankhalid.hysabkytab.components;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import androidx.core.widget.NestedScrollView;

public class CustomLockable_Scrollview extends NestedScrollView {
    private boolean scrollingEnabled;

    public CustomLockable_Scrollview(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.scrollingEnabled = true;
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        return this.scrollingEnabled && super.onInterceptTouchEvent(motionEvent);
    }

    @Override
    public boolean onTouchEvent(MotionEvent motionEvent) {
        return this.scrollingEnabled && super.onTouchEvent(motionEvent);
    }

    public void setScrollingEnabled(boolean scrollingFlag) {
        this.scrollingEnabled = scrollingFlag;
    }
}
