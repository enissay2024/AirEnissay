package com.airenissay.gesture.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface AirEnissayDao {

    @Query("SELECT * FROM gesture_profiles ORDER BY name ASC")
    fun observeProfiles(): Flow<List<GestureProfileEntity>>

    @Query("SELECT COUNT(*) FROM gesture_profiles")
    suspend fun getProfileCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfiles(profiles: List<GestureProfileEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: GestureProfileEntity)

    @Query("DELETE FROM gesture_profiles WHERE id = :profileId")
    suspend fun deleteProfile(profileId: String)

    @Query("UPDATE gesture_profiles SET isActive = (id = :profileId)")
    suspend fun markActiveProfile(profileId: String)

    @Query("SELECT * FROM gesture_rules WHERE profileId = :profileId ORDER BY isDefault DESC, name ASC")
    fun observeRulesForProfile(profileId: String): Flow<List<GestureRuleEntity>>

    @Query("SELECT * FROM gesture_rules")
    fun observeAllRules(): Flow<List<GestureRuleEntity>>

    @Query("SELECT * FROM gesture_rules WHERE id = :ruleId LIMIT 1")
    suspend fun getRuleById(ruleId: String): GestureRuleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRules(rules: List<GestureRuleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: GestureRuleEntity)

    @Query("DELETE FROM gesture_rules WHERE id = :ruleId")
    suspend fun deleteRule(ruleId: String)

    @Query("DELETE FROM gesture_rules WHERE profileId = :profileId")
    suspend fun deleteRulesByProfile(profileId: String)

    @Query("SELECT * FROM app_shortcuts ORDER BY label ASC")
    fun observeAppShortcuts(): Flow<List<AppShortcutEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppShortcut(shortcut: AppShortcutEntity)

    @Query("DELETE FROM app_shortcuts WHERE id = :shortcutId")
    suspend fun deleteAppShortcut(shortcutId: String)

    @Transaction
    suspend fun seedInitialData(
        profiles: List<GestureProfileEntity>,
        rules: List<GestureRuleEntity>
    ) {
        if (getProfileCount() == 0) {
            insertProfiles(profiles)
            insertRules(rules)
        }
    }
}
