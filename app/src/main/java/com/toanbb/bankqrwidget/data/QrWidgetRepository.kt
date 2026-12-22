package com.toanbb.bankqrwidget.data

import com.toanbb.bankqrwidget.domain.logic.WidgetConfigResolver
import com.toanbb.bankqrwidget.domain.model.AppDataSnapshot
import com.toanbb.bankqrwidget.domain.model.AppSettings
import com.toanbb.bankqrwidget.domain.model.BankAccount
import com.toanbb.bankqrwidget.domain.model.QrSource
import com.toanbb.bankqrwidget.domain.model.WidgetConfig
import com.toanbb.bankqrwidget.domain.model.WidgetSize
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class QrWidgetRepository(
    private val localStorage: LocalStorage,
    private val imageStore: ImageStore,
    private val json: Json = defaultJson
) {
    private val _snapshot = MutableStateFlow(loadInitialSnapshot())
    val snapshot: StateFlow<AppDataSnapshot> = _snapshot.asStateFlow()

    fun getAccounts(): List<BankAccount> = _snapshot.value.accounts

    fun getAccountById(id: String): BankAccount? = _snapshot.value.accounts.firstOrNull { it.id == id }

    fun getWidgets(): List<WidgetConfig> = _snapshot.value.widgets

    fun getWidgetConfig(widgetId: Int): WidgetConfig? =
        _snapshot.value.widgets.firstOrNull { it.widgetId == widgetId }

    fun getOrCreateWidgetConfig(widgetId: Int, size: WidgetSize): WidgetConfig {
        getWidgetConfig(widgetId)?.let { return it }
        val settings = _snapshot.value.settings
        val created = WidgetConfig(
            widgetId = widgetId,
            size = size,
            name = "BankQR ${size.label}",
            backgroundColor = settings.defaultBackgroundColor,
            textColor = settings.defaultTextColor,
            accentColor = settings.defaultAccentColor,
            slotColor = settings.defaultSlotColor
        )
        upsertWidget(created)
        return created
    }

    fun getSettings(): AppSettings = _snapshot.value.settings

    fun upsertAccount(account: BankAccount) {
        val current = _snapshot.value
        val existing = current.accounts.firstOrNull { it.id == account.id }
        if (existing != null &&
            existing.source is QrSource.SavedImage &&
            (account.source !is QrSource.SavedImage || account.source.imagePath != existing.source.imagePath)
        ) {
            imageStore.deleteImage(existing.source.imagePath)
        }
        if (existing?.customIconPath != null && existing.customIconPath != account.customIconPath) {
            imageStore.deleteImage(existing.customIconPath)
        }

        val updatedAccounts = if (existing == null) {
            current.accounts + account
        } else {
            current.accounts.map { if (it.id == account.id) account else it }
        }
        persist(current.copy(accounts = updatedAccounts))
    }

    fun deleteAccount(accountId: String) {
        val current = _snapshot.value
        val target = current.accounts.firstOrNull { it.id == accountId } ?: return
        if (target.source is QrSource.SavedImage) {
            imageStore.deleteImage(target.source.imagePath)
        }
        target.customIconPath?.let { imageStore.deleteImage(it) }

        val updatedAccounts = current.accounts.filterNot { it.id == accountId }
        val updatedWidgets = current.widgets.map { widget ->
            widget.copy(
                slots = widget.slots.map { slot ->
                    if (slot.accountId == accountId) slot.copy(accountId = null, customLabel = null) else slot
                }
            )
        }
        persist(current.copy(accounts = updatedAccounts, widgets = updatedWidgets))
    }

    fun upsertWidget(config: WidgetConfig) {
        val sanitized = WidgetConfigResolver.sanitize(config)
        val current = _snapshot.value
        val exists = current.widgets.any { it.widgetId == sanitized.widgetId }
        val updatedWidgets = if (exists) {
            current.widgets.map { if (it.widgetId == sanitized.widgetId) sanitized else it }
        } else {
            current.widgets + sanitized
        }
        persist(current.copy(widgets = updatedWidgets))
    }

    fun deleteWidget(widgetId: Int) {
        val current = _snapshot.value
        val updated = current.widgets.filterNot { it.widgetId == widgetId }
        if (updated.size != current.widgets.size) {
            persist(current.copy(widgets = updated))
        }
    }

    fun updateSettings(settings: AppSettings) {
        persist(_snapshot.value.copy(settings = settings))
    }

    fun moveAccount(accountId: String, delta: Int): Boolean {
        val current = _snapshot.value
        val index = current.accounts.indexOfFirst { it.id == accountId }
        if (index == -1) return false
        val targetIndex = (index + delta).coerceIn(0, current.accounts.lastIndex)
        if (targetIndex == index) return false
        val mutable = current.accounts.toMutableList()
        val item = mutable.removeAt(index)
        mutable.add(targetIndex, item)
        persist(current.copy(accounts = mutable))
        return true
    }

    fun replaceSnapshot(snapshot: AppDataSnapshot) {
        val sanitizedWidgets = snapshot.widgets.map { WidgetConfigResolver.sanitize(it) }
        persist(snapshot.copy(widgets = sanitizedWidgets))
    }

    private fun loadInitialSnapshot(): AppDataSnapshot {
        val raw = localStorage.readSnapshot() ?: return AppDataSnapshot()
        return runCatching {
            json.decodeFromString<AppDataSnapshot>(raw)
        }.getOrElse {
            AppDataSnapshot()
        }
    }

    private fun persist(next: AppDataSnapshot) {
        _snapshot.value = next
        localStorage.writeSnapshot(json.encodeToString(next))
    }

    companion object {
        val defaultJson: Json = Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }
    }
}
