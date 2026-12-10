package com.example.walk_a_living.utils

import com.example.walk_a_living.config.AppConfig
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.random.Random

sealed class CodeVerificationResult {
    data class ValidVoucher(
        val cleanCode: String,
        val formattedCode: String,
        val serviceCode: String,
        val quantity: Int,
        val expiryDay: Int
    ) : CodeVerificationResult()

    data class ValidDonation(
        val cleanCode: String,
        val formattedCode: String,
        val points: Int,
        val expiryDay: Int
    ) : CodeVerificationResult()

    data class InvalidChecksum(val cleanCode: String) : CodeVerificationResult()
    data class Expired(val cleanCode: String, val expiryDay: Int) : CodeVerificationResult()
    data class AlreadyUsed(val cleanCode: String) : CodeVerificationResult()
    data class InvalidFormat(val cleanCode: String) : CodeVerificationResult()
}

object CodeGenerator {

    /**
     * Custom Base32 alphabet: A-Z and 2-9 without I, O, 0, 1.
     * Total 32 characters.
     */
    const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private const val BASE_DATE_TIME_MILLIS = 1767225600000L // 2026-01-01 00:00:00 UTC

    /**
     * Calculates days elapsed since 2026-01-01.
     */
    fun daysSinceBase(timestamp: Long = System.currentTimeMillis()): Int {
        val diff = Math.max(0L, timestamp - BASE_DATE_TIME_MILLIS)
        return (diff / (1000L * 60 * 60 * 24)).toInt()
    }

    /**
     * Calculates 7-day expiry day count (days since 2026-01-01).
     */
    fun getExpiryDay(timestamp: Long = System.currentTimeMillis()): Int {
        val expiryMillis = timestamp + (7L * 24 * 60 * 60 * 1000L)
        return daysSinceBase(expiryMillis)
    }

    /**
     * Generates 4 random characters from the custom alphabet.
     */
    fun getRandom4(): String {
        val sb = StringBuilder()
        for (i in 0 until 4) {
            sb.append(ALPHABET[Random.nextInt(ALPHABET.length)])
        }
        return sb.toString()
    }

    /**
     * Computes the checksum: first 4 characters of Base32(SHA-256(SECRET + payload)).
     */
    fun computeChecksum(payload: String, secret: String = AppConfig.SECRET): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest((secret + payload).toByteArray(Charsets.UTF_8))

        val sb = StringBuilder()
        var bitBuffer = 0
        var bitCount = 0

        for (b in hashBytes) {
            bitBuffer = (bitBuffer shl 8) or (b.toInt() and 0xFF)
            bitCount += 8
            while (bitCount >= 5) {
                val index = (bitBuffer shr (bitCount - 5)) and 0x1F
                sb.append(ALPHABET[index])
                bitCount -= 5
            }
        }
        return sb.substring(0, 4)
    }

    /**
     * Formats a raw code string into groups of 4 characters separated by spaces.
     */
    fun formatIn4s(rawCode: String): String {
        val clean = cleanCode(rawCode)
        return clean.chunked(4).joinToString(" ")
    }

    /**
     * Strips whitespace and normalizes code to uppercase.
     */
    fun cleanCode(rawCode: String): String {
        return rawCode.replace(Regex("[^A-Za-z0-9]"), "").uppercase(Locale.ROOT)
    }

    /**
     * Generates a prototype Voucher Code.
     * Payload = serviceCode (2 letters) + quantity (2 digits) + expiryDay (3 digits) + 4 random characters.
     * Full code = payload + checksum (4 chars).
     */
    fun generateVoucherCode(serviceCode: String, quantity: Int, timestamp: Long = System.currentTimeMillis()): Pair<String, String> {
        val sCode = serviceCode.take(2).uppercase(Locale.ROOT).padStart(2, 'X')
        val qtyStr = String.format(Locale.US, "%02d", quantity.coerceIn(1, 99))
        val expDayStr = String.format(Locale.US, "%03d", getExpiryDay(timestamp).coerceIn(0, 999))
        val random4 = getRandom4()

        val payload = "$sCode$qtyStr$expDayStr$random4"
        val checksum = computeChecksum(payload)
        val cleanCode = "$payload$checksum"
        val formattedCode = formatIn4s(cleanCode)

        return Pair(cleanCode, formattedCode)
    }

    /**
     * Generates a prototype Donation Code.
     * Payload = "D" + points (3 digits) + expiryDay (3 digits) + 4 random characters.
     * Full code = payload + checksum (4 chars).
     */
    fun generateDonationCode(points: Int, timestamp: Long = System.currentTimeMillis()): Pair<String, String> {
        val ptsStr = String.format(Locale.US, "%03d", points.coerceIn(1, 999))
        val expDayStr = String.format(Locale.US, "%03d", getExpiryDay(timestamp).coerceIn(0, 999))
        val random4 = getRandom4()

        val payload = "D$ptsStr$expDayStr$random4"
        val checksum = computeChecksum(payload)
        val cleanCode = "$payload$checksum"
        val formattedCode = formatIn4s(cleanCode)

        return Pair(cleanCode, formattedCode)
    }

    /**
     * Verifies and decodes a Voucher or Donation code using the shared secret and used codes list.
     */
    fun verifyAndDecodeCode(rawCode: String, usedCodes: Set<String>, secret: String = AppConfig.SECRET): CodeVerificationResult {
        val clean = cleanCode(rawCode)

        if (clean.length < 11) {
            return CodeVerificationResult.InvalidFormat(clean)
        }

        if (usedCodes.contains(clean)) {
            return CodeVerificationResult.AlreadyUsed(clean)
        }

        val payload = clean.substring(0, clean.length - 4)
        val checksum = clean.substring(clean.length - 4)

        val expectedChecksum = computeChecksum(payload, secret)
        if (!checksum.equals(expectedChecksum, ignoreCase = true)) {
            return CodeVerificationResult.InvalidChecksum(clean)
        }

        val currentDay = daysSinceBase()

        return if (payload.startsWith("D") && payload.getOrNull(1)?.isDigit() == true) {
            // Donation Code: "D" (1) + pts (3) + expDay (3) + random4 (4) = 11 chars payload
            if (payload.length != 11) return CodeVerificationResult.InvalidFormat(clean)
            val pts = payload.substring(1, 4).toIntOrNull() ?: 0
            val expDay = payload.substring(4, 7).toIntOrNull() ?: 0

            if (currentDay > expDay) {
                CodeVerificationResult.Expired(clean, expDay)
            } else {
                CodeVerificationResult.ValidDonation(clean, formatIn4s(clean), pts, expDay)
            }
        } else {
            // Voucher Code: sCode (2) + qty (2) + expDay (3) + random4 (4) = 11 chars payload
            if (payload.length != 11) return CodeVerificationResult.InvalidFormat(clean)
            val sCode = payload.substring(0, 2)
            val qty = payload.substring(2, 4).toIntOrNull() ?: 1
            val expDay = payload.substring(4, 7).toIntOrNull() ?: 0

            if (currentDay > expDay) {
                CodeVerificationResult.Expired(clean, expDay)
            } else {
                CodeVerificationResult.ValidVoucher(clean, formatIn4s(clean), sCode, qty, expDay)
            }
        }
    }
}
