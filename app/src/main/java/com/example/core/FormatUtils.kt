package com.example.core

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.google.firebase.Timestamp
import java.io.ByteArrayOutputStream
import java.security.SecureRandom
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

enum class ChallengePhase { BEFORE_OPEN, LIVE, RESULT_PROCESSING }

data class ChallengeCountdown(
    val phase: ChallengePhase,
    val label: String,
    val remainingText: String
)

object FormatUtils {
    private val istTimeZone = TimeZone.getTimeZone("Asia/Kolkata")
    private val secureRandom = SecureRandom()
    private val codeChars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private val inrFormat = DecimalFormat("0.00")

    fun pointsToInr(points: Long, pointsPerRupee: Long = 60L): Double {
        val rate = if (pointsPerRupee <= 0L) 60L else pointsPerRupee
        return points.toDouble() / rate.toDouble()
    }

    fun formatInr(points: Long, pointsPerRupee: Long = 60L): String {
        return "₹${inrFormat.format(pointsToInr(points, pointsPerRupee))}"
    }

    fun formatInrAmount(amount: Double): String = "₹${inrFormat.format(amount)}"

    fun formatPoints(points: Long): String {
        val sign = if (points < 0) "-" else ""
        return "$sign${String.format(Locale.US, "%,d", abs(points))} Points"
    }

    /** Reward-day boundary resets daily at 4:00 AM IST (Asia/Kolkata). */
    fun todayDateKey(): String {
        val cal = Calendar.getInstance(istTimeZone)
        cal.add(Calendar.HOUR_OF_DAY, -4)
        return dateKeyFor(cal.time)
    }

    fun yesterdayDateKey(): String {
        val cal = Calendar.getInstance(istTimeZone)
        cal.add(Calendar.HOUR_OF_DAY, -4)
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return dateKeyFor(cal.time)
    }

    fun last7DateKeys(): Set<String> {
        val result = mutableSetOf<String>()
        val cal = Calendar.getInstance(istTimeZone)
        cal.add(Calendar.HOUR_OF_DAY, -4)
        repeat(7) {
            result.add(dateKeyFor(cal.time))
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return result
    }

    fun last7DateKeysOrdered(): List<String> {
        val result = mutableListOf<String>()
        val cal = Calendar.getInstance(istTimeZone)
        cal.add(Calendar.HOUR_OF_DAY, -4)
        repeat(7) {
            result.add(dateKeyFor(cal.time))
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return result.reversed()
    }

    fun dateKeyFor(date: Date): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        fmt.timeZone = istTimeZone
        return fmt.format(date)
    }

    /** Computes live LINKGO Challenge phase & countdown (Open 4:00 AM IST – Close 4:00 PM IST). */
    fun challengeCountdown(): ChallengeCountdown {
        val now = Calendar.getInstance(istTimeZone)
        val hour = now.get(Calendar.HOUR_OF_DAY)
        val openToday = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 4); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val closeToday = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 16); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val openTomorrow = (openToday.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }

