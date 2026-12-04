package dev.nekora.about;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;

/** Draws the text logo "Nekora OS", centered and scaled to fit its bounds. */
public class NekoraLogoDrawable extends Drawable {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String text;

    public NekoraLogoDrawable(String text, boolean night) {
        this.text = text;
        paint.setColor(night ? 0xFFFFFFFF : 0xFF111111);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        if (b.width() <= 0 || b.height() <= 0) return;
        paint.setTextSize(100f);
        float w = paint.measureText(text);
        Paint.FontMetrics fm = paint.getFontMetrics();
        float h = fm.descent - fm.ascent;
        float scale = Math.min(b.width() * 0.9f / w, b.height() * 0.9f / h);
        paint.setTextSize(100f * scale);
        w = paint.measureText(text);
        fm = paint.getFontMetrics();
        float x = b.left + (b.width() - w) / 2f;
        float y = b.top + (b.height() - (fm.descent - fm.ascent)) / 2f - fm.ascent;
        canvas.drawText(text, x, y, paint);
    }

    @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
    @Override public void setColorFilter(ColorFilter cf) { paint.setColorFilter(cf); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    @Override public int getIntrinsicWidth() { return 720; }
    @Override public int getIntrinsicHeight() { return 220; }
}
