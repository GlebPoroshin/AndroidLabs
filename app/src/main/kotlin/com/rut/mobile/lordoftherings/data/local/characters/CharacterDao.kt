package com.rut.mobile.lordoftherings.data.local.characters

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CharacterDao {
    @Query(
        "SELECT * FROM characters WHERE filterName = :filterName AND raceFilter = :raceFilter ORDER BY page ASC, orderIndex ASC, name ASC",
    )
    fun observeCharacters(filterName: String, raceFilter: String): Flow<List<CharacterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CharacterEntity>)

    @Query("DELETE FROM characters WHERE filterName = :filterName AND raceFilter = :raceFilter")
    suspend fun clearFilter(filterName: String, raceFilter: String)

    @Query("DELETE FROM characters WHERE filterName = :filterName AND raceFilter = :raceFilter AND page = :page")
    suspend fun clearPage(filterName: String, raceFilter: String, page: Int)

    @Query("SELECT COALESCE(MAX(page), 0) FROM characters WHERE filterName = :filterName AND raceFilter = :raceFilter")
    suspend fun maxPage(filterName: String, raceFilter: String): Int
}
