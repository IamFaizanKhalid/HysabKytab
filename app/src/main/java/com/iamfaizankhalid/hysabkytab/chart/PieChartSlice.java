package com.iamfaizankhalid.hysabkytab.chart;

import android.graphics.Bitmap;

public class PieChartSlice extends PieChartRendererBase {


    protected double pieAmount;


    protected int pieValue;


    private float pieChartSliceAmount;


    private float pieChartSliceValue;


    private boolean pieFlag;


    private float sweepAngle;
    private Bitmap pieBitmap;

    public PieChartSlice() {
        this.pieFlag = false;
    }

    public Bitmap getPieBitmap() {
        return this.pieBitmap;
    }

    public void setAmount(double amount) {
        this.pieAmount = amount;
    }

    public void setSliceAngles(float chartAmount, float circleChartAmount) {
        this.sweepAngle = circleChartAmount;
        this.pieChartSliceAmount = chartAmount;
        this.pieChartSliceValue = chartAmount + circleChartAmount;
    }

    public void setFlag(boolean pieChartSliceFlag) {
        this.pieFlag = pieChartSliceFlag;
    }

    public int getValue() {
        return this.pieValue;
    }

    public float getEndAngle() {
        return this.pieChartSliceValue;
    }

    public double getAmount() {
        return this.pieAmount;
    }

    public float getStartAngle() {
        return this.pieChartSliceAmount;
    }

    public float getSweepAngle() {
        return this.sweepAngle;
    }

    public boolean isFlag() {
        return this.pieFlag;
    }

    public String toString() {
        return "" + this.pieAmount;
    }

    public PieChartSlice(double amount, int color, String unusedLabel, int sliceIndex, Bitmap bitmap) {
        super(sliceIndex);
        this.pieFlag = false;
        this.pieAmount = amount;
        this.pieValue = color;
        this.pieBitmap = bitmap;
    }
}
