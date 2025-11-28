package com.rut.mobile.lordoftherings.settings.domain.repository

import com.rut.mobile.lordoftherings.settings.domain.model.BackupSnapshot

interface BackupRepository {
    suspend fun snapshot(fileName: String): BackupSnapshot

    suspend fun createBackup(fileName: String): BackupSnapshot

    suspend fun deleteBackup(fileName: String): BackupSnapshot

    suspend fun restoreBackup(fileName: String): BackupSnapshot
}
