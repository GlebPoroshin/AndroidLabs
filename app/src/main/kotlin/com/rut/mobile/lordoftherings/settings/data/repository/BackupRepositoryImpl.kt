package com.rut.mobile.lordoftherings.settings.data.repository

import android.content.Context
import android.os.Environment
import com.rut.mobile.lordoftherings.domain.model.Character
import com.rut.mobile.lordoftherings.domain.model.CharacterQuery
import com.rut.mobile.lordoftherings.domain.model.CharacterResult
import com.rut.mobile.lordoftherings.domain.repository.CharacterRepository
import com.rut.mobile.lordoftherings.settings.domain.model.BackupInfo
import com.rut.mobile.lordoftherings.settings.domain.model.BackupSnapshot
import com.rut.mobile.lordoftherings.settings.domain.repository.BackupRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BackupRepositoryImpl(
    private val context: Context,
    private val characterRepository: CharacterRepository,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : BackupRepository {

    override suspend fun snapshot(fileName: String): BackupSnapshot =
        withContext(ioDispatcher) { buildSnapshot(fileName) }

    override suspend fun createBackup(fileName: String): BackupSnapshot =
        withContext(ioDispatcher) {
            val target = ensureExternalFile(fileName)
            val content = buildBackupContent()
            target.writeText(content)
            buildSnapshot(fileName)
        }

    override suspend fun deleteBackup(fileName: String): BackupSnapshot =
        withContext(ioDispatcher) {
            val external = externalFile(fileName)
            if (external.exists()) {
                val internal = internalFile(fileName)
                external.copyTo(internal, overwrite = true)
                external.delete()
            }
            buildSnapshot(fileName)
        }

    override suspend fun restoreBackup(fileName: String): BackupSnapshot =
        withContext(ioDispatcher) {
            val internal = internalFile(fileName)
            if (!internal.exists()) {
                error("No internal backup found to restore")
            }
            val external = ensureExternalFile(fileName)
            internal.copyTo(external, overwrite = true)
            buildSnapshot(fileName)
        }

    private suspend fun buildBackupContent(): String {
        val result = characterRepository.getCharacters(CharacterQuery(page = 1, limit = 50))
        val payload =
            when (result) {
                is CharacterResult.Success -> result.data.items.joinToString("\n") { it.toBackupLine() }
                is CharacterResult.Failure -> "error=${result.error}"
            }
        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return buildString {
            appendLine("Lord of the Rings backup")
            appendLine("Generated: ${formatter.format(Date())}")
            appendLine("Items:")
            appendLine(payload.ifEmpty { "No characters available" })
        }
    }

    private fun Character.toBackupLine(): String =
        listOf(id, name, race ?: "-", gender ?: "-", realm ?: "-").joinToString(";")

    private fun buildSnapshot(fileName: String): BackupSnapshot {
        val external = externalFile(fileName)
        val internal = internalFile(fileName)
        return BackupSnapshot(
            external = external.toBackupInfo(isExternal = true),
            internal = internal.toBackupInfo(isExternal = false),
        )
    }

    private fun ensureExternalFile(fileName: String): File {
        val external = externalFile(fileName)
        external.parentFile?.mkdirs()
        return external
    }

    private fun externalFile(fileName: String): File =
        File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
            ensureTxtExtension(fileName),
        )

    private fun internalFile(fileName: String): File {
        val dir = File(context.filesDir, "backup_internal")
        if (!dir.exists()) dir.mkdirs()
        return File(dir, ensureTxtExtension(fileName))
    }

    private fun File.toBackupInfo(isExternal: Boolean): BackupInfo =
        BackupInfo(
            exists = exists(),
            path = if (exists()) absolutePath else null,
            sizeBytes = if (exists()) length() else 0L,
            lastModified = if (exists()) lastModified() else 0L,
            isExternal = isExternal,
        )

    private fun ensureTxtExtension(value: String): String =
        if (value.endsWith(".txt")) value else "$value.txt"
}
