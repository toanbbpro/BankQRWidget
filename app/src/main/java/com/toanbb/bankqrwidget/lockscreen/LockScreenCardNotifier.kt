package com.toanbb.bankqrwidget.lockscreen

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.toanbb.bankqrwidget.QrWidgetApp
import com.toanbb.bankqrwidget.R
import com.toanbb.bankqrwidget.data.BankCatalog
import com.toanbb.bankqrwidget.domain.logic.LockScreenResolver
import com.toanbb.bankqrwidget.domain.model.BankAccount
import com.toanbb.bankqrwidget.domain.model.QrSource
import com.toanbb.bankqrwidget.ui.i18n.AppStringsResolver
import com.toanbb.bankqrwidget.ui.viewer.QrViewerActivity

object LockScreenCardNotifier {
    const val CHANNEL_ID = "lockscreen_qr_card"
    const val NOTIFICATION_ID = 9101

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

    @SuppressLint("MissingPermission")
    fun sync(context: Context) {
        val app = context.applicationContext as? QrWidgetApp ?: return
        val snapshot = app.repository.snapshot.value
        val notificationManager = NotificationManagerCompat.from(context)

        if (!snapshot.settings.lockScreenCardEnabled || snapshot.accounts.isEmpty()) {
            notificationManager.cancel(NOTIFICATION_ID)
            return
        }

        if (!hasNotificationPermission(context)) {
            return
        }

        val strings = AppStringsResolver.resolve(snapshot.settings.language)
        ensureChannel(context, strings.lockScreenCardTitle)

        val accounts = LockScreenResolver.resolveCardAccounts(
            configuredIds = snapshot.settings.lockScreenAccountIds,
            accounts = snapshot.accounts
        )
        if (accounts.isEmpty()) {
            notificationManager.cancel(NOTIFICATION_ID)
            return
        }

        val remoteViews = RemoteViews(context.packageName, R.layout.notification_lockscreen_card)
        val firstPendingIntent = bindSlot(
            context = context,
            app = app,
            remoteViews = remoteViews,
            slotIndex = 0,
            account = accounts[0],
            containerId = R.id.card_slot_0,
            iconId = R.id.card_slot_0_icon,
            labelId = R.id.card_slot_0_label,
            subtitleId = R.id.card_slot_0_subtitle,
            fallbackSubtitle = strings.lockScreenTapToOpenQr
        )

        if (accounts.size > 1) {
            remoteViews.setViewVisibility(R.id.card_slot_1, View.VISIBLE)
            bindSlot(
                context = context,
                app = app,
                remoteViews = remoteViews,
                slotIndex = 1,
                account = accounts[1],
                containerId = R.id.card_slot_1,
                iconId = R.id.card_slot_1_icon,
                labelId = R.id.card_slot_1_label,
                subtitleId = R.id.card_slot_1_subtitle,
                fallbackSubtitle = strings.lockScreenTapToOpenQr
            )
        } else {
            remoteViews.setViewVisibility(R.id.card_slot_1, View.GONE)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_qr_badge)
            .setContentTitle(strings.lockScreenCardTitle)
            .setContentText(strings.lockScreenTapToOpenQr)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setCustomContentView(remoteViews)
            .setCustomBigContentView(remoteViews)
            .setContentIntent(firstPendingIntent)
            .setOngoing(true)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun ensureChannel(context: Context, channelName: String) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            channelName,
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            setShowBadge(false)
            enableLights(false)
            enableVibration(false)
            setSound(null, null)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(channel)
    }

    private fun bindSlot(
        context: Context,
        app: QrWidgetApp,
        remoteViews: RemoteViews,
        slotIndex: Int,
        account: BankAccount,
        containerId: Int,
        iconId: Int,
        labelId: Int,
        subtitleId: Int,
        fallbackSubtitle: String
    ): PendingIntent {
        val logo = app.bankLogoLoader.loadLogoForAccount(account)
        if (logo != null) {
            remoteViews.setImageViewBitmap(iconId, logo)
            remoteViews.setInt(iconId, "setColorFilter", 0)
        } else {
            remoteViews.setImageViewResource(iconId, R.drawable.ic_qr_badge)
            remoteViews.setInt(iconId, "setColorFilter", account.accentColorHex.toInt())
        }

        val subtitle = when (val source = account.source) {
            is QrSource.BankAccount -> BankCatalog.findByBin(source.bankBin)?.shortName ?: fallbackSubtitle
            is QrSource.RawPayload -> source.bankBin?.let { BankCatalog.findByBin(it)?.shortName } ?: fallbackSubtitle
            is QrSource.SavedImage -> fallbackSubtitle
        }

        remoteViews.setTextViewText(labelId, account.displayName)
        remoteViews.setTextViewText(subtitleId, subtitle)

        val intent = Intent(context, QrViewerActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra(QrViewerActivity.EXTRA_ACCOUNT_ID, account.id)
            putExtra(QrViewerActivity.EXTRA_FROM_WIDGET, true)
            putExtra(QrViewerActivity.EXTRA_FROM_LOCK_SCREEN, true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            9100 + slotIndex,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        remoteViews.setOnClickPendingIntent(containerId, pendingIntent)
        return pendingIntent
    }
}
