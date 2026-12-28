package com.missing.nfp;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.print.PrintManager;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.io.File;
public class ActivityChartPreview extends AppCompatActivity {

    public static final String EXTRA_PNG_PATH = "extra_png_path";
    public static final String EXTRA_NUM_ROWS = "extra_num_rows";
    public static final String EXTRA_NUM_COLS = "extra_num_cols";
    public static final String EXTRA_CHART_TITLE = "extra_chart_title";

    private ZoomableChartImageView chartImageView;
    private File pngFile;
    private Bitmap printBitmap;
    private int numRows;
    private int numCols;
    private String chartTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chart_preview);

        Toolbar toolbar = findViewById(R.id.preview_toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.chart_preview_title);
        }

        chartImageView = findViewById(R.id.chart_preview_image);
        String path = getIntent().getStringExtra(EXTRA_PNG_PATH);
        numRows = getIntent().getIntExtra(EXTRA_NUM_ROWS, ActivityMain.defaultNumRows);
        numCols = getIntent().getIntExtra(EXTRA_NUM_COLS, ActivityMain.defaultNumCols);
        chartTitle = getIntent().getStringExtra(EXTRA_CHART_TITLE);
        if (chartTitle == null) {
            chartTitle = ChartExportFiles.defaultShareBaseName();
        }

        if (path == null) {
            finishWithError();
            return;
        }
        pngFile = new File(path);
        if (!pngFile.exists()) {
            finishWithError();
            return;
        }

        Bitmap previewBitmap = BitmapFactory.decodeFile(path);
        if (previewBitmap == null) {
            finishWithError();
            return;
        }
        chartImageView.setImageBitmap(previewBitmap);
        printBitmap = previewBitmap;
    }

    private void finishWithError() {
        Toast.makeText(this, R.string.chart_preview_failed, Toast.LENGTH_LONG).show();
        finish();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_chart_preview, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        }
        if (id == R.id.action_share_chart) {
            shareChart();
            return true;
        }
        if (id == R.id.action_print_chart) {
            printChart();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void shareChart() {
        if (pngFile == null || !pngFile.exists()) {
            Toast.makeText(this, R.string.chart_preview_failed, Toast.LENGTH_SHORT).show();
            return;
        }
        startActivity(ChartShareHelper.buildShareIntent(this, pngFile, chartTitle));
    }

    private void printChart() {
        if (printBitmap == null) {
            Toast.makeText(this, R.string.chart_preview_failed, Toast.LENGTH_SHORT).show();
            return;
        }
        PrintManager printManager = (PrintManager) getSystemService(PRINT_SERVICE);
        if (printManager == null) {
            Toast.makeText(this, R.string.print_unavailable, Toast.LENGTH_SHORT).show();
            return;
        }
        ChartPrintDocumentAdapter adapter = new ChartPrintDocumentAdapter(
                printBitmap, numRows, numCols, chartTitle);
        printManager.print(chartTitle, adapter, null);
    }

}