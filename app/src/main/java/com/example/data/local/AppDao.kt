package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
  // Scan history
  @Query("SELECT * FROM scan_records ORDER BY scannedAt DESC")
  fun observeScans(): Flow<List<ScanRecordEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertScan(record: ScanRecordEntity): Long

  @Query("DELETE FROM scan_records WHERE id = :id")
  suspend fun deleteScanById(id: Long)

  @Query("DELETE FROM scan_records")
  suspend fun clearAllScans()

  // Platform checks
  @Query("SELECT * FROM platform_checks")
  fun observePlatformChecks(): Flow<List<PlatformCheckEntity>>

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun seedPlatformChecks(checks: List<PlatformCheckEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertPlatformCheck(check: PlatformCheckEntity)

  @Query("DELETE FROM platform_checks")
  suspend fun clearAllPlatformChecks()

  // Identity search profile
  @Query("SELECT * FROM identity_profile WHERE id = 1")
  fun observeIdentityProfile(): Flow<IdentityProfileEntity?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertIdentityProfile(profile: IdentityProfileEntity)

  @Query("DELETE FROM identity_profile")
  suspend fun clearIdentityProfile()

  // Hygiene checklist
  @Query("SELECT * FROM hygiene_state")
  fun observeHygieneStates(): Flow<List<HygieneStateEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertHygieneState(state: HygieneStateEntity)

  @Query("DELETE FROM hygiene_state")
  suspend fun clearHygieneStates()
}
