package za.co.digitalfreedom.tvhome;

import android.service.dreams.DreamService;
import android.widget.ImageView;

public final class ArtworkDreamService extends DreamService {
    @Override public void onAttachedToWindow() {
        super.onAttachedToWindow();
        setInteractive(false);
        setFullscreen(true);
        setScreenBright(false);
        ImageView picture = new ImageView(this);
        picture.setScaleType(ImageView.ScaleType.CENTER_CROP);
        picture.setImageResource(R.drawable.welcome);
        setContentView(picture);
    }
}