        return when {
            hour < 4 -> {
                val diffMs = (openToday.timeInMillis - now.timeInMillis).coerceAtLeast(0L)
                ChallengeCountdown(ChallengePhase.BEFORE_OPEN, "Opens at 4:00 AM IST", formatHms(diffMs))
            }
            hour < 16 -> {
                val diffMs = (closeToday.timeInMillis - now.timeInMillis).coerceAtLeast(0L)
                ChallengeCountdown(ChallengePhase.LIVE, "Live until 4:00 PM IST", formatHms(diffMs))
            }
            else -> {
                val diffMs = (openTomorrow.timeInMillis - now.timeInMillis).coerceAtLeast(0L)
                ChallengeCountdown(ChallengePhase.RESULT_PROCESSING, "Result Processing · Next opens 4:00 AM IST", formatHms(diffMs))
            }
        }
    }

    private fun formatHms(diffMs: Long): String {
        val totalSec = diffMs / 1000L
        val h = totalSec / 3600L
        val m = (totalSec % 3600L) / 60L
        val s = totalSec % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }

    fun formatDisplayDate(timestamp: Timestamp?): String {
        val date = timestamp?.toDate() ?: Date()
        return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(date)
    }

    fun formatShortDate(timestamp: Timestamp?): String {
        val date = timestamp?.toDate() ?: Date()
        return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(date)
    }

    fun isValidIndianMobile(raw: String): Boolean {
        val digits = raw.filter { it.isDigit() }
        val normalized = if (digits.length == 12 && digits.startsWith("91")) digits.drop(2) else digits
        return normalized.matches(Regex("^[6-9][0-9]{9}$"))
    }

    fun isValidIfsc(raw: String): Boolean =
        raw.trim().uppercase(Locale.US).matches(Regex("^[A-Z]{4}0[A-Z0-9]{6}$"))

    fun isValidSafeHttpUrl(raw: String): Boolean {
        val trimmed = raw.trim()
        return (trimmed.startsWith("https://") || trimmed.startsWith("http://")) && trimmed.length >= 10
    }

    fun generateReferralCode(): String = buildString(6) {
        repeat(6) {
            append(codeChars[secureRandom.nextInt(codeChars.length)])
        }
    }

    fun generateCaptcha(): String = buildString(5) {
        repeat(5) {
            append(codeChars[secureRandom.nextInt(codeChars.length)])
        }
    }

    fun generateDisplayCode(uid: String): String {
        val hash = abs(uid.hashCode() % 9000) + 1000
        return "LG$hash"
    }

    fun generateShortId(prefix: String): String {
        val num = 100000 + secureRandom.nextInt(899999)
        return "$prefix$num"
    }

    fun maskUserLabel(displayCode: String): String {
        val digits = displayCode.filter { it.isDigit() }.takeLast(3).ifBlank { "101" }
        return "User $digits"
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun openSafeUrl(context: Context, rawUrl: String): Boolean {
        if (!isValidSafeHttpUrl(rawUrl)) return false
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl.trim()))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun shareText(context: Context, text: String, targetPackage: String? = null) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            if (!targetPackage.isNullOrBlank()) {
                setPackage(targetPackage)
            }
        }
        try {
            context.startActivity(Intent.createChooser(sendIntent, "Share via"))
        } catch (_: Exception) {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            runCatching { context.startActivity(Intent.createChooser(fallback, "Share via")) }
        }
    }

    /** Formats countdown duration as MM:SS (e.g. 19:58). */
    fun formatCountdownMmSs(remainingMs: Long): String {
        val totalSec = (remainingMs / 1000L).coerceAtLeast(0L)
        val m = totalSec / 60L
        val s = totalSec % 60L
        return String.format(Locale.US, "%02d:%02d", m, s)
    }

    /** Formats elapsed completion duration as compact human text (e.g. 02m 15s). */
    fun formatElapsedLabel(elapsedMs: Long): String {
        val totalSec = (elapsedMs / 1000L).coerceAtLeast(1L)
        val m = totalSec / 60L
        val s = totalSec % 60L
        return if (m > 0L) {
            String.format(Locale.US, "%02dm %02ds", m, s)
        } else {
            String.format(Locale.US, "%02ds", s)
        }
    }

    private val timeTagRegex = Regex("^\\[Time:\\s*([^\\]]+)\\]\\s*")

    /** Extracts optional `[Time: 02m 15s]` prefix stored in proofNote for Admin & History display. */
    fun extractCompletionTimeTag(proofNote: String): Pair<String?, String> {
        val trimmed = proofNote.trim()
        val match = timeTagRegex.find(trimmed) ?: return null to trimmed
        val label = match.groupValues[1].trim().takeIf { it.isNotBlank() }
        val rest = trimmed.removeRange(match.range).trim()
        return label to rest
    }

    /**
     * Compresses a user-selected screenshot URI (from Android Photo Picker) into a bounded
     * JPEG Base64 string using inSampleSize for fast off-thread encoding well under
     * Firestore's 180,000-character rule limit.
     */
    fun compressImageUriToBase64(context: Context, uri: Uri, maxDim: Int = 560): String? {
        return try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, boundsOpts)
            } ?: return null
            if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return null

            var sampleSize = 1
            var halfW = boundsOpts.outWidth / 2
            var halfH = boundsOpts.outHeight / 2
            while (halfW / sampleSize >= maxDim || halfH / sampleSize >= maxDim) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize.coerceAtLeast(1)
            }
            val original = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return null

            val scale = minOf(1f, maxDim.toFloat() / maxOf(original.width, original.height).toFloat())
            val width = (original.width * scale).toInt().coerceAtLeast(1)
            val height = (original.height * scale).toInt().coerceAtLeast(1)
            val resized = if (scale < 0.99f) {
                Bitmap.createScaledBitmap(original, width, height, true)
            } else {
                original
            }

            var quality = 66
            var bytes: ByteArray
            do {
                val out = ByteArrayOutputStream()
                resized.compress(Bitmap.CompressFormat.JPEG, quality, out)
                bytes = out.toByteArray()
                quality -= 12
            } while (bytes.size > 90_000 && quality >= 20)

            if (resized != original) resized.recycle()
            original.recycle()

            if (bytes.size > 115_000) return null
            val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
            if (encoded.length > 170_000) null else encoded
        } catch (_: Exception) {
            null
        }
    }

    fun decodeBase64ToBitmap(base64: String?): Bitmap? {
        if (base64.isNullOrBlank()) return null
        return try {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }
}
