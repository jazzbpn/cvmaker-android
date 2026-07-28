package outlander.showcaseview;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.AttributeSet;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by aashish totla.
 */
public class ShowcaseViewBuilder extends FrameLayout implements View.OnTouchListener {

    private Activity mActivity;
    private View mTargetView;
    private final List<View> mCustomViews = new ArrayList<>();
    private final List<Float> mCustomViewLeftMargins = new ArrayList<>();
    private final List<Float> mCustomViewTopMargins = new ArrayList<>();
    private final List<Float> mCustomViewRightMargins = new ArrayList<>();
    private final List<Float> mCustomViewBottomMargins = new ArrayList<>();
    private final List<Integer> mCustomViewGravity = new ArrayList<>();
    private float mCenterX, mCenterY, mRadius;
    private Drawable mMarkerDrawable;
    private int mMarkerDrawableGravity;
    private int ringColor, backgroundOverlayColor;
    private int mCustomViewMargin, mShape = SHAPE_CIRCLE, mBgOverlayShape = FULL_SCREEN;
    private int mRoundRectCorner;
    private final HashMap<Integer, OnClickListener> idsClickListenerMap = new HashMap<>();
    private boolean mHideOnTouchOutside;
    private float mRingWidth = 10, mShowcaseMargin = 12, mRoundRectOffset = 170;
    private float mMarkerDrawableLeftMargin = 0, mMarkerDrawableRightMargin = 0,
            mMarkerDrawableTopMargin = 0, mMarkerDrawableBottomMargin = 0;
    
    private Bitmap mOverlayBitmap;
    private Canvas tempCanvas;
    private Paint backgroundPaint, transparentPaint, ringPaint;
    private static final String TAG = "SHOWCASE_VIEW";
    
    // Showcase Shapes constants
    public static final int SHAPE_CIRCLE = 0;   // Default Shape
    public static final int SHAPE_SKEW = 1;
    
    // Bg Overlay Shapes constants
    public static final int FULL_SCREEN = 2;   // Default Shape
    public static final int ROUND_RECT = 3;
    
    // Round rect corner direction constants
    public static final int BOTTOM_LEFT = 4;
    public static final int BOTTOM_RIGHT = 5;
    public static final int TOP_LEFT = 6;
    public static final int TOP_RIGHT = 7;

    public ShowcaseViewBuilder(Context context) {
        super(context);
        initInternal();
    }

    public ShowcaseViewBuilder(Context context, AttributeSet attrs) {
        super(context, attrs);
        initInternal();
    }

    public ShowcaseViewBuilder(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initInternal();
    }

    private void initInternal() {
        setWillNotDraw(false);
        setClickable(true);
        transparentPaint = new Paint();
        ringPaint = new Paint();
        backgroundPaint = new Paint();
    }

    public static ShowcaseViewBuilder init(Activity activity) {
        ShowcaseViewBuilder showcaseViewBuilder = new ShowcaseViewBuilder(activity);
        showcaseViewBuilder.mActivity = activity;
        return showcaseViewBuilder;
    }

    public ShowcaseViewBuilder setTargetView(View view) {
        mTargetView = view;
        return this;
    }

    private void calculateRadiusAndCenter() {
        if (mTargetView == null) return;
        int width = mTargetView.getMeasuredWidth();
        int height = mTargetView.getMeasuredHeight();

        int[] targetLocation = new int[2];
        mTargetView.getLocationInWindow(targetLocation);

        int[] showcaseLocation = new int[2];
        getLocationInWindow(showcaseLocation);

        mCenterX = (targetLocation[0] - showcaseLocation[0]) + (width / 2f);
        mCenterY = (targetLocation[1] - showcaseLocation[1]) + (height / 2f);

        if (width > height) {
            mRadius = 7f * width / 12f;
        } else {
            mRadius = 7f * height / 12f;
        }
    }

