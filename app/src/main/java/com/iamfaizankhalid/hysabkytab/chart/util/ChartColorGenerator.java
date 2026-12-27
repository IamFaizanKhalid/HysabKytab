package com.iamfaizankhalid.hysabkytab.chart.util;

import android.graphics.Color;
import android.util.Log;
import com.iamfaizankhalid.hysabkytab.chart.HsvColor;
import java.util.ArrayList;

public class ChartColorGenerator {
    private static ArrayList<Float> getAmountList(float chartColorGeneratorAmount, int chartColorGeneratorValue) {
        ArrayList<Float> arrayListF = (chartColorGeneratorAmount < 90.0f || chartColorGeneratorAmount > 270.0f) ? calculateRedHueList(chartColorGeneratorAmount, chartColorGeneratorValue) : calculateGreenHueList(chartColorGeneratorAmount, chartColorGeneratorValue);
        handleArrayList(arrayListF);
        return arrayListF;
    }

    public static ArrayList<HsvColor> getValueList(int chartColorGeneratorValue, int mainColor) {
        return createHsvColorList(chartColorGeneratorValue, mainColor);
    }

    private static void handleArrayList(ArrayList<Float> arrayList) {
        if (arrayList.size() != 1) {
            float fFloatValue = arrayList.get(0).floatValue();
            float arrayAmount = arrayList.get(arrayList.size() - 1).floatValue();
            if (fFloatValue == arrayAmount || Math.abs(arrayAmount - fFloatValue) < 60.0f) {
                arrayList.set(arrayList.size() - 1, arrayList.get(1));
            }
        }
    }

    private static ArrayList<Float> calculateGreenHueList(float chartColorGeneratorAmount, int chartColorGeneratorValue) {
        ArrayList<Float> arrayList = new ArrayList<>();
        float greenAmount = chartColorGeneratorAmount;
        while (arrayList.size() < chartColorGeneratorValue) {
            if (greenAmount < 90.0f || greenAmount > 270.0f) {
                while (true) {
                    if (greenAmount < 90.0f || greenAmount > 270.0f) {
                        greenAmount += 60.0f;
                        if (greenAmount >= 360.0f) {
                            greenAmount = chartColorGeneratorAmount + 20.0f;
                        }
                    }
                }
            } else {
                arrayList.add(Float.valueOf(greenAmount));
                greenAmount += 60.0f;
                if (greenAmount >= 360.0f) {
                    greenAmount = chartColorGeneratorAmount + 20.0f;
                }
            }
        }
        for (int index = 0; index < arrayList.size(); index++) {
            Log.e("ColorUtils", "list result green color i: " + index + " " + arrayList.get(index));
        }
        return arrayList;
    }

    private static ArrayList<HsvColor> createHsvColorList(int chartColorGeneratorValue, int mainColor) {
        ArrayList<HsvColor> arrayList = new ArrayList<>();
        float[] chartColorGeneratorAmountArray = new float[3];
        Color.colorToHSV(mainColor, chartColorGeneratorAmountArray);
        float chartColorGeneratorAmount = chartColorGeneratorAmountArray[0];
        ArrayList<Float> arrayListA = getAmountList(chartColorGeneratorAmount, chartColorGeneratorValue);
        float hsvAmount = chartColorGeneratorAmountArray[1];
        float hsvValue = chartColorGeneratorAmountArray[2];
        if (chartColorGeneratorAmount < 90.0f || chartColorGeneratorAmount > 270.0f) {
            hsvValue = 0.85f;
            hsvAmount = 1.0f;
        }
        for (int index = 0; index < chartColorGeneratorValue; index++) {
            arrayList.add(new HsvColor(arrayListA.get(index).floatValue(), hsvAmount, hsvValue));
        }
        return arrayList;
    }

    private static ArrayList<Float> calculateRedHueList(float chartColorGeneratorAmount, int chartColorGeneratorValue) {
        ArrayList<Float> arrayList = new ArrayList<>();
        float redAmount = 0.0f;
        while (arrayList.size() < chartColorGeneratorValue) {
            if (redAmount <= 90.0f || redAmount >= 270.0f) {
                arrayList.add(Float.valueOf(redAmount));
                redAmount += 60.0f;
                if (redAmount >= 360.0f) {
                    redAmount = chartColorGeneratorAmount + 20.0f;
                }
            } else {
                while (redAmount > 90.0f && redAmount < 270.0f) {
                    redAmount += 60.0f;
                    if (redAmount >= 360.0f) {
                        redAmount = chartColorGeneratorAmount + 20.0f;
                    }
                }
            }
        }
        for (int index = 0; index < arrayList.size(); index++) {
            Log.e("ColorUtils", "list result red color i: " + index + " " + arrayList.get(index));
        }
        return arrayList;
    }
}
