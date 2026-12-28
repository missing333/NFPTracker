package com.missing.nfp;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.pdf.PdfDocument;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class ChartExportFiles {

    private ChartExportFiles() {
    }

    public static File chartCacheDir(Context context) {
        File dir = new File(context.getCacheDir(), "chart_share");
        if (!dir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        return dir;
    }

    public static String defaultShareBaseName() {
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MMM-dd", Locale.US);
        return "Charti-" + df.format(new Date());
    }

    public static File writePng(Context context, Bitmap bitmap, String baseName) throws IOException {
        File file = new File(chartCacheDir(context), baseName + ".png");
        try (FileOutputStream out = new FileOutputStream(file)) {
            if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                throw new IOException("PNG compression failed");
            }
        }
        return file;
    }

    /** Single-page PDF of the full chart (auto-save and non-print exports). */
    public static void writeSinglePagePdf(OutputStream out, Bitmap bitmap) throws IOException {
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(
                bitmap.getWidth(), bitmap.getHeight(), 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        canvas.drawBitmap(bitmap, 0, 0, null);
        document.finishPage(page);
        document.writeTo(out);
        document.close();
    }

    /** Two-page PDF using legacy print pagination. */
    public static void writeTwoPagePrintPdf(OutputStream out, Bitmap bitmap, int numRows, int numCols)
            throws IOException {
        PdfDocument document = new PdfDocument();
        int pageCount = ChartPrintLayout.printPageCount(numCols);
        for (int page = 0; page < pageCount; page++) {
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(
                    ChartPrintLayout.PRINT_PAGE_WIDTH_PT,
                    ChartPrintLayout.PRINT_PAGE_HEIGHT_PT,
                    page + 1).create();
            PdfDocument.Page pdfPage = document.startPage(pageInfo);
            pdfPage.getCanvas().drawBitmap(
                    bitmap,
                    null,
                    ChartPrintLayout.printDestinationRect(page, numRows),
                    null);
            document.finishPage(pdfPage);
        }
        document.writeTo(out);
        document.close();
    }
}