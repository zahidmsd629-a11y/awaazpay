package com.awaazpay.soundbox.parser

import com.awaazpay.soundbox.data.TxDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class PaymentNotificationParserTest {

    @Test
    fun parsesJazzCashIncomingSms() {
        val result = PaymentNotificationParser.parse(
            packageName = "com.google.android.apps.messaging",
            title = "8558",
            text = "Rs. 1,500.00 received from Muhammad Ali on JazzCash. New Balance Rs. 12,400.00. TID: 0928374651."
        )
        assertNotNull(result)
        assertEquals("jazzcash", result!!.walletId)
        assertEquals(TxDirection.INCOMING, result.direction)
        assertEquals(1500.0, result.amount, 0.01)
        assertEquals("Muhammad Ali", result.partyName)
        assertEquals("0928374651", result.referenceId)
    }

    @Test
    fun parsesEasypaisaAppNotification() {
        val result = PaymentNotificationParser.parse(
            packageName = "pk.com.telenor.phoenix",
            title = "Money Received",
            text = "You have received Rs. 750 from Ayesha Khan via Easypaisa. Trx ID: 12345678."
        )
        assertNotNull(result)
        assertEquals("easypaisa", result!!.walletId)
        assertEquals(TxDirection.INCOMING, result.direction)
        assertEquals(750.0, result.amount, 0.01)
        assertEquals("Ayesha Khan", result.partyName)
        assertEquals("12345678", result.referenceId)
    }

    @Test
    fun parsesSadaPayIncomingNotification() {
        val result = PaymentNotificationParser.parse(
            packageName = "com.sadapay.app",
            title = "SadaPay",
            text = "Ahmed Raza sent you Rs. 2,300"
        )
        assertNotNull(result)
        assertEquals("sadapay", result!!.walletId)
        assertEquals(TxDirection.INCOMING, result.direction)
        assertEquals(2300.0, result.amount, 0.01)
        assertEquals("Ahmed Raza", result.partyName)
    }

    @Test
    fun parsesMeezanBankAlertIgnoringBalance() {
        val result = PaymentNotificationParser.parse(
            packageName = "com.android.mms",
            title = "Meezan Bank",
            text = "Dear Customer, your Meezan Bank account has been credited with PKR 15,000.00 from Usman Tariq. Avail Bal PKR 245,000.00."
        )
        assertNotNull(result)
        assertEquals("meezan", result!!.walletId)
        assertEquals(TxDirection.INCOMING, result.direction)
        assertEquals(15000.0, result.amount, 0.01)
        assertEquals("Usman Tariq", result.partyName)
    }

    @Test
    fun parsesOutgoingBankDebit() {
        val result = PaymentNotificationParser.parse(
            packageName = "com.hbl.android.hblmobilebanking",
            title = "HBL Alert",
            text = "PKR 4,000 debited from your HBL account paid to K-Electric. Ref: HBL998877"
        )
        assertNotNull(result)
        assertEquals("hbl", result!!.walletId)
        assertEquals(TxDirection.OUTGOING, result.direction)
        assertEquals(4000.0, result.amount, 0.01)
    }

    @Test
    fun rejectsOtpAndPromoMessages() {
        val otp = PaymentNotificationParser.parse(
            packageName = "com.google.android.apps.messaging",
            title = "Easypaisa",
            text = "Your OTP verification code is 482910. Never share with anyone."
        )
        assertNull(otp)

        val promo = PaymentNotificationParser.parse(
            packageName = "com.techlogix.mobilinkcustomer",
            title = "JazzCash Offer",
            text = "Get Rs. 500 cashback offer when you subscribe to our weekly bundle!"
        )
        assertNull(promo)

        val failed = PaymentNotificationParser.parse(
            packageName = "com.nayapay.app",
            title = "NayaPay",
            text = "Payment of Rs. 1,200 failed due to insufficient balance."
        )
        assertNull(failed)
    }
}
