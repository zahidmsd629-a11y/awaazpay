package com.awaazpay.soundbox.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.awaazpay.soundbox.data.AnnouncementConfig
import com.awaazpay.soundbox.data.RemoteAppConfig
import com.awaazpay.soundbox.data.SponsorConfig
import com.awaazpay.soundbox.data.UpdateConfig
import com.awaazpay.soundbox.ui.theme.CardBorder
import com.awaazpay.soundbox.ui.theme.EmeraldDark
import com.awaazpay.soundbox.ui.theme.EmeraldPrimary
import com.awaazpay.soundbox.ui.theme.EmeraldSoft
import com.awaazpay.soundbox.ui.theme.ExpenseRed
import com.awaazpay.soundbox.ui.theme.ExpenseSoft
import com.awaazpay.soundbox.ui.theme.GoldAccent
import com.awaazpay.soundbox.ui.theme.GoldSoft
import com.awaazpay.soundbox.ui.theme.InkDark
import com.awaazpay.soundbox.ui.theme.InkMuted

val LocalRemoteConfig = compositionLocalOf { RemoteAppConfig() }

object SponsorActions {
    fun dial(context: Context, sponsor: SponsorConfig) {
        val raw = sponsor.phoneRaw.ifBlank { sponsor.phoneDisplay.filter(Char::isDigit) }
        runCatching {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$raw")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openWhatsApp(context: Context, sponsor: SponsorConfig) {
        val e164 = sponsor.whatsappE164.ifBlank { "923239794936" }
        runCatching {
            val text = Uri.encode("Assalam-o-Alaikum ${sponsor.shopName}! AwaazPay app se contact kar raha hoon.")
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$e164?text=$text")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            dial(context, sponsor)
        }
    }

    fun openUrl(context: Context, url: String) {
        if (url.isBlank()) return
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}

@Composable
fun FreeForeverBanner(modifier: Modifier = Modifier) {
    val cfg = LocalRemoteConfig.current.freeBadge
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = EmeraldSoft,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(EmeraldPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.AllInclusive,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = cfg.title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = EmeraldDark
                )
                Text(
                    text = cfg.subtitle,
                    fontSize = 10.5.sp,
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun AnnouncementBanner(
    announcement: AnnouncementConfig = LocalRemoteConfig.current.announcement,
    sponsor: SponsorConfig = LocalRemoteConfig.current.sponsor,
    modifier: Modifier = Modifier
) {
    if (!announcement.enabled || (announcement.title.isBlank() && announcement.message.isBlank())) return
    val context = LocalContext.current

    val (bg, border, titleColor, bodyColor, btnColor) = when (announcement.type) {
        "urgent" -> listOf(ExpenseSoft, ExpenseRed.copy(alpha = 0.55f), Color(0xFF7F1D1D), ExpenseRed, ExpenseRed)
        "info" -> listOf(EmeraldSoft, EmeraldPrimary.copy(alpha = 0.45f), EmeraldDark, EmeraldPrimary, EmeraldPrimary)
        else -> listOf(GoldSoft, GoldAccent.copy(alpha = 0.6f), Color(0xFF5D4300), Color(0xFF6B520F), EmeraldPrimary)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = bg as Color,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, border as Color)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Campaign, contentDescription = null, tint = titleColor as Color, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(7.dp))
                Text(announcement.title, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = titleColor)
            }
            if (announcement.message.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(announcement.message, fontSize = 12.sp, color = bodyColor as Color, lineHeight = 17.sp)
            }
            if (announcement.ctaAction != "none" && announcement.ctaLabel.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (announcement.ctaAction == "call") SponsorActions.dial(context, sponsor)
                        else SponsorActions.openWhatsApp(context, sponsor)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = btnColor as Color),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(announcement.ctaLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun UpdateAvailableBanner(
    currentVersionCode: Int,
    update: UpdateConfig = LocalRemoteConfig.current.update,
    modifier: Modifier = Modifier
) {
    if (update.latestVersionCode <= currentVersionCode || update.apkDownloadUrl.isBlank()) return
    val context = LocalContext.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color(0xFFEFF6FF),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFF2563EB).copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = Color(0xFF1D4ED8))
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Update Available: v${update.latestVersionName}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E3A8A))
                if (update.releaseNotes.isNotBlank()) {
                    Text(update.releaseNotes, fontSize = 11.sp, color = Color(0xFF1E40AF), maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = { SponsorActions.openUrl(context, update.apkDownloadUrl) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Update", fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun SponsorAdCard(
    modifier: Modifier = Modifier,
    headline: String? = null,
    sponsor: SponsorConfig = LocalRemoteConfig.current.sponsor
) {
    if (!sponsor.enabled) return
    val context = LocalContext.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.7f)),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFFFFFCF2), Color(0xFFF3FBF7))
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(EmeraldPrimary, EmeraldDark))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Storefront,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(GoldSoft)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = (headline ?: sponsor.headline).uppercase(),
                            color = Color(0xFF8A6500),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = sponsor.shopName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldDark
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "${sponsor.location}  •  ${sponsor.phoneDisplay}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = InkDark
                        )
                    }
                }
            }

            if (sponsor.tagline.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(text = sponsor.tagline, fontSize = 11.5.sp, color = InkMuted)
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { SponsorActions.dial(context, sponsor) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Call Now", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { SponsorActions.openWhatsApp(context, sponsor) },
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.2.dp, Color(0xFF16A34A)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF15803D)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SponsorCompactStrip(
    modifier: Modifier = Modifier,
    sponsor: SponsorConfig = LocalRemoteConfig.current.sponsor
) {
    if (!sponsor.enabled) return
    val context = LocalContext.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable { SponsorActions.dial(context, sponsor) },
        color = GoldSoft,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Rounded.Storefront,
                contentDescription = null,
                tint = Color(0xFF8A6500),
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(9.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${sponsor.shopName} • ${sponsor.location}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5D4300),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Call / WhatsApp: ${sponsor.phoneDisplay}",
                    fontSize = 11.sp,
                    color = Color(0xFF7B5D10)
                )
            }
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(EmeraldPrimary)
                    .clickable { SponsorActions.dial(context, sponsor) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Call, contentDescription = "Call", tint = Color.White, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF16A34A))
                    .clickable { SponsorActions.openWhatsApp(context, sponsor) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = "WhatsApp", tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun SponsorMiniFooter(
    modifier: Modifier = Modifier,
    sponsor: SponsorConfig = LocalRemoteConfig.current.sponsor
) {
    if (!sponsor.enabled || !sponsor.showOnReceipt) return
    val context = LocalContext.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable { SponsorActions.dial(context, sponsor) },
        color = Color(0xFFF3F6F4),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Text(
            text = "Free App by ${sponsor.shopName}, ${sponsor.location} • ${sponsor.phoneDisplay}",
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = InkMuted,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
        )
    }
}
