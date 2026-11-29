package org.telegram.ui.Components;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Shader;
import android.view.View;
import android.view.animation.LinearInterpolator;

/**
 * Breathing pulse plus a soft moving highlight, reused from
 * {@link InputTaskStatusView}'s shimmer line, but drawn over a chat bubble's
 * text instead of a composer bar.
 */
public final class LiveStatusShimmer {

    private final View view;
    private final Matrix shaderMatrix = new Matrix();
    private final Paint highlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private LinearGradient shader;
    private ValueAnimator shimmerAnimator;
    private ValueAnimator pulseAnimator;
    private float shimmerTx;
    private float pulse;
    private boolean running;

    public LiveStatusShimmer(View view) {
        this.view = view;
        highlightPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP));
    }

    public void start() {
        if (running) {
            return;
        }
        running = true;
        if (shimmerAnimator != null) {
            shimmerAnimator.cancel();
        }
        shimmerAnimator = ValueAnimator.ofFloat(0f, 1f);
        shimmerAnimator.setDuration(1800);
        shimmerAnimator.setRepeatCount(ValueAnimator.INFINITE);
        shimmerAnimator.setInterpolator(new LinearInterpolator());
        shimmerAnimator.addUpdateListener(a -> {
            shimmerTx = (float) a.getAnimatedValue();
            view.invalidate();
        });
        shimmerAnimator.start();

        if (pulseAnimator != null) {
            pulseAnimator.cancel();
        }
        pulseAnimator = ValueAnimator.ofFloat(0f, 1f);
        pulseAnimator.setDuration(1600);
        pulseAnimator.setRepeatCount(ValueAnimator.INFINITE);
        pulseAnimator.setRepeatMode(ValueAnimator.REVERSE);
        pulseAnimator.setInterpolator(CubicBezierInterpolator.DEFAULT);
        pulseAnimator.addUpdateListener(a -> {
            pulse = (float) a.getAnimatedValue();
            view.invalidate();
        });
        pulseAnimator.start();
    }

    public void stop() {
        running = false;
        if (shimmerAnimator != null) {
            shimmerAnimator.cancel();
            shimmerAnimator = null;
        }
        if (pulseAnimator != null) {
            pulseAnimator.cancel();
            pulseAnimator = null;
        }
        pulse = 0f;
        shimmerTx = 0f;
    }

    public boolean isRunning() {
        return running;
    }

    public float textAlpha() {
        return 0.72f + 0.28f * pulse;
    }

    public void drawHighlight(Canvas canvas, float left, float top, float width, float height) {
        if (!running || width <= 0 || height <= 0) {
            return;
        }
        float band = Math.max(dp(80), width * 0.45f);
        if (shader == null) {
            int highlight = 0x66FFFFFF;
            int clear = 0x00FFFFFF;
            shader = new LinearGradient(0, 0, band, 0, new int[]{clear, highlight, clear}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP);
            highlightPaint.setShader(shader);
        }
        float travel = width + band;
        shaderMatrix.reset();
        shaderMatrix.setTranslate(left + shimmerTx * travel - band, top);
        shader.setLocalMatrix(shaderMatrix);
        canvas.drawRect(left, top, left + width, top + height, highlightPaint);
    }
}
