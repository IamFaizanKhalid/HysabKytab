package com.iamfaizankhalid.hysabkytab.helper;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import androidx.viewpager.widget.ViewPager;

public class MyViewPager extends ViewPager {
    public MyViewPager(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        return false;
    }

    @Override
    protected void onMeasure(int measureValue, int viewPagerValue) {
        try {
            int childCount = getChildCount();
            for (int index = 0; index < childCount; index++) {
                View childAt = getChildAt(index);
                if (childAt != null) {
                    childAt.measure(measureValue, View.MeasureSpec.makeMeasureSpec(0, 0));
                    viewPagerValue = Math.max(viewPagerValue, View.MeasureSpec.makeMeasureSpec(childAt.getMeasuredHeight(), 1073741824));
                }
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        super.onMeasure(measureValue, viewPagerValue);
    }

    @Override
    public boolean onTouchEvent(MotionEvent motionEvent) {
        return false;
    }
}
