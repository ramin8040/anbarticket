package com.example.util

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.local.TicketDetailItem
import com.example.util.PersianUtils.toPersianNumber
import java.io.File

/**
 * Safely resolves internal `file://` ticket photo URIs through [FileProvider]
 * and launches Android share sheets for single or multiple ticket photos.
 */
object TicketShareHelper {

    fun resolveShareableUri(context: Context, rawMediaUri: String): Uri? {
        if (rawMediaUri.isBlank()) return null
        val parsed = runCatching { Uri.parse(rawMediaUri) }.getOrNull() ?: return null
        return when (parsed.scheme?.lowercase()) {
            "content" -> parsed
            "file", null -> {
                val file = parsed.path?.let { File(it) } ?: File(rawMediaUri)
                if (!file.exists()) return null
                runCatching {
                    FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file,
                    )
                }.getOrNull()
            }
            else -> null
        }
    }

    fun shareSingleTicket(context: Context, ticket: TicketDetailItem) {
        val shareUri = resolveShareableUri(context, ticket.mediaUri)
        if (shareUri == null) {
            Toast.makeText(context, "فایل تصویر برای اشتراک‌گذاری یافت نشد.", Toast.LENGTH_SHORT).show()
            return
        }

        val locationSummary = buildString {
            append("${ticket.warehouseName} ← ${ticket.rowName} ← ${ticket.palletName}")
            if (!ticket.cartonName.isNullOrBlank()) {
                append(" ← ${ticket.cartonName}")
            }
        }
        val caption = buildString {
            appendLine(if (ticket.isCartonTicket) "🗃️ تیکت کارتن" else "📦 تیکت پالت")
            appendLine("📍 مسیر: $locationSummary")
            appendLine("🕒 زمان ثبت: ${ticket.jalaliDateTime}")
            if (ticket.note.isNotBlank()) {
                append("📝 یادداشت: ${ticket.note}")
            }
        }.trim()

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_STREAM, shareUri)
            putExtra(Intent.EXTRA_SUBJECT, "تیکت انبار - ${ticket.palletName}")
            putExtra(Intent.EXTRA_TEXT, caption)
            clipData = ClipData.newRawUri(ticket.fileName, shareUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        runCatching {
            context.startActivity(Intent.createChooser(sendIntent, "اشتراک‌گذاری تصویر تیکت"))
        }.onFailure {
            Toast.makeText(context, "برنامه‌ای برای اشتراک‌گذاری تصویر یافت نشد.", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareMultipleTickets(context: Context, tickets: List<TicketDetailItem>) {
        if (tickets.isEmpty()) return
        if (tickets.size == 1) {
            shareSingleTicket(context, tickets.first())
            return
        }

        val uris = ArrayList<Uri>(tickets.size)
        tickets.forEach { ticket ->
            resolveShareableUri(context, ticket.mediaUri)?.let { uris.add(it) }
        }

        if (uris.isEmpty()) {
            Toast.makeText(context, "فایل تصاویر انتخاب‌شده برای اشتراک‌گذاری یافت نشد.", Toast.LENGTH_SHORT).show()
            return
        }

        val clip = ClipData.newRawUri("tickets", uris.first()).apply {
            for (i in 1 until uris.size) {
                addItem(ClipData.Item(uris[i]))
            }
        }

        val sendIntent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = "image/*"
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
            putExtra(
                Intent.EXTRA_SUBJECT,
                "${uris.size.toPersianNumber()} تصویر تیکت انبار",
            )
            putExtra(
                Intent.EXTRA_TEXT,
                "📸 ${uris.size.toPersianNumber()} تصویر تیکت ثبت‌شده از تیکت‌شمار انبار",
            )
            clipData = clip
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        runCatching {
            context.startActivity(
                Intent.createChooser(
                    sendIntent,
                    "اشتراک‌گذاری ${uris.size.toPersianNumber()} تصویر تیکت",
                ),
            )
        }.onFailure {
            Toast.makeText(context, "برنامه‌ای برای اشتراک‌گذاری تصاویر یافت نشد.", Toast.LENGTH_SHORT).show()
        }
    }
}
