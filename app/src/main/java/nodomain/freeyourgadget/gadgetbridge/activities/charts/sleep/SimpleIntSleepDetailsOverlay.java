package nodomain.freeyourgadget.gadgetbridge.activities.charts.sleep;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;

import java.util.List;
import java.util.Locale;

public class SimpleIntSleepDetailsOverlay implements SleepDetailsOverlay {

        private final List<Integer> data;

        private final int yMin;
        private final int yMax;

        private final Path linePath = new Path();
        private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint hudPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint hudBackgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Rect labelRect = new Rect();

        private final Paint scalePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        public SimpleIntSleepDetailsOverlay(int yMin, int yMax, List<Integer> data) {
            linePaint.setStyle(Paint.Style.STROKE);
            linePaint.setStrokeWidth(4);
            linePaint.setColor(Color.parseColor("#ffab40"));

            dotPaint.setStyle(Paint.Style.FILL);
            dotPaint.setColor(Color.parseColor("#ffab40"));

            hudPaint.setStyle(Paint.Style.STROKE);
            hudPaint.setStrokeWidth(2);
            hudPaint.setColor(Color.parseColor("#ffab40"));

            hudBackgroundPaint.setStyle(Paint.Style.FILL);
            hudBackgroundPaint.setColor(Color.BLACK);

            labelPaint.setColor(Color.GRAY);
            labelPaint.setTextAlign(Paint.Align.CENTER);
            labelPaint.setTextSize(25);

            scalePaint.setColor(Color.GRAY);
            scalePaint.setTextAlign(Paint.Align.RIGHT);
            scalePaint.setTextSize(25);

            this.data = data;
            this.yMax = yMax;
            this.yMin = yMin;
        }

        private float getAdjustedValue(float val) {
            if(val < yMin) {
                return 0;
            }
            if(val > yMax) {
                return yMax - yMin;
            }
            return val - yMin;
        }

        @Override
        public void drawOverlayScale(Canvas canvas, int lineSpacing, int horizontalLineCount, int chartTopStart, int x) {

            int yDelta = (yMax - yMin) / horizontalLineCount;
            int yStart = yMax;
            for (int i = 0; i <= horizontalLineCount; i++) {
                final float y = (i * lineSpacing);
                final String currentValue = String.format(Locale.ROOT, "%d", yStart);
                canvas.drawText(currentValue, x, chartTopStart + y, scalePaint);
                yStart -= yDelta;
            }
        }

        @Override
        public void drawOverlay(Canvas canvas, int left, int top, int height, int width) {
            if (data == null || data.isEmpty())
                return;

            float unitHeight = ((float) height / (yMax - yMin));
            float unitWidth = ((float) width / data.size());
            linePath.reset();
            boolean first = true;
            float prevX = 0;
            float prevY = 0;
            for (int i = 0; i < data.size(); i++) {
                if (data.get(i) < 0) {
                    continue;
                }
                float curX = left + i * unitWidth;
                float curY = top + (height - (getAdjustedValue(data.get(i)) * unitHeight));
                if (first) {
                    linePath.moveTo(curX, curY);
                    first = false;
                } else {
                    float conX1, conY1, conX2, conY2;
                    conX1 = (prevX + curX) / 2;
                    conY1 = prevY;
                    conX2 = (prevX + curX) / 2;
                    conY2 = curY;
                    linePath.cubicTo(
                            conX1, conY1, conX2, conY2,
                            curX, curY
                    );
                }
                prevX = curX;
                prevY = curY;
            }
            canvas.drawPath(linePath, linePaint);
        }

        @Override
        public void drawOverlaySelector(Canvas canvas, int left, int top, int height, int width, float selectorPos) {

            float unitHeight = ((float) height / (yMax - yMin));
            float unitWidth = ((float) width / data.size());

            int idx = (int) ((selectorPos - left) / unitWidth);
            if (idx > 0 && idx < data.size() && data.get(idx) > 0) {
                final int padding = 12;
                final int horizontalPadding = 16;
                final float cornerRadius = 10F;
                final float lineLength = 15F;

                float centerX = left + idx * unitWidth;
                float dataValue = data.get(idx);
                float centerY = top + height - (getAdjustedValue(dataValue) * unitHeight);

                canvas.drawCircle(centerX, centerY, 7, dotPaint);

                final String currentValue = String.format(Locale.ROOT, "%d", (int) dataValue);

                labelPaint.getTextBounds(currentValue, 0, currentValue.length(), labelRect);

                float bgLeft = centerX - (labelRect.width() / 2f) - horizontalPadding;
                float bgBottom = centerY - lineLength - padding;
                float bgTop = bgBottom - labelRect.height() - 2 * padding;
                float bgRight = centerX + (labelRect.width() / 2f) + horizontalPadding;

                if (bgLeft < left + padding) {
                    bgLeft = left + padding;
                    bgRight = bgLeft + labelRect.width() + 2 * horizontalPadding;
                }
                if (bgRight > left + width - padding) {
                    bgRight = left + width - padding;
                    bgLeft = bgRight - (labelRect.width() + 2 * horizontalPadding);
                }

                float adjustedCenterX = (bgLeft + bgRight) / 2f;

                canvas.drawLine(centerX, centerY, adjustedCenterX, bgBottom, dotPaint);
                canvas.drawRoundRect(bgLeft, bgTop, bgRight, bgBottom, cornerRadius, cornerRadius, hudBackgroundPaint);
                canvas.drawRoundRect(bgLeft, bgTop, bgRight, bgBottom, cornerRadius, cornerRadius, hudPaint);
                canvas.drawText(currentValue, adjustedCenterX, bgBottom - padding, labelPaint);
            }

        }


}
