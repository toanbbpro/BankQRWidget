package com.toanbb.bankqrwidget.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class BankCatalogTest {
    @Test
    fun `all 78 banks have unique codes valid BINs and existing preloaded logo PNGs`() {
        assertEquals(78, BankCatalog.banks.size)
        val codes = BankCatalog.banks.map { it.code }
        assertEquals(codes.size, codes.toSet().size)
        assertTrue(BankCatalog.banks.all { it.napasBin.matches(Regex("^\\d{6}$")) })

        val assetsRoot = File("src/main/assets")
        if (assetsRoot.exists()) {
            BankCatalog.banks.forEach { bank ->
                val logoFile = File(assetsRoot, bank.logoAssetPath)
                assertTrue("Missing logo for ${bank.code}: ${logoFile.path}", logoFile.exists() && logoFile.length() > 0)
            }
        }
    }

    @Test
    fun `findByBin findByCode and findByNameOrText locate expected banks`() {
        assertEquals("Vietcombank", BankCatalog.findByBin("970436")?.shortName)
        assertEquals("970422", BankCatalog.findByCode("mb")?.napasBin)
        assertEquals("VietinBank", BankCatalog.findByCode("VTB")?.shortName)
        assertEquals("Techcombank", BankCatalog.findByNameOrText("Chuyen khoan Techcombank 1903")?.shortName)
        assertEquals("bank_logos/tcb.png", BankCatalog.resolve(hintText = "Techcombank")?.logoAssetPath)
        assertNull(BankCatalog.findByBin("000000"))
    }

    @Test
    fun `search filters by shortName code and bin`() {
        assertEquals(BankCatalog.banks.size, BankCatalog.search("").size)
        assertTrue(BankCatalog.search("techcom").any { it.code == "TCB" })
        assertTrue(BankCatalog.search("970416").any { it.code == "ACB" })
        assertNotNull(BankCatalog.search("vcb").firstOrNull())
    }
}
