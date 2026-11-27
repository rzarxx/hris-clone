package id.albahjah.hris.ui

import androidx.compose.foundation.background
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.albahjah.hris.BuildConfig
import id.albahjah.hris.data.AppVersion
import id.albahjah.hris.data.AttendanceRecord
import id.albahjah.hris.data.Me
import id.albahjah.hris.data.MyAnnouncement
import id.albahjah.hris.data.PURPOSE_FACE_ENROLL
import id.albahjah.hris.data.PayslipSummary
import id.albahjah.hris.data.durationText
import java.time.ZonedDateTime

/**
 * Beranda (Clean Minimalist): sapaan, satu kartu presensi hari ini dengan satu tombol besar
 * (MASTER.md §10.2), pengumuman, lalu akses cepat. Muat ulang lewat tarik layar.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun HomeContent(
    me: Me,
    today: AttendanceRecord?,
    now: ZonedDateTime,
    refreshing: Boolean,
    crash: String?,
    onCopyCrash: () -> Unit,
    onDismissCrash: () -> Unit,
    onCapture: (String) -> Unit,
    onHistory: () -> Unit,
    onRefresh: () -> Unit,
    onLogout: () -> Unit,
    pendingApprovals: Int = 0,
    onRequests: () -> Unit = {},
    announcements: List<MyAnnouncement> = emptyList(),
    onAnnouncement: (MyAnnouncement) -> Unit = {},
    onAnnouncements: () -> Unit = {},
    onPayslip: () -> Unit = {},
    footer: String? = null,
    offlineSince: Long? = null,
    update: AppVersion? = null,
    onUpdate: () -> Unit = {},
    /** Slip terbaru yang belum dibuka (D68); null bila tidak ada. */
    newPayslip: PayslipSummary? = null,
    unreadPayslips: Int = 0,
    onOpenPayslip: (PayslipSummary) -> Unit = {},
) {
    StatusBarIcons(dark = true)
    val ready = me.deviceStatus == "approved" && !me.mustChangePassword
    val unread = announcements.count { it.readAt == null }

    Column(
        Modifier.fillMaxSize().ambientCanvas().verticalScroll(rememberScrollState()).statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = bottomContentSpace(20.dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(ContentWidth.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("${greeting(now)},", style = figmaText(14, color = Hc.InkSoft))
                Text(titleCaseName(me.fullName), style = figmaText(22, FontWeight.Bold, tracking = -0.2f).copy(lineHeight = 28.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    listOfNotNull(me.position, me.subdivision.name).joinToString(" · ").ifBlank { "Pejuang Yayasan" },
                    style = figmaText(13, color = Hc.InkSoft), maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
            Avatar(me.fullName, size = 48.dp, photo = LocalMyPhoto.current)
        }

        if (crash != null) CrashNotice(crash, onCopyCrash, onDismissCrash)
        if (update != null) {
            // Versi baru tersedia (D63); aplikasi tetap bisa dipakai sampai diperbarui.
            StatusBanner(
                Tone.Info,
                Icons.Filled.Refresh,
                "Versi baru tersedia",
                listOfNotNull(
                    "Versi ${update.latestName} siap dipasang.",
                    update.notes.lineSequence().firstOrNull { it.isNotBlank() },
                ).joinToString(" "),
            ) { BannerAction("Perbarui", enabled = true, onClick = onUpdate) }
        }
        if (offlineSince != null) {
            // Sesi tetap tersimpan saat internet putus (D62); data yang tampil adalah salinan terakhir.
            StatusBanner(
                Tone.Warning,
                Icons.Filled.Warning,
                "Mode offline",
                "Menampilkan data terakhir ${offlineSinceText(offlineSince, now)}. Presensi dan pengajuan memerlukan internet.",
            ) { BannerAction("Coba lagi", enabled = !refreshing, onClick = onRefresh) }
        }
        when (me.deviceStatus) {
            "approved" -> {}
            "pending" -> StatusBanner(Tone.Warning, HrisIcons.Smartphone, "HP menunggu persetujuan", "SDM perlu menyetujui HP ini sebelum Anda bisa presensi. Tarik layar ke bawah setelah disetujui.")
            else -> StatusBanner(Tone.Danger, HrisIcons.Smartphone, "HP tidak aktif", "HP ini sudah tidak terdaftar. Silakan hubungi SDM.")
        }
        if (me.mustChangePassword) StatusBanner(Tone.Warning, Icons.Filled.Lock, "Ganti kata sandi dulu", "Buka menu Profil, lalu pilih Ganti kata sandi.")
        if (!me.faceEnrolled) {
            StatusBanner(Tone.Info, HrisIcons.FaceScan, "Daftarkan wajah Anda", "Sekali saja, di lokasi kantor, sebelum presensi pertama.") {
                BannerAction("Daftarkan sekarang", enabled = ready) { onCapture(PURPOSE_FACE_ENROLL) }
            }
        }

        TodayCard(me, today, now, onCapture)

        if (newPayslip != null) {
            // Pengganti notifikasi push: tampil sampai slipnya dibuka (D68).
            StatusBanner(
                Tone.Success,
                FigmaIcons.NavReceipt,
                "Slip ubar ${periodName(newPayslip.year, newPayslip.month)} sudah terbit",
                "Lihat rinciannya dan unduh PDF di tab Slip.",
            ) { BannerAction("Lihat slip", enabled = true) { onOpenPayslip(newPayslip) } }
        }

        // Banner tampil sampai berakhir; yang belum dibaca lebih dulu (urutan dari server).
        val visibleAnnouncements = announcements.filter { it.type == "banner" }.take(2)
        if (visibleAnnouncements.isNotEmpty()) {
            Text("INFORMASI DARI SDM", style = figmaText(11, FontWeight.Bold, Hc.InkSoft, tracking = 0.8f), modifier = Modifier.padding(start = 4.dp, top = 4.dp))
        }
        visibleAnnouncements.forEach { AnnouncementBanner(it, onClick = { onAnnouncement(it) }) }

        Text("Akses cepat", style = figmaText(16, FontWeight.SemiBold), modifier = Modifier.padding(start = 4.dp, top = 4.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickTile(HrisIcons.History, "Riwayat presensi", "31 hari terakhir", 0, Modifier.weight(1f).fillMaxHeight(), onHistory)
                QuickTile(FigmaIcons.NavNote, "Cuti dan izin", if (pendingApprovals > 0) "Menunggu keputusan Anda" else "Ajukan dan pantau", pendingApprovals, Modifier.weight(1f).fillMaxHeight(), onRequests)
            }
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickTile(FigmaIcons.MessageText, "Pengumuman", if (unread > 0) "Ada yang belum dibaca" else "Informasi dari SDM", unread, Modifier.weight(1f).fillMaxHeight(), onAnnouncements)
                QuickTile(FigmaIcons.NavReceipt, "Slip ubar", if (unreadPayslips > 0) "Slip baru terbit" else "Rincian per periode", unreadPayslips, Modifier.weight(1f).fillMaxHeight(), onPayslip)
            }
        }

        AppFooter(footer, version = BuildConfig.VERSION_NAME)
      }
    }
}

/** Kartu utama Beranda: status hari ini, jam masuk dan pulang, dan satu tombol presensi. */
@Composable
private fun TodayCard(me: Me, today: AttendanceRecord?, now: ZonedDateTime, onCapture: (String) -> Unit) {
    val (statusText, _) = statusLabel(today?.status)
    val action = clockAction(me, today)
    val actionAvailable = action.purpose != null
    val activeShift = today?.clockInAt != null && today.clockOutAt == null
    FigmaCard(gap = 16.dp) {
        // Header berkontras tinggi menjadikan status kerja fokus utama Beranda.
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Hc.BrandDeep).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("RINGKASAN HARI INI", style = figmaText(10, FontWeight.Bold, Color.White.copy(alpha = 0.72f), tracking = 1.1f))
                    Text(longDateLabel(now.toLocalDate()), style = figmaText(13, FontWeight.Medium, Color.White.copy(alpha = 0.9f)))
                }
                Row(
                    Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.13f)).padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    if (activeShift) PulsingStatusDot()
                    Text(statusText, style = figmaText(12, FontWeight.Bold, Color.White))
                }
            }

            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    when {
                        activeShift -> "Hari kerja berjalan"
                        today?.clockOutAt != null -> "Presensi selesai"
                        today?.clockInAt != null -> "Presensi tercatat"
                        today?.status == "leave" -> "Hari istirahat"
                        else -> "Mulai hari kerja Anda"
                    },
                    style = figmaText(20, FontWeight.Bold, Color.White, lineHeight = 1.2f, tracking = -0.3f),
                    modifier = Modifier.weight(1f),
                )
                if (today?.clockInAt != null) {
                    Text(workModeLabel(today.workMode), style = figmaText(11, FontWeight.SemiBold, Color.White), modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.14f)).padding(horizontal = 10.dp, vertical = 6.dp))
                }
            }

            Text(
                when {
                    activeShift -> "Presensi masuk ${wibTime(today?.clockInAt)} WIB · jangan lupa catat waktu pulang."
                    today?.clockOutAt != null -> "Masuk ${wibTime(today.clockInAt)} · pulang ${wibTime(today.clockOutAt)} WIB."
                    today?.status == "leave" -> "Jadwal cuti atau izin Anda sudah tercatat untuk hari ini."
                    else -> "Catat kehadiran dengan verifikasi wajah dan lokasi."
                },
                style = figmaText(12, FontWeight.Medium, Color.White.copy(alpha = 0.8f), lineHeight = 1.4f),
            )
        }

        Text("WAKTU KERJA", style = figmaText(10, FontWeight.Bold, Hc.InkSoft, tracking = 1f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TimeTile("Masuk", wibTime(today?.clockInAt), Modifier.weight(1f))
            TimeTile("Pulang", wibTime(today?.clockOutAt), Modifier.weight(1f))
        }
        if (today?.clockInAt != null) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Hc.Field).padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(FigmaIcons.ClockBold, contentDescription = null, tint = Hc.BrandDeep, modifier = Modifier.size(17.dp))
                Text(if (activeShift) "Sedang bekerja" else "Total jam kerja", style = figmaText(12, FontWeight.SemiBold, Hc.InkSoft), modifier = Modifier.weight(1f))
                androidx.compose.animation.AnimatedContent(
                    targetState = durationLabel(workedMinutesOf(today, now)),
                    label = "durasi kerja hari ini",
                ) { duration -> Text(duration, style = figmaText(14, FontWeight.Bold, Hc.Ink)) }
            }
        }

        if (today?.clockInAt == null && action.purpose != null) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Hc.BrandSoft).padding(13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                SoftIconTile(FigmaIcons.LocationTick, 38.dp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Verifikasi sebelum tersimpan", style = figmaText(12, FontWeight.Bold, Hc.BrandDeep))
                    Text("Lokasi dan wajah diperiksa saat Anda presensi.", style = figmaText(11, color = Hc.InkSoft, lineHeight = 1.35f))
                }
            }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(FigmaIcons.LocationTick, contentDescription = null, tint = Hc.BrandDeep, modifier = Modifier.size(16.dp))
                Text(
                    today?.locationName ?: today?.let { workModeLabel(it.workMode) } ?: "Belum ada presensi hari ini",
                    style = figmaText(12, FontWeight.Medium, Hc.InkSoft),
                    modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                today?.takeIf { it.lateMinutes > 0 }?.let { StatusChip("Telat ${durationText(it.lateMinutes)}", Tone.Warning) }
            }
        }

        SlideToAction(action.label, enabled = action.purpose != null) { action.purpose?.let(onCapture) }
        if (action.note != null) {
            Text(action.note, style = figmaText(12, if (actionAvailable) FontWeight.Medium else FontWeight.Normal, color = if (actionAvailable) Hc.BrandDeep else Hc.InkSoft, lineHeight = 1.4f), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun TimeTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(Hc.Field).padding(horizontal = 16.dp, vertical = 14.dp)
            .semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(label, style = figmaText(12, FontWeight.Medium, Hc.InkSoft))
        Text(value, style = figmaText(24, FontWeight.Bold, if (value == "--:--") Hc.InkMuted else Hc.Ink, tracking = -0.3f).copy(lineHeight = 30.sp))
    }
}

