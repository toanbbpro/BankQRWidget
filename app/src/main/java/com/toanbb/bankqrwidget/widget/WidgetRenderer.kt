package com.toanbb.bankqrwidget.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RectF
import android.os.Build
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import com.toanbb.bankqrwidget.QrWidgetApp
import com.toanbb.bankqrwidget.R
import com.toanbb.bankqrwidget.data.BankCatalog
import com.toanbb.bankqrwidget.domain.logic.ResolvedSlot
import com.toanbb.bankqrwidget.domain.logic.WidgetConfigResolver
import com.toanbb.bankqrwidget.domain.model.BankAccount
import com.toanbb.bankqrwidget.domain.model.QrSource
import com.toanbb.bankqrwidget.domain.model.WidgetConfig
import com.toanbb.bankqrwidget.domain.model.WidgetOrientation
import com.toanbb.bankqrwidget.domain.model.WidgetSize
import com.toanbb.bankqrwidget.domain.qr.VietQrEncoder
import com.toanbb.bankqrwidget.ui.config.WidgetConfigActivity
import com.toanbb.bankqrwidget.ui.i18n.AppStringsResolver
import com.toanbb.bankqrwidget.ui.viewer.QrBitmapHelper
import com.toanbb.bankqrwidget.ui.viewer.QrViewerActivity

