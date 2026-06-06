package com.aarogyam7r.test.helpers;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ViewGroup;

public class DrawingView extends ViewGroup {

    private Paint paint;
    private Path path;
    boolean isDrawn = false;
    private float currentX, currentY;
    private float lastTouchX;
    private float lastTouchY;

    public DrawingView(Context context) {
        super(context);
        init();
    }

    public DrawingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paint = new Paint();
        paint.setColor(Color.BLACK);
        paint.setStrokeWidth(8f);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setAntiAlias(true);

        path = new Path();
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        // Layout child views if needed
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int desiredWidth = 100; // Set your desired width
        int desiredHeight = 100; // Set your desired height

        int width = resolveSize(desiredWidth, widthMeasureSpec);
        int height = resolveSize(desiredHeight, heightMeasureSpec);

        setMeasuredDimension(width, height);
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        canvas.drawPath(path, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        getParent().requestDisallowInterceptTouchEvent(true);
        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                path.moveTo(x, y);
                currentX = x;
                currentY = y;
                return true;
            case MotionEvent.ACTION_MOVE:
                float dx = Math.abs(x - currentX);
                float dy = Math.abs(y - currentY);
                if (dx >= 4 || dy >= 4) {
                    path.quadTo(currentX, currentY, (x + currentX) / 2, (y + currentY) / 2);
                    currentX = x;
                    currentY = y;
                }
                break;
            case MotionEvent.ACTION_UP:
                path.lineTo(currentX, currentY);
                break;
            default:
                return false;
        }
        isDrawn = true;

        invalidate();
        return true;
    }

    public boolean isCanvasDrawn() {
        return isDrawn;
    }

    public void clearCanvas() {
        path.reset();
        isDrawn = false;
        invalidate();
    }
}