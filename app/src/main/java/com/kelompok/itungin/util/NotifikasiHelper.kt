package com.kelompok.itungin.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.kelompok.itungin.R
import com.kelompok.itungin.ui.DetailBillActivity

object NotifikasiHelper {

    fun formatPesanPengingat(judul: String, namaBelumBayar: List<String>): String? {
        if (namaBelumBayar.isEmpty()) return null
        val daftarNama = when (namaBelumBayar.size) {
            1 -> namaBelumBayar[0]
            2 -> "${namaBelumBayar[0]} & ${namaBelumBayar[1]}"
            else -> {
                val awal = namaBelumBayar.dropLast(1).joinToString(", ")
                "$awal & ${namaBelumBayar.last()}"
            }
        }
        return "$judul: $daftarNama belum bayar"
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelId = context.getString(R.string.notif_channel_id)
            val channelName = context.getString(R.string.notif_channel_name)
            val channelDesc = context.getString(R.string.notif_channel_desc)

            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = channelDesc
            }

            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun kirimPengingat(
        context: Context,
        billId: Int,
        judul: String,
        namaBelumBayar: List<String>
    ): Boolean {
        val pesan = formatPesanPengingat(judul, namaBelumBayar) ?: return false
        if (!hasNotificationPermission(context)) return false

        ensureChannel(context)

        val detailIntent = Intent(context, DetailBillActivity::class.java).apply {
            putExtra(DetailBillActivity.EXTRA_BILL_ID, billId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            billId,
            detailIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(
            context,
            context.getString(R.string.notif_channel_id)
        )
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.notif_title))
            .setContentText(pesan)
            .setStyle(NotificationCompat.BigTextStyle().bigText(pesan))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(billId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }
}
