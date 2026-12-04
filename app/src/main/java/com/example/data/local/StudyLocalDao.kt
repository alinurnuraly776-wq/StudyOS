package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyLocalDao {

    // --- Accounts & Profile ---
    @Query("SELECT * FROM local_accounts WHERE usernameLower = :usernameLower LIMIT 1")
    suspend fun findAccountByUsername(usernameLower: String): LocalAccountEntity?

    @Query("SELECT * FROM local_accounts WHERE userId = :userId LIMIT 1")
    suspend fun getAccountById(userId: String): LocalAccountEntity?

    @Query("SELECT * FROM local_accounts WHERE userId = :userId LIMIT 1")
    fun observeAccount(userId: String): Flow<LocalAccountEntity?>

    @Query("SELECT * FROM local_accounts ORDER BY updatedAtMs DESC")
    fun observeAllAccounts(): Flow<List<LocalAccountEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccount(account: LocalAccountEntity)

    @Query(
        """
        UPDATE local_accounts
        SET selectedGrade = COALESCE(:selectedGrade, selectedGrade),
            darkModeEnabled = COALESCE(:darkModeEnabled, darkModeEnabled),
            soundEnabled = COALESCE(:soundEnabled, soundEnabled),
            displayName = COALESCE(:displayName, displayName),
            updatedAtMs = :updatedAtMs
        WHERE userId = :userId
        """
    )
    suspend fun updateAccountPreferences(
        userId: String,
        selectedGrade: Int?,
        darkModeEnabled: Boolean?,
        soundEnabled: Boolean?,
        displayName: String?,
        updatedAtMs: Long
    )

    @Query("UPDATE local_accounts SET lastSubjectId = :subjectId, lastLessonId = :lessonId, updatedAtMs = :updatedAtMs WHERE userId = :userId")
    suspend fun updateLastLesson(userId: String, subjectId: String, lessonId: String, updatedAtMs: Long)

    @Query("UPDATE local_accounts SET totalPoints = totalPoints + :delta, updatedAtMs = :updatedAtMs WHERE userId = :userId")
    suspend fun incrementPoints(userId: String, delta: Long, updatedAtMs: Long)

    // --- Lesson Progress ---
    @Query("SELECT * FROM local_lesson_progress WHERE userId = :userId")
    fun observeLessonProgress(userId: String): Flow<List<LocalLessonProgressEntity>>

    @Query("SELECT * FROM local_lesson_progress WHERE id = :id LIMIT 1")
    suspend fun getLessonProgress(id: String): LocalLessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(entity: LocalLessonProgressEntity)

    // --- Quiz Results ---
    @Query("SELECT * FROM local_quiz_results WHERE userId = :userId ORDER BY createdAtMs DESC")
    fun observeQuizResults(userId: String): Flow<List<LocalQuizResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizResult(entity: LocalQuizResultEntity)

    // --- Notes ---
    @Query("SELECT * FROM local_notes WHERE userId = :userId ORDER BY pinned DESC, updatedAtMs DESC")
    fun observeNotes(userId: String): Flow<List<LocalNoteEntity>>

    @Query("SELECT * FROM local_notes WHERE id = :noteId AND userId = :userId LIMIT 1")
    suspend fun getNoteById(userId: String, noteId: String): LocalNoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(entity: LocalNoteEntity)

    @Query("UPDATE local_notes SET pinned = :pinned, updatedAtMs = :updatedAtMs WHERE id = :noteId AND userId = :userId")
    suspend fun setNotePinned(userId: String, noteId: String, pinned: Boolean, updatedAtMs: Long)

    @Query("DELETE FROM local_notes WHERE id = :noteId AND userId = :userId")
    suspend fun deleteNote(userId: String, noteId: String)

    // --- Homework ---
    @Query("SELECT * FROM local_homework WHERE userId = :userId ORDER BY completed ASC, createdAtMs DESC")
    fun observeHomework(userId: String): Flow<List<LocalHomeworkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHomework(entity: LocalHomeworkEntity)

    @Query("UPDATE local_homework SET completed = :completed, updatedAtMs = :updatedAtMs WHERE id = :taskId AND userId = :userId")
    suspend fun setHomeworkCompleted(userId: String, taskId: String, completed: Boolean, updatedAtMs: Long)

    @Query("DELETE FROM local_homework WHERE id = :taskId AND userId = :userId")
    suspend fun deleteHomework(userId: String, taskId: String)

    // --- Calculator History ---
    @Query("SELECT * FROM local_calc_history WHERE userId = :userId ORDER BY createdAtMs DESC LIMIT 50")
    fun observeCalcHistory(userId: String): Flow<List<LocalCalcHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalcHistory(entity: LocalCalcHistoryEntity)

    @Query("DELETE FROM local_calc_history WHERE userId = :userId")
    suspend fun clearCalcHistory(userId: String)
}
