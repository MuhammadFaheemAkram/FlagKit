package bitfuse.flagkit.sdk.internal.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import bitfuse.flagkit.sdk.model.FlagSource
import bitfuse.flagkit.sdk.model.FlagType
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FlagDaoTest {
    private lateinit var database: FlagDatabase
    private lateinit var dao: FlagDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, FlagDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.flagDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun savesAndReadsFlag() = runTest {
        val flag = entity(key = "new_home", value = "true")

        dao.upsertFlag(flag)

        assertEquals(flag, dao.getByKey("new_home"))
        assertEquals(listOf(flag), dao.getAll())
    }

    @Test
    fun updatesFlagWithSameKey() = runTest {
        dao.upsertFlag(entity(key = "theme", value = "classic"))

        dao.upsertFlag(entity(key = "theme", value = "modern", updatedAt = 2L))

        assertEquals("modern", dao.getByKey("theme")?.value)
        assertEquals(2L, dao.getByKey("theme")?.lastUpdated)
        assertEquals(1, dao.getAll().size)
    }

    @Test
    fun clearsAllFlags() = runTest {
        dao.upsertFlags(listOf(entity("a", "true"), entity("b", "false")))

        dao.clear()

        assertEquals(emptyList<FlagEntity>(), dao.getAll())
        assertNull(dao.getByKey("a"))
    }

    @Test
    fun emitsFlagUpdates() = runTest {
        dao.observeAll().test {
            assertEquals(emptyList<FlagEntity>(), awaitItem())

            val flag = entity("checkout", "enabled")
            dao.upsertFlag(flag)

            assertEquals(listOf(flag), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun entity(
        key: String,
        value: String,
        updatedAt: Long = 1L,
    ): FlagEntity = FlagEntity(
        key = key,
        value = value,
        type = FlagType.STRING,
        source = FlagSource.CACHE,
        lastUpdated = updatedAt,
    )
}
