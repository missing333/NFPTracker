package com.missing.nfp;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.pdf.PdfDocument;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;

import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Android print framework adapter: always paginates the chart across {@link ChartPrintLayout#printPageCount(int)} pages.
 */
public class ChartPrintDocumentAdapter extends PrintDocumentAdapter {

    private final Bitmap chartBitmap;
    private final int numRows;
    private final int numCols;
    private final String jobName;

    public ChartPrintDocumentAdapter(Bitmap chartBitmap, int numRows, int numCols, String jobName) {
        this.chartBitmap = chartBitmap;
        this.numRows = numRows;
        this.numCols = numCols;
        this.jobName = jobName;
    }

    @Override
    public void onLayout(PrintAttributes oldAttributes,
                         PrintAttributes newAttributes,
                         CancellationSignal cancellationSignal,
                         LayoutResultCallback callback,
                         Bundle extras) {
        if (cancellationSignal.isCanceled()) {
            callback.onLayoutCancelled();
            return;
        }
        int pages = ChartPrintLayout.printPageCount(numCols);
        PrintDocumentInfo info = new PrintDocumentInfo.Builder(jobName)
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(pages)
                .build();
        callback.onLayoutFinished(info, true);
    }

    @Override
    public void onWrite(PageRange[] pages,
                        ParcelFileDescriptor destination,
                        CancellationSignal cancellationSignal,
                        WriteResultCallback callback) {
        PdfDocument document = new PdfDocument();
        try {
            int totalPages = ChartPrintLayout.printPageCount(numCols);
            for (int pageIndex = 0; pageIndex < totalPages; pageIndex++) {
                if (cancellationSignal.isCanceled()) {
                    callback.onWriteCancelled();
                    return;
                }
                if (!pageInRange(pages, pageIndex)) {
                    continue;
                }
                PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(
                        ChartPrintLayout.PRINT_PAGE_WIDTH_PT,
                        ChartPrintLayout.PRINT_PAGE_HEIGHT_PT,
                        pageIndex + 1).create();
                PdfDocument.Page page = document.startPage(pageInfo);
                Canvas canvas = page.getCanvas();
                canvas.drawBitmap(
                        chartBitmap,
                        null,
                        ChartPrintLayout.printDestinationRect(pageIndex, numRows),
                        null);
                document.finishPage(page);
            }
            try (FileOutputStream out = new FileOutputStream(destination.getFileDescriptor())) {
                document.writeTo(out);
            }
            callback.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES});
        } catch (IOException e) {
            callback.onWriteFailed(e.getMessage());
        } finally {
            document.close();
        }
    }

    private static boolean pageInRange(PageRange[] pages, int pageIndex) {
        for (PageRange range : pages) {
            if (range.getStart() <= pageIndex && pageIndex <= range.getEnd()) {
                return true;
            }
        }
        return false;
    }
}