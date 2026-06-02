package com.smartledger.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

public class StackedBarChartView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private List<String> bucketLabels = new ArrayList<>();
    private List<String> categoryLabels = new ArrayList<>();
    private long[][] values = new long[0][0];
    private int[] colors = new int[0];

    public StackedBarChartView(Context context) {
        super(context);
        paint.setTextSize(28);
    }

    public void setData(List<String> bucketLabels, List<String> categoryLabels, long[][] values, int[] colors) {
        this.bucketLabels = bucketLabels;
        this.categoryLabels = categoryLabels;
        this.values = values;
        this.colors = colors;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        int left = 60;
        int top = 30;
        int right = width - 20;
        int bottom = height - 70;

        paint.setColor(0xFFE2E5E9);
        paint.setStrokeWidth(3);
        canvas.drawLine(left, bottom, right, bottom, paint);
        canvas.drawLine(left, top, left, bottom, paint);

        long maxBucket = maxBucketTotal();
        if (maxBucket == 0 || bucketLabels.isEmpty()) {
            paint.setColor(0xFF8A8F98);
            canvas.drawText("暂无统计数据", left + 30, top + 80, paint);
            drawLegend(canvas, left, height - 35);
            return;
        }

        int bucketCount = bucketLabels.size();
        float slotWidth = (right - left) * 1f / bucketCount;
        float barWidth = Math.max(12, slotWidth * 0.45f);
        float chartHeight = bottom - top;

        for (int i = 0; i < bucketCount; i++) {
            long bucketTotal = bucketTotal(i);
            float currentBottom = bottom;
            for (int j = 0; j < categoryLabels.size(); j++) {
                long value = values[i][j];
                if (value <= 0) {
                    continue;
                }
                float segmentHeight = chartHeight * value / maxBucket;
                paint.setColor(colors[j % colors.length]);
                float cx = left + slotWidth * i + slotWidth / 2;
                RectF rect = new RectF(cx - barWidth / 2, currentBottom - segmentHeight, cx + barWidth / 2, currentBottom);
                canvas.drawRoundRect(rect, 8, 8, paint);
                currentBottom -= segmentHeight;
            }

            paint.setColor(0xFF7A8088);
            paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(bucketLabels.get(i), left + slotWidth * i + slotWidth / 2, height - 42, paint);

            if (bucketTotal > 0) {
                paint.setColor(0xFF20242A);
                canvas.drawText(String.valueOf(bucketTotal / 100), left + slotWidth * i + slotWidth / 2, Math.max(top + 24, currentBottom - 8), paint);
            }
        }

        paint.setTextAlign(Paint.Align.LEFT);
        drawLegend(canvas, left, height - 12);
    }

    private void drawLegend(Canvas canvas, int left, int y) {
        int x = left;
        paint.setTextSize(24);
        for (int i = 0; i < categoryLabels.size(); i++) {
            paint.setColor(colors.length == 0 ? 0xFF8A8F98 : colors[i % colors.length]);
            canvas.drawCircle(x + 8, y - 8, 8, paint);
            paint.setColor(0xFF5F6670);
            canvas.drawText(categoryLabels.get(i), x + 22, y, paint);
            x += Math.max(88, categoryLabels.get(i).length() * 28 + 42);
            if (x > getWidth() - 120) {
                break;
            }
        }
        paint.setTextSize(28);
    }

    private long maxBucketTotal() {
        long max = 0;
        for (int i = 0; i < values.length; i++) {
            max = Math.max(max, bucketTotal(i));
        }
        return max;
    }

    private long bucketTotal(int bucketIndex) {
        if (bucketIndex >= values.length) {
            return 0;
        }
        long total = 0;
        for (int j = 0; j < values[bucketIndex].length; j++) {
            total += values[bucketIndex][j];
        }
        return total;
    }
}
