package com.rut.mobile.lordoftherings.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.rut.mobile.lordoftherings.data.local.characters.CharacterDao
import com.rut.mobile.lordoftherings.data.local.characters.CharacterEntity

@Database(
    entities = [CharacterEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class LotrDatabase : RoomDatabase() {
    abstract fun characterDao(): CharacterDao
}
