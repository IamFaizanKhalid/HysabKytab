package com.iamfaizankhalid.hysabkytab.chart;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import com.iamfaizankhalid.hysabkytab.base.BaseActivity;
import com.iamfaizankhalid.hysabkytab.chart.util.BitmapScaler;
import com.iamfaizankhalid.hysabkytab.database.Hkb_category;
import com.iamfaizankhalid.hysabkytab.utilities.Utils;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;

public class PieChartSliceRenderer extends PieChartRenderer {
    private float leaderStartY;
    private Paint pieChartSlicePaint;
    private int pieChartSliceValue;
    private ArrayList<PieChartSlice> pieChartSliceList;
    private PieChartSlice pieChartSlice;
    private boolean pieChartSliceFlag;
    private Bitmap bitmap;
    private double labelBitmapX;
    private double labelBitmapY;
    private int sliceIndex;
    private String pieText;
    private Rect rect;
    private double labelTextX;
    private double labelTextY;
    private float leaderEndX;
    private float leaderEndY;
    private float leaderStartX;

    public PieChartSliceRenderer(PieChartConfig pieChartConfig) {
        super(pieChartConfig);
        this.pieChartSliceFlag = true;
    }

    private float calculateValues(int[] directionSigns, float angleDegrees) {
        if (angleDegrees < 0.0f) {
            directionSigns[0] = 1;
            directionSigns[1] = 1;
            directionSigns[2] = 1;
            return Math.abs(angleDegrees);
        }
        if (angleDegrees >= 0.0f && angleDegrees < 90.0f) {
            directionSigns[0] = 1;
            directionSigns[1] = -1;
            directionSigns[2] = 2;
            return angleDegrees;
        }
        if (angleDegrees >= 90.0f && angleDegrees < 180.0f) {
            directionSigns[0] = 1;
            directionSigns[1] = -1;
            directionSigns[2] = 3;
            return angleDegrees;
        }
        float wrappedAngle = angleDegrees + 180.0f;
        directionSigns[2] = 4;
        directionSigns[1] = 1;
        directionSigns[0] = -1;
        return wrappedAngle;
    }

    private void calculateBestLabelPosition(double sinAngle, double cosAngle, double bestDistance, int xDirection, int yDirection, int quadrant) {
        double candidateLabelX;
        double candidateLabelY;
        double nextWidth;
        double chosenWidth;
        PointF bestPoint;
        PieChartSliceRenderer host = this;
        int[] pieChartSliceValueArray = new int[2];
        double width = host.rect.width();
        host.calculateLabelOffsets(quadrant, pieChartSliceValueArray);
        Hashtable pointsByDistance = new Hashtable();
        double smallestDistance = Double.MAX_VALUE;
        int iterationCount = 0;
        float widthStepMultiplier = 2.0f;
        boolean multiplierDoubled = false;
        boolean converged = false;
        double referenceWidth = width;
        while (true) {
            double maxRadius = bestDistance + width;
            int[] iArr = pieChartSliceValueArray;
            double centerX = host.pieAmount;
            double previousWidth = referenceWidth;
            double xFactor = xDirection;
            double xOffset = iArr[0] * (host.rect.width() / 2);
            candidateLabelX = centerX + (xFactor * cosAngle * maxRadius) + xOffset;
            double centerY = host.pieChartAmount;
            double currentWidth = width;
            double yFactor = yDirection;
            double centerYOffset = centerY - ((yFactor * sinAngle) * maxRadius);
            double yOffset = iArr[1] * (host.rect.height() / 2);
            candidateLabelY = centerYOffset + yOffset;
            iterationCount++;
            double centerYValue = host.pieChartAmount;
            double yDistanceSquared = Math.pow(candidateLabelY - centerYValue, 2.0d);
            double centerXValue = host.pieAmount;
            double distanceDelta = Math.sqrt(yDistanceSquared + Math.pow(candidateLabelX - centerXValue, 2.0d)) - bestDistance;
            if (distanceDelta > 0.02d || distanceDelta < -0.02d) {
                pointsByDistance.put(Double.valueOf(distanceDelta), new PointF((float) candidateLabelX, (float) candidateLabelY));
                if (distanceDelta < smallestDistance) {
                    smallestDistance = distanceDelta;
                }
                if (distanceDelta > 0.0d) {
                    if (multiplierDoubled) {
                        widthStepMultiplier = 2.0f;
                        multiplierDoubled = false;
                    }
                    double widthDivisor = widthStepMultiplier;
                    nextWidth = currentWidth / widthDivisor;
                    chosenWidth = currentWidth;
                } else {
                    widthStepMultiplier *= 2.0f;
                    double widthDivisorValue = widthStepMultiplier;
                    nextWidth = previousWidth - (previousWidth / widthDivisorValue);
                    chosenWidth = previousWidth;
                    multiplierDoubled = true;
                }
                if (iterationCount >= 50) {
                    break;
                }
                previousWidth = chosenWidth;
                width = nextWidth;
            } else {
                width = currentWidth;
                converged = true;
            }
            if (converged) {
                break;
            }
            host = this;
            pieChartSliceValueArray = iArr;
            referenceWidth = previousWidth;
        }
        if (!converged && (bestPoint = (PointF) pointsByDistance.get(Double.valueOf(smallestDistance))) != null) {
            candidateLabelX = bestPoint.x;
            candidateLabelY = bestPoint.y;
        }
        if (quadrant == 1) {
            this.labelTextX = candidateLabelX;
            this.labelTextY = candidateLabelY;
            return;
        }
        if (quadrant == 2) {
            this.labelTextX = candidateLabelX;
            double rectHeight = this.rect.height();
            this.labelTextY = candidateLabelY + rectHeight;
            return;
        }
        if (quadrant == 3) {
            double rectWidth = this.rect.width();
            this.labelTextX = candidateLabelX - rectWidth;
            double rectHeightForQuadrant = this.rect.height();
            this.labelTextY = candidateLabelY + rectHeightForQuadrant;
            return;
        }
        if (quadrant == 4) {
            double rectWidthForQuadrant = this.rect.width();
            this.labelTextX = candidateLabelX - rectWidthForQuadrant;
            this.labelTextY = candidateLabelY;
        }
    }

