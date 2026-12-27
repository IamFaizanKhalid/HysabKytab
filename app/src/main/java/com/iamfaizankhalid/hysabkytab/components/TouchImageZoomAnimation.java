package com.iamfaizankhalid.hysabkytab.components;

import android.graphics.PointF;
import android.view.animation.AccelerateDecelerateInterpolator;

final class TouchImageZoomAnimation implements Runnable {

    private final TouchImageView host;
    private final long animationStartTime;
    private final float startZoom;
    private final float targetZoom;
    private final float focusX;
    private final float focusY;
    private final boolean shouldAnimate;
    private final AccelerateDecelerateInterpolator interpolator = new AccelerateDecelerateInterpolator();
    private final PointF startFocusPoint;
    private final PointF targetFocusPoint;

    TouchImageZoomAnimation(TouchImageView host, float targetZoom, float focusX, float focusY, boolean shouldAnimate) {
        this.host = host;
        host.setState(TouchImageOption.ANIMATE_ZOOM);
        this.animationStartTime = System.currentTimeMillis();
        this.startZoom = host.getCurrentZoom();
        this.targetZoom = targetZoom;
        this.shouldAnimate = shouldAnimate;
        PointF imagePoint = host.mapViewPointToImage(focusX, focusY, false);
        this.focusX = imagePoint.x;
        this.focusY = imagePoint.y;
        this.startFocusPoint = host.createPointFFromAmount(this.focusX, this.focusY);
        this.targetFocusPoint = new PointF(host.getViewWidthPx() / 2.0f, host.getViewHeightPx() / 2.0f);
    }

    private double calculateScale(float progress) {
        double animatedZoom = this.startZoom + (progress * (this.targetZoom - this.startZoom));
        return animatedZoom / this.host.getCurrentZoom();
    }

    private float calculateFlingInterpolation() {
        return this.interpolator.getInterpolation(
                Math.min(1.0f, (System.currentTimeMillis() - this.animationStartTime) / 500.0f));
    }

    private void updateFlingMatrix(float progress) {
        float startX = this.startFocusPoint.x;
        float currentX = startX + ((this.targetFocusPoint.x - startX) * progress);
        float startY = this.startFocusPoint.y;
        float currentY = startY + (progress * (this.targetFocusPoint.y - startY));
        PointF imagePoint = this.host.createPointFFromAmount(this.focusX, this.focusY);
        this.host.getTouchMatrix().postTranslate(currentX - imagePoint.x, currentY - imagePoint.y);
    }

    @Override
    public void run() {
        float progress = calculateFlingInterpolation();
        this.host.applyScaleTransform(calculateScale(progress), this.focusX, this.focusY, this.shouldAnimate);
        updateFlingMatrix(progress);
        this.host.centerImageInView();
        this.host.setImageMatrix(this.host.getTouchMatrix());
        this.host.notifyTouchImageChanged();
        if (progress < 1.0f) {
            this.host.runOnNextFrame(this);
        } else {
            this.host.setState(TouchImageOption.NONE);
        }
    }
}