    public ShowcaseViewBuilder setHideOnTouchOutside(boolean value) {
        this.mHideOnTouchOutside = value;
        return this;
    }

    public ShowcaseViewBuilder setMarkerDrawable(Drawable drawable, int gravity) {
        this.mMarkerDrawable = drawable;
        this.mMarkerDrawableGravity = gravity;
        return this;
    }

    public ShowcaseViewBuilder setDrawableLeftMargin(float margin) {
        this.mMarkerDrawableLeftMargin = margin;
        return this;
    }

    public ShowcaseViewBuilder setRoundRectOffset(float roundRectOffset) {
        this.mRoundRectOffset = roundRectOffset;
        return this;
    }

    public ShowcaseViewBuilder setDrawableRightMargin(float margin) {
        this.mMarkerDrawableRightMargin = margin;
        return this;
    }

    public ShowcaseViewBuilder setDrawableTopMargin(float margin) {
        this.mMarkerDrawableTopMargin = margin;
        return this;
    }

    public ShowcaseViewBuilder setDrawableBottomMargin(float margin) {
        this.mMarkerDrawableBottomMargin = margin;
        return this;
    }

    public ShowcaseViewBuilder setShowcaseShape(int shape) {
        this.mShape = shape;
        return this;
    }

    public ShowcaseViewBuilder setBgOverlayShape(int bgOverlayShape) {
        this.mBgOverlayShape = bgOverlayShape;
        return this;
    }

    public ShowcaseViewBuilder setRoundRectCornerDirection(int roundRectCornerDirection) {
        this.mRoundRectCorner = roundRectCornerDirection;
        return this;
    }

    public ShowcaseViewBuilder addCustomView(int layoutId, int gravity) {
        return addCustomView(layoutId, gravity, 0f, 0f, 0f, 0f);
    }

    public ShowcaseViewBuilder addCustomView(View view, int gravity) {
        return addCustomView(view, gravity, 0f, 0f, 0f, 0f);
    }

    public ShowcaseViewBuilder addCustomView(int layoutId, int gravity, float leftMargin, float topMargin, float rightMargin, float bottomMargin) {
        View view = LayoutInflater.from(getContext()).inflate(layoutId, this, false);
        return addCustomView(view, gravity, leftMargin, topMargin, rightMargin, bottomMargin);
    }

