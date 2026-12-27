package com.iamfaizankhalid.hysabkytab.components;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.PointF;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.widget.ImageView;

public class TouchImageView extends ImageView {
    private float matchViewWidth;
    private float matchViewHeight;
    private ScaleGestureDetector touchScaleGestureDetector;
    private GestureDetector gestureDetector;
    private GestureDetector.OnDoubleTapListener touchOnDoubleTapListener;
    private View.OnTouchListener touchOnTouchListener;
    private Callback onTouchImageViewListener;

    private float currentZoom;
    private Matrix touchMatrix;
    private Matrix touchImageMatrix;
    private TouchImageOption option;
    private float minZoom;
    private float maxZoom;
    private float touchAmount;
    private float touchImageAmount;
    private float[] touchAmountArray;
    private Context touchContext;
    private TouchImageFlingRunnable flingRunnable;
    private ImageView.ScaleType fitCenter;
    private boolean imageRendered;
    private boolean touchFlag;
    private TouchImageZoomState zoomState;
    private int viewWidthPx;
    private int viewHeightPx;
    private int viewWidth;
    private int viewHeight;
    private float scaledImageWidth;
    private float scaledImageHeight;

    public interface Callback {
        void onTouchImageChanged();
    }

    public TouchImageView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.touchOnDoubleTapListener = null;
        this.touchOnTouchListener = null;
        this.onTouchImageViewListener = null;
        initializeTouchControls(context);
    }

    @TargetApi(16)
    public void runOnNextFrame(Runnable runnable) {
        if (Build.VERSION.SDK_INT >= 16) {
            postOnAnimation(runnable);
        } else {
            postDelayed(runnable, 16L);
        }
    }

    private void updateMatrixForScaleType() {
        Drawable drawable = getDrawable();
        if (drawable == null || drawable.getIntrinsicWidth() == 0 || drawable.getIntrinsicHeight() == 0 || this.touchMatrix == null || this.touchImageMatrix == null) {
            return;
        }
        int intrinsicWidth = drawable.getIntrinsicWidth();
        int intrinsicHeight = drawable.getIntrinsicHeight();
        float baseWidth = intrinsicWidth;
        float fitScaleX = this.viewWidthPx / baseWidth;
        float baseHeight = intrinsicHeight;
        float fitScaleY = this.viewHeightPx / baseHeight;
        int scaleTypeOrdinal = TouchImageScaleTypeMapping.SCALE_TYPE_VALUES[this.fitCenter.ordinal()];
        if (scaleTypeOrdinal != 1) {
            if (scaleTypeOrdinal != 2) {
                if (scaleTypeOrdinal == 3) {
                    fitScaleX = Math.min(1.0f, Math.min(fitScaleX, fitScaleY));
                    fitScaleY = fitScaleX;
                } else if (scaleTypeOrdinal != 4) {
                    if (scaleTypeOrdinal != 5) {
                        throw new UnsupportedOperationException("TouchImageView does not support FIT_START or FIT_END");
                    }
                }
                fitScaleX = Math.min(fitScaleX, fitScaleY);
            } else {
                fitScaleX = Math.max(fitScaleX, fitScaleY);
            }
            fitScaleY = fitScaleX;
        } else {
            fitScaleX = 1.0f;
            fitScaleY = 1.0f;
        }
        int viewWidthValue = this.viewWidthPx;
        float horizontalInset = viewWidthValue - (fitScaleX * baseWidth);
        int viewHeightValue = this.viewHeightPx;
        float verticalInset = viewHeightValue - (fitScaleY * baseHeight);
        this.scaledImageWidth = viewWidthValue - horizontalInset;
        this.scaledImageHeight = viewHeightValue - verticalInset;
        if (isZoomed() || this.imageRendered) {
            if (this.matchViewWidth == 0.0f || this.matchViewHeight == 0.0f) {
                saveMatrixBounds();
            }
            this.touchImageMatrix.getValues(this.touchAmountArray);
            float[] touchImageAmountArray = this.touchAmountArray;
            float baseScaleX = this.scaledImageWidth / baseWidth;
            float previousZoom = this.currentZoom;
            touchImageAmountArray[0] = baseScaleX * previousZoom;
            touchImageAmountArray[4] = (this.scaledImageHeight / baseHeight) * previousZoom;
            float translateX = touchImageAmountArray[2];
            float translateY = touchImageAmountArray[5];
            adjustTouchMatrixValue(2, translateX, this.matchViewWidth * previousZoom, getImageWidth(), this.viewWidth, this.viewWidthPx, intrinsicWidth);
            adjustTouchMatrixValue(5, translateY, this.matchViewHeight * this.currentZoom, getImageHeight(), this.viewHeight, this.viewHeightPx, intrinsicHeight);
            this.touchMatrix.setValues(this.touchAmountArray);
        } else {
            this.touchMatrix.setScale(fitScaleX, fitScaleY);
            this.touchMatrix.postTranslate(horizontalInset / 2.0f, verticalInset / 2.0f);
            this.currentZoom = 1.0f;
        }
        constrainMatrixBounds();
        setImageMatrix(this.touchMatrix);
    }

    public void centerImageInView() {
        constrainMatrixBounds();
        this.touchMatrix.getValues(this.touchAmountArray);
        float imageWidth = getImageWidth();
        int centerValue = this.viewWidthPx;
        if (imageWidth < centerValue) {
            this.touchAmountArray[2] = (centerValue - getImageWidth()) / 2.0f;
        }
        float imageHeight = getImageHeight();
        int viewHeightValue = this.viewHeightPx;
        if (imageHeight < viewHeightValue) {
            this.touchAmountArray[5] = (viewHeightValue - getImageHeight()) / 2.0f;
        }
        this.touchMatrix.setValues(this.touchAmountArray);
    }

    public void constrainMatrixBounds() {
        this.touchMatrix.getValues(this.touchAmountArray);
        float[] touchImageAmountArray = this.touchAmountArray;
        float constrainAmount = touchImageAmountArray[2];
        float constrainValue = touchImageAmountArray[5];
        float horizontalOffset = resolveVerticalOffset(constrainAmount, this.viewWidthPx, getImageWidth());
        float verticalOffset = resolveVerticalOffset(constrainValue, this.viewHeightPx, getImageHeight());
        if (horizontalOffset == 0.0f && verticalOffset == 0.0f) {
            return;
        }
        this.touchMatrix.postTranslate(horizontalOffset, verticalOffset);
    }

    public float resolveHorizontalOffset(float offset, float viewSize, float imageWidth) {
        if (imageWidth <= viewSize) {
            return 0.0f;
        }
        return offset;
    }

    private float resolveVerticalOffset(float offset, float viewSize, float imageHeight) {
        float minOffset;
        float maxOffset;
        if (imageHeight <= viewSize) {
            maxOffset = viewSize - imageHeight;
            minOffset = 0.0f;
        } else {
            minOffset = viewSize - imageHeight;
            maxOffset = 0.0f;
        }
        if (offset < minOffset) {
            return (-offset) + minOffset;
        }
        if (offset > maxOffset) {
            return (-offset) + maxOffset;
        }
        return 0.0f;
    }

    private void saveMatrixBounds() {
        Matrix matrix = this.touchMatrix;
        if (matrix == null || this.viewHeightPx == 0 || this.viewWidthPx == 0) {
            return;
        }
        matrix.getValues(this.touchAmountArray);
        this.touchImageMatrix.setValues(this.touchAmountArray);
        this.matchViewHeight = this.scaledImageHeight;
        this.matchViewWidth = this.scaledImageWidth;
        this.viewHeight = this.viewHeightPx;
        this.viewWidth = this.viewWidthPx;
    }

    public void applyScaleTransform(double targetScaleFactor, float focusX, float focusY, boolean animated) {
        float minAllowedScale;
        float maxAllowedScale;
        if (animated) {
            minAllowedScale = this.touchAmount;
            maxAllowedScale = this.touchImageAmount;
        } else {
            minAllowedScale = this.minZoom;
            maxAllowedScale = this.maxZoom;
        }
        float oldZoom = this.currentZoom;
        float newZoom = (float) ((double) oldZoom * targetScaleFactor);
        this.currentZoom = newZoom;
        if (newZoom > maxAllowedScale) {
            this.currentZoom = maxAllowedScale;
            targetScaleFactor = maxAllowedScale / oldZoom;
        } else if (newZoom < minAllowedScale) {
            this.currentZoom = minAllowedScale;
            targetScaleFactor = minAllowedScale / oldZoom;
        }
        float clampedScaleFactor = (float) targetScaleFactor;
        this.touchMatrix.postScale(clampedScaleFactor, clampedScaleFactor, focusX, focusY);
        centerImageInView();
    }

    private int resolveSizeConstraint(int mode, int size, int intrinsicWidth) {
        if (mode != Integer.MIN_VALUE) {
            return mode != 0 ? size : intrinsicWidth;
        }
        return Math.min(intrinsicWidth, size);
    }

    private void initializeTouchControls(Context context) {
        super.setClickable(true);
        this.touchContext = context;
        this.touchScaleGestureDetector = new ScaleGestureDetector(context, new TouchImageScaleListener(this));
        this.gestureDetector = new GestureDetector(context, new TouchImageGestureListener(this));
        this.touchMatrix = new Matrix();
        this.touchImageMatrix = new Matrix();
        this.touchAmountArray = new float[9];
        this.currentZoom = 1.0f;
        if (this.fitCenter == null) {
            this.fitCenter = ImageView.ScaleType.FIT_CENTER;
        }
        this.minZoom = 1.0f;
        this.maxZoom = 3.0f;
        this.touchAmount = 1.0f * 0.75f;
        this.touchImageAmount = 3.0f * 1.25f;
        setImageMatrix(this.touchMatrix);
        setScaleType(ImageView.ScaleType.MATRIX);
        setState(TouchImageOption.NONE);
        this.touchFlag = false;
        super.setOnTouchListener(new TouchImageTouchListener(this));
    }

    public PointF createPointFFromAmount(float imageX, float imageY) {
        this.touchMatrix.getValues(this.touchAmountArray);
        return new PointF(this.touchAmountArray[2] + (getImageWidth() * (imageX / getDrawable().getIntrinsicWidth())), this.touchAmountArray[5] + (getImageHeight() * (imageY / getDrawable().getIntrinsicHeight())));
    }

    public PointF mapViewPointToImage(float viewX, float viewY, boolean clampToImage) {
        this.touchMatrix.getValues(this.touchAmountArray);
        float intrinsicWidth = getDrawable().getIntrinsicWidth();
        float intrinsicHeight = getDrawable().getIntrinsicHeight();
        float[] touchImageAmountArray = this.touchAmountArray;
        float translateX = touchImageAmountArray[2];
        float translateY = touchImageAmountArray[5];
        float imageWidth = ((viewX - translateX) * intrinsicWidth) / getImageWidth();
        float imageHeight = ((viewY - translateY) * intrinsicHeight) / getImageHeight();
        if (clampToImage) {
            imageWidth = Math.min(Math.max(imageWidth, 0.0f), intrinsicWidth);
            imageHeight = Math.min(Math.max(imageHeight, 0.0f), intrinsicHeight);
        }
        return new PointF(imageWidth, imageHeight);
    }

    private void adjustTouchMatrixValue(int matrixIndex, float offsetAmount, float scaledViewSize, float imageWidth, int viewWidth, int contentWidth, int intrinsicWidth) {
        if (imageWidth < contentWidth) {
            this.touchAmountArray[matrixIndex] = (contentWidth - (intrinsicWidth * this.touchAmountArray[0])) * 0.5f;
        } else if (offsetAmount > 0.0f) {
            this.touchAmountArray[matrixIndex] = -((imageWidth - contentWidth) * 0.5f);
        } else {
            this.touchAmountArray[matrixIndex] = -((((Math.abs(offsetAmount) + (viewWidth * 0.5f)) / scaledViewSize) * imageWidth) - (contentWidth * 0.5f));
        }
    }

    public float getImageHeight() {
        return this.scaledImageHeight * this.currentZoom;
    }

    public float getImageWidth() {
        return this.scaledImageWidth * this.currentZoom;
    }

    public void setState(TouchImageOption state) {
        this.option = state;
    }

    public boolean isZoomed() {
        return this.currentZoom != 1.0f;
    }

    public void resetZoom() {
        this.currentZoom = 1.0f;
        updateMatrixForScaleType();
    }

    public void setZoomCentered(float zoom, float focusX, float focusY) {
        setZoomWithScaleType(zoom, focusX, focusY, this.fitCenter);
    }

    public void setZoomWithScaleType(float zoomAmount, float zoomStateAmount, float zoomValue, ImageView.ScaleType scaleType) {
        if (!this.touchFlag) {
            this.zoomState = new TouchImageZoomState(zoomAmount, zoomStateAmount, zoomValue, scaleType);
            return;
        }
        if (scaleType != this.fitCenter) {
            setScaleType(scaleType);
        }
        resetZoom();
        applyScaleTransform(zoomAmount, this.viewWidthPx / 2, this.viewHeightPx / 2, true);
        this.touchMatrix.getValues(this.touchAmountArray);
        this.touchAmountArray[2] = -((zoomStateAmount * getImageWidth()) - (this.viewWidthPx * 0.5f));
        this.touchAmountArray[5] = -((zoomValue * getImageHeight()) - (this.viewHeightPx * 0.5f));
        this.touchMatrix.setValues(this.touchAmountArray);
        constrainMatrixBounds();
        setImageMatrix(this.touchMatrix);
    }

    @Override
    public boolean canScrollHorizontally(int canValue) {
        this.touchMatrix.getValues(this.touchAmountArray);
        float canAmount = this.touchAmountArray[2];
        if (getImageWidth() < this.viewWidthPx) {
            return false;
        }
        if (canAmount < -1.0f || canValue >= 0) {
            return (Math.abs(canAmount) + ((float) this.viewWidthPx)) + 1.0f < getImageWidth() || canValue <= 0;
        }
        return false;
    }

    public float getCurrentZoom() {
        return this.currentZoom;
    }

    public float getMaxZoom() {
        return this.maxZoom;
    }

    public float getMinZoom() {
        return this.minZoom;
    }

    @Override
    public ImageView.ScaleType getScaleType() {
        return this.fitCenter;
    }

    public PointF getScrollPosition() {
        Drawable drawable = getDrawable();
        if (drawable == null) {
            return null;
        }
        int intrinsicWidth = drawable.getIntrinsicWidth();
        int intrinsicHeight = drawable.getIntrinsicHeight();
        PointF pointFP = mapViewPointToImage(this.viewWidthPx / 2, this.viewHeightPx / 2, true);
        pointFP.x /= intrinsicWidth;
        pointFP.y /= intrinsicHeight;
        return pointFP;
    }

    public RectF getZoomedRect() {
        if (this.fitCenter == ImageView.ScaleType.FIT_XY) {
            throw new UnsupportedOperationException("getZoomedRect() not supported with FIT_XY");
        }
        PointF pointFP = mapViewPointToImage(0.0f, 0.0f, true);
        PointF pointFp = mapViewPointToImage(this.viewWidthPx, this.viewHeightPx, true);
        float intrinsicWidth = getDrawable().getIntrinsicWidth();
        float intrinsicHeight = getDrawable().getIntrinsicHeight();
        return new RectF(pointFP.x / intrinsicWidth, pointFP.y / intrinsicHeight, pointFp.x / intrinsicWidth, pointFp.y / intrinsicHeight);
    }

    @Override
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        saveMatrixBounds();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        this.touchFlag = true;
        this.imageRendered = true;
        TouchImageZoomState zoomStateLocal = this.zoomState;
        if (zoomStateLocal != null) {
            setZoomWithScaleType(zoomStateLocal.zoomAmount, zoomStateLocal.zoomStateAmount, zoomStateLocal.zoomValue, zoomStateLocal.zoomScaleType);
            this.zoomState = null;
        }
        super.onDraw(canvas);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        Drawable drawable = getDrawable();
        if (drawable == null || drawable.getIntrinsicWidth() == 0 || drawable.getIntrinsicHeight() == 0) {
            setMeasuredDimension(0, 0);
            return;
        }
        int intrinsicWidth = drawable.getIntrinsicWidth();
        int intrinsicHeight = drawable.getIntrinsicHeight();
        int size = View.MeasureSpec.getSize(widthMeasureSpec);
        int mode = View.MeasureSpec.getMode(widthMeasureSpec);
        int heightSize = View.MeasureSpec.getSize(heightMeasureSpec);
        int heightMode = View.MeasureSpec.getMode(heightMeasureSpec);
        this.viewWidthPx = resolveSizeConstraint(mode, size, intrinsicWidth);
        int resolvedHeight = resolveSizeConstraint(heightMode, heightSize, intrinsicHeight);
        this.viewHeightPx = resolvedHeight;
        setMeasuredDimension(this.viewWidthPx, resolvedHeight);
        updateMatrixForScaleType();
    }

    @Override
    public void onRestoreInstanceState(Parcelable parcelable) {
        if (!(parcelable instanceof Bundle)) {
            super.onRestoreInstanceState(parcelable);
            return;
        }
        Bundle bundle = (Bundle) parcelable;
        this.currentZoom = bundle.getFloat("saveScale");
        float[] floatArray = bundle.getFloatArray("matrix");
        this.touchAmountArray = floatArray;
        this.touchImageMatrix.setValues(floatArray);
        this.matchViewHeight = bundle.getFloat("matchViewHeight");
        this.matchViewWidth = bundle.getFloat("matchViewWidth");
        this.viewHeight = bundle.getInt("viewHeight");
        this.viewWidth = bundle.getInt("viewWidth");
        this.imageRendered = bundle.getBoolean("imageRendered");
        super.onRestoreInstanceState(bundle.getParcelable("instanceState"));
    }

    @Override
    public Parcelable onSaveInstanceState() {
        Bundle bundle = new Bundle();
        bundle.putParcelable("instanceState", super.onSaveInstanceState());
        bundle.putFloat("saveScale", this.currentZoom);
        bundle.putFloat("matchViewHeight", this.scaledImageHeight);
        bundle.putFloat("matchViewWidth", this.scaledImageWidth);
        bundle.putInt("viewWidth", this.viewWidthPx);
        bundle.putInt("viewHeight", this.viewHeightPx);
        this.touchMatrix.getValues(this.touchAmountArray);
        bundle.putFloatArray("matrix", this.touchAmountArray);
        bundle.putBoolean("imageRendered", this.imageRendered);
        return bundle;
    }

    @Override
    public void setImageBitmap(Bitmap bitmap) {
        super.setImageBitmap(bitmap);
        saveMatrixBounds();
        updateMatrixForScaleType();
    }

    @Override
    public void setImageDrawable(Drawable drawable) {
        super.setImageDrawable(drawable);
        saveMatrixBounds();
        updateMatrixForScaleType();
    }

    @Override
    public void setImageResource(int resourceValue) {
        super.setImageResource(resourceValue);
        saveMatrixBounds();
        updateMatrixForScaleType();
    }

    @Override
    public void setImageURI(Uri uri) {
        super.setImageURI(uri);
        saveMatrixBounds();
        updateMatrixForScaleType();
    }

    public void setMaxZoom(float maxAmount) {
        this.maxZoom = maxAmount;
        this.touchImageAmount = maxAmount * 1.25f;
    }

    public void setMinZoom(float minAmount) {
        this.minZoom = minAmount;
        this.touchAmount = minAmount * 0.75f;
    }

    public void setOnDoubleTapListener(GestureDetector.OnDoubleTapListener onDoubleTapListener) {
        this.touchOnDoubleTapListener = onDoubleTapListener;
    }

    public void setOnTouchImageViewListener(Callback touchCallback) {
        this.onTouchImageViewListener = touchCallback;
    }

    @Override
    public void setOnTouchListener(View.OnTouchListener onTouchListener) {
        this.touchOnTouchListener = onTouchListener;
    }

    @Override
    public void setScaleType(ImageView.ScaleType scaleType) {
        if (scaleType == ImageView.ScaleType.FIT_START || scaleType == ImageView.ScaleType.FIT_END) {
            throw new UnsupportedOperationException("TouchImageView does not support FIT_START or FIT_END");
        }
        ImageView.ScaleType scaleScaleType = ImageView.ScaleType.MATRIX;
        if (scaleType == scaleScaleType) {
            super.setScaleType(scaleScaleType);
            return;
        }
        this.fitCenter = scaleType;
        if (this.touchFlag) {
            setZoom(this);
        }
    }

    public void setZoom(float zoomAmount) {
        setZoomCentered(zoomAmount, 0.5f, 0.5f);
    }


    Context getTouchContext() {
        return this.touchContext;
    }

    Matrix getTouchMatrix() {
        return this.touchMatrix;
    }

    float[] getTouchAmountArray() {
        return this.touchAmountArray;
    }

    int getViewWidthPx() {
        return this.viewWidthPx;
    }

    int getViewHeightPx() {
        return this.viewHeightPx;
    }

    TouchImageOption getOption() {
        return this.option;
    }

    TouchImageFlingRunnable getFlingRunnable() {
        return this.flingRunnable;
    }

    ScaleGestureDetector getTouchScaleGestureDetector() {
        return this.touchScaleGestureDetector;
    }

    GestureDetector getGestureDetector() {
        return this.gestureDetector;
    }

    GestureDetector.OnDoubleTapListener getTouchOnDoubleTapListener() {
        return this.touchOnDoubleTapListener;
    }

    View.OnTouchListener getTouchOnTouchListener() {
        return this.touchOnTouchListener;
    }

    void startFling(int velocityX, int velocityY) {
        this.flingRunnable = new TouchImageFlingRunnable(this, velocityX, velocityY);
        runOnNextFrame(this.flingRunnable);
    }

    void notifyTouchImageChanged() {
        if (this.onTouchImageViewListener != null) {
            this.onTouchImageViewListener.onTouchImageChanged();
        }
    }

    public void setZoom(TouchImageView touchImageView) {
        PointF scrollPosition = touchImageView.getScrollPosition();
        setZoomWithScaleType(touchImageView.getCurrentZoom(), scrollPosition.x, scrollPosition.y, touchImageView.getScaleType());
    }
}
