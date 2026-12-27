package com.iamfaizankhalid.hysabkytab.components;

import android.widget.ImageView;

final class TouchImageZoomState {

    final float zoomAmount;
    final float zoomStateAmount;
    final float zoomValue;
    final ImageView.ScaleType zoomScaleType;

    TouchImageZoomState(float zoom, float focusX, float focusY, ImageView.ScaleType scaleType) {
        this.zoomAmount = zoom;
        this.zoomStateAmount = focusX;
        this.zoomValue = focusY;
        this.zoomScaleType = scaleType;
    }
}
