package com.toanbb.bankqrwidget.ui.config

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.toanbb.bankqrwidget.QrWidgetApp
import com.toanbb.bankqrwidget.domain.model.WidgetSize
import com.toanbb.bankqrwidget.ui.i18n.LocalAppStrings
import com.toanbb.bankqrwidget.ui.settings.WidgetEditorScreen
import com.toanbb.bankqrwidget.ui.theme.BankQrWidgetTheme
import com.toanbb.bankqrwidget.widget.WidgetUpdater

class WidgetConfigActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val widgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        )
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            setResult(RESULT_CANCELED)
            finish()
            return
        }

        // Default to canceled if user exits before confirming
        setResult(
            RESULT_CANCELED,
            Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
        )

        val app = application as QrWidgetApp
        val size = WidgetUpdater.resolveWidgetSize(this, widgetId) ?: WidgetSize.SIZE_1X1
        val initialConfig = app.repository.getOrCreateWidgetConfig(widgetId, size)

        setContent {
            val snapshot by app.repository.snapshot.collectAsState()
            BankQrWidgetTheme(
                themeMode = snapshot.settings.themeMode,
                language = snapshot.settings.language
            ) {
                val strings = LocalAppStrings.current
                WidgetEditorScreen(
                    initialConfig = initialConfig,
                    accounts = snapshot.accounts,
                    allWidgets = snapshot.widgets,
                    title = strings.configureWidgetTitle(size.label),
                    onBack = { finish() },
                    onSave = { config ->
                        app.repository.upsertWidget(config)
                        WidgetUpdater.updateWidget(this, widgetId, config.size)
                        val resultValue = Intent().apply {
                            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                        }
                        setResult(RESULT_OK, resultValue)
                        finish()
                    }
                )
            }
        }
    }
}
