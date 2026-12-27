package com.iamfaizankhalid.hysabkytab.chart;

import android.graphics.Paint;
import com.iamfaizankhalid.hysabkytab.chart.PieChartRendererBase;

public abstract class PieChartRenderable<T extends PieChartRendererBase> {


    protected int pieValue = -1;


    protected int pieChartRenderableValue = -1;


    protected Paint piePaint;


    protected boolean pieFlag;

    public PieChartRenderable() {
        Paint paint = new Paint();
        this.piePaint = paint;
        this.pieFlag = true;
        paint.setColor(-16777216);
    }

    public void setPieValues(int sizeValue, int pieChartAnimationValue) {
        if (this.pieFlag) {
            this.pieFlag = false;
            this.pieValue = sizeValue;
            this.pieChartRenderableValue = pieChartAnimationValue;
        }
    }
}
