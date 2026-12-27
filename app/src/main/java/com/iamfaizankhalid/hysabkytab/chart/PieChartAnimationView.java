package com.iamfaizankhalid.hysabkytab.chart;

import android.content.Context;
import android.graphics.Canvas;
import android.os.Handler;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.ScaleAnimation;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import java.util.ArrayList;
import java.util.List;

public class PieChartAnimationView extends View implements ChartAnimationCallback {


    public Handler pieHandler;
    public long pieValue;
    private PieChartSliceRenderer pieChartSliceRenderer;
    private AnimationSet pieAnimationSet;
    private Callback onSizeChangedListener;


    private class AnimationListener implements Animation.AnimationListener {


        public ChartAnimationCallback chartAnimationCallback;


        

        public AnimationListener(ChartAnimationCallback chartAnimationCallback) {
            this.chartAnimationCallback = chartAnimationCallback;
        }

        @Override
        public void onAnimationEnd(Animation animation) {
        }

        @Override
        public void onAnimationRepeat(Animation animation) {
        }

        @Override
        public void onAnimationStart(Animation animation) {
            PieChartAnimationView host = PieChartAnimationView.this;
            host.pieHandler.postDelayed(() -> AnimationListener.this.chartAnimationCallback.startSliceAnimation(), (host.pieValue * 2) / 3);
        }
    }


    public interface Callback {
        void onLabelPositionChanged(float localAmount, float changedAmount, float changedValue);
    }

    public PieChartAnimationView(Context context, long height) {
        super(context);
        this.pieHandler = new Handler();
        AnimationSet animationSet = new AnimationSet(true);
        this.pieAnimationSet = animationSet;
        this.pieValue = height;
        animationSet.setDuration(height * 2);
        this.pieAnimationSet.setInterpolator(new DecelerateInterpolator());
        this.pieAnimationSet.addAnimation(new ScaleAnimation(0.5f, 1.0f, 0.5f, 1.0f, 1, 0.5f, 1, 0.5f));
        this.pieAnimationSet.addAnimation(new AlphaAnimation(0.0f, 1.0f));
    }

    @Override
    public void startSliceAnimation() {
        setVisibility(0);
        startAnimation(this.pieAnimationSet);
    }

    public void enlargeChartSlice() {
        animate().setInterpolator(new DecelerateInterpolator()).setDuration(this.pieValue).scaleX(1.15f).scaleY(1.15f);
    }

    public void bindSliceData(int arrayValue, ArrayList<PieChartSlice> arrayList, PieChartConfig pieChartConfig, List<Hkb_category> list) {
        PieChartSliceRenderer pieChartSliceRendererLocal = new PieChartSliceRenderer(pieChartConfig);
        this.pieChartSliceRenderer = pieChartSliceRendererLocal;
        pieChartSliceRendererLocal.bindSliceData(arrayValue, arrayList, list);
    }

    public void resetChartSliceScale() {
        animate().setInterpolator(new DecelerateInterpolator()).setDuration(this.pieValue).scaleX(1.0f).scaleY(1.0f);
    }

    @Override
    public void onDraw(Canvas canvas) {
        this.pieChartSliceRenderer.drawPieChart(canvas);
    }

    @Override
    public void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        this.pieChartSliceRenderer.setPieValues(width, height);
        this.pieChartSliceRenderer.initializeChartGeometry();
        Callback sizeCallback = this.onSizeChangedListener;
        if (sizeCallback != null) {
            sizeCallback.onLabelPositionChanged(this.pieChartSliceRenderer.calculateLabelTopY(), this.pieChartSliceRenderer.calculateLabelBottomY(), this.pieChartSliceRenderer.calculateLabelAngle());
        }
    }

    public void setObserverAnimation(ChartAnimationCallback chartAnimationCallback) {
        this.pieAnimationSet.setAnimationListener(new AnimationListener(chartAnimationCallback));
    }

    public void setOnSizeChangedListener(Callback chartSizeChangeCallback) {
        this.onSizeChangedListener = chartSizeChangeCallback;
    }
}
