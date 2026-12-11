package com.example.focustimer.data

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.focustimer.R
import com.example.focustimer.util.formatAsTimer
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SessionReportManager(private val context: Context) {

    companion object {
        private const val REPORTS_DIR = "reports"
        private const val REPORT_FILE_NAME = "focus_session_report.txt"
        private const val DATE_PATTERN = "yyyy-MM-dd HH:mm:ss"
    }

    fun createReportUri(secondsElapsed: Int): Uri {
        val reportsDir = File(context.cacheDir, REPORTS_DIR).apply { mkdirs() }
        val reportFile = File(reportsDir, REPORT_FILE_NAME)
        val timestamp = SimpleDateFormat(DATE_PATTERN, Locale.getDefault()).format(Date())
        val formattedDuration = secondsElapsed.formatAsTimer()

        val content = context.getString(
            R.string.report_content_template,
            timestamp,
            formattedDuration
        )
        reportFile.writeText(content)

        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            reportFile
        )
    }
}