    public ShowcaseViewBuilder addCustomView(View view, int gravity, float leftMargin, float topMargin, float rightMargin, float bottomMargin) {
        if (view == null) return this;
        if (view.getParent() != null) {
            ((ViewGroup) view.getParent()).removeView(view);
        }
        addView(view, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        mCustomViews.add(view);
        mCustomViewGravity.add(gravity);
        mCustomViewLeftMargins.add(leftMargin);
        mCustomViewTopMargins.add(topMargin);
        mCustomViewRightMargins.add(rightMargin);
        mCustomViewBottomMargins.add(bottomMargin);

        bindPendingClickListeners(view);
        return this;
    }

    public ShowcaseViewBuilder addCustomView(View view) {
        return addCustomView(view, Gravity.CENTER, 0f, 0f, 0f, 0f);
    }

    public ShowcaseViewBuilder addCustomView(int layoutId) {
        return addCustomView(layoutId, Gravity.CENTER, 0f, 0f, 0f, 0f);
    }

    private void bindPendingClickListeners(View parentView) {
        for (Map.Entry<Integer, OnClickListener> entry : idsClickListenerMap.entrySet()) {
            View clickTarget = parentView.findViewById(entry.getKey());
            if (clickTarget != null) {
                clickTarget.setOnClickListener(entry.getValue());
            }
        }
    }

    public ShowcaseViewBuilder setCustomViewMargin(int margin) {
        this.mCustomViewMargin = margin;
        return this;
    }

    public ShowcaseViewBuilder setRingColor(int color) {
        this.ringColor = color;
        return this;
    }

    public ShowcaseViewBuilder setRingWidth(float ringWidth) {
        this.mRingWidth = ringWidth;
        return this;
    }

    public ShowcaseViewBuilder setShowcaseMargin(float showcaseMargin) {
        this.mShowcaseMargin = showcaseMargin;
        return this;
    }

    public ShowcaseViewBuilder setBackgroundOverlayColor(int color) {
        this.backgroundOverlayColor = color;
        return this;
    }

    public void show() {
        if (mActivity == null || mActivity.isFinishing() || mActivity.isDestroyed()) {
            return;
        }

        if (mTargetView != null) {
            if (mTargetView.getWidth() == 0 || mTargetView.getHeight() == 0) {
                mTargetView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
                            mTargetView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                        } else {
                            mTargetView.getViewTreeObserver().removeGlobalOnLayoutListener(this);
                        }
                        if (mActivity != null && !mActivity.isFinishing() && !mActivity.isDestroyed()) {
                            addShowcaseView();
                            invalidate();
                        }
                    }
                });
            } else {
                addShowcaseView();
                invalidate();
            }
        } else {
            addShowcaseView();
            invalidate();
        }
        setOnTouchListener(this);
    }

    private void addShowcaseView() {
        if (mActivity == null || mActivity.isFinishing() || mActivity.isDestroyed()) {
            return;
        }
        if (getParent() == null) {
            ViewGroup decorView = (ViewGroup) mActivity.getWindow().getDecorView();
            decorView.addView(this, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
        }
    }

    public void hide() {
        mCustomViews.clear();
        mCustomViewGravity.clear();
        mCustomViewLeftMargins.clear();
        mCustomViewRightMargins.clear();
        mCustomViewTopMargins.clear();
        mCustomViewBottomMargins.clear();
        idsClickListenerMap.clear();
        mHideOnTouchOutside = false;

        if (mOverlayBitmap != null && !mOverlayBitmap.isRecycled()) {
            mOverlayBitmap.recycle();
            mOverlayBitmap = null;
        }

        if (getParent() != null) {
            ((ViewGroup) getParent()).removeView(this);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (mOverlayBitmap != null && !mOverlayBitmap.isRecycled()) {
            mOverlayBitmap.recycle();
            mOverlayBitmap = null;
        }
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (mTargetView != null) {
            calculateRadiusAndCenter();
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                int index = mCustomViews.indexOf(child);
                if (index < 0) continue;

                int childWidth = child.getMeasuredWidth();
                int childHeight = child.getMeasuredHeight();
                float marginTop = mCustomViewTopMargins.get(index);
                float marginLeft = mCustomViewLeftMargins.get(index);
                float marginRight = mCustomViewRightMargins.get(index);
                float marginBottom = mCustomViewBottomMargins.get(index);
                int gravity = mCustomViewGravity.get(index);

                int cl, ct, cr, cb;
                switch (gravity) {
                    case Gravity.START:
                    case Gravity.LEFT:
                        cr = (int) (mCenterX - mRadius - marginRight);
                        cl = cr - childWidth;
                        ct = (int) (mCenterY - childHeight / 2f + marginTop);
                        cb = ct + childHeight;
                        break;

                    case Gravity.TOP:
                        cl = (int) ((getWidth() - childWidth) / 2f + marginLeft);
                        cr = cl + childWidth;
                        cb = (int) (mCenterY - mRadius - marginBottom);
                        ct = cb - childHeight;
                        break;

                    case Gravity.END:
                    case Gravity.RIGHT:
                        cl = (int) (mCenterX + mRadius + marginLeft);
                        cr = cl + childWidth;
                        ct = (int) (mCenterY - childHeight / 2f + marginTop);
                        cb = ct + childHeight;
                        break;

                    case Gravity.BOTTOM:
                    default:
                        cl = (int) ((getWidth() - childWidth) / 2f + marginLeft);
                        cr = cl + childWidth;
                        ct = (int) (mCenterY + mRadius + marginTop);
                        cb = ct + childHeight;
                        break;
                }

                // Clamp child bounds within screen overlay boundaries to avoid high-DPI truncation
                if (cl < 0) { cl = 0; cr = cl + childWidth; }
                if (cr > getWidth()) { cr = getWidth(); cl = Math.max(0, cr - childWidth); }
                if (ct < 0) { ct = 0; cb = ct + childHeight; }
                if (cb > getHeight()) { cb = getHeight(); ct = Math.max(0, cb - childHeight); }

                child.layout(cl, ct, cr, cb);
            }
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (mTargetView != null) {
            setShowcase(canvas);
            drawMarkerDrawable(canvas);
        }
        super.onDraw(canvas);
    }

    private void drawMarkerDrawable(Canvas canvas) {
        if (mMarkerDrawable != null) {
            switch (mMarkerDrawableGravity) {
                case Gravity.LEFT:
                case Gravity.START:
                    mMarkerDrawable.setBounds((int) (mCenterX + mMarkerDrawableLeftMargin - mRadius - mMarkerDrawable.getMinimumWidth() - mRingWidth - 10),
                            (int) (mCenterY + mMarkerDrawableTopMargin - mMarkerDrawable.getMinimumHeight()),
                            (int) (mCenterX + mMarkerDrawableLeftMargin - mRadius - mRingWidth - 10), (int) (mCenterY + mMarkerDrawableTopMargin));
                    break;

                case Gravity.TOP:
                    mMarkerDrawable.setBounds((int) (mCenterX + mMarkerDrawableLeftMargin - mMarkerDrawable.getMinimumWidth()),
                            (int) (mCenterY + mMarkerDrawableTopMargin - mRadius - mMarkerDrawable.getMinimumHeight() - mRingWidth - 10),
                            (int) (mCenterX + mMarkerDrawableLeftMargin), (int) (mCenterY + mMarkerDrawableTopMargin - mRadius - mRingWidth - 10));
                    break;

                case Gravity.RIGHT:
                case Gravity.END:
                    mMarkerDrawable.setBounds((int) (mCenterX + mMarkerDrawableLeftMargin + mRadius + mRingWidth + 10),
                            (int) (mCenterY + mMarkerDrawableTopMargin - mMarkerDrawable.getMinimumHeight()),
                            (int) (mCenterX + mMarkerDrawableLeftMargin + mRadius + mMarkerDrawable.getMinimumWidth() + mRingWidth + 10),
                            (int) (mCenterY + mMarkerDrawableTopMargin));
                    break;

                case Gravity.BOTTOM:
                    mMarkerDrawable.setBounds((int) (mCenterX + mMarkerDrawableLeftMargin - mMarkerDrawable.getMinimumWidth()),
                            (int) (mCenterY + mMarkerDrawableTopMargin + mRadius + mRingWidth + 10), (int) (mCenterX + mMarkerDrawableLeftMargin),
                            (int) (mCenterY + mMarkerDrawableTopMargin + mRadius + mMarkerDrawable.getMinimumHeight() + mRingWidth + 10));
                    break;
            }

            mMarkerDrawable.draw(canvas);
        } else {
            Log.d(TAG, "No marker drawable defined");
        }
    }

    private void setShowcase(Canvas canvas) {
        calculateRadiusAndCenter();
        int width = canvas.getWidth();
        int height = canvas.getHeight();
        if (width <= 0 || height <= 0) return;

        if (mOverlayBitmap == null || mOverlayBitmap.getWidth() != width || mOverlayBitmap.getHeight() != height) {
            if (mOverlayBitmap != null && !mOverlayBitmap.isRecycled()) {
                mOverlayBitmap.recycle();
            }
            mOverlayBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            tempCanvas = new Canvas(mOverlayBitmap);
        } else {
            mOverlayBitmap.eraseColor(android.graphics.Color.TRANSPARENT);
        }

        backgroundPaint.setColor(backgroundOverlayColor);
        backgroundPaint.setAntiAlias(true);

        transparentPaint.setColor(ContextCompat.getColor(getContext(), android.R.color.transparent));
        transparentPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
        transparentPaint.setAntiAlias(true);

        ringPaint.setColor(ringColor);
        ringPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
        ringPaint.setAntiAlias(true);

        if (mBgOverlayShape == ROUND_RECT) {
            RectF oval = new RectF();
            switch (mRoundRectCorner) {
                case BOTTOM_LEFT:
                    oval.set(-mRoundRectOffset, -tempCanvas.getHeight(), 2 * tempCanvas.getWidth() + mRoundRectOffset, tempCanvas.getHeight());
                    tempCanvas.drawArc(oval, 90F, 90F, true, backgroundPaint);
                    break;

                case BOTTOM_RIGHT:
                    oval.set(-tempCanvas.getWidth() - mRoundRectOffset, -tempCanvas.getHeight(), tempCanvas.getWidth() + mRoundRectOffset, tempCanvas.getHeight());
                    tempCanvas.drawArc(oval, 360F, 90F, true, backgroundPaint);
                    break;

                case TOP_LEFT:
                    oval.set(-mRoundRectOffset, 0, 2 * tempCanvas.getWidth() + mRoundRectOffset, 2 * tempCanvas.getHeight());
                    tempCanvas.drawArc(oval, 180F, 90F, true, backgroundPaint);
                    break;

                case TOP_RIGHT:
                    oval.set(-tempCanvas.getWidth() - mRoundRectOffset, 0, tempCanvas.getWidth() + mRoundRectOffset, 2 * tempCanvas.getHeight());
                    tempCanvas.drawArc(oval, 270F, 90F, true, backgroundPaint);
                    break;

                default:
                    oval.set(-mRoundRectOffset, -tempCanvas.getHeight(), 2 * tempCanvas.getWidth() + mRoundRectOffset, tempCanvas.getHeight());
                    tempCanvas.drawArc(oval, 90F, 90F, true, backgroundPaint);
                    break;
            }
        } else {
            tempCanvas.drawRect(0, 0, tempCanvas.getWidth(), tempCanvas.getHeight(), backgroundPaint);
        }

        if (mTargetView != null) {
            if (mShape == SHAPE_SKEW) {
                Rect r = new Rect();
                Rect ring = new Rect();
                mTargetView.getGlobalVisibleRect(r);
                mTargetView.getGlobalVisibleRect(ring);
                // Showcase rect
                r.top -= mShowcaseMargin;
                r.left -= mShowcaseMargin;
                r.right += mShowcaseMargin;
                r.bottom += mShowcaseMargin;
                // Showcase ring rect
                ring.top -= mShowcaseMargin + mRingWidth;
                ring.left -= mShowcaseMargin + mRingWidth;
                ring.right += mShowcaseMargin + mRingWidth;
                ring.bottom += mShowcaseMargin + mRingWidth;
                tempCanvas.drawRect(ring, ringPaint);
                tempCanvas.drawRect(r, transparentPaint);
            } else {
                tempCanvas.drawCircle(mCenterX, mCenterY, mRadius + mRingWidth, ringPaint);
                tempCanvas.drawCircle(mCenterX, mCenterY, mRadius, transparentPaint);
            }
        }

        canvas.drawBitmap(mOverlayBitmap, 0, 0, null);
    }

    public void setClickListenerOnView(int id, final View.OnClickListener clickListener) {
        if (clickListener == null) return;
        idsClickListenerMap.put(id, clickListener);
        for (View customView : mCustomViews) {
            View targetView = customView.findViewById(id);
            if (targetView != null) {
                targetView.setOnClickListener(clickListener);
            }
        }
    }

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_UP) {
            if (mHideOnTouchOutside) {
                hide();
                return true;
            }
        }
        return false;
    }
}


