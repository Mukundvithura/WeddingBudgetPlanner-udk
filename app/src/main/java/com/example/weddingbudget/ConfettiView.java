package com.example.weddingbudget;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Full-screen confetti burst drawn by hand.
 * Call celebrate() and colored pieces rain down for ~3 seconds.
 */
public class ConfettiView extends View {

    private static class Piece {
        float x, y, speed, size, rotation, spin, drift;
        int color;
    }

    private static final int[] COLORS = {
            0xFFC9A227, // gold
            0xFF800020, // maroon
            0xFFE8574F, // coral
            0xFF4CAF50, // green
            0xFF42A5F5, // blue
            0xFFAB47BC  // purple
    };

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final List<Piece> pieces = new ArrayList<>();
    private final Random random = new Random();
    private ValueAnimator animator;

    public ConfettiView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public void celebrate() {
        pieces.clear();
        for (int i = 0; i < 120; i++) {
            Piece p = new Piece();
            p.x = random.nextFloat() * getWidth();
            p.y = -random.nextFloat() * getHeight(); // start above the screen
            p.speed = 6 + random.nextFloat() * 10;
            p.size = 12 + random.nextFloat() * 16;
            p.rotation = random.nextFloat() * 360;
            p.spin = -8 + random.nextFloat() * 16;
            p.drift = -3 + random.nextFloat() * 6;
            p.color = COLORS[random.nextInt(COLORS.length)];
            pieces.add(p);
        }

        if (animator != null) animator.cancel();
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(3000);
        animator.addUpdateListener(a -> {
            for (Piece p : pieces) {
                p.y += p.speed;
                p.x += p.drift;
                p.rotation += p.spin;
            }
            invalidate();
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                pieces.clear();
                invalidate();
            }
        });
        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        for (Piece p : pieces) {
            paint.setColor(p.color);
            canvas.save();
            canvas.rotate(p.rotation, p.x, p.y);
            canvas.drawRect(p.x - p.size / 2, p.y - p.size / 4,
                    p.x + p.size / 2, p.y + p.size / 4, paint);
            canvas.restore();
        }
    }
}
