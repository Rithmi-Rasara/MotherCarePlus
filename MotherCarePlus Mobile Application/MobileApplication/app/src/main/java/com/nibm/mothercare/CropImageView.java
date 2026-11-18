package com.nibm.mothercare;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;

/**
 * Interactive pinch-to-zoom and drag-to-pan circular/square crop view for profile photos.
 */
public class CropImageView extends AppCompatImageView {

    private static final float MAX_ZOOM_MULTIPLIER = 5.0f;

    private final Matrix drawMatrix = new Matrix();
    private final float[] matrixValues = new float[9];
    private final RectF cropRect = new RectF();
    private final Path overlayPath = new Path();
    private final Paint overlayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint squareGuidePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private Bitmap sourceBitmap;
    private ScaleGestureDetector scaleDetector;

    private float minScale = 1.0f;
    private float maxScale = 5.0f;
    private float lastTouchX;
    private float lastTouchY;
    private int activePointerId = MotionEvent.INVALID_POINTER_ID;
    private boolean isDragging = false;

    public CropImageView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public CropImageView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public CropImageView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        setScaleType(ScaleType.MATRIX);

        overlayPaint.setColor(0xAA120D18);
        overlayPaint.setStyle(Paint.Style.FILL);

        borderPaint.setColor(Color.WHITE);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(2.5f * getResources().getDisplayMetrics().density);

        squareGuidePaint.setColor(0x55FFFFFF);
        squareGuidePaint.setStyle(Paint.Style.STROKE);
        squareGuidePaint.setStrokeWidth(1.0f * getResources().getDisplayMetrics().density);

