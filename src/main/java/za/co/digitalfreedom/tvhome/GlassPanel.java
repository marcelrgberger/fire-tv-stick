package za.co.digitalfreedom.tvhome;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

final class GlassPanel extends Drawable {
    private Paint frost;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF area = new RectF();
    private final float radius;
    private final boolean selected;

    GlassPanel(float radius, boolean selected) {
        this.radius = radius;
        this.selected = selected;
        rim.setStyle(Paint.Style.STROKE);
        rim.setStrokeWidth(selected ? 4 : 1.5f);
    }

    GlassPanel(float radius, Bitmap backdrop) {
        this(radius, false);
        frost = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        frost.setShader(new BitmapShader(backdrop, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onBoundsChange(Rect bounds) {
        area.set(bounds);
        float inset = rim.getStrokeWidth() / 2;
        area.inset(inset, inset);
        if (area.isEmpty()) return;
        if (frost != null) {
            Matrix crop = new Matrix();
            crop.setScale(area.width() / 13, area.height() / 16);
            crop.postTranslate(-area.width() * 18 / 13, -area.height() / 16);
            frost.getShader().setLocalMatrix(crop);
        }
        int[] tint = selected ? new int[]{Color.WHITE, 0xfaffffff, 0xede8f0fc}
                : new int[]{0xab5b6274, 0xb01e2434, 0xb81a1e2c};
        fill.setShader(new LinearGradient(0, 0, area.width() * .28f, area.height(),
                tint, new float[]{0f, .42f, 1f}, Shader.TileMode.CLAMP));
        rim.setShader(new LinearGradient(0, 0, area.right, area.bottom,
                new int[]{0xdcffffff, 0x31ffffff, 0x12ffffff, 0x96edfbff}, null, Shader.TileMode.CLAMP));
    }

    @Override public void getOutline(android.graphics.Outline outline) {
        outline.setRoundRect(getBounds(), radius);
    }

    @Override public void draw(Canvas canvas) {
        if (frost != null) canvas.drawRoundRect(area, radius, radius, frost);
        canvas.drawRoundRect(area, radius, radius, fill);
        canvas.drawRoundRect(area, radius, radius, rim);
    }

    @Override public void setAlpha(int alpha) {
        fill.setAlpha(alpha);
        rim.setAlpha(alpha);
        invalidateSelf();
    }

    @Override public void setColorFilter(ColorFilter filter) {
        fill.setColorFilter(filter);
        rim.setColorFilter(filter);
        invalidateSelf();
    }

    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