object WidgetRenderer {
    fun render(
        context: Context,
        config: WidgetConfig,
        accounts: List<BankAccount>
    ): RemoteViews {
        val sanitized = WidgetConfigResolver.sanitize(config)
        val isNightMode = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val effectiveColors = WidgetConfigResolver.resolveColors(sanitized, isNightMode)
        val isDirectQr2x2 = sanitized.size == WidgetSize.SIZE_2X2 && sanitized.showDirectQr

        val layoutRes = when {
            isDirectQr2x2 -> R.layout.widget_2x2_direct_qr
            sanitized.size == WidgetSize.SIZE_1X1 -> R.layout.widget_1x1
            sanitized.size == WidgetSize.SIZE_1X2 -> if (sanitized.orientation == WidgetOrientation.VERTICAL) {
                R.layout.widget_1x2_vertical
            } else {
                R.layout.widget_1x2
            }
            sanitized.size == WidgetSize.SIZE_1X4 -> if (sanitized.orientation == WidgetOrientation.VERTICAL) {
                R.layout.widget_1x4_vertical
            } else {
                R.layout.widget_1x4
            }
            else -> R.layout.widget_2x2
        }

        val views = RemoteViews(context.packageName, layoutRes)

        val (bgW, bgH) = when (sanitized.size) {
            WidgetSize.SIZE_1X1 -> 240 to 240
            WidgetSize.SIZE_1X2 -> if (sanitized.orientation == WidgetOrientation.VERTICAL) 180 to 360 else 360 to 180
            WidgetSize.SIZE_1X4 -> if (sanitized.orientation == WidgetOrientation.VERTICAL) 180 to 520 else 560 to 160
            WidgetSize.SIZE_2X2 -> 320 to 320
        }
        val (slotW, slotH) = when {
            isDirectQr2x2 -> 300 to 300
            sanitized.size == WidgetSize.SIZE_1X1 -> 220 to 220
            sanitized.size == WidgetSize.SIZE_1X2 -> if (sanitized.orientation == WidgetOrientation.VERTICAL) 160 to 160 else 170 to 160
            sanitized.size == WidgetSize.SIZE_1X4 -> if (sanitized.orientation == WidgetOrientation.VERTICAL) 160 to 120 else 135 to 140
            else -> 150 to 145
        }
        val radiusFraction = (sanitized.cornerRadiusDp.toFloat() / WidgetConfigResolver.MAX_CORNER_RADIUS_DP.toFloat())
            .coerceIn(0f, 1f)
        val bgRadiusPx = radiusFraction * (minOf(bgW, bgH) / 2f)
        val slotRadiusPx = radiusFraction * (minOf(slotW, slotH) / 2f)

        val bgBitmap = createRoundedBitmap(
            widthPx = bgW,
            heightPx = bgH,
            color = WidgetConfigResolver.applyAlpha(effectiveColors.backgroundColor, sanitized.backgroundAlpha),
            radiusPx = bgRadiusPx
        )
        views.setImageViewBitmap(R.id.widget_bg, bgBitmap)

        if (sanitized.showHeader && sanitized.size != WidgetSize.SIZE_1X1) {
            views.setViewVisibility(R.id.widget_header, View.VISIBLE)
            views.setTextViewText(R.id.widget_header, sanitized.name)
            views.setTextColor(R.id.widget_header, effectiveColors.textColor.toInt())
        } else {
            views.setViewVisibility(R.id.widget_header, View.GONE)
        }

        val app = context.applicationContext as? QrWidgetApp
        val settings = app?.repository?.getSettings()
        val strings = AppStringsResolver.resolve(settings?.language ?: com.toanbb.bankqrwidget.domain.model.AppLanguage.SYSTEM)

        val resolvedSlots = WidgetConfigResolver.resolveSlots(
            config = sanitized,
            accounts = accounts,
            unassignedLabel = strings.unassignedLabel,
            unassignedSubtitle = strings.unassignedSubtitle,
            savedImageSubtitle = strings.modeSavedImage,
            scannedQrSubtitle = strings.scannedQrSubtitle,
            bankShortNameLookup = { bin -> BankCatalog.findByBin(bin)?.shortName }
        )

        val slotBgBitmap = createRoundedBitmap(
            widthPx = slotW,
            heightPx = slotH,
            color = WidgetConfigResolver.applyAlpha(
                effectiveColors.slotColor,
                (sanitized.backgroundAlpha * 0.92f).coerceIn(0f, 1f)
            ),
            radiusPx = slotRadiusPx
        )

        if (isDirectQr2x2) {
            val slot0 = resolvedSlots.first()
            views.setImageViewBitmap(R.id.slot_0_bg, slotBgBitmap)
            val qrBitmap = renderAccountQrBitmap(app, slot0.account)
            if (qrBitmap != null) {
                views.setImageViewBitmap(R.id.slot_0_qr, qrBitmap)
                views.setInt(R.id.slot_0_qr, "setColorFilter", 0)
            } else {
                views.setImageViewResource(R.id.slot_0_qr, R.drawable.ic_qr_badge)
                views.setInt(R.id.slot_0_qr, "setColorFilter", sanitized.accentColor.toInt())
            }
            if (sanitized.showAccountLabel) {
                views.setViewVisibility(R.id.slot_0_label, View.VISIBLE)
                views.setTextViewText(R.id.slot_0_label, slot0.label)
                views.setTextColor(R.id.slot_0_label, effectiveColors.textColor.toInt())
            } else {
                views.setViewVisibility(R.id.slot_0_label, View.GONE)
            }
            if (sanitized.showBankName) {
                views.setViewVisibility(R.id.slot_0_subtitle, View.VISIBLE)
                views.setTextViewText(R.id.slot_0_subtitle, slot0.subtitle)
                views.setTextColor(
                    R.id.slot_0_subtitle,
                    WidgetConfigResolver.applyAlpha(effectiveColors.textColor, 0.72f)
                )
            } else {
                views.setViewVisibility(R.id.slot_0_subtitle, View.GONE)
            }
            views.setOnClickPendingIntent(R.id.slot_0, createSlotPendingIntent(context, sanitized, slot0))
            return views
        }

        val slotIds = slotViewIdsFor(sanitized.size)
        val logoLoader = app?.bankLogoLoader

        resolvedSlots.forEachIndexed { index, slot ->
            if (index >= slotIds.size) return@forEachIndexed
            val ids = slotIds[index]
            views.setImageViewBitmap(ids.bgId, slotBgBitmap)
            if (sanitized.showAccountLabel) {
                views.setViewVisibility(ids.labelId, View.VISIBLE)
                views.setTextViewText(ids.labelId, slot.label)
                views.setTextColor(ids.labelId, effectiveColors.textColor.toInt())
            } else {
                views.setViewVisibility(ids.labelId, View.GONE)
            }

            if (sanitized.showBankName) {
                views.setViewVisibility(ids.subtitleId, View.VISIBLE)
                views.setTextViewText(ids.subtitleId, slot.subtitle)
                views.setTextColor(
                    ids.subtitleId,
                    WidgetConfigResolver.applyAlpha(effectiveColors.textColor, 0.72f)
                )
            } else {
                views.setViewVisibility(ids.subtitleId, View.GONE)
            }

            if (sanitized.showQrBadge) {
                views.setViewVisibility(ids.badgeId, View.VISIBLE)
                val iconSizeDp = sanitized.iconSizeDp
                val iconPx = dpToPx(context, iconSizeDp)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    views.setViewLayoutWidth(ids.badgeId, iconSizeDp.toFloat(), TypedValue.COMPLEX_UNIT_DIP)
                    views.setViewLayoutHeight(ids.badgeId, iconSizeDp.toFloat(), TypedValue.COMPLEX_UNIT_DIP)
                }
                val bankLogo = logoLoader?.loadLogoForAccount(slot.account)
                if (bankLogo != null) {
                    val scaledLogo = Bitmap.createScaledBitmap(bankLogo, iconPx, iconPx, true).apply {
                        density = context.resources.displayMetrics.densityDpi
                    }
                    views.setImageViewBitmap(ids.badgeId, scaledLogo)
                    views.setInt(ids.badgeId, "setColorFilter", 0)
                } else {
                    val badgeColor = if (slot.isAssigned) {
                        (slot.account?.accentColorHex ?: sanitized.accentColor).toInt()
                    } else {
                        WidgetConfigResolver.applyAlpha(effectiveColors.textColor, 0.35f)
                    }
                    val badgeBitmap = renderVectorBadgeBitmap(context, iconPx, badgeColor)?.apply {
                        density = context.resources.displayMetrics.densityDpi
                    }
                    if (badgeBitmap != null) {
                        views.setImageViewBitmap(ids.badgeId, badgeBitmap)
                        views.setInt(ids.badgeId, "setColorFilter", 0)
                    } else {
                        views.setImageViewResource(ids.badgeId, R.drawable.ic_qr_badge)
                        views.setInt(ids.badgeId, "setColorFilter", badgeColor)
                    }
                }
            } else {
                views.setViewVisibility(ids.badgeId, View.GONE)
            }

            val pendingIntent = createSlotPendingIntent(context, sanitized, slot)
            views.setOnClickPendingIntent(ids.containerId, pendingIntent)
        }

