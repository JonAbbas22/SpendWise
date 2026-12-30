package com.example.expensetracker.utils

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.expensetracker.models.Transaction
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportExporter {

    fun buildCsvContent(transactions: List<Transaction>, currencyCode: String): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val builder = StringBuilder()
        builder.appendLine("ID,Title,Type,Category,Amount ($currencyCode),Date,Description")
        transactions.forEach { tx ->
            val safeTitle = escapeCsv(tx.title)
            val safeCategory = escapeCsv(tx.categoryName)
            val safeDesc = escapeCsv(tx.description)
            val dateStr = dateFormat.format(Date(tx.dateMillis))
            builder.appendLine(
                "${tx.id},$safeTitle,${tx.type.label},$safeCategory,${String.format(Locale.US, "%.2f", tx.amount)},$dateStr,$safeDesc"
            )
        }
        return builder.toString()
    }

    fun exportAndShareCsv(
        context: Context,
        transactions: List<Transaction>,
        currencyCode: String
    ): Result<File> {
        return runCatching {
            val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val csvFile = File(reportsDir, "SpendWise_Report_$timestamp.csv")
            csvFile.writeText(buildCsvContent(transactions, currencyCode))

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                csvFile
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "SpendWise Financial Report")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Export SpendWise Report").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            csvFile
        }
    }

    private fun escapeCsv(value: String): String {
        val cleaned = value.replace("\n", " ").replace("\r", " ")
        return if (cleaned.contains(',') || cleaned.contains('"')) {
            "\"${cleaned.replace("\"", "\"\"")}\""
        } else {
            cleaned
        }
    }
}
