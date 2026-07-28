package com.mobotechnology.cvmaker.templates.model_utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.io.ByteArrayOutputStream;

public class CaptureSignaturePadView extends View {

    private Bitmap _Bitmap;
    private Canvas _Canvas;
    private Path _Path;
    private Paint _BitmapPaint;
    private Paint _paint;
    private float _mX;
    private float _mY;
    private float TouchTolerance = 4;
    private float LineThickness = 4;
    private boolean mHasSigned = false;

    public CaptureSignaturePadView(Context context, AttributeSet attr) {
        super(context, attr);
        _Path = new Path();
        _BitmapPaint = new Paint(Paint.DITHER_FLAG);
        _paint = new Paint();
        _paint.setAntiAlias(true);
        _paint.setDither(true);
        _paint.setColor(Color.argb(255, 0, 0, 0));
        _paint.setStyle(Paint.Style.STROKE);
        _paint.setStrokeJoin(Paint.Join.ROUND);
        _paint.setStrokeCap(Paint.Cap.ROUND);
        _paint.setStrokeWidth(LineThickness);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (_Bitmap != null && !_Bitmap.isRecycled()) {
            _Bitmap.recycle();
            _Bitmap = null;
        }
        int bitmapHeight = h > 0 ? h : (getParent() instanceof View ? ((View) getParent()).getHeight() : 0);
        if (w > 0 && bitmapHeight > 0) {
            _Bitmap = Bitmap.createBitmap(w, bitmapHeight, Bitmap.Config.ARGB_8888);
            _Canvas = new Canvas(_Bitmap);
            _Canvas.drawColor(Color.WHITE);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Color.WHITE);
        if (_Bitmap != null && !_Bitmap.isRecycled()) {
            canvas.drawBitmap(_Bitmap, 0, 0, _BitmapPaint);
        }
        canvas.drawPath(_Path, _paint);
    }

    private void TouchStart(float x, float y) {
        _Path.reset();
        _Path.moveTo(x, y);
        _mX = x;
        _mY = y;
    }

    private void TouchMove(float x, float y) {
        float dx = Math.abs(x - _mX);
        float dy = Math.abs(y - _mY);

        if (dx >= TouchTolerance || dy >= TouchTolerance) {
            _Path.quadTo(_mX, _mY, (x + _mX) / 2, (y + _mY) / 2);
            _mX = x;
            _mY = y;
            mHasSigned = true;
        }
    }

    private void TouchUp() {
        if (!_Path.isEmpty()) {
            _Path.lineTo(_mX, _mY);
            if (_Canvas != null) {
                _Canvas.drawPath(_Path, _paint);
            }
            mHasSigned = true;
        } else {
            if (_Canvas != null) {
                _Canvas.drawPoint(_mX, _mY, _paint);
            }
            mHasSigned = true;
        }

        _Path.reset();
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        super.onTouchEvent(e);
        float x = e.getX();
        float y = e.getY();

        switch (e.getAction()) {
            case MotionEvent.ACTION_DOWN:
                TouchStart(x, y);
                invalidate();
                break;
            case MotionEvent.ACTION_MOVE:
                TouchMove(x, y);
                invalidate();
                break;
            case MotionEvent.ACTION_UP:
                TouchUp();
                invalidate();
                break;
        }

        return true;
    }

    public void clearCanvas() {
        if (_Canvas != null) {
            _Canvas.drawColor(Color.WHITE);
        }
        mHasSigned = false;
        invalidate();
    }

    public boolean isSigned() {
        return mHasSigned;
    }

    public byte[] getBytes() {
        if (!mHasSigned) {
            return null;
        }
        Bitmap b = getBitmap();
        if (b == null) {
            return null;
        }
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        b.compress(Bitmap.CompressFormat.PNG, 100, baos);
        byte[] bytes = baos.toByteArray();
        try {
            baos.close();
        } catch (Exception ignored) {}
        if (!b.isRecycled()) {
            b.recycle();
        }
        return bytes;
    }

    public Bitmap getBitmap() {
        if (_Bitmap != null && !_Bitmap.isRecycled()) {
            return _Bitmap.copy(Bitmap.Config.ARGB_8888, false);
        }
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return null;
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        draw(c);
        return b;
    }

    public void recycleBitmap() {
        if (_Bitmap != null && !_Bitmap.isRecycled()) {
            _Bitmap.recycle();
            _Bitmap = null;
        }
        _Canvas = null;
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        recycleBitmap();
    }
}