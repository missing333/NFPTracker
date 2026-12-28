package com.missing.nfp;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ChartPrintLayoutTest {

    @Test
    public void printPageCount_onePageWhenWithinSinglePageColumns() {
        assertEquals(1, ChartPrintLayout.printPageCount(1));
        assertEquals(1, ChartPrintLayout.printPageCount(18));
    }

    @Test
    public void printPageCount_twoPagesWhenWideChart() {
        assertEquals(2, ChartPrintLayout.printPageCount(19));
        assertEquals(2, ChartPrintLayout.printPageCount(35));
    }

    @Test
    public void printPageCount_zeroWhenNoColumns() {
        assertEquals(0, ChartPrintLayout.printPageCount(0));
        assertEquals(0, ChartPrintLayout.printPageCount(-1));
    }

    @Test
    public void printContentBottom_scalesWithRows() {
        assertEquals(300, ChartPrintLayout.printContentBottom(3));
        assertEquals(500, ChartPrintLayout.printContentBottom(5));
    }

    @Test
    public void secondPageThreshold_is19Columns() {
        assertEquals(ChartPrintLayout.SECOND_PAGE_MIN_COLUMNS, 19);
    }
}