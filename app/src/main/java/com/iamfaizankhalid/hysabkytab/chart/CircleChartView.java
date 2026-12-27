package com.iamfaizankhalid.hysabkytab.chart;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.View;
import android.widget.RelativeLayout;
import com.iamfaizankhalid.hysabkytab.R;
import com.iamfaizankhalid.hysabkytab.app.MyApplication;
import com.iamfaizankhalid.hysabkytab.chart.listeners.ChartValueSelectionListener;
import com.iamfaizankhalid.hysabkytab.chart.listeners.PieChartSelectionListener;
import com.iamfaizankhalid.hysabkytab.chart.util.ChartSliceFactory;
import com.iamfaizankhalid.hysabkytab.chart.util.GenColorException;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import java.util.ArrayList;
import java.util.List;

public class CircleChartView extends RelativeLayout implements PieChartSelectionListener {

    ChartAnimationCallback chartAnimationCallback;
    private ChartValueSelectionListener chartValueSelectionListener;
    private long circleValue;
    private PieChartConfig pieChartConfig;
    private int mainColor;
    private boolean startAnimationOnLoad;
    private boolean circleFlag;
    private List<Hkb_category> categoryList;

    class ChartSizeChangeCallback implements PieChartAnimationView.Callback {

        final PieChartInteractionView pieChartInteractionView;

        ChartSizeChangeCallback(CircleChartView circleChartView, CircleChartView chartSizeChangeCallbackCircleChartView, PieChartInteractionView pieChartInteractionView) {
            this.pieChartInteractionView = pieChartInteractionView;
        }

        @Override
        public void onLabelPositionChanged(float chartSizeChangeCallbackAmount, float chartSizeChangeCallbackValue, float changedAmount) {
            this.pieChartInteractionView.setInteractionMetrics(chartSizeChangeCallbackAmount, chartSizeChangeCallbackValue, changedAmount);
        }
    }

