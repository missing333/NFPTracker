package com.missing.nfp;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import androidx.core.content.FileProvider;

import java.io.File;

public final class ChartShareHelper {

    public static final String PNG_MIME = "image/png";

    private ChartShareHelper() {
    }

    public static Intent buildShareIntent(Context context, File pngFile, String chartTitle) {
        Uri contentUri = FileProvider.getUriForFile(
                context,
                context.getPackageName() + ".fileprovider",
                pngFile);
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType(PNG_MIME);
        share.putExtra(Intent.EXTRA_STREAM, contentUri);
        share.putExtra(Intent.EXTRA_SUBJECT, chartTitle);
        share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        return Intent.createChooser(share, context.getString(R.string.share_chart));
    }
}