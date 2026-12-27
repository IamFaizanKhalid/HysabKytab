package com.iamfaizankhalid.hysabkytab.chart;

import android.graphics.Paint;
import android.graphics.RectF;

public class PieChartRenderer extends PieChartRenderable<PieChartSlice> {


    protected float pieAmount;


    protected float pieChartAmount;
    protected float pieChartValue;
    protected float labelCircleRadius;
    protected float availableRadius;
    protected float startAngle;
    protected RectF pieRectF;
    protected Paint pieChartPaint;
    protected PieChartConfig pieChartConfig;
    protected Paint separatorPaint;
    protected float outerArcRadius;
    protected float chartDiameter;
    protected float separatorStrokeWidth;
    protected RectF pieChartRectF;
    protected Paint outlinePaint;

    public PieChartRenderer(PieChartConfig pieChartConfig) {
        this.pieChartConfig = pieChartConfig;
    }

    public void initializeChartGeometry() {
        int maxValue = this.pieValue;
        float pieValueHalf = maxValue / 2;
        this.pieAmount = pieValueHalf;
        int renderableSize = this.pieChartRenderableValue;
        float renderableHalf = renderableSize / 2;
        this.pieChartAmount = renderableHalf;
        if (maxValue > renderableSize) {
            this.availableRadius = renderableHalf;
        } else {
            this.availableRadius = pieValueHalf;
        }
        float chartDiameterValue = ((this.availableRadius - this.pieChartConfig.getChartInset()) - this.pieChartConfig.getChartTextWidth()) - this.pieChartConfig.getChartVerticalOffset();
        this.chartDiameter = chartDiameterValue;
        this.outerArcRadius = chartDiameterValue + (this.pieChartConfig.getChartInset() / 2.0f);
        float diameterValue = this.chartDiameter;
        float radiusValue = diameterValue / 2.0f;
        this.pieChartValue = radiusValue;
        float radiusOffset = diameterValue / 18.0f;
        this.separatorStrokeWidth = radiusOffset * 2.0f;
        this.labelCircleRadius = (diameterValue / 3.0f) + radiusOffset;
        float centerX = this.pieAmount;
        float pieLeft = centerX - radiusValue;
        float centerY = this.pieChartAmount;
        float pieTop = centerY - radiusValue;
        float pieRight = centerX + radiusValue;
        float pieBottom = centerY + radiusValue;
        this.pieRectF = new RectF(pieLeft, pieTop, pieRight, pieBottom);
        float centerXForCircle = this.pieAmount;
        float labelRadius = this.labelCircleRadius;
        float centerYForCircle = this.pieChartAmount;
        this.pieChartRectF = new RectF(centerXForCircle - labelRadius, centerYForCircle - labelRadius, centerXForCircle + labelRadius, centerYForCircle + labelRadius);
        Paint paint = new Paint();
        this.pieChartPaint = paint;
        paint.setAntiAlias(true);
        this.pieChartPaint.setStyle(Paint.Style.STROKE);
        this.pieChartPaint.setStrokeWidth(this.chartDiameter / 3.0f);
        Paint initializePaint = new Paint();
        this.separatorPaint = initializePaint;
        initializePaint.setAntiAlias(true);
        this.separatorPaint.setStyle(Paint.Style.STROKE);
        Paint outlinePaintLocal = new Paint();
        this.outlinePaint = outlinePaintLocal;
        outlinePaintLocal.setAntiAlias(true);
        this.outlinePaint.setColor(-16777216);
        this.outlinePaint.setAlpha(75);
        this.outlinePaint.setStyle(Paint.Style.STROKE);
        this.outlinePaint.setStrokeWidth(this.separatorStrokeWidth);
    }
}
