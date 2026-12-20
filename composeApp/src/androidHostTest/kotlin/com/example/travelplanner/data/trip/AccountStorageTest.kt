package com.example.travelplanner.data.trip

import com.example.travelplanner.data.account.AccountIdentity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AccountStorageTest {
    private val traveler = AccountIdentity("a".repeat(32), "orbit")

    @Test
    fun guestUpgradesKeepTheExistingFileAndUsersHaveSeparateFiles() {
        assertEquals("travel-planner.db", tripDatabaseName(null))
        assertNotEquals(tripDatabaseName(null), tripDatabaseName(traveler))
        assertNotEquals(tripDatabaseName(traveler), tripDatabaseName(traveler.copy(accountId = "b".repeat(32))))
        assertEquals(tripDatabaseName(traveler), tripDatabaseName(traveler.copy(username = "new_name")))
    }

    @Test
    fun rejectsInvalidIdentifiersBeforeOpeningRoom() {
        assertThrows(IllegalArgumentException::class.java) {
            tripDatabaseName(traveler.copy(accountId = "../guest"))
        }
    }
}
