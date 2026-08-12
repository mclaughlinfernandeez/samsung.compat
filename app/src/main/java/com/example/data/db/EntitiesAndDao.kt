package com.example.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "command_logs")
data class CommandLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val command: String,
    val output: String,
    val exitCode: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val executedVia: String // "SHIZUKU_ADB", "SU_ROOT", or "SIMULATION"
)

@Entity(tableName = "custom_patches")
data class CustomPatchEntity(
    @PrimaryKey val patchId: String,
    val title: String,
    val targetPath: String,
    val category: String,
    val description: String,
    val xmlContent: String,
    val isApplied: Boolean,
    val riskLevel: String,
    val createdTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "safety_backups")
data class SafetyBackupEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val backupName: String,
    val timestamp: Long = System.currentTimeMillis(),
    val appliedPatchIds: String, // Comma separated IDs
    val totalGrantedPrivileges: Int,
    val systemFingerprint: String,
    val backupJsonData: String
)

@Dao
interface CommandLogDao {
    @Query("SELECT * FROM command_logs ORDER BY timestamp DESC LIMIT 100")
    fun getAllLogs(): Flow<List<CommandLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: CommandLogEntity)

    @Query("DELETE FROM command_logs")
    suspend fun clearLogs()
}

@Dao
interface CustomPatchDao {
    @Query("SELECT * FROM custom_patches ORDER BY createdTimestamp DESC")
    fun getAllPatches(): Flow<List<CustomPatchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPatch(patch: CustomPatchEntity)

    @Query("UPDATE custom_patches SET isApplied = :isApplied WHERE patchId = :id")
    suspend fun updatePatchApplied(id: String, isApplied: Boolean)

    @Delete
    suspend fun deletePatch(patch: CustomPatchEntity)
}

@Dao
interface SafetyBackupDao {
    @Query("SELECT * FROM safety_backups ORDER BY timestamp DESC")
    fun getAllBackups(): Flow<List<SafetyBackupEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBackup(backup: SafetyBackupEntity)

    @Delete
    suspend fun deleteBackup(backup: SafetyBackupEntity)
}
