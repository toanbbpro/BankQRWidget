package com.toanbb.bankqrwidget.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import com.toanbb.bankqrwidget.QrWidgetApp
import com.toanbb.bankqrwidget.domain.model.WidgetSize

object WidgetUpdater {
    fun updateWidget(context: Context, appWidgetId: Int, size: WidgetSize? = null) {
        val app = context.applicationContext as QrWidgetApp
        val repo = app.repository
        val manager = AppWidgetManager.getInstance(context)
        val resolvedSize = size ?: resolveWidgetSize(context, appWidgetId) ?: WidgetSize.SIZE_1X1
        val config = repo.getOrCreateWidgetConfig(appWidgetId, resolvedSize)
        val views = WidgetRenderer.render(context, config, repo.getAccounts())
        manager.updateAppWidget(appWidgetId, views)
    }

    fun updateAllWidgets(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val providers = listOf(
            QrWidget1x1Provider::class.java to WidgetSize.SIZE_1X1,
            QrWidget1x2Provider::class.java to WidgetSize.SIZE_1X2,
            QrWidget1x4Provider::class.java to WidgetSize.SIZE_1X4,
            QrWidget2x2Provider::class.java to WidgetSize.SIZE_2X2
        )
        providers.forEach { (clazz, size) ->
            val ids = manager.getAppWidgetIds(ComponentName(context, clazz))
            ids.forEach { id -> updateWidget(context, id, size) }
        }
    }

    fun resolveWidgetSize(context: Context, appWidgetId: Int): WidgetSize? {
        val manager = AppWidgetManager.getInstance(context)
        val providerClassName = manager.getAppWidgetInfo(appWidgetId)?.provider?.className ?: return null
        return when (providerClassName) {
            QrWidget1x1Provider::class.java.name -> WidgetSize.SIZE_1X1
            QrWidget1x2Provider::class.java.name -> WidgetSize.SIZE_1X2
            QrWidget1x4Provider::class.java.name -> WidgetSize.SIZE_1X4
            QrWidget2x2Provider::class.java.name -> WidgetSize.SIZE_2X2
            else -> null
        }
    }

    fun syncPlacedWidgets(context: Context) {
        val app = context.applicationContext as QrWidgetApp
        val repo = app.repository
        val manager = AppWidgetManager.getInstance(context)
        val providers = listOf(
            QrWidget1x1Provider::class.java to WidgetSize.SIZE_1X1,
            QrWidget1x2Provider::class.java to WidgetSize.SIZE_1X2,
            QrWidget1x4Provider::class.java to WidgetSize.SIZE_1X4,
            QrWidget2x2Provider::class.java to WidgetSize.SIZE_2X2
        )
        val activeIds = mutableSetOf<Int>()
        providers.forEach { (clazz, size) ->
            val ids = manager.getAppWidgetIds(ComponentName(context, clazz))
            ids.forEach { id ->
                activeIds += id
                repo.getOrCreateWidgetConfig(id, size)
            }
        }
        repo.getWidgets()
            .filterNot { it.widgetId in activeIds }
            .forEach { repo.deleteWidget(it.widgetId) }
    }
}
