package com.missing.nfp;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

import androidx.collection.LruCache;
import androidx.recyclerview.widget.RecyclerView;

/**
 * Renders the chart {@link RecyclerView} into one continuous bitmap.
 */
public final class ChartRecyclerBitmapRenderer {

    public static final int DEFAULT_EXPORT_SCALE = 2;

    private ChartRecyclerBitmapRenderer() {
    }

    public static Bitmap capture(RecyclerView view, int numRows) {
        return capture(view, numRows, 1);
    }

  /**
   * @param scaleFactor values &gt; 1 increase cell measure size for sharper export (preview/share).
   */
    public static Bitmap capture(RecyclerView view, int numRows, int scaleFactor) {
        if (scaleFactor < 1) {
            scaleFactor = 1;
        }
        @SuppressWarnings("rawtypes")
        RecyclerView.Adapter adapter = view.getAdapter();
        if (adapter == null) {
            return null;
        }
        int size = adapter.getItemCount();
        int width = 0;
        Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        int iWidth = 0;
        final int maxMemory = (int) (Runtime.getRuntime().maxMemory() / 1024);
        final int cacheSize = maxMemory / 8;
        LruCache<String, Bitmap> bitmapCache = new LruCache<>(cacheSize);

        int rvWidth = Math.max(view.getWidth(), 1) * scaleFactor;
        int rvHeight = Math.max(view.getHeight(), 1) * scaleFactor;

        for (int i = 0; i < size; i++) {
            RecyclerView.ViewHolder holder = adapter.createViewHolder(view, adapter.getItemViewType(i));
            adapter.onBindViewHolder(holder, i);
            holder.itemView.measure(
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                    View.MeasureSpec.makeMeasureSpec(rvHeight, View.MeasureSpec.EXACTLY));
            iWidth = holder.itemView.getMeasuredWidth();
            holder.itemView.measure(
                    View.MeasureSpec.makeMeasureSpec(rvWidth, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            int iHeight = holder.itemView.getMeasuredHeight();
            holder.itemView.layout(0, 0, iWidth, iHeight);
            holder.itemView.setDrawingCacheEnabled(true);
            holder.itemView.buildDrawingCache();
            Bitmap drawingCache = holder.itemView.getDrawingCache();
            if (drawingCache != null) {
                bitmapCache.put(String.valueOf(i), drawingCache);
            }
            width += iWidth;
        }

        if (numRows <= 0) {
            return null;
        }
        int chartWidth = width / numRows;
        int chartHeight = view.getMeasuredHeight() * scaleFactor;
        if (chartWidth <= 0 || chartHeight <= 0) {
            chartHeight = rvHeight;
        }

        Bitmap bigBitmap = Bitmap.createBitmap(chartWidth, chartHeight, Bitmap.Config.ARGB_8888);
        Canvas bigCanvas = new Canvas(bigBitmap);
        bigCanvas.drawColor(Color.WHITE);

        float tempWidth = 0f;
        float tempHeight = 0f;
        for (int i = 0; i < size; i++) {
            Bitmap bitmap = bitmapCache.get(String.valueOf(i));
            if (bitmap == null) {
                continue;
            }
            bigCanvas.drawBitmap(bitmap, tempWidth, tempHeight, paint);
            tempHeight += bitmap.getHeight();
            if (i % numRows == numRows - 1) {
                tempWidth += iWidth;
                tempHeight = 0;
            }
        }
        return bigBitmap;
    }
}