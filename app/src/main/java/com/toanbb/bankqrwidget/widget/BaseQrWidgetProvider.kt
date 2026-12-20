package com.toanbb.bankqrwidget.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import com.toanbb.bankqrwidget.QrWidgetApp
import com.toanbb.bankqrwidget.domain.model.WidgetSize

abstract class BaseQrWidgetProvider(private val widgetSize: WidgetSize) : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { widgetId ->
            WidgetUpdater.updateWidget(context, widgetId, widgetSize)
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val repo = (context.applicationContext as QrWidgetApp).repository
        appWidgetIds.forEach { widgetId ->
            repo.deleteWidget(widgetId)
        }
    }
}

class QrWidget1x1Provider : BaseQrWidgetProvider(WidgetSize.SIZE_1X1)
class QrWidget1x2Provider : BaseQrWidgetProvider(WidgetSize.SIZE_1X2)
class QrWidget1x4Provider : BaseQrWidgetProvider(WidgetSize.SIZE_1X4)
class QrWidget2x2Provider : BaseQrWidgetProvider(WidgetSize.SIZE_2X2)
