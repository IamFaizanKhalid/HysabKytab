package com.iamfaizankhalid.hysabkytab.chart;

import android.graphics.Color;

public class HsvColor {


    private int hsvValue;

    public HsvColor(float hue, float saturation, float brightnessValue) {
        float[] hsvValues = {hue, saturation, brightnessValue};
        this.hsvValue = Color.HSVToColor(hsvValues);
    }

    public int getValue() {
        return this.hsvValue;
    }
}
