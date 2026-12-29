package com.awaazpay.soundbox.parser

import com.awaazpay.soundbox.data.TxDirection
import com.awaazpay.soundbox.data.WalletProvider
import com.awaazpay.soundbox.data.WalletRegistry
import java.util.Locale

data class ParsedPayment(
    val amount: Double,
    val direction: TxDirection,
    val walletId: String,
    val walletName: String,
    val partyName: String = "",
    val referenceId: String = "",
    val rawText: String
)

/**
 * Parses incoming Pakistani wallet & bank notifications/SMS messages without ever
 * asking for bank credentials, PIN, or OTP.
 */
object PaymentNotificationParser {

    // Ignore OTPs, promos, login alerts, failed/declined messages, etc.
    private val ignoredPatterns = listOf(
        Regex("""\b(otp|one[- ]?time password|verification code|pin code|mpin|login alert|logged in|password changed)\b""", RegexOption.IGNORE_CASE),
        Regex("""\b(insufficient balance|failed|declined|unsuccessful|rejected|cancelled|canceled|pending request|payment request|collect request)\b""", RegexOption.IGNORE_CASE),
        Regex("""\b(win up to|cashback offer|discount|bundle|subscribe|loan offer|get up to|lucky draw|free mb|data bundle|special offer)\b""", RegexOption.IGNORE_CASE)
    )

    private val incomingKeywords = listOf(
        "received", "credited", "deposited", "you got", "sent you",
        "transferred to your", "received rs", "received pkr", "qr payment received",
        "inward", "payment of", "cash received", "moosool", "wasool"
    )

    private val outgoingKeywords = listOf(
        "you sent", "sent to", "debited", "transferred to", "paid to",
        "bill paid", "payment sent", "withdrawn", "deducted", "purchase at",
        "mobile load", "easyload sent", "outward", "has been sent"
    )

    // Matches Rs. 1,500 / Rs 1500.50 / PKR 2,340 / PKR.500 / 1,500 PKR / 1500 Rs
    private val amountPatterns = listOf(
        Regex("""(?:rs\.?|pkr\.?|rupees)\s*([0-9][0-9,]*(?:\.[0-9]{1,2})?)""", RegexOption.IGNORE_CASE),
        Regex("""([0-9][0-9,]*(?:\.[0-9]{1,2})?)\s*(?:rs\.?|pkr|rupees)\b""", RegexOption.IGNORE_CASE)
    )

    private val senderPatterns = listOf(
        Regex("""\bfrom\s+([A-Za-z][A-Za-z .'\-]{1,36}?)(?=\s+(?:on|via|at|ref|tid|trx|tx|id|bal|balance|new|acc|account|with|has|your)\b|[.,;(\n]|$)""", RegexOption.IGNORE_CASE),
        Regex("""\bby\s+([A-Za-z][A-Za-z .'\-]{1,36}?)(?=\s+(?:on|via|at|ref|tid|trx|tx|id|bal|balance|new|into)\b|[.,;(\n]|$)""", RegexOption.IGNORE_CASE),
        Regex("""(?:^|\|\s*)([A-Za-z][A-Za-z .'\-]{1,28}?)\s+sent\s+you\b""", RegexOption.IGNORE_CASE)
    )

    private val receiverPatterns = listOf(
        Regex("""\bto\s+([A-Za-z][A-Za-z .'\-]{1,36}?)(?=\s+(?:on|via|at|ref|tid|trx|tx|id|bal|balance|new|acc|account|with|has)\b|[.,;(\n]|$)""", RegexOption.IGNORE_CASE)
    )

    private val referencePatterns = listOf(
        Regex("""\b(?:tid|trx\s*id|tx\s*id|trx|ref(?:\s*no\.?|\s*id)?|stan)\s*[:#\-]?\s*([A-Z0-9]{5,24})""", RegexOption.IGNORE_CASE)
    )

    fun parse(
        packageName: String,
        title: String,
        text: String
    ): ParsedPayment? {
        val combined = listOf(title.trim(), text.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" | ")
        if (combined.length < 6) return null

        val lowerPkg = packageName.lowercase(Locale.ROOT)
        val lowerText = combined.lowercase(Locale.ROOT)

        // Identify provider from package or text
        val provider = detectProvider(lowerPkg, lowerText) ?: return null

        // Skip OTPs, promos, failed messages
        if (ignoredPatterns.any { it.containsMatchIn(lowerText) }) return null

        // Determine incoming vs outgoing direction
        val direction = detectDirection(lowerText) ?: return null

        // Avoid picking "balance Rs. 10,000" instead of the actual transaction amount
        val textWithoutBalance = stripBalanceClause(combined)
        val amount = extractAmount(textWithoutBalance) ?: extractAmount(combined) ?: return null
        if (amount <= 0.0 || amount > 50_000_000.0) return null

        val party = extractPartyName(combined, direction)
        val refId = extractReferenceId(combined)

        return ParsedPayment(
            amount = amount,
            direction = direction,
            walletId = provider.id,
            walletName = provider.displayName,
            partyName = party,
            referenceId = refId,
            rawText = combined
        )
    }