    private void calculateLabelOffsets(int quadrant, int[] directionSigns) {
        if (quadrant == 1) {
            directionSigns[0] = -1;
            directionSigns[1] = 1;
            return;
        }
        if (quadrant == 2) {
            directionSigns[0] = -1;
            directionSigns[1] = -1;
        } else if (quadrant == 3) {
            directionSigns[0] = 1;
            directionSigns[1] = -1;
        } else if (quadrant == 4) {
            directionSigns[0] = 1;
            directionSigns[1] = 1;
        }
    }

    private float calculateLabelMidAngle() {
        double degrees = Math.toDegrees(Math.asin(this.pieChartConfig.getChartInset() / (this.outerArcRadius * 2.0f)));
        double midAmount = this.pieChartSliceList.get(0).getStartAngle() + (this.pieChartSliceList.get(0).getSweepAngle() / 2.0f);
        double midValue = midAmount + degrees;
        for (int index = 1; index <= this.pieChartSliceValue; index++) {
            midAmount = this.pieChartSliceList.get(index).getStartAngle() + (this.pieChartSliceList.get(index).getSweepAngle() / 2.0f);
            if (midAmount - degrees < midValue) {
                midAmount = midValue + degrees;
            }
            midValue = midAmount + degrees;
        }
        return (float) midAmount;
    }

    private void calculateLabelPosition() {
        int[] directionSigns = new int[3];
        double radians = Math.toRadians(calculateValues(directionSigns, this.startAngle + (this.pieChartSlice.getSweepAngle() / 2.0f)));
        double sinAngle = Math.sin(radians);
        double labelRadius = this.pieChartValue + (this.chartDiameter / 6.0f);
        double centerX = this.pieAmount;
        double xDirection = directionSigns[0];
        double cosAngle = xDirection * labelRadius * Math.cos(radians);
        this.leaderStartX = (float) (centerX + cosAngle);
        double centerY = this.pieChartAmount;
        double yDirection = directionSigns[1];
        this.leaderStartY = (float) (centerY - ((yDirection * labelRadius) * sinAngle));
    }

