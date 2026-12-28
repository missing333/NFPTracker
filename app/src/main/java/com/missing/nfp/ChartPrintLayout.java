package com.missing.nfp;

import android.graphics.Rect;

/**
 * Layout math for splitting a full chart bitmap across physical print pages.
 * Preview and share use the full bitmap on a single page; printing uses these rects.
 */
public final class ChartPrintLayout {

    public static final int PRINT_PAGE_WIDTH_PT = 842;
    public static final int PRINT_PAGE_HEIGHT_PT = 595;
    /** Bitmap source/dest split edge used for the first print page (matches legacy PDF export). */
    public static final int PRINT_EDGE_INITIAL = 1650;
    public static final int PRINT_ROW_HEIGHT_UNIT = 100;
    public static final int SECOND_PAGE_MIN_COLUMNS = 19;

    private ChartPrintLayout() {
    }

    public static int printPageCount(int numCols) {
        if (numCols <= 0) {
            return 0;
        }
        return numCols >= SECOND_PAGE_MIN_COLUMNS ? 2 : 1;
    }

    public static int printContentBottom(int numRows) {
        return PRINT_ROW_HEIGHT_UNIT * numRows;
    }

    /**
     * Destination rectangle on a PDF/print page canvas (legacy behavior).
     */
    public static Rect printDestinationRect(int pageIndex, int numRows) {
        int bottom = printContentBottom(numRows);
        if (pageIndex == 0) {
            return new Rect(10, 0, PRINT_EDGE_INITIAL, bottom);
        }
        int edge = PRINT_EDGE_INITIAL / 2;
        return new Rect(-edge, 0, edge, bottom);
    }
}