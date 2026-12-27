package com.iamfaizankhalid.hysabkytab.components;

import android.view.MotionEvent;

final class TouchImageGestureListener extends android.view.GestureDetector.SimpleOnGestureListener {

    private final TouchImageView host;

    TouchImageGestureListener(TouchImageView host) {
        this.host = host;
    }

    @Override
    public boolean onDoubleTap(MotionEvent motionEvent) {
        boolean doubleTapHandled = this.host.getTouchOnDoubleTapListener() != null
                && this.host.getTouchOnDoubleTapListener().onDoubleTap(motionEvent);
        if (this.host.getOption() != TouchImageOption.NONE) {
            return doubleTapHandled;
        }
        float targetZoom = this.host.getCurrentZoom() == this.host.getMinZoom()
                ? this.host.getMaxZoom()
                : this.host.getMinZoom();
        this.host.runOnNextFrame(new TouchImageZoomAnimation(
                this.host, targetZoom, motionEvent.getX(), motionEvent.getY(), false));
        return true;
    }

    @Override
    public boolean onDoubleTapEvent(MotionEvent motionEvent) {
        if (this.host.getTouchOnDoubleTapListener() != null) {
            return this.host.getTouchOnDoubleTapListener().onDoubleTapEvent(motionEvent);
        }
        return false;
    }

    @Override
    public boolean onFling(MotionEvent motionEvent, MotionEvent flingMotionEvent, float flingAmount, float gestureAmount) {
        if (this.host.getFlingRunnable() != null) {
            this.host.getFlingRunnable().stopScrolling();
        }
        this.host.startFling((int) flingAmount, (int) gestureAmount);
        return super.onFling(motionEvent, flingMotionEvent, flingAmount, gestureAmount);
    }

    @Override
    public void onLongPress(MotionEvent motionEvent) {
        this.host.performLongClick();
    }

    @Override
    public boolean onSingleTapConfirmed(MotionEvent motionEvent) {
        return this.host.getTouchOnDoubleTapListener() != null
                ? this.host.getTouchOnDoubleTapListener().onSingleTapConfirmed(motionEvent)
                : this.host.performClick();
    }
}
