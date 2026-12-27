package com.iamfaizankhalid.hysabkytab.components;

import android.content.Context;
import android.os.Build;
import android.widget.OverScroller;
import android.widget.Scroller;

final class TouchImageScrollDelegate {

    private final Scroller scroller;
    private final OverScroller overScroller;
    private final boolean legacyScroller;

    TouchImageScrollDelegate(Context context) {
        this.legacyScroller = Build.VERSION.SDK_INT < 9;
        this.scroller = this.legacyScroller ? new Scroller(context) : null;
        this.overScroller = this.legacyScroller ? null : new OverScroller(context);
    }

    boolean checkState() {
        if (this.legacyScroller) {
            return this.scroller.computeScrollOffset();
        }
        return this.overScroller.computeScrollOffset();
    }

    void flingScroller(int startX, int startY, int velocityX, int velocityY, int minX, int maxX, int minY, int maxY) {
        if (this.legacyScroller) {
            this.scroller.fling(startX, startY, velocityX, velocityY, minX, maxX, minY, maxY);
        } else {
            this.overScroller.fling(startX, startY, velocityX, velocityY, minX, maxX, minY, maxY);
        }
    }

    void forceFinishScroll(boolean finished) {
        if (this.legacyScroller) {
            this.scroller.forceFinished(finished);
        } else {
            this.overScroller.forceFinished(finished);
        }
    }

    int getScrollX() {
        return this.legacyScroller ? this.scroller.getCurrX() : this.overScroller.getCurrX();
    }

    int getScrollY() {
        return this.legacyScroller ? this.scroller.getCurrY() : this.overScroller.getCurrY();
    }

    boolean isScrollFinished() {
        return this.legacyScroller ? this.scroller.isFinished() : this.overScroller.isFinished();
    }
}
