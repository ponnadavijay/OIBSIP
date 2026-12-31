package com.oibsip.unitconverter.features.converter.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import com.oibsip.unitconverter.R;

/** Draws the markings of a tape measure across its full width. Decoration only. */
public class TapeMeasureView extends View {
    private static final int TICKS_PER_NUMBER = 10;

    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hook = new Paint();
    private final float dp = getResources().getDisplayMetrics().density;

    public TapeMeasureView(Context context, AttributeSet attributes) {
        super(context, attributes);
        ink.setColor(context.getColor(R.color.ink));
        ink.setStrokeWidth(1.5f * dp);
        ink.setTextSize(17 * dp);
        ink.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL));
        hook.setColor(context.getColor(R.color.hook));
        setBackgroundColor(context.getColor(R.color.tape));
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float bottom = getHeight();
        float step = 8 * dp;
        canvas.drawRect(0, 0, 6 * dp, bottom, hook);
        for (int i = 1; i * step < getWidth(); i++) {
            float x = 6 * dp + i * step;
            boolean whole = i % TICKS_PER_NUMBER == 0;
            float length = whole ? 26 * dp : i % (TICKS_PER_NUMBER / 2) == 0 ? 18 * dp : 10 * dp;
            canvas.drawLine(x, bottom, x, bottom - length, ink);
            if (whole) canvas.drawText(String.valueOf(i / TICKS_PER_NUMBER), x + 5 * dp, bottom - 14 * dp, ink);
        }
    }
}
