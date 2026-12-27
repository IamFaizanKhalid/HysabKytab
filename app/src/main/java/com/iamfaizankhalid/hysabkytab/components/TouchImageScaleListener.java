package com.iamfaizankhalid.hysabkytab.components;

import android.view.ScaleGestureDetector;

final class TouchImageScaleListener extends ScaleGestureDetector.SimpleOnScaleGestureListener {

    private final TouchImageView host;

    TouchImageScaleListener(TouchImageView host) {
        this.host = host;
    }

    @Override
    public boolean onScale(ScaleGestureDetector scaleGestureDetector) {
        this.host.applyScaleTransform(scaleGestureDetector.getScaleFactor(),
                scaleGestureDetector.getFocusX(), scaleGestureDetector.getFocusY(), true);
        this.host.notifyTouchImageChanged();
        return true;
    }

    @Override
    public boolean onScaleBegin(ScaleGestureDetector scaleGestureDetector) {
        this.host.setState(TouchImageOption.ZOOM);
        return true;
    }

    @Override
    public void onScaleEnd(ScaleGestureDetector scaleGestureDetector) {
        super.onScaleEnd(scaleGestureDetector);
        this.host.setState(TouchImageOption.NONE);
        float targetZoom = this.host.getCurrentZoom();
        boolean needsAnimation = true;
        if (this.host.getCurrentZoom() > this.host.getMaxZoom()) {
            targetZoom = this.host.getMaxZoom();
        } else if (this.host.getCurrentZoom() < this.host.getMinZoom()) {
            targetZoom = this.host.getMinZoom();
        } else {
            needsAnimation = false;
        }
        if (needsAnimation) {
            this.host.runOnNextFrame(new TouchImageZoomAnimation(
                    this.host, targetZoom, this.host.getViewWidthPx() / 2.0f,
                    this.host.getViewHeightPx() / 2.0f, true));
        }
    }
}
