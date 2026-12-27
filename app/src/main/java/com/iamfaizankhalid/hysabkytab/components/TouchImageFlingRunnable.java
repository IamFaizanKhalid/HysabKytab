package com.iamfaizankhalid.hysabkytab.components;

import android.graphics.Matrix;

final class TouchImageFlingRunnable implements Runnable {

    private final TouchImageView host;
    private TouchImageScrollDelegate scrollDelegate;
    private int lastScrollX;
    private int lastScrollY;

    TouchImageFlingRunnable(TouchImageView host, int velocityX, int velocityY) {
        this.host = host;
        host.setState(TouchImageOption.FLING);
        this.scrollDelegate = new TouchImageScrollDelegate(host.getTouchContext());
        Matrix touchMatrix = host.getTouchMatrix();
        float[] touchAmountArray = host.getTouchAmountArray();
        touchMatrix.getValues(touchAmountArray);
        int startScrollX = (int) touchAmountArray[2];
        int startScrollY = (int) touchAmountArray[5];
        int minScrollX;
        int maxScrollX;
        int minScrollY;
        int maxScrollY;
        if (host.getImageWidth() > host.getViewWidthPx()) {
            minScrollX = host.getViewWidthPx() - ((int) host.getImageWidth());
            maxScrollX = 0;
        } else {
            minScrollX = startScrollX;
            maxScrollX = minScrollX;
        }
        if (host.getImageHeight() > host.getViewHeightPx()) {
            minScrollY = host.getViewHeightPx() - ((int) host.getImageHeight());
            maxScrollY = 0;
        } else {
            minScrollY = startScrollY;
            maxScrollY = minScrollY;
        }
        this.scrollDelegate.flingScroller(startScrollX, startScrollY, velocityX, velocityY,
                minScrollX, maxScrollX, minScrollY, maxScrollY);
        this.lastScrollX = startScrollX;
        this.lastScrollY = startScrollY;
    }

    void stopScrolling() {
        if (this.scrollDelegate != null) {
            this.host.setState(TouchImageOption.NONE);
            this.scrollDelegate.forceFinishScroll(true);
        }
    }

    @Override
    public void run() {
        this.host.notifyTouchImageChanged();
        if (this.scrollDelegate.isScrollFinished()) {
            this.scrollDelegate = null;
            return;
        }
        if (this.scrollDelegate.checkState()) {
            int scrollX = this.scrollDelegate.getScrollX();
            int scrollY = this.scrollDelegate.getScrollY();
            int deltaX = scrollX - this.lastScrollX;
            int deltaY = scrollY - this.lastScrollY;
            this.lastScrollX = scrollX;
            this.lastScrollY = scrollY;
            this.host.getTouchMatrix().postTranslate(deltaX, deltaY);
            this.host.constrainMatrixBounds();
            this.host.setImageMatrix(this.host.getTouchMatrix());
            this.host.runOnNextFrame(this);
        }
    }
}
