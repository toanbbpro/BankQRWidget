package com.toanbb.bankqrwidget.data

import com.toanbb.bankqrwidget.domain.model.AppSettings
import com.toanbb.bankqrwidget.domain.model.BankAccount
import com.toanbb.bankqrwidget.domain.model.QrSource
import com.toanbb.bankqrwidget.domain.model.WidgetConfig
import com.toanbb.bankqrwidget.domain.model.WidgetSize
import com.toanbb.bankqrwidget.domain.model.WidgetSlot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeLocalStorage(var content: String? = null) : LocalStorage {
    override fun readSnapshot(): String? = content
    override fun writeSnapshot(json: String) {
        content = json
    }
}

class FakeImageStore : ImageStore {
    val deletedPaths = mutableListOf<String>()
    override fun deleteImage(path: String): Boolean {
        deletedPaths += path
        return true
    }

    override fun exists(path: String): Boolean = true
}

class QrWidgetRepositoryTest {
    @Test
    fun `upsert and reload snapshot round-trips accounts widgets and settings`() {
        val storage = FakeLocalStorage()
        val images = FakeImageStore()
        val repo = QrWidgetRepository(storage, images)

        val account = BankAccount("a1", "VCB", QrSource.BankAccount("970436", "0123456789", "NGUYEN VAN A"))
        repo.upsertAccount(account)
        val widget = repo.getOrCreateWidgetConfig(42, WidgetSize.SIZE_1X2)
        repo.upsertWidget(widget.copy(name = "Main QR", slots = listOf(WidgetSlot(0, "a1", "VCB Chính"), WidgetSlot(1, null))))
        repo.updateSettings(AppSettings(autoMaxBrightness = false, keepScreenOn = false))

        val reloaded = QrWidgetRepository(storage, images)
        assertEquals(1, reloaded.getAccounts().size)
        assertEquals("VCB", reloaded.getAccountById("a1")?.displayName)
        assertEquals("Main QR", reloaded.getWidgetConfig(42)?.name)
        assertEquals(false, reloaded.getSettings().autoMaxBrightness)
    }

    @Test
    fun `deleteAccount clears referencing widget slots and deletes saved image`() {
        val storage = FakeLocalStorage()
        val images = FakeImageStore()
        val repo = QrWidgetRepository(storage, images)

        val account = BankAccount("img1", "Saved QR", QrSource.SavedImage("/files/qr1.jpg"))
        repo.upsertAccount(account)
        repo.upsertWidget(
            WidgetConfig(
                widgetId = 7,
                size = WidgetSize.SIZE_1X2,
                slots = listOf(WidgetSlot(0, "img1", "Alias"), WidgetSlot(1, null))
            )
        )

        repo.deleteAccount("img1")

        assertNull(repo.getAccountById("img1"))
        assertTrue(images.deletedPaths.contains("/files/qr1.jpg"))
        assertNull(repo.getWidgetConfig(7)?.slots?.get(0)?.accountId)
        assertNull(repo.getWidgetConfig(7)?.slots?.get(0)?.customLabel)
    }

    @Test
    fun `replacing saved image with bank account deletes old image file`() {
        val storage = FakeLocalStorage()
        val images = FakeImageStore()
        val repo = QrWidgetRepository(storage, images)

        repo.upsertAccount(BankAccount("a1", "QR", QrSource.SavedImage("/files/old.jpg")))
        repo.upsertAccount(BankAccount("a1", "QR", QrSource.BankAccount("970436", "123456")))

        assertEquals(listOf("/files/old.jpg"), images.deletedPaths)
    }

    @Test
    fun `corrupted JSON falls back cleanly to empty snapshot`() {
        val repo = QrWidgetRepository(FakeLocalStorage("{not-valid-json"), FakeImageStore())
        assertTrue(repo.getAccounts().isEmpty())
        assertTrue(repo.getWidgets().isEmpty())
    }

    @Test
    fun `moveAccount reorders accounts and replaceSnapshot restores data`() {
        val storage = FakeLocalStorage()
        val repo = QrWidgetRepository(storage, FakeImageStore())
        repo.upsertAccount(BankAccount("a1", "One", QrSource.BankAccount("970423", "111")))
        repo.upsertAccount(BankAccount("a2", "Two", QrSource.BankAccount("970436", "222")))
        repo.upsertAccount(BankAccount("a3", "Three", QrSource.BankAccount("970422", "333")))

        assertFalse(repo.moveAccount("missing", 1))
        assertFalse(repo.moveAccount("a1", -1))
        assertTrue(repo.moveAccount("a3", -1))
        assertEquals(listOf("a1", "a3", "a2"), repo.getAccounts().map { it.id })

        val snapshot = repo.snapshot.value
        val freshRepo = QrWidgetRepository(FakeLocalStorage(), FakeImageStore())
        freshRepo.replaceSnapshot(snapshot)
        assertEquals(listOf("a1", "a3", "a2"), freshRepo.getAccounts().map { it.id })
    }
}
