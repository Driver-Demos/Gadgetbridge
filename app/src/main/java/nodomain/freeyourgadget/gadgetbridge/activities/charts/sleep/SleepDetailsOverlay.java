package nodomain.freeyourgadget.gadgetbridge.activities.charts.sleep;

import android.graphics.Canvas;

public interface SleepDetailsOverlay {

    void drawOverlayScale(Canvas canvas, int lineSpacing, int horizontalLineCount, int chartTopStart, int x);

    void drawOverlay(Canvas canvas, int left, int top, int height, int width);

    void drawOverlaySelector(Canvas canvas, int left, int top, int height, int width, float selectorPos);
}
