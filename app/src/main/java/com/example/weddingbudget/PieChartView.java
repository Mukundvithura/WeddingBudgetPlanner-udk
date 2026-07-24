package com.example.weddingbudget;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Simple pie chart drawn by hand with Canvas.
 * Call setData() with the expense list and it animates a sweep from 0 to 360 degrees.
 */
public class PieChartView extends android.view.View {

    private final Paint slicePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bounds = new RectF();
    private final List<ExpenseItem> items = new ArrayList<>();
    private long total = 0;
    private float sweepFraction = 1f; // 0..1, used for the reveal animation

    public PieChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        slicePaint.setStyle(Paint.Style.FILL);
    }

    public void setData(List<ExpenseItem> data) {
        items.clear();
        total = 0;
        for (ExpenseItem item : data) {
            if (item.amount > 0) {
                items.add(item);
                total += item.amount;
            }
        }

        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(1200);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(a -> {
            sweepFraction = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (total == 0) return;

        // Keep the pie a centered square inside the view
        float size = Math.min(getWidth(), getHeight()) * 0.9f;
        float left = (getWidth() - size) / 2f;
        float top = (getHeight() - size) / 2f;
        bounds.set(left, top, left + size, top + size);

        float startAngle = -90f; // start at 12 o'clock
        for (ExpenseItem item : items) {
            float sweep = 360f * item.amount / total * sweepFraction;
            slicePaint.setColor(item.color);
            canvas.drawArc(bounds, startAngle, sweep, true, slicePaint);
            startAngle += sweep;
        }
    }
}
