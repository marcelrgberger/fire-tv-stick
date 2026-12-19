package za.co.digitalfreedom.tvhome;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewOutlineProvider;

final class AppTile extends View {
    private static final int ART_HEIGHT = 180;
    private final Paint image = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint gloss = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Bitmap art;

    AppTile(Context context, Drawable icon, CharSequence label) {
        super(context);
        setFocusable(true);
        setContentDescription(label);
        float ratio = icon.getIntrinsicWidth() / (float) Math.max(1, icon.getIntrinsicHeight());
        int width = Math.max(1, Math.round(ART_HEIGHT * Math.min(2f, ratio > 0 ? ratio : 1)));
        art = Bitmap.createBitmap(width, ART_HEIGHT, Bitmap.Config.ARGB_8888);
        Canvas bitmapCanvas = new Canvas(art);
        icon.setBounds(0, 0, width, ART_HEIGHT);
        icon.draw(bitmapCanvas);
        if (width <= ART_HEIGHT) {
            // Fill transparent corners before extending the edges, keeping the whole wordmark.
            Paint backdrop = new Paint();
            backdrop.setShader(new LinearGradient(0, 0, 0, ART_HEIGHT,
                    art.getPixel(width / 2, 0), art.getPixel(width / 2, ART_HEIGHT - 1), Shader.TileMode.CLAMP));
            backdrop.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OVER));
            bitmapCanvas.drawPaint(backdrop);
        }
        bitmapCanvas.drawColor(0xff263c57, PorterDuff.Mode.DST_OVER);
        image.setShader(new BitmapShader(art, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
        edge.setStyle(Paint.Style.STROKE);
        edge.setStrokeWidth(1.5f);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, getWidth(), getHeight(), radius());
            }
        });
    }

    private float radius() { return getHeight() * .19f; }

    @Override protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        rect.set(0, 0, width, height);
        float fit = Math.min(width / (float) art.getWidth(), height / (float) art.getHeight());
        Matrix transform = new Matrix();
        transform.setScale(fit, fit);
        transform.postTranslate((width - fit * art.getWidth()) / 2, (height - fit * art.getHeight()) / 2);
        image.getShader().setLocalMatrix(transform);
        gloss.setShader(new LinearGradient(0, 0, width * .15f, height,
                new int[]{0x45ffffff, 0x00ffffff, 0x10000000}, null, Shader.TileMode.CLAMP));
    }

    @Override protected void onDraw(Canvas canvas) {
        float r = radius();
        canvas.drawRoundRect(rect, r, r, image);
        if (hasFocus()) canvas.drawRoundRect(rect, r, r, gloss);
        edge.setStrokeWidth(isActivated() ? getHeight() * .075f : 1.5f);
        edge.setColor(isActivated() ? 0xffffce66 : hasFocus() ? 0x88ffffff : 0x30ffffff);
        canvas.drawRoundRect(rect, r, r, edge);
    }
}
