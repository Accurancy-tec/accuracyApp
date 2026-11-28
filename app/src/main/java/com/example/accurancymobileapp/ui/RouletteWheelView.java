package com.example.accurancymobileapp.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/** European roulette wheel (37 pockets) with a fixed pointer at the top. */
public class RouletteWheelView extends View {

    /** Pockets clockwise from 0, as on a real European wheel. */
    public static final int[] WHEEL_ORDER = {
            0, 32, 15, 19, 4, 21, 2, 25, 17, 34, 6, 27, 13, 36, 11, 30, 8, 23, 10,
            5, 24, 16, 33, 1, 20, 14, 31, 9, 22, 18, 29, 7, 28, 12, 35, 3, 26
    };
    private static final int[] RED = {1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36};
    private static final float SEGMENT = 360f / WHEEL_ORDER.length;
    private static final long SPIN_MS = 4200;

    private final Paint pocketPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hubPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pointerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private final Path pointer = new Path();

    private float rotationDegrees = 0f;
    private ValueAnimator animator;
    private @Nullable Runnable onPocketPassed;
    private int lastPocket = -1;

    /** Called each time a new pocket passes under the pointer while spinning (for the tick sound). */
    public void setOnPocketPassed(@Nullable Runnable listener) {
        onPocketPassed = listener;
    }

    public RouletteWheelView(Context context) { this(context, null); }

    public RouletteWheelView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setColor(Color.argb(140, 255, 255, 255));
        textPaint.setColor(Color.WHITE);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        rimPaint.setStyle(Paint.Style.STROKE);
        rimPaint.setColor(Color.parseColor("#2563EB"));
        hubPaint.setColor(Color.parseColor("#0B1424"));
        pointerPaint.setColor(Color.WHITE);
        pointerPaint.setShadowLayer(6f, 0f, 2f, Color.argb(120, 0, 0, 0));
        setLayerType(LAYER_TYPE_SOFTWARE, null); // shadow of the pointer
    }

    public static String colorOf(int number) {
        if (number == 0) return "verde";
        for (int red : RED) if (red == number) return "vermelho";
        return "preto";
    }

    public boolean isSpinning() {
        return animator != null && animator.isRunning();
    }

    /** Spins several turns and stops with {@code number} exactly under the pointer. */
    public void spinTo(int number, @NonNull Runnable onEnd) {
        int index = 0;
        for (int i = 0; i < WHEEL_ORDER.length; i++) if (WHEEL_ORDER[i] == number) index = i;

        float current = rotationDegrees % 360f;
        float landing = ((360f - index * SEGMENT) % 360f + 360f) % 360f;
        float target = rotationDegrees - current + 360f * 6 + landing;

        if (animator != null) animator.cancel();
        animator = ValueAnimator.ofFloat(rotationDegrees, target);
        animator.setDuration(SPIN_MS);
        animator.setInterpolator(new DecelerateInterpolator(2.2f));
        animator.addUpdateListener(a -> {
            rotationDegrees = (float) a.getAnimatedValue();
            int pocket = (int) Math.floor((rotationDegrees + SEGMENT / 2f) / SEGMENT);
            if (pocket != lastPocket) {
                lastPocket = pocket;
                if (onPocketPassed != null) onPocketPassed.run();
            }
            invalidate();
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                rotationDegrees = target % 360f;
                invalidate();
                onEnd.run();
            }
        });
        animator.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) animator.cancel();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        setMeasuredDimension(width, width); // always a square
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float pointerHeight = getWidth() * 0.07f;
        float radius = Math.min(cx, cy) - pointerHeight * 0.6f;
        float rim = radius * 0.05f;
        float wheel = radius - rim;

        rimPaint.setStrokeWidth(rim);
        canvas.drawCircle(cx, cy, radius - rim / 2f, rimPaint);

        canvas.save();
        canvas.rotate(rotationDegrees, cx, cy);
        oval.set(cx - wheel, cy - wheel, cx + wheel, cy + wheel);
        linePaint.setStrokeWidth(Math.max(1f, wheel * 0.006f));
        textPaint.setTextSize(wheel * 0.085f);
        for (int i = 0; i < WHEEL_ORDER.length; i++) {
            int number = WHEEL_ORDER[i];
            String color = colorOf(number);
            pocketPaint.setColor(Color.parseColor(
                    "verde".equals(color) ? "#15803D" : "vermelho".equals(color) ? "#D93545" : "#1B2436"));
            float start = -90f + i * SEGMENT - SEGMENT / 2f;
            canvas.drawArc(oval, start, SEGMENT, true, pocketPaint);
            canvas.drawArc(oval, start, SEGMENT, true, linePaint);

            canvas.save();
            canvas.rotate(i * SEGMENT, cx, cy);
            canvas.drawText(String.valueOf(number), cx, cy - wheel * 0.80f, textPaint);
            canvas.restore();
        }
        canvas.restore();

        canvas.drawCircle(cx, cy, wheel * 0.55f, hubPaint);
        rimPaint.setStrokeWidth(rim * 0.6f);
        canvas.drawCircle(cx, cy, wheel * 0.55f, rimPaint);

        float top = cy - radius - pointerHeight * 0.35f;
        pointer.reset();
        pointer.moveTo(cx - pointerHeight * 0.5f, top);
        pointer.lineTo(cx + pointerHeight * 0.5f, top);
        pointer.lineTo(cx, top + pointerHeight);
        pointer.close();
        canvas.drawPath(pointer, pointerPaint);
    }
}
