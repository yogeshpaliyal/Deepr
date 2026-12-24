package com.yogeshpaliyal.deepr.backup

import android.webkit.MimeTypeMap

/**
 * MIME type that this device's file providers report for .csv files.
 *
 * Many Android versions map .csv to "text/comma-separated-values" rather than "text/csv".
 * The system file picker only lets you pick an existing file whose type matches the
 * requested one, so asking for "text/csv" greys out an earlier deepr_export.csv: it can't
 * be chosen to overwrite, and a "deepr_export (1).csv" copy is saved instead (#484).
 */
fun csvMimeType(): String = MimeTypeMap.getSingleton().getMimeTypeFromExtension("csv") ?: "text/csv"
