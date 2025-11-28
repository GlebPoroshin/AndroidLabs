package com.rut.mobile.lordoftherings.settings.domain.model

data class BackupInfo(
    val exists: Boolean = false,
    val path: String? = null,
    val sizeBytes: Long = 0L,
    val lastModified: Long = 0L,
    val isExternal: Boolean,
)

data class BackupSnapshot(
    val external: BackupInfo = BackupInfo(isExternal = true),
    val internal: BackupInfo = BackupInfo(isExternal = false),
)
