package com.shaher.pettycash

import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class StoreTest {

    private fun fresh(): AppStore = AppStore(ApplicationProvider.getApplicationContext())

    @Test
    fun firstAdvanceSetsOpeningBalance() {
        val s = fresh()
        s.receiveAdvance(2000.0)
        assertEquals(2000.0, s.ledger.openingAmount, 0.001)
        assertTrue("should not add a log entry: " + s.ledger.entries.size, s.ledger.entries.isEmpty())
        assertEquals(2000.0, s.ledger.remaining, 0.001)
    }

    @Test
    fun laterAdvanceIsALogEntry() {
        val s = fresh()
        s.receiveAdvance(2000.0)
        s.receiveAdvance(500.0)
        assertEquals(2000.0, s.ledger.openingAmount, 0.001)
        assertEquals(1, s.ledger.entries.size)
        assertEquals(2500.0, s.ledger.remaining, 0.001)
    }

    @Test
    fun advanceAfterSpendingIsALogEntry() {
        val s = fresh()
        s.addExpense(300.0, "بنزين", null)
        s.receiveAdvance(1000.0)
        assertEquals(0.0, s.ledger.openingAmount, 0.001)
        assertEquals(1, s.ledger.entries.count { it.kind == EntryKind.TOPUP })
    }

    @Test
    fun afterResetFirstAdvanceSetsOpeningAgain() {
        val s = fresh()
        s.receiveAdvance(2000.0)
        s.addExpense(300.0, "بنزين", null)
        s.resetAll()
        assertTrue(s.ledger.entries.isEmpty())
        assertEquals(0.0, s.ledger.openingAmount, 0.001)
        s.receiveAdvance(1500.0)
        assertEquals(1500.0, s.ledger.openingAmount, 0.001)
        assertTrue(s.ledger.entries.isEmpty())
        assertEquals(1500.0, s.ledger.remaining, 0.001)
    }
}
