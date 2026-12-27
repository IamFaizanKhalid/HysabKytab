package com.iamfaizankhalid.hysabkytab.chart;

public class PieChartConfig {


    float pieAmount;


    boolean pieFlag;


    private float pieChartConfigAmount;


    private float pieValue;


    private float pieChartConfigValue;


    private float chartVerticalOffset;

    public PieChartConfig(float chartInset, float chartTextSize, float chartVerticalOffset, float chartTextWidth, float pieAmount, boolean pieFlag) {
        this.pieChartConfigAmount = chartInset;
        this.pieValue = chartTextWidth;
        this.pieChartConfigValue = chartTextSize;
        this.chartVerticalOffset = chartVerticalOffset;
        this.pieAmount = pieAmount;
        this.pieFlag = pieFlag;
    }

    public float getChartInset() {
        return this.pieChartConfigAmount;
    }

    public float getChartTextWidth() {
        return this.pieValue;
    }

    public float getChartTextSize() {
        return this.pieChartConfigValue;
    }

    public float getChartVerticalOffset() {
        return this.chartVerticalOffset;
    }
}