    private fun detectProvider(lowerPkg: String, lowerText: String): WalletProvider? {
        // 1. Exact/substring match on official banking/wallet package name
        val byPackage = WalletRegistry.selectableAlertProviders.firstOrNull { provider ->
            provider.packageHints.any { hint -> lowerPkg.contains(hint) }
        }
        if (byPackage != null) return byPackage

        // 2. If notification comes from an SMS app, messaging app, or contains clear bank keywords
        val isSmsLike = WalletRegistry.smsAppPackages.any { lowerPkg.contains(it) } ||
            lowerPkg.contains("sms") || lowerPkg.contains("mms") || lowerPkg.contains("messag") ||
            lowerPkg.contains("bank") || lowerPkg.contains("pay") || lowerPkg.contains("wallet")

        // Prefer specific wallet/bank keywords before generic "raast"/"ibft"
        val specificProviders = WalletRegistry.selectableAlertProviders.filter { it.id != "raast" }
        val byKeyword = specificProviders.firstOrNull { provider ->
            provider.textKeywords.any { kw -> lowerText.contains(kw) }
        }
        if (byKeyword != null) {
            return if (isSmsLike || hasStrongPaymentSignal(lowerText)) byKeyword else byKeyword
        }

        // 3. Fallback to generic Raast / Bank QR when text looks strongly like a bank alert
        val raastProvider = WalletRegistry.findById("raast")
        if (raastProvider.textKeywords.any { lowerText.contains(it) }) {
            return raastProvider
        }

        return null
    }

    private fun hasStrongPaymentSignal(lowerText: String): Boolean {
        return (lowerText.contains("rs") || lowerText.contains("pkr")) &&
            (lowerText.contains("received") || lowerText.contains("credited") || lowerText.contains("debited"))
    }

    private fun detectDirection(lowerText: String): TxDirection? {
        // Handle "from X" + "sent you" or "received" carefully
        if (lowerText.contains("sent you") || lowerText.contains("you have received") || lowerText.contains("you received")) {
            return TxDirection.INCOMING
        }
        val inScore = incomingKeywords.count { lowerText.contains(it) }
        val outScore = outgoingKeywords.count { lowerText.contains(it) }

        return when {
            inScore > outScore -> TxDirection.INCOMING
            outScore > inScore -> TxDirection.OUTGOING
            inScore > 0 -> TxDirection.INCOMING
            else -> null
        }
    }

    private fun stripBalanceClause(input: String): String {
        return input.replace(
            Regex("""(?:new\s+|avail(?:able)?\s+|current\s+|updated\s+)?bal(?:ance)?\s*(?:is|:)?\s*(?:rs\.?|pkr\.?)?\s*[0-9][0-9,]*(?:\.[0-9]{1,2})?""", RegexOption.IGNORE_CASE),
            " "
        )
    }

    private fun extractAmount(text: String): Double? {
        for (pattern in amountPatterns) {
            val match = pattern.find(text)
            if (match != null) {
                val numeric = match.groupValues[1].replace(",", "").trim()
                val parsed = numeric.toDoubleOrNull()
                if (parsed != null && parsed > 0.0) return parsed
            }
        }
        return null
    }

    private fun extractPartyName(text: String, direction: TxDirection): String {
        val patterns = if (direction == TxDirection.INCOMING) senderPatterns else receiverPatterns
        val blockedNames = setOf(
            "jazzcash", "easypaisa", "sadapay", "nayapay", "upaisa", "meezan", "hbl", "ubl",
            "mcb", "raast", "your", "account", "bank", "wallet", "number", "mobile", "pk",
            "iban", "merchant", "app", "digikhata", "payvay", "online", "transfer"
        )
        for (pattern in patterns) {
            val match = pattern.find(text) ?: continue
            val cleaned = match.groupValues[1]
                .replace(Regex("""\s+"""), " ")
                .trim()
                .trimEnd('.', ',', ':', '-')
            val lower = cleaned.lowercase(Locale.ROOT)
            if (cleaned.length >= 2 && lower !in blockedNames && !cleaned.all { it.isDigit() }) {
                return cleaned
            }
        }
        return ""
    }

    private fun extractReferenceId(text: String): String {
        for (pattern in referencePatterns) {
            val match = pattern.find(text)
            if (match != null) return match.groupValues[1].trim()
        }
        return ""
    }
}
