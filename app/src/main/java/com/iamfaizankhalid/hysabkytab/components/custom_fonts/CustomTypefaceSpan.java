package com.iamfaizankhalid.hysabkytab.components.custom_fonts;

import android.content.res.Resources;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.text.style.TypefaceSpan;
import android.util.TypedValue;

public class CustomTypefaceSpan extends TypefaceSpan {


    private final Typeface customTypeface;
    private final int customValue;

    public CustomTypefaceSpan(String typefaceSpanText, Typeface typeface, int typefaceSpanValue) {
        super(typefaceSpanText);
        this.customTypeface = typeface;
        this.customValue = typefaceSpanValue;
    }

    private static void applyTypefaceToPaint(Paint paint, Typeface typeface, int typefaceSpanValue) {
        try {
            Typeface typefaceSpanTypeface = paint.getTypeface();
            int style = (typefaceSpanTypeface == null ? 0 : typefaceSpanTypeface.getStyle()) & (typeface.getStyle() ^ (-1));
            if ((style & 1) != 0) {
                paint.setFakeBoldText(true);
            }
            if ((style & 2) != 0) {
                paint.setTextSkewX(-0.25f);
            }
            paint.setTextSize(calculateAmount(typefaceSpanValue));
            paint.setTypeface(typeface);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public static float calculateAmount(float typefaceSpanAmount) {
        return TypedValue.applyDimension(1, typefaceSpanAmount, Resources.getSystem().getDisplayMetrics());
    }

    @Override
    public void updateDrawState(TextPaint textPaint) {
        applyTypefaceToPaint(textPaint, this.customTypeface, this.customValue);
    }

    @Override
    public void updateMeasureState(TextPaint textPaint) {
        applyTypefaceToPaint(textPaint, this.customTypeface, this.customValue);
    }
}
