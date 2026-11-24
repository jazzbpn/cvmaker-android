package com.mobotechnology.cvmaker.app_utils;

import android.app.Activity;
import android.app.Application;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Insets;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

/**
 * Keeps every screen clear of the status bar, navigation bar, display cutout and keyboard on
 * Android 15+ (API 35+), where apps targeting SDK 36 are always drawn edge-to-edge and the old
 * windowOptOutEdgeToEdgeEnforcement flag is ignored.
 *
 * <p>The app's layouts were built for the classic window (bars outside the content), so rather than
 * reworking 30+ layouts we restore that model once, for every app activity: the window's root view is
 * padded by the system-bar insets (and by the keyboard, replacing adjustResize, which no longer resizes
 * edge-to-edge windows), and the padded strips are painted in the theme's status-bar colour (top) and
 * black (navigation bar), as before. Below API 35 nothing changes.
 */
public final class SystemBars {

    private SystemBars() {
    }

    public static void install(Application app) {
        if (Build.VERSION.SDK_INT < 35) return;
        app.registerActivityLifecycleCallbacks(new Callbacks());
    }

    @RequiresApi(35)
    private static final class Callbacks implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityPostCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
            // only our own screens; ads, sign-in and billing activities handle their own windows
            if (activity.getClass().getName().startsWith("com.mobotechnology.")) apply(activity);
        }

        @Override public void onActivityCreated(@NonNull Activity a, @Nullable Bundle b) { }
        @Override public void onActivityStarted(@NonNull Activity a) { }
        @Override public void onActivityResumed(@NonNull Activity a) { }
        @Override public void onActivityPaused(@NonNull Activity a) { }
        @Override public void onActivityStopped(@NonNull Activity a) { }
        @Override public void onActivitySaveInstanceState(@NonNull Activity a, @NonNull Bundle b) { }
        @Override public void onActivityDestroyed(@NonNull Activity a) { }
    }

    @RequiresApi(35)
    static void apply(Activity activity) {
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup) || ((ViewGroup) decor).getChildCount() == 0) return;
        View root = ((ViewGroup) decor).getChildAt(0);

        BarsBackground background = new BarsBackground(decor.getBackground(), statusBarColor(activity), Color.BLACK);
        decor.setBackground(background);

        int adjust = activity.getWindow().getAttributes().softInputMode & WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST;
        boolean resizeForKeyboard = adjust != WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN
                && adjust != WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING;

        root.setOnApplyWindowInsetsListener((v, insets) -> {
            Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            int bottom = bars.bottom;
            if (resizeForKeyboard) bottom = Math.max(bottom, insets.getInsets(WindowInsets.Type.ime()).bottom);
            v.setPadding(bars.left, bars.top, bars.right, bottom);
            background.setBars(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsets.CONSUMED;
        });
        root.requestApplyInsets();
    }

    /** The theme's android:statusBarColor, or colorPrimaryDark when the theme makes it transparent. */
    private static int statusBarColor(Activity activity) {
        TypedArray a = activity.obtainStyledAttributes(new int[]{
                android.R.attr.statusBarColor, androidx.appcompat.R.attr.colorPrimaryDark});
        try {
            int status = a.getColor(0, Color.TRANSPARENT);
            return Color.alpha(status) != 0 ? status : a.getColor(1, Color.BLACK);
        } finally {
            a.recycle();
        }
    }

    /** The window background, with the system-bar strips painted over it. */
    private static final class BarsBackground extends Drawable {
        private final Drawable base;
        private final Paint statusPaint = new Paint();
        private final Paint navPaint = new Paint();
        private int left, top, right, bottom;

        BarsBackground(@Nullable Drawable base, int statusColor, int navColor) {
            this.base = base;
            statusPaint.setColor(statusColor);
            navPaint.setColor(navColor);
        }

        void setBars(int left, int top, int right, int bottom) {
            this.left = left;
            this.top = top;
            this.right = right;
            this.bottom = bottom;
            invalidateSelf();
        }

        @Override
        protected void onBoundsChange(@NonNull android.graphics.Rect bounds) {
            if (base != null) base.setBounds(bounds);
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            android.graphics.Rect b = getBounds();
            if (base != null) base.draw(canvas);
            if (top > 0) canvas.drawRect(b.left, b.top, b.right, b.top + top, statusPaint);
            if (bottom > 0) canvas.drawRect(b.left, b.bottom - bottom, b.right, b.bottom, navPaint);
            if (left > 0) canvas.drawRect(b.left, b.top, b.left + left, b.bottom, navPaint);
            if (right > 0) canvas.drawRect(b.right - right, b.top, b.right, b.bottom, navPaint);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.OPAQUE;
        }
    }
}
