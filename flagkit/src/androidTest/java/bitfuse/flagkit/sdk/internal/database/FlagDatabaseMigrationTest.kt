package bitfuse.flagkit.sdk.internal.database

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FlagDatabaseMigrationTest {
    @get:Rule
    val migrationHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        FlagDatabase::class.java,
    )

    @Test
    fun migratesFromOneToTwoWithoutLosingFlags() {
        migrationHelper.createDatabase(TEST_DATABASE, 1).apply {
            execSQL(
                """
                INSERT INTO flags (`key`, value, type, source, lastUpdated)
                VALUES ('existing_flag', 'true', 'BOOLEAN', 'CACHE', 123)
                """.trimIndent(),
            )
            close()
        }

        val migrated = migrationHelper.runMigrationsAndValidate(
            TEST_DATABASE,
            2,
            true,
            FlagDatabase.MIGRATION_1_2,
        )

        migrated.query(
            "SELECT value, rolloutPercentage FROM flags WHERE `key` = 'existing_flag'",
        ).use { cursor ->
            cursor.moveToFirst()
            assertEquals("true", cursor.getString(0))
            assertNull(if (cursor.isNull(1)) null else cursor.getInt(1))
        }
        migrated.query("SELECT COUNT(*) FROM targeting_rules").use { cursor ->
            cursor.moveToFirst()
            assertEquals(0, cursor.getInt(0))
        }
    }

    private companion object {
        const val TEST_DATABASE: String = "flagkit-migration-test"
    }
}