    @Override
    public void initializeChartGeometry() {
        super.initializeChartGeometry();
        Paint paint = new Paint();
        this.pieChartSlicePaint = paint;
        paint.setAntiAlias(true);
        this.pieChartSlicePaint.setColor(Color.parseColor("#22000000"));
        this.pieChartSlicePaint.setStrokeWidth(2.0f);
        this.rect = new Rect();
        if (this.pieChartConfig.pieFlag) {
            this.piePaint.setTypeface(Typeface.SANS_SERIF);
            this.piePaint.setTextSize(this.pieChartConfig.getChartTextSize());
            Paint initializePaint = this.piePaint;
            String labelText = this.pieText;
            initializePaint.getTextBounds(labelText, 0, labelText.length(), this.rect);
        }
        calculateLabelPosition();
        int[] directionSigns = new int[3];
        double radians = Math.toRadians(calculateValues(directionSigns, calculateLabelMidAngle()));
        double sinAngle = Math.sin(radians);
        double cosAngle = Math.cos(radians);
        float innerRadius = this.chartDiameter + (this.pieChartConfig.getChartInset() / 2.0f);
        float outerRadius = this.chartDiameter + this.pieChartConfig.getChartInset() + 10.0f;
        double centerX = this.pieAmount;
        double xDirectionInner = directionSigns[0] * innerRadius;
        float labelBitmapXOffset = (float) ((xDirectionInner * cosAngle) + centerX);
        double centerY = this.pieChartAmount;
        double yDirectionInner = directionSigns[1] * innerRadius;
        double xDirectionOuter = directionSigns[0] * outerRadius;
        this.labelTextX = centerX + (xDirectionOuter * cosAngle);
        double yDirectionOuter = directionSigns[1] * outerRadius;
        this.labelTextY = centerY - (yDirectionOuter * sinAngle);
        this.labelBitmapY = ((float) (centerY - (yDirectionInner * sinAngle))) - (this.pieChartConfig.getChartInset() / 2.0f);
        this.labelBitmapX = labelBitmapXOffset - (this.pieChartConfig.getChartInset() / 2.0f);
        double centerXValue = this.pieAmount;
        float xDirectionFloat = directionSigns[0];
        float diameter = this.chartDiameter;
        double offsetX = xDirectionFloat * diameter;
        this.leaderEndX = (float) (centerXValue + (offsetX * cosAngle));
        double centerYValue = this.pieChartAmount;
        double yDirectionDiameter = directionSigns[1] * diameter;
        this.leaderEndY = (float) (centerYValue - (yDirectionDiameter * sinAngle));
        double labelTextXBeforeCenter = this.labelTextX;
        double halfRectWidth = this.rect.width() / 2.0f;
        this.labelTextX = labelTextXBeforeCenter - halfRectWidth;
        double labelTextYBeforeCenter = this.labelTextY;
        double halfRectHeight = this.rect.height() / 2.0f;
        this.labelTextY = labelTextYBeforeCenter + halfRectHeight;
        calculateBestLabelPosition(sinAngle, cosAngle, outerRadius, directionSigns[0], directionSigns[1], directionSigns[2]);
        RectF rectF = new RectF();
        rectF.top = ((float) this.labelTextY) - this.rect.height();
        double labelTextXValue = this.labelTextX;
        double rectWidthForBounds = this.rect.width();
        rectF.right = (float) (labelTextXValue + rectWidthForBounds);
        rectF.left = (float) this.labelTextX;
        rectF.bottom = (float) this.labelTextY;
    }

    public void bindSliceData(int sliceIndex, ArrayList<PieChartSlice> slices, List<Hkb_category> categories) {
        this.pieChartSliceList = slices;
        this.pieChartSliceValue = sliceIndex;
        PieChartSlice slice = slices.get(sliceIndex);
        this.pieChartSlice = slice;
        this.startAngle = slice.getStartAngle();
        Bitmap sliceBitmap = slices.get(sliceIndex).getPieBitmap();
        int iconSize = (int) this.pieChartConfig.pieAmount;
        this.bitmap = BitmapScaler.createBitmapFromBitmap(sliceBitmap, iconSize, iconSize);
        StringBuilder builder = new StringBuilder();
        if (categories.get(sliceIndex).getId().longValue() != -1) {
            builder.append("");
            builder.append(Math.round(this.pieChartSlice.getAmount()));
            builder.append("%");
        } else {
            builder = new StringBuilder();
            builder.append("");
            builder.append("Other");
        }
        this.pieText = builder.toString();
        this.sliceIndex = sliceIndex;
    }

    public void drawPieChart(Canvas canvas) {
        Paint paint = this.pieChartPaint;
        if (paint != null) {
            if (this.pieChartSliceFlag) {
                paint.setColor(this.pieChartSlice.getValue());
                this.piePaint.setAntiAlias(true);
                this.piePaint.setColor(-7829368);
                this.pieChartSliceFlag = false;
            }
            try {
                this.pieChartPaint.setColor(Utils.calculateContext(BaseActivity.getAppContext(), this.sliceIndex));
                canvas.drawLine(this.leaderStartX, this.leaderStartY, this.leaderEndX, this.leaderEndY, this.pieChartSlicePaint);
                canvas.drawArc(this.pieRectF, this.startAngle, this.pieChartSlice.getSweepAngle() + 1.0f, false, this.pieChartPaint);
                canvas.drawBitmap(this.bitmap, (float) this.labelBitmapX, (float) this.labelBitmapY, this.pieChartPaint);
                if (this.pieChartConfig.pieFlag) {
                    canvas.drawText(this.pieText, (float) this.labelTextX, (float) this.labelTextY, this.piePaint);
                }
                canvas.drawArc(this.pieChartRectF, this.startAngle - 0.5f, this.pieChartSlice.getSweepAngle() + 1.0f, false, this.outlinePaint);
            } catch (ArrayIndexOutOfBoundsException exception) {
                exception.printStackTrace();
            }
        }
    }

    public float calculateLabelAngle() {
        float insetHalf = this.pieChartConfig.getChartInset() / 2.0f;
        return (float) Math.toDegrees(Math.asin(insetHalf / (this.chartDiameter + insetHalf)));
    }

    public float calculateLabelTopY() {
        return this.pieChartValue - ((this.chartDiameter / 6.0f) * 1.5f);
    }

    public float calculateLabelBottomY() {
        return this.pieChartValue + ((this.chartDiameter / 6.0f) * 1.5f);
    }
}
