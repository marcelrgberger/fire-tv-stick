package za.co.digitalfreedom.tvhome;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.util.LruCache;
import android.widget.ImageView;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.HttpsURLConnection;

final class CoverLoader {
    private static final int MAX_BYTES = 1024 * 1024;
    private static final int WORKERS = 3;
    private final ThreadPoolExecutor workers = new ThreadPoolExecutor(WORKERS, WORKERS,
            0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>());
    private final LruCache<String, Bitmap> images = new LruCache<String, Bitmap>(10 * MAX_BYTES) {
        @Override protected int sizeOf(String key, Bitmap image) { return image.getAllocationByteCount(); }
    };

    void clearQueue() { workers.getQueue().clear(); }

    void close() {
        workers.shutdownNow();
        images.evictAll();
    }

    void load(String url, ImageView target) {
        if (target != null) {
            target.setTag(url);
            target.setImageDrawable(null);
            target.setBackgroundColor(0xff263347);
        }
        if (url.isEmpty()) return;
        Bitmap cached = images.get(url);
        if (cached != null) {
            if (target != null) display(target, cached);
            return;
        }
        workers.execute(() -> {
            try {
                Bitmap bitmap = download(url);
                if (bitmap == null || workers.isShutdown()) return;
                images.put(url, bitmap);
                if (target != null) target.post(() -> {
                    if (url.equals(target.getTag())) display(target, bitmap);
                });
            } catch (IOException | RuntimeException unavailable) {
                // A missing image must never prevent launching the title.
            }
        });
    }

    private static void display(ImageView target, Bitmap image) {
        boolean portrait = image.getWidth() < image.getHeight();
        if (portrait) {
            BitmapDrawable glow = new BitmapDrawable(target.getResources(), Bitmap.createScaledBitmap(image, 5, 6, true));
            glow.setFilterBitmap(true);
            glow.setColorFilter(0x63081525, android.graphics.PorterDuff.Mode.SRC_ATOP);
            target.setBackground(glow);
        }
        target.setScaleType(portrait ? ImageView.ScaleType.FIT_CENTER : ImageView.ScaleType.CENTER_CROP);
        target.setImageBitmap(image);
    }

    private static Bitmap download(String url) throws IOException {
        HttpsURLConnection connection = (HttpsURLConnection) new URL(url).openConnection();
        connection.setInstanceFollowRedirects(false);
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        try {
            if (connection.getResponseCode() != 200 || connection.getContentLength() > MAX_BYTES) return null;
            byte[] data = new byte[MAX_BYTES];
            int length = 0;
            try (InputStream input = connection.getInputStream()) {
                while (length < MAX_BYTES) {
                    if (Thread.currentThread().isInterrupted()) return null;
                    int read = input.read(data, length, MAX_BYTES - length);
                    if (read < 0) break;
                    length += read;
                }
                if (length == MAX_BYTES && input.read() != -1) return null;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(data, 0, length, options);
            if (options.outWidth < 1 || options.outHeight < 1 || options.outWidth > 4096 || options.outHeight > 4096) return null;
            options.inJustDecodeBounds = false;
            options.inSampleSize = 1;
            while (options.outWidth / options.inSampleSize > 800 || options.outHeight / options.inSampleSize > 540) {
                options.inSampleSize *= 2;
            }
            return BitmapFactory.decodeByteArray(data, 0, length, options);
        } finally {
            connection.disconnect();
        }
    }
}
