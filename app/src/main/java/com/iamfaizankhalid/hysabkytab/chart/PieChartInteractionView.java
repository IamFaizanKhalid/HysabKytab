package com.iamfaizankhalid.hysabkytab.chart;

import android.content.Context;
import android.view.MotionEvent;
import android.view.View;
import com.iamfaizankhalid.hysabkytab.chart.listeners.PieChartSelectionListener;
import java.util.ArrayList;

public class PieChartInteractionView extends View {


    int pieValue;
    private ArrayList<PieChartSlice> pieChartSliceList;
    private float pieAmount;
    private float pieChartInteractionAmount;
    private float pieChartInteractionValue;
    private float innerRadius;
    private float selectionTolerance;
    private boolean pieFlag;
    private PieChartSelectionListener pieChartSelectionListener;
    private int selectedSliceIndex;

    public PieChartInteractionView(Context context, PieChartSelectionListener pieChartSelectionListener) {
        super(context);
        this.pieFlag = true;
        this.selectedSliceIndex = -1;
        this.pieChartSelectionListener = pieChartSelectionListener;
    }

    private float calculateAmount(float touchX, float touchY) {
        return Math.abs(((float) Math.toDegrees((float) Math.atan2(touchX - this.pieAmount, touchY - this.pieChartInteractionAmount))) - 270.0f) - 180.0f;
    }

    private void initializeChartCenter() {
        this.pieFlag = false;
        int width = getWidth();
        int height = getHeight();
        this.pieAmount = width / 2;
        this.pieChartInteractionAmount = height / 2;
    }

    private void selectSlice(int motionValue) {
        if (motionValue == -1 || this.pieChartSliceList.get(motionValue).isFlag() || this.selectedSliceIndex == motionValue) {
            return;
        }
        this.selectedSliceIndex = motionValue;
        this.pieChartSliceList.get(motionValue).setFlag(true);
        this.pieChartSelectionListener.onSliceSelected(this.selectedSliceIndex);
    }

    private void updateSliceSelectionFromTouch(MotionEvent motionEvent) {
        selectSlice(findSliceIndexAtPoint(motionEvent.getX(), motionEvent.getY()));
    }

    private int findSliceIndexAtPoint(float touchX, float touchY) {
        float touchAngle = calculateAmount(touchX, touchY);
        boolean insideSliceRing = checkAmount(touchX, touchY);
        int size = this.pieChartSliceList.size();
        for (int index = 0; index < size; index++) {
            PieChartSlice pieChartSlice = this.pieChartSliceList.get(index);
            float startAngle = pieChartSlice.getStartAngle();
            float endAngle = pieChartSlice.getEndAngle();
            if (insideSliceRing) {
                if (startAngle <= touchAngle && touchAngle <= endAngle) {
                    return index;
                }
            } else if (Math.abs(((startAngle + endAngle) / 2.0f) - touchAngle) <= this.selectionTolerance) {
                return index;
            }
        }
        return -1;
    }

    private void clearSelectedSlice() {
        int clearValue = this.selectedSliceIndex;
        if (clearValue == -1 || !this.pieChartSliceList.get(clearValue).isFlag()) {
            return;
        }
        this.pieChartSliceList.get(this.selectedSliceIndex).setFlag(false);
        this.pieChartSelectionListener.onSliceDeselected(this.selectedSliceIndex);
        this.selectedSliceIndex = -1;
    }

    private void updateSliceSelectionOnTouch(MotionEvent motionEvent) {
        int motionValue = findSliceIndexAtPoint(motionEvent.getX(), motionEvent.getY());
        if (motionValue != this.selectedSliceIndex) {
            clearSelectedSlice();
        }
        if (motionValue != -1) {
            selectSlice(motionValue);
        }
    }

    private boolean checkAmount(float touchX, float touchY) {
        double distance = Math.hypot(touchX - this.pieAmount, touchY - this.pieChartInteractionAmount);
        return distance <= ((double) this.pieChartInteractionValue) && distance >= ((double) this.innerRadius);
    }

    public void setInteractionMetrics(float innerRadius, float outerRadius, float selectionTolerance) {
        this.pieChartInteractionValue = outerRadius;
        this.innerRadius = innerRadius;
        this.selectionTolerance = selectionTolerance;
    }

    @Override
    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (this.pieFlag) {
            initializeChartCenter();
        }
        int action = motionEvent.getAction();
        this.pieValue = action;
        if (action == 0) {
            updateSliceSelectionFromTouch(motionEvent);
            return true;
        }
        if (action != 1) {
            if (action == 2) {
                updateSliceSelectionOnTouch(motionEvent);
                return true;
            }
            if (action != 3) {
                return super.onTouchEvent(motionEvent);
            }
        }
        clearSelectedSlice();
        return true;
    }

    public void setData(ArrayList<PieChartSlice> arrayList) {
        this.pieChartSliceList = arrayList;
    }
}