        scaleDetector = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(ScaleGestureDetector detector) {
                if (sourceBitmap == null) return false;
                float currentScale = getCurrentScale();
                float targetScale = currentScale * detector.getScaleFactor();
                float clampedScale = Math.max(minScale, Math.min(maxScale, targetScale));
                float factor = clampedScale / currentScale;
                drawMatrix.postScale(factor, factor, detector.getFocusX(), detector.getFocusY());
                constrainMatrix();
                setImageMatrix(drawMatrix);
                return true;
            }
        });
    }

    public void setCropBitmap(@Nullable Bitmap bitmap) {
        this.sourceBitmap = bitmap;
        super.setImageBitmap(bitmap);
        resetCrop();
    }

    public void resetCrop() {
        if (sourceBitmap == null || getWidth() == 0 || getHeight() == 0) {
            return;
        }
        computeCropRect();

        float bmpW = sourceBitmap.getWidth();
        float bmpH = sourceBitmap.getHeight();
        float cropSize = cropRect.width();

        minScale = Math.max(cropSize / bmpW, cropSize / bmpH);
        maxScale = minScale * MAX_ZOOM_MULTIPLIER;

        drawMatrix.reset();
        drawMatrix.postScale(minScale, minScale);
        float dx = cropRect.centerX() - (bmpW * minScale) / 2f;
        float dy = cropRect.centerY() - (bmpH * minScale) / 2f;
        drawMatrix.postTranslate(dx, dy);

        constrainMatrix();
        setImageMatrix(drawMatrix);
        invalidate();
    }

    public void rotate90() {
        if (sourceBitmap == null) return;
        Matrix rotateMatrix = new Matrix();
        rotateMatrix.postRotate(90f);
        Bitmap rotated = Bitmap.createBitmap(
                sourceBitmap, 0, 0,
                sourceBitmap.getWidth(), sourceBitmap.getHeight(),
                rotateMatrix, true
        );
        if (rotated != sourceBitmap) {
            sourceBitmap.recycle();
        }
        setCropBitmap(rotated);
    }

    @Nullable
    public Bitmap getCroppedBitmap(int outputSizePx) {
        if (sourceBitmap == null || cropRect.width() <= 0f) {
            return null;
        }
        Bitmap output = Bitmap.createBitmap(outputSizePx, outputSizePx, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);
        canvas.drawColor(Color.BLACK);

        Matrix exportMatrix = new Matrix(drawMatrix);
        exportMatrix.postTranslate(-cropRect.left, -cropRect.top);
        float scaleToOutput = outputSizePx / cropRect.width();
        exportMatrix.postScale(scaleToOutput, scaleToOutput);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        canvas.drawBitmap(sourceBitmap, exportMatrix, paint);
        return output;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        computeCropRect();
        resetCrop();
    }

    private void computeCropRect() {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        float margin = 24f * getResources().getDisplayMetrics().density;
        float size = Math.max(100f, Math.min(w, h) - 2f * margin);
        float left = (w - size) / 2f;
        float top = (h - size) / 2f;
        cropRect.set(left, top, left + size, top + size);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (cropRect.width() <= 0f) return;

        overlayPath.reset();
        overlayPath.setFillType(Path.FillType.EVEN_ODD);
        overlayPath.addRect(0, 0, getWidth(), getHeight(), Path.Direction.CW);
        overlayPath.addCircle(cropRect.centerX(), cropRect.centerY(), cropRect.width() / 2f, Path.Direction.CCW);

        canvas.drawPath(overlayPath, overlayPaint);
        canvas.drawRect(cropRect, squareGuidePaint);
        canvas.drawCircle(cropRect.centerX(), cropRect.centerY(), cropRect.width() / 2f, borderPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (sourceBitmap == null) return false;
        scaleDetector.onTouchEvent(event);

        int action = event.getActionMasked();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                lastTouchX = event.getX();
                lastTouchY = event.getY();
                activePointerId = event.getPointerId(0);
                isDragging = true;
                break;

            case MotionEvent.ACTION_POINTER_DOWN:
                isDragging = false;
                break;

            case MotionEvent.ACTION_MOVE:
                if (isDragging && !scaleDetector.isInProgress() && event.getPointerCount() == 1) {
                    int idx = event.findPointerIndex(activePointerId);
                    if (idx != -1) {
                        float x = event.getX(idx);
                        float y = event.getY(idx);
                        drawMatrix.postTranslate(x - lastTouchX, y - lastTouchY);
                        constrainMatrix();
                        setImageMatrix(drawMatrix);
                        lastTouchX = x;
                        lastTouchY = y;
                    }
                }
                break;

            case MotionEvent.ACTION_POINTER_UP: {
                int pointerIndex = event.getActionIndex();
                int pointerId = event.getPointerId(pointerIndex);
                if (pointerId == activePointerId) {
                    int newIndex = pointerIndex == 0 ? 1 : 0;
                    if (newIndex < event.getPointerCount()) {
                        lastTouchX = event.getX(newIndex);
                        lastTouchY = event.getY(newIndex);
                        activePointerId = event.getPointerId(newIndex);
                    }
                }
                isDragging = event.getPointerCount() - 1 == 1;
                break;
            }

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                activePointerId = MotionEvent.INVALID_POINTER_ID;
                isDragging = false;
                break;
        }
        return true;
    }

    private float getCurrentScale() {
        drawMatrix.getValues(matrixValues);
        return matrixValues[Matrix.MSCALE_X];
    }

    private void constrainMatrix() {
        if (sourceBitmap == null || cropRect.width() <= 0f) return;

        drawMatrix.getValues(matrixValues);
        float scale = matrixValues[Matrix.MSCALE_X];
        float transX = matrixValues[Matrix.MTRANS_X];
        float transY = matrixValues[Matrix.MTRANS_Y];

        float scaledW = sourceBitmap.getWidth() * scale;
        float scaledH = sourceBitmap.getHeight() * scale;

        float dx = 0f;
        float dy = 0f;

        if (transX > cropRect.left) {
            dx = cropRect.left - transX;
        } else if (transX + scaledW < cropRect.right) {
            dx = cropRect.right - (transX + scaledW);
        }

        if (transY > cropRect.top) {
            dy = cropRect.top - transY;
        } else if (transY + scaledH < cropRect.bottom) {
            dy = cropRect.bottom - (transY + scaledH);
        }

        if (dx != 0f || dy != 0f) {
            drawMatrix.postTranslate(dx, dy);
        }
    }
}
