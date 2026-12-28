package com.missing.nfp;

import android.content.Context;
import android.graphics.Matrix;
import android.graphics.PointF;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;

/**
 * Pinch-zoom, double-tap zoom, and bounded pan for chart preview.
 */
public class ZoomableChartImageView extends AppCompatImageView {

    private static final float MIN_SCALE = 1f;
    private static final float MAX_SCALE = 6f;
    private static final float DOUBLE_TAP_SCALE = 2.5f;

    private final Matrix displayMatrix = new Matrix();
    private final Matrix savedMatrix = new Matrix();
    private final float[] matrixValues = new float[9];
    private final PointF lastTouch = new PointF();

    private ScaleGestureDetector scaleDetector;
    private GestureDetector gestureDetector;
    private boolean scaling;

    public ZoomableChartImageView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public ZoomableChartImageView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public ZoomableChartImageView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        setScaleType(ScaleType.MATRIX);
        scaleDetector = new ScaleGestureDetector(context, new ScaleListener());
        gestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDoubleTap(MotionEvent e) {
                float current = getCurrentScale();
                float target = current > MIN_SCALE + 0.05f ? MIN_SCALE : Math.min(DOUBLE_TAP_SCALE, MAX_SCALE);
                zoomToPoint(target, e.getX(), e.getY());
                return true;
            }
        });
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        scaleDetector.onTouchEvent(event);
        gestureDetector.onTouchEvent(event);
        if (scaling) {
            if (event.getActionMasked() == MotionEvent.ACTION_UP
                    || event.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                scaling = false;
            }
            return true;
        }
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                savedMatrix.set(displayMatrix);
                lastTouch.set(event.getX(), event.getY());
                break;
            case MotionEvent.ACTION_MOVE:
                if (event.getPointerCount() == 1) {
                    displayMatrix.set(savedMatrix);
                    float dx = event.getX() - lastTouch.x;
                    float dy = event.getY() - lastTouch.y;
                    displayMatrix.postTranslate(dx, dy);
                    clampMatrix();
                    setImageMatrix(displayMatrix);
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                savedMatrix.set(displayMatrix);
                break;
            default:
                break;
        }
        return true;
    }

    public void resetZoom() {
        displayMatrix.reset();
        fitImageToView();
        setImageMatrix(displayMatrix);
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (changed && getDrawable() != null) {
            resetZoom();
        }
    }

    private void fitImageToView() {
        if (getDrawable() == null || getWidth() == 0 || getHeight() == 0) {
            return;
        }
        int imageWidth = getDrawable().getIntrinsicWidth();
        int imageHeight = getDrawable().getIntrinsicHeight();
        float scale = Math.min((float) getWidth() / imageWidth, (float) getHeight() / imageHeight);
        displayMatrix.reset();
        displayMatrix.postScale(scale, scale);
        float dx = (getWidth() - imageWidth * scale) / 2f;
        float dy = (getHeight() - imageHeight * scale) / 2f;
        displayMatrix.postTranslate(dx, dy);
        setImageMatrix(displayMatrix);
        savedMatrix.set(displayMatrix);
    }

    private float getCurrentScale() {
        displayMatrix.getValues(matrixValues);
        return matrixValues[Matrix.MSCALE_X];
    }

    private void zoomToPoint(float targetScale, float focusX, float focusY) {
        float current = getCurrentScale();
        if (current <= 0f) {
            return;
        }
        float factor = targetScale / current;
        displayMatrix.postScale(factor, factor, focusX, focusY);
        clampMatrix();
        setImageMatrix(displayMatrix);
        savedMatrix.set(displayMatrix);
    }

    private void clampMatrix() {
        if (getDrawable() == null) {
            return;
        }
        RectF bounds = getImageBounds();
        float viewWidth = getWidth();
        float viewHeight = getHeight();
        float deltaX = 0f;
        float deltaY = 0f;
        if (bounds.width() <= viewWidth) {
            deltaX = (viewWidth - bounds.width()) / 2f - bounds.left;
        } else {
            if (bounds.left > 0) {
                deltaX = -bounds.left;
            } else if (bounds.right < viewWidth) {
                deltaX = viewWidth - bounds.right;
            }
        }
        if (bounds.height() <= viewHeight) {
            deltaY = (viewHeight - bounds.height()) / 2f - bounds.top;
        } else {
            if (bounds.top > 0) {
                deltaY = -bounds.top;
            } else if (bounds.bottom < viewHeight) {
                deltaY = viewHeight - bounds.bottom;
            }
        }
        displayMatrix.postTranslate(deltaX, deltaY);
        enforceScaleLimits();
    }

    private void enforceScaleLimits() {
        float scale = getCurrentScale();
        if (scale < MIN_SCALE) {
            float factor = MIN_SCALE / scale;
            displayMatrix.postScale(factor, factor, getWidth() / 2f, getHeight() / 2f);
        } else if (scale > MAX_SCALE) {
            float factor = MAX_SCALE / scale;
            displayMatrix.postScale(factor, factor, getWidth() / 2f, getHeight() / 2f);
        }
    }

    private RectF getImageBounds() {
        RectF rect = new RectF(0, 0,
                getDrawable().getIntrinsicWidth(),
                getDrawable().getIntrinsicHeight());
        displayMatrix.mapRect(rect);
        return rect;
    }

    private class ScaleListener extends ScaleGestureDetector.SimpleOnScaleGestureListener {
        @Override
        public boolean onScaleBegin(@NonNull ScaleGestureDetector detector) {
            scaling = true;
            savedMatrix.set(displayMatrix);
            return true;
        }

        @Override
        public boolean onScale(@NonNull ScaleGestureDetector detector) {
            float scaleFactor = detector.getScaleFactor();
            float current = getCurrentScale();
            float next = current * scaleFactor;
            if (next < MIN_SCALE * 0.9f || next > MAX_SCALE * 1.1f) {
                return true;
            }
            displayMatrix.set(savedMatrix);
            displayMatrix.postScale(scaleFactor, scaleFactor, detector.getFocusX(), detector.getFocusY());
            clampMatrix();
            setImageMatrix(displayMatrix);
            return true;
        }

        @Override
        public void onScaleEnd(@NonNull ScaleGestureDetector detector) {
            savedMatrix.set(displayMatrix);
            scaling = false;
        }
    }
}