package com.awaazpay.soundbox.data

import androidx.compose.ui.graphics.Color

data class WalletProvider(
    val id: String,
    val displayName: String,
    val shortName: String,
    val urduName: String,
    val category: String, // "Wallet", "Bank", "QR / Other", "Cash"
    val colorHex: Long,
    val packageHints: List<String>,
    val textKeywords: List<String>,
    val defaultEnabled: Boolean = true
) {
    val color: Color get() = Color(colorHex)
}

object WalletRegistry {
    val providers: List<WalletProvider> = listOf(
        WalletProvider(
            id = "jazzcash",
            displayName = "JazzCash",
            shortName = "JC",
            urduName = "جاز کیش",
            category = "Wallet",
            colorHex = 0xFFD32F2F,
            packageHints = listOf("com.techlogix.mobilinkcustomer", "com.jazz.jazzcash"),
            textKeywords = listOf("jazzcash", "jazz cash", "8558", "mobilink microfinance")
        ),
        WalletProvider(
            id = "jazzcash_business",
            displayName = "JazzCash Business / QR",
            shortName = "JCB",
            urduName = "جاز کیش بزنس",
            category = "QR / Other",
            colorHex = 0xFFB71C1C,
            packageHints = listOf("com.jazz.jazzcashbusiness", "com.techlogix.mobilinkmerchant"),
            textKeywords = listOf("jazzcash business", "jc business", "qr payment received", "till id", "merchant qr")
        ),
        WalletProvider(
            id = "easypaisa",
            displayName = "Easypaisa",
            shortName = "EP",
            urduName = "ایزی پیسہ",
            category = "Wallet",
            colorHex = 0xFF00A651,
            packageHints = listOf("pk.com.telenor.phoenix", "com.easypaisa"),
            textKeywords = listOf("easypaisa", "easy paisa", "3737", "telenor microfinance")
        ),
        WalletProvider(
            id = "sadapay",
            displayName = "SadaPay",
            shortName = "SP",
            urduName = "سدا پے",
            category = "Wallet",
            colorHex = 0xFF00BFA5,
            packageHints = listOf("com.sadapay.app"),
            textKeywords = listOf("sadapay", "sada pay")
        ),
        WalletProvider(
            id = "nayapay",
            displayName = "NayaPay",
            shortName = "NP",
            urduName = "نیا پے",
            category = "Wallet",
            colorHex = 0xFFFF6D00,
            packageHints = listOf("com.nayapay.app"),
            textKeywords = listOf("nayapay", "naya pay")
        ),
        WalletProvider(
            id = "upaisa",
            displayName = "UPaisa",
            shortName = "UP",
            urduName = "یو پیسہ",
            category = "Wallet",
            colorHex = 0xFFEF6C00,
            packageHints = listOf("com.ufone.upaisa", "pk.com.ufone.upaisa"),
            textKeywords = listOf("upaisa", "u paisa", "u microfinance")
        ),
        WalletProvider(
            id = "digikhata",
            displayName = "DigiKhata / PayVay",
            shortName = "DK",
            urduName = "ڈیجی کھاتہ",
            category = "QR / Other",
            colorHex = 0xFF6A1B9A,
            packageHints = listOf("com.digikhata", "com.payvay"),
            textKeywords = listOf("digikhata", "digi khata", "payvay", "mobilink dost", "dost bank")
        ),
        WalletProvider(
            id = "meezan",
            displayName = "Meezan Bank",
            shortName = "MZ",
            urduName = "میزان بینک",
            category = "Bank",
            colorHex = 0xFF5E2B86,
            packageHints = listOf("com.meezan", "invo.meezan"),
            textKeywords = listOf("meezan", "mbl alert", "meezan bank")
        ),
        WalletProvider(
            id = "hbl",
            displayName = "HBL (Habib Bank)",
            shortName = "HBL",
            urduName = "ایچ بی ایل",
            category = "Bank",
            colorHex = 0xFF007A5E,
            packageHints = listOf("com.hbl.android.hblmobilebanking", "com.konnect.hbl", "pk.com.hbl"),
            textKeywords = listOf("hbl", "habib bank", "konnect by hbl")
        ),
        WalletProvider(
            id = "ubl",
            displayName = "UBL Digital",
            shortName = "UBL",
            urduName = "یو بی ایل",
            category = "Bank",
            colorHex = 0xFF0067B1,
            packageHints = listOf("app.com.brd", "com.ubl"),
            textKeywords = listOf("ubl", "united bank", "ubl digital")
        ),
        WalletProvider(
            id = "mcb",
            displayName = "MCB Bank",
            shortName = "MCB",
            urduName = "ایم سی بی",
            category = "Bank",
            colorHex = 0xFF1A237E,
            packageHints = listOf("com.mcb", "com.mcbmobile"),
            textKeywords = listOf("mcb", "muslim commercial", "mcb live")
        ),
        WalletProvider(
            id = "allied",
            displayName = "Allied Bank (ABL)",
            shortName = "ABL",
            urduName = "الائیڈ بینک",
            category = "Bank",
            colorHex = 0xFF1565C0,
            packageHints = listOf("com.abl", "pk.com.abl"),
            textKeywords = listOf("allied bank", "myabl", "abl alert")
        ),
        WalletProvider(
            id = "askari",
            displayName = "Askari Bank",
            shortName = "AKB",
            urduName = "عسکری بینک",
            category = "Bank",
            colorHex = 0xFF0277BD,
            packageHints = listOf("com.askari", "pk.com.askari"),
            textKeywords = listOf("askari", "akbl")
        ),
        WalletProvider(
            id = "alhabib",
            displayName = "Bank Al Habib",
            shortName = "BAH",
            urduName = "بینک الحبیب",
            category = "Bank",
            colorHex = 0xFF00695C,
            packageHints = listOf("com.bahl", "pk.com.bankalhabib"),
            textKeywords = listOf("bank al habib", "al habib", "bahl")
        ),
        WalletProvider(
            id = "faysal",
            displayName = "Faysal Bank",
            shortName = "FBL",
            urduName = "فیصل بینک",
            category = "Bank",
            colorHex = 0xFF283593,
            packageHints = listOf("com.faysalbank", "com.fbl"),
            textKeywords = listOf("faysal bank", "fbl", "faysal digibank")
        ),
        WalletProvider(
            id = "soneri",
            displayName = "Soneri Bank",
            shortName = "SNB",
            urduName = "سونیری بینک",
            category = "Bank",
            colorHex = 0xFFC62828,
            packageHints = listOf("com.soneribank", "com.soneri"),
            textKeywords = listOf("soneri bank", "soneri")
        ),
        WalletProvider(
            id = "dib",
            displayName = "Dubai Islamic Bank",
            shortName = "DIB",
            urduName = "دبئی اسلامک بینک",
            category = "Bank",
            colorHex = 0xFF00838F,
            packageHints = listOf("com.dib", "pk.com.dibpak"),
            textKeywords = listOf("dubai islamic", "dibpak", "dib ")
        ),
        WalletProvider(
            id = "raast",
            displayName = "Raast / Bank QR",
            shortName = "RST",
            urduName = "راست پیمنٹ",
            category = "QR / Other",
            colorHex = 0xFF2E7D32,
            packageHints = emptyList(),
            textKeywords = listOf("raast", "ibft", "qr payment")
        ),
        WalletProvider(
            id = "cash",
            displayName = "Cash (Manual)",
            shortName = "PKR",
            urduName = "نقد رقم",
            category = "Cash",
            colorHex = 0xFF5D4037,
            packageHints = emptyList(),
            textKeywords = emptyList()
        )
    )

    private val byId = providers.associateBy { it.id }

    fun findById(id: String): WalletProvider =
        byId[id] ?: WalletProvider(
            id = "other",
            displayName = "Bank / Wallet",
            shortName = "BNK",
            urduName = "بینک",
            category = "Bank",
            colorHex = 0xFF455A64,
            packageHints = emptyList(),
            textKeywords = emptyList()
        )

    val selectableAlertProviders: List<WalletProvider>
        get() = providers.filter { it.id != "cash" }

    val smsAppPackages: Set<String> = setOf(
        "com.google.android.apps.messaging",
        "com.samsung.android.messaging",
        "com.android.mms",
        "com.coloros.sms",
        "com.oplus.messaging",
        "com.miui.sms",
        "com.transsion.sms",
        "com.android.messaging",
        "org.thoughtcrime.securesms",
        "com.whatsapp",
        "com.whatsapp.w4b"
    )
}