        return views
    }

    private fun createSlotPendingIntent(
        context: Context,
        config: WidgetConfig,
        slot: ResolvedSlot
    ): PendingIntent {
        val requestCode = config.widgetId * 10 + slot.slotIndex
        val intent = if (slot.account != null) {
            Intent(context, QrViewerActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                putExtra(QrViewerActivity.EXTRA_ACCOUNT_ID, slot.account.id)
                putExtra(QrViewerActivity.EXTRA_OVERRIDE_LABEL, slot.label)
                putExtra(QrViewerActivity.EXTRA_FROM_WIDGET, true)
            }
        } else {
            Intent(context, WidgetConfigActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, config.widgetId)
            }
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun renderAccountQrBitmap(app: QrWidgetApp?, account: BankAccount?): Bitmap? {
        account ?: return null
        return when (val source = account.source) {
            is QrSource.BankAccount -> {
                val payload = runCatching {
                    VietQrEncoder.buildStaticPayload(source.bankBin, source.accountNumber)
                }.getOrNull() ?: return null
                QrBitmapHelper.renderPayloadToBitmap(payload, sizePx = 512, margin = 1)
            }
            is QrSource.RawPayload -> {
                QrBitmapHelper.renderPayloadToBitmap(source.payload, sizePx = 512, margin = 1)
            }
            is QrSource.SavedImage -> {
                app?.imageStore?.loadBitmap(source.imagePath)
            }
        }
    }

    private fun dpToPx(context: Context, dp: Int): Int {
        val density = context.resources.displayMetrics.density
        return (dp * density).toInt().coerceAtLeast(1)
    }

    private fun renderVectorBadgeBitmap(context: Context, sizePx: Int, tintColor: Int): Bitmap? {
        val drawable = ContextCompat.getDrawable(context, R.drawable.ic_qr_badge)?.mutate() ?: return null
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, sizePx, sizePx)
        drawable.colorFilter = PorterDuffColorFilter(tintColor, PorterDuff.Mode.SRC_IN)
        drawable.draw(canvas)
        return bitmap
    }

    private fun createRoundedBitmap(
        widthPx: Int,
        heightPx: Int,
        color: Int,
        radiusPx: Float
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        canvas.drawRoundRect(
            RectF(0f, 0f, widthPx.toFloat(), heightPx.toFloat()),
            radiusPx,
            radiusPx,
            paint
        )
        return bitmap
    }

    private data class SlotViewIds(
        val containerId: Int,
        val bgId: Int,
        val badgeId: Int,
        val labelId: Int,
        val subtitleId: Int
    )

    private fun slotViewIdsFor(size: WidgetSize): List<SlotViewIds> {
        val all = listOf(
            SlotViewIds(R.id.slot_0, R.id.slot_0_bg, R.id.slot_0_icon, R.id.slot_0_label, R.id.slot_0_subtitle),
            SlotViewIds(R.id.slot_1, R.id.slot_1_bg, R.id.slot_1_icon, R.id.slot_1_label, R.id.slot_1_subtitle),
            SlotViewIds(R.id.slot_2, R.id.slot_2_bg, R.id.slot_2_icon, R.id.slot_2_label, R.id.slot_2_subtitle),
            SlotViewIds(R.id.slot_3, R.id.slot_3_bg, R.id.slot_3_icon, R.id.slot_3_label, R.id.slot_3_subtitle)
        )
        return all.take(size.slotCount)
    }
}
