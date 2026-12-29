# AwaazPay — Payment Soundbox & Daily Hisaab (Android)

An independent, offline-first, **100% FREE A-to-Z** Android payment soundbox and daily Hisaab app built for Pakistani shopkeepers using **Kotlin**, **Jetpack Compose**, **Room**, **NotificationListenerService**, **Android TextToSpeech**, **PdfDocument**, and **ZXing QR**.

> **Sponsored by:** Zahid Mobile Zone, Mola Khan Sarai — Call / WhatsApp: `0323-9794936`

## Download Installable Android APK (100% Free)
**[⬇️ Download AwaazPay-v1.1.0-Free.apk (Latest — with Admin Panel)](https://github.com/zahidmsd629-a11y/awaazpay/raw/main/releases/AwaazPay-v1.1.0-Free.apk)**

- Android 7.0+ (API 24–35)
- Signed installable APK (`com.awaazpay.soundbox` v1.1.0, versionCode 2)
- Previous build: [AwaazPay-v1.0.0-Free.apk](https://github.com/zahidmsd629-a11y/awaazpay/raw/main/releases/AwaazPay-v1.0.0-Free.apk)

## Admin Panel (Manage Ads, Broadcast Notices & Updates)
- **Web Admin Panel:** Open `admin/index.html` (or enable GitHub Pages on `main`) to edit Sponsor Ads, per-screen placements, Broadcast Offer Banner, Free Badge, and APK updates — then push directly to `config/app-config.json`.
- **In-App Admin Panel:** Inside AwaazPay → **Settings → Admin Panel** (default PIN: `0323`, changeable inside the panel) with live preview, GitHub sync, JSON share, and reset defaults.
- **Live Remote Config URL:** `https://raw.githubusercontent.com/zahidmsd629-a11y/awaazpay/main/config/app-config.json`

## 100% Free A-to-Z (No Paid Mode, No Monthly Limits)
- **Unlimited Voice Alerts** (Urdu, Roman Urdu, English) with offline synthesized dual-tone soundbox chime & Volume Boost
- **18+ Pakistani Wallets & Banks**: JazzCash, JazzCash Business / QR, Easypaisa, SadaPay, NayaPay, UPaisa, DigiKhata / PayVay, Meezan Bank, HBL, UBL, MCB, Allied Bank (ABL), Askari Bank, Bank Al Habib, Faysal Bank, Soneri Bank, Dubai Islamic Bank, Raast / Bank QR
- **Smart Deduplication** (skips duplicate app + SMS alerts within 90 seconds) & OTP/Promo/Failed alert filtering
- **Payment Guard** foreground service for Android 14/15/16 reliability
- **Daily Hisaab Ledger** with Date/Direction/Search filters, wallet-by-wallet breakdown bars, Manual Entry, Test Alert Simulator, and Receipt Replay
- **PDF Report Export** (free, shareable via WhatsApp or save as PDF)
- **Home Screen Widget** showing today's total received, alert count, and latest payment
- **Counter Phone Link (QR + Local Wi-Fi)** to mirror spoken alerts to a second phone on the same shop Wi-Fi with zero cloud servers
- **In-App Advertising Placements** for **Zahid Mobile Zone • Mola Khan Sarai • 0323-9794936** (tappable Call & WhatsApp buttons)

## Install on Android
Download the compiled `.apk` file, open it on your Android phone, allow *Install unknown apps* if prompted, then:
1. Open **AwaazPay**
2. Enable **Notification Access**
3. Disable **Battery Optimization** (recommended for Android 14/15+)
4. Tap **Test Alert** to hear your first Urdu/English payment announcement!

## Build From Source
```bash
gradle :app:testDebugUnitTest :app:assembleRelease
```
Output APK: `app/build/outputs/apk/release/app-release.apk`