@Composable
private fun PulsingStatusDot() {
    val pulse = rememberInfiniteTransition(label = "status presensi")
    val scale by pulse.animateFloat(0.84f, 1.2f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "denyut")
    val alpha by pulse.animateFloat(0.62f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "denyut alpha")
    Box(
        Modifier.size(8.dp).graphicsLayer { scaleX = scale; scaleY = scale; this.alpha = alpha }
            .clip(CircleShape).background(Hc.BrandBright),
    )
}

private fun titleCaseName(value: String): String = value.trim().split(Regex("\\s+")).joinToString(" ") { word ->
    word.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
}

/** Ubin akses cepat: ikon mint, judul, keterangan, dan jumlah bila ada yang menunggu. */
@Composable
private fun QuickTile(icon: ImageVector, title: String, subtitle: String, count: Int, modifier: Modifier, onClick: () -> Unit) {
    TactileWrapper(
        modifier
            .heightIn(min = 112.dp)
            .softShadow(CardShape, 12.dp)
            .clip(CardShape)
            .background(Color.White.copy(alpha = 0.78f))
            .border(1.dp, Color.White.copy(alpha = 0.9f), CardShape)
            .semantics { contentDescription = if (count > 0) "$title, $count menunggu" else title }
            .padding(16.dp),
        onClick = onClick,
    ) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                SoftIconTile(icon, 40.dp)
                Box(Modifier.weight(1f), contentAlignment = Alignment.TopEnd) { if (count > 0) CountPill(count) }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = figmaText(14, FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = figmaText(12, color = Hc.InkSoft, lineHeight = 1.35f), maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun BannerAction(text: String, enabled: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = ControlShape,
        color = if (enabled) Tone.Info.content else Hc.Line,
        modifier = Modifier.alpha(if (enabled) 1f else 0.7f),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) Color.White else Hc.InkMuted,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        )
    }
}
