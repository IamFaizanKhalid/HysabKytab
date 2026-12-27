package com.iamfaizankhalid.hysabkytab.chart;

import android.graphics.Bitmap;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import java.util.List;

public class ChartViewModel {


    private String chartText;


    private float chartAmount;


    private int chartValue;


    private Bitmap chartBitmap;


    private List<Hkb_category> categoryList;

    public ChartViewModel(String chartViewModelText, float chartViewModelAmount, Bitmap bitmap) {
        this(chartViewModelText, chartViewModelAmount, -1, bitmap);
    }

    public Bitmap getChartBitmap() {
        return this.chartBitmap;
    }

    public int getValue() {
        return this.chartValue;
    }

    public String getText() {
        return this.chartText;
    }

    public float getAmount() {
        return this.chartAmount;
    }

    public String toString() {
        return "ChartViewModel{f7862a='" + this.chartText + "', f7863b=" + this.chartAmount + ", f7864c=" + this.chartValue + ", f7865d=" + this.chartBitmap + ", hkb_categories=" + this.categoryList + '}';
    }

    public ChartViewModel(String chartViewModelText, float chartViewModelAmount, int chartViewModelValue, Bitmap bitmap) {
        this.chartText = chartViewModelText;
        this.chartAmount = chartViewModelAmount;
        this.chartValue = chartViewModelValue;
        this.chartBitmap = bitmap;
    }
}