    public CircleChartView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        float circleChartAmount;
        float circleChartValue;
        boolean circleChartFlag;
        this.chartAnimationCallback = null;
        this.mainColor = -65536;
        this.startAnimationOnLoad = true;
        this.circleFlag = false;
        Resources resources = getResources();
        float dimensionPixelSize = resources.getDimensionPixelSize(R.dimen.marginTen);
        float marginTen = resources.getDimensionPixelSize(R.dimen.marginTen);
        Paint paint = new Paint();
        paint.setTextSize(dimensionPixelSize);
        paint.setTypeface(MyApplication.getMyApplication().createTypefaceFromValue(1));
        Rect rect = new Rect();
        paint.getTextBounds("100%", 0, 4, rect);
        float fWidth = rect.width() > rect.height() ? rect.width() : rect.height();
        float dimensionPixelOffset = resources.getDimensionPixelOffset(R.dimen.marginTen);
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, PieChartStyleable.pieValueArray);
        if (typedArrayObtainStyledAttributes != null) {
            this.circleValue = typedArrayObtainStyledAttributes.getInt(0, 200);
            float dimension = typedArrayObtainStyledAttributes.getDimension(1, dimensionPixelSize);
            circleChartAmount = typedArrayObtainStyledAttributes.getDimension(2, resources.getDimensionPixelOffset(R.dimen.marginEighteen));
            circleChartFlag = typedArrayObtainStyledAttributes.getBoolean(3, true);
            typedArrayObtainStyledAttributes.recycle();
            circleChartValue = dimension;
        } else {
            circleChartAmount = dimensionPixelOffset;
            circleChartValue = dimensionPixelSize;
            circleChartFlag = true;
        }
        this.pieChartConfig = new PieChartConfig(circleChartAmount, circleChartValue, marginTen, fWidth, circleChartAmount, circleChartFlag);
    }

    private void setChartAnimationCallback(ArrayList<PieChartSlice> arrayList) {
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.addRule(13);
        PieChartAnimationView pieChartAnimationViewLocal = null;
        this.chartAnimationCallback = null;
        int size = arrayList.size();
        float chartAmount = -90.0f;
        int chartValue = 0;
        while (chartValue < size) {
            float circleChartAmount = (float) ((arrayList.get(chartValue).getAmount() * 360.0d) / 100.0d);
            if (chartValue == size - 1 && (chartAmount + circleChartAmount) / 360.0f != 0.0f) {
                chartAmount = 270.0f - circleChartAmount;
            }
            arrayList.get(chartValue).setSliceAngles(chartAmount, circleChartAmount);
            PieChartAnimationView pieChartAnimationView = new PieChartAnimationView(getContext(), this.circleValue);
            pieChartAnimationView.bindSliceData(chartValue, arrayList, this.pieChartConfig, this.categoryList);
            pieChartAnimationView.setLayoutParams(layoutParams);
            pieChartAnimationView.setVisibility(View.INVISIBLE);
            addView(pieChartAnimationView);
            if (pieChartAnimationViewLocal != null) {
                pieChartAnimationViewLocal.setObserverAnimation(pieChartAnimationView);
            } else {
                this.chartAnimationCallback = pieChartAnimationView;
            }
            chartAmount += circleChartAmount;
            chartValue++;
            pieChartAnimationViewLocal = pieChartAnimationView;
        }
        PieChartInteractionView pieChartInteractionView = new PieChartInteractionView(getContext(), this);
        pieChartInteractionView.setData(arrayList);
        if (pieChartAnimationViewLocal != null) {
            pieChartAnimationViewLocal.setOnSizeChangedListener(new ChartSizeChangeCallback(this, this, pieChartInteractionView));
        }
        addView(pieChartInteractionView);
        ChartAnimationCallback chartAnimationCallbackLocal = this.chartAnimationCallback;
        if (chartAnimationCallbackLocal != null) {
            this.circleFlag = false;
            if (this.startAnimationOnLoad) {
                chartAnimationCallbackLocal.startSliceAnimation();
            }
        }
    }

    @Override
    public void onSliceDeselected(int selectedSliceIndex) {
        PieChartAnimationView pieChartAnimationView = (PieChartAnimationView) getChildAt(selectedSliceIndex);
        if (pieChartAnimationView != null) {
            pieChartAnimationView.resetChartSliceScale();
        }
    }

    @Override
    public void onSliceSelected(int selectedSliceIndex) {
        PieChartAnimationView pieChartAnimationView = (PieChartAnimationView) getChildAt(selectedSliceIndex);
        if (pieChartAnimationView != null) {
            pieChartAnimationView.enlargeChartSlice();
        }
        ChartValueSelectionListener chartValueSelectionListenerLocal = this.chartValueSelectionListener;
        if (chartValueSelectionListenerLocal != null) {
            chartValueSelectionListenerLocal.onLegendSelected(selectedSliceIndex);
        }
    }

    public void startChartAnimationOnce() {
        ChartAnimationCallback chartAnimationCallbackLocal = this.chartAnimationCallback;
        if (chartAnimationCallbackLocal == null || this.circleFlag) {
            return;
        }
        chartAnimationCallbackLocal.startSliceAnimation();
        this.circleFlag = true;
    }

    public void setChartData(ArrayList<ChartViewModel> arrayList, List<Hkb_category> list) {
        if (isInEditMode()) {
            return;
        }
        removeAllViews();
        try {
            this.categoryList = list;
            setChartAnimationCallback(ChartSliceFactory.getArrayListList(arrayList, this.mainColor));
        } catch (GenColorException exception) {
            exception.printStackTrace();
        }
    }

    public void setMainColor(int mainValue) {
        this.mainColor = mainValue;
    }

    public void setOnItemChartSelectListener(ChartValueSelectionListener onItemChartSelectListener) {
        this.chartValueSelectionListener = onItemChartSelectListener;
    }

    public void setStartAnimationOnLoad(boolean startFlag) {
        this.startAnimationOnLoad = startFlag;
    }
}
