package com.iamfaizankhalid.hysabkytab.components;

import android.graphics.PointF;
import android.view.MotionEvent;
import android.view.View;

final class TouchImageTouchListener implements View.OnTouchListener {

    private final TouchImageView host;
    private final PointF touchPointF = new PointF();

    TouchImageTouchListener(TouchImageView host) {
        this.host = host;
    }

    @Override
    public boolean onTouch(View touchedView, MotionEvent motionEvent) {
        this.host.getTouchScaleGestureDetector().onTouchEvent(motionEvent);
        this.host.getGestureDetector().onTouchEvent(motionEvent);
        PointF pointF = new PointF(motionEvent.getX(), motionEvent.getY());
        TouchImageOption currentOption = this.host.getOption();
        if (currentOption == TouchImageOption.NONE
                || currentOption == TouchImageOption.DRAG
                || currentOption == TouchImageOption.FLING) {
            int action = motionEvent.getAction();
            if (action == MotionEvent.ACTION_DOWN) {
                this.touchPointF.set(pointF);
                if (this.host.getFlingRunnable() != null) {
                    this.host.getFlingRunnable().stopScrolling();
                }
                this.host.setState(TouchImageOption.DRAG);
            } else if (action == MotionEvent.ACTION_UP) {
                this.host.setState(TouchImageOption.NONE);
            } else if (action == MotionEvent.ACTION_MOVE) {
                if (this.host.getOption() == TouchImageOption.DRAG) {
                    float deltaX = pointF.x - this.touchPointF.x;
                    float deltaY = pointF.y - this.touchPointF.y;
                    float adjustedDeltaX = this.host.resolveHorizontalOffset(
                            deltaX, this.host.getViewWidthPx(), this.host.getImageWidth());
                    float adjustedDeltaY = this.host.resolveHorizontalOffset(
                            deltaY, this.host.getViewHeightPx(), this.host.getImageHeight());
                    this.host.getTouchMatrix().postTranslate(adjustedDeltaX, adjustedDeltaY);
                    this.host.constrainMatrixBounds();
                    this.touchPointF.set(pointF.x, pointF.y);
                }
            } else if (action == MotionEvent.ACTION_POINTER_UP) {
                this.host.setState(TouchImageOption.NONE);
            }
        }
        this.host.setImageMatrix(this.host.getTouchMatrix());
        if (this.host.getTouchOnTouchListener() != null) {
            this.host.getTouchOnTouchListener().onTouch(touchedView, motionEvent);
        }
        this.host.notifyTouchImageChanged();
        return true;
    }
}
