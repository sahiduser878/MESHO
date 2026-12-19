package com.example.core

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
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

    data class CompressedProofImage(
        val base64: String,
        val originalBytes: Long,
        val compressedBytes: Int
    )

    private const val MAX_INPUT_IMAGE_BYTES = 20L * 1024L * 1024L // 20 MB (comfortably supports 5MB+ photos)
    private const val MAX_PROOF_JPEG_BYTES = 122_000
    private const val MAX_PROOF_BASE64_CHARS = 165_000 // Firestore rule allows <= 180,000

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val kb = bytes / 1024.0
        return if (kb >= 1024.0) {
            String.format(Locale.US, "%.1f MB", kb / 1024.0)
        } else {
            String.format(Locale.US, "%.0f KB", kb.coerceAtLeast(1.0))
        }
    }

    /**
     * Reliably decodes and compresses photos/screenshots up to 20 MB (including 5MB+ camera photos,
     * tall PNG screenshots, WebP, and HEIC on API 28+) into a fast-uploading JPEG Base64 string
     * strictly under Firestore's 180,000-character rule limit.
     */
    fun compressImageUriToProof(context: Context, uri: Uri): Result<CompressedProofImage> {
        return try {
            val originalBytes = runCatching {
                context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: -1L
            }.getOrDefault(-1L).let { if (it > 0L) it else 0L }

            if (originalBytes > MAX_INPUT_IMAGE_BYTES) {
                return Result.failure(IllegalArgumentException("Photo is larger than 20 MB. Please choose a smaller photo."))
            }

            val decoded = decodeSafeSoftwareBitmap(context, uri, maxInitialDim = 1080)
                ?: return Result.failure(IllegalStateException("Could not read this image format. Please choose a JPG or PNG photo."))

            // Flatten alpha onto solid white so transparent PNG screenshots compress cleanly
            val flatSource = if (decoded.hasAlpha() || decoded.config != Bitmap.Config.ARGB_8888) {
                val white = Bitmap.createBitmap(decoded.width, decoded.height, Bitmap.Config.ARGB_8888)
                Canvas(white).apply {
                    drawColor(Color.WHITE)
                    drawBitmap(decoded, 0f, 0f, null)
                }
                decoded.recycle()
                white
            } else {
                decoded
            }

            val maxDims = listOf(960, 760, 620, 500, 400, 320, 240, 180)
            val qualities = listOf(78, 64, 50, 38, 28, 18)

            var bestBytes: ByteArray? = null
            var bestEncoded: String? = null

            for (targetMax in maxDims) {
                val scale = minOf(1f, targetMax.toFloat() / maxOf(flatSource.width, flatSource.height).toFloat())
                val w = (flatSource.width * scale).toInt().coerceAtLeast(1)
                val h = (flatSource.height * scale).toInt().coerceAtLeast(1)
                val resized = if (scale < 0.99f) {
                    Bitmap.createScaledBitmap(flatSource, w, h, true)
                } else {
                    flatSource
                }

                for (q in qualities) {
                    val out = ByteArrayOutputStream()
                    resized.compress(Bitmap.CompressFormat.JPEG, q, out)
                    val bytes = out.toByteArray()
                    if (bytes.size <= MAX_PROOF_JPEG_BYTES) {
                        val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
                        if (encoded.length <= MAX_PROOF_BASE64_CHARS) {
                            bestBytes = bytes
                            bestEncoded = encoded
                            break
                        }
                    }
                }

                if (resized !== flatSource) resized.recycle()
                if (bestEncoded != null) break
            }

            flatSource.recycle()

            if (bestBytes == null || bestEncoded == null) {
                return Result.failure(IllegalStateException("Could not optimize this photo. Please crop or try another screenshot."))
            }

            Result.success(
                CompressedProofImage(
                    base64 = bestEncoded,
                    originalBytes = originalBytes,
                    compressedBytes = bestBytes.size
                )
            )
        } catch (_: OutOfMemoryError) {
            Result.failure(IllegalStateException("Photo resolution is too high for available memory. Please crop and retry."))
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.localizedMessage ?: "Could not process selected photo."))
        }
    }

    fun compressImageUriToBase64(context: Context, uri: Uri): String? =
        compressImageUriToProof(context, uri).getOrNull()?.base64

    private fun decodeSafeSoftwareBitmap(context: Context, uri: Uri, maxInitialDim: Int): Bitmap? {
        // Strategy 1: ImageDecoder (API 28+) supports HEIC/HEIF/AVIF/EXIF rotation natively
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val fromDecoder = runCatching {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    decoder.isMutableRequired = false
                    val srcW = info.size.width.coerceAtLeast(1)
                    val srcH = info.size.height.coerceAtLeast(1)
                    val scale = minOf(1f, maxInitialDim.toFloat() / maxOf(srcW, srcH).toFloat())
                    if (scale < 0.99f) {
                        decoder.setTargetSize(
                            (srcW * scale).toInt().coerceAtLeast(1),
                            (srcH * scale).toInt().coerceAtLeast(1)
                        )
                    }
                }
            }.getOrNull()
            if (fromDecoder != null) return fromDecoder
        }

        // Strategy 2: Two-pass BitmapFactory with inSampleSize
        val fromBounds = runCatching {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, boundsOpts)
            }
            if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return@runCatching null
            var sampleSize = 1
            while ((boundsOpts.outWidth / sampleSize) > maxInitialDim * 2 ||
                (boundsOpts.outHeight / sampleSize) > maxInitialDim * 2
            ) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize.coerceAtLeast(1)
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            }
        }.getOrNull()
        if (fromBounds != null) return fromBounds

        // Strategy 3: Fallback buffered byte-array decode for non-seekable streams
        return runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.use { input ->
                val buffer = ByteArrayOutputStream()
                val chunk = ByteArray(16 * 1024)
                var total = 0L
                while (true) {
                    val read = input.read(chunk)
                    if (read <= 0) break
                    total += read
                    if (total > MAX_INPUT_IMAGE_BYTES) return@runCatching null
                    buffer.write(chunk, 0, read)
                }
                buffer.toByteArray()
            } ?: return@runCatching null

            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(raw, 0, raw.size, boundsOpts)
            var sampleSize = 1
            while ((boundsOpts.outWidth / sampleSize) > maxInitialDim * 2 ||
                (boundsOpts.outHeight / sampleSize) > maxInitialDim * 2
            ) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize.coerceAtLeast(1)
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeByteArray(raw, 0, raw.size, decodeOpts)
        }.getOrNull()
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
