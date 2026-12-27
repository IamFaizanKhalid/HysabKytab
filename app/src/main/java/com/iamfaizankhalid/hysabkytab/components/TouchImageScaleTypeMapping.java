package com.iamfaizankhalid.hysabkytab.components;

import android.widget.ImageView;

final class TouchImageScaleTypeMapping {

    static final int[] SCALE_TYPE_VALUES = new int[ImageView.ScaleType.values().length];

    static {
        SCALE_TYPE_VALUES[ImageView.ScaleType.CENTER.ordinal()] = 1;
        SCALE_TYPE_VALUES[ImageView.ScaleType.CENTER_CROP.ordinal()] = 2;
        SCALE_TYPE_VALUES[ImageView.ScaleType.CENTER_INSIDE.ordinal()] = 3;
        SCALE_TYPE_VALUES[ImageView.ScaleType.FIT_CENTER.ordinal()] = 4;
        SCALE_TYPE_VALUES[ImageView.ScaleType.FIT_XY.ordinal()] = 5;
    }

    private TouchImageScaleTypeMapping() {
    }
}
