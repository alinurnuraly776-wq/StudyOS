package com.example.data.local

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID

private val Context.localSessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "studyos_local_session"
)

data class LocalUserSession(
    val userId: String,
    val username: String,
    val displayName: String
)

data class SavedLocalProfileSummary(
    val userId: String,
    val displayName: String,
    val selectedGrade: Int,
    val totalPoints: Long
)

class LocalAuthService(
    private val context: Context,
    private val dao: StudyLocalDao
) {
    private companion object {
        val KEY_ACTIVE_USER_ID = stringPreferencesKey("active_local_user_id")
        const val HASH_ROUNDS = 10_000
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeSessionFlow: Flow<LocalUserSession?> = context.localSessionDataStore.data
        .map { prefs -> prefs[KEY_ACTIVE_USER_ID] }
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank()) {
                flowOf(null)
            } else {
                dao.observeAccount(uid).map { account ->
                    account?.let {
                        LocalUserSession(
                            userId = it.userId,
                            username = it.username,
                            displayName = it.displayName
                        )
                    }
                }
            }
        }

    val savedProfilesFlow: Flow<List<SavedLocalProfileSummary>> = dao.observeAllAccounts()
        .map { list ->
            list.map {
                SavedLocalProfileSummary(
                    userId = it.userId,
                    displayName = it.displayName,
                    selectedGrade = it.selectedGrade,
                    totalPoints = it.totalPoints
                )
            }
        }

    /**
     * Fast entry with ONLY First Name + Last Name + Grade (no Gmail, no email, no password).
     */
    suspend fun enterWithFullName(
        firstName: String,
        lastName: String,
        grade: Int
    ): Result<LocalUserSession> {
        val cleanFirst = firstName.trim().take(40)
        val cleanLast = lastName.trim().take(40)
        if (cleanFirst.length < 2) {
            return Result.failure(IllegalArgumentException("Введите имя (минимум 2 буквы)"))
        }
        if (cleanLast.length < 2) {
            return Result.failure(IllegalArgumentException("Введите фамилию (минимум 2 буквы)"))
        }

        val fullName = "$cleanFirst $cleanLast"
        val normalizedKey = fullName.lowercase().replace(Regex("\\s+"), "_")
        val clampedGrade = grade.coerceIn(1, 11)

        return try {
            val existing = dao.findAccountByUsername(normalizedKey)
            if (existing != null) {
                dao.updateAccountPreferences(
                    userId = existing.userId,
                    selectedGrade = clampedGrade,
                    darkModeEnabled = null,
                    soundEnabled = null,
                    displayName = fullName,
                    updatedAtMs = System.currentTimeMillis()
                )
                context.localSessionDataStore.edit { prefs ->
                    prefs[KEY_ACTIVE_USER_ID] = existing.userId
                }
                Result.success(LocalUserSession(existing.userId, existing.username, fullName))
            } else {
                val now = System.currentTimeMillis()
                val newUserId = "local_${UUID.randomUUID()}"
                val entity = LocalAccountEntity(
                    userId = newUserId,
                    username = fullName,
                    usernameLower = normalizedKey,
                    displayName = fullName,
                    passwordSalt = "",
                    passwordHash = "",
                    selectedGrade = clampedGrade,
                    totalPoints = 0L,
                    streakDays = 1L,
                    darkModeEnabled = false,
                    soundEnabled = true,
                    createdAtMs = now,
                    updatedAtMs = now
                )
                dao.insertAccount(entity)
                context.localSessionDataStore.edit { prefs ->
                    prefs[KEY_ACTIVE_USER_ID] = newUserId
                }
                Result.success(LocalUserSession(newUserId, fullName, fullName))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.localizedMessage ?: "Не удалось открыть профиль"))
        }
    }

    suspend fun switchToSavedProfile(userId: String): Result<LocalUserSession> {
        return try {
            val existing = dao.getAccountById(userId)
                ?: return Result.failure(IllegalStateException("Профиль не найден"))
            context.localSessionDataStore.edit { prefs ->
                prefs[KEY_ACTIVE_USER_ID] = existing.userId
            }
            Result.success(LocalUserSession(existing.userId, existing.username, existing.displayName))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registerWithoutEmail(
        displayName: String,
        username: String,
        password: String,
        grade: Int
    ): Result<LocalUserSession> {
        val cleanName = displayName.trim().take(80)
        val cleanUsername = username.trim().take(40)
        val lowerUsername = cleanUsername.lowercase()

        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Введите имя (минимум 2 символа)"))
        }
        if (cleanUsername.length < 3) {
            return Result.failure(IllegalArgumentException("Логин должен содержать минимум 3 символа"))
        }
        if (cleanUsername.contains(" ")) {
            return Result.failure(IllegalArgumentException("Логин не должен содержать пробелы"))
        }
        if (password.length < 4) {
            return Result.failure(IllegalArgumentException("Пароль должен содержать минимум 4 символа"))
        }

        return try {
            val existing = dao.findAccountByUsername(lowerUsername)
            if (existing != null) {
                return Result.failure(IllegalStateException("Логин «$cleanUsername» уже занят. Выберите другой или войдите."))
            }

            val saltBytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
            val saltB64 = Base64.encodeToString(saltBytes, Base64.NO_WRAP)
            val hashB64 = hashPassword(password, saltBytes)
            val now = System.currentTimeMillis()
            val newUserId = "local_${UUID.randomUUID()}"

            val entity = LocalAccountEntity(
                userId = newUserId,
                username = cleanUsername,
                usernameLower = lowerUsername,
                displayName = cleanName,
                passwordSalt = saltB64,
                passwordHash = hashB64,
                selectedGrade = grade.coerceIn(1, 11),
                totalPoints = 0L,
                streakDays = 1L,
                darkModeEnabled = false,
                soundEnabled = true,
                createdAtMs = now,
                updatedAtMs = now
            )
            dao.insertAccount(entity)
            context.localSessionDataStore.edit { prefs ->
                prefs[KEY_ACTIVE_USER_ID] = newUserId
            }
            Result.success(LocalUserSession(newUserId, cleanUsername, cleanName))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.localizedMessage ?: "Не удалось создать профиль"))
        }
    }

    suspend fun loginWithoutEmail(
        username: String,
        password: String
    ): Result<LocalUserSession> {
        val cleanUsername = username.trim()
        val lowerUsername = cleanUsername.lowercase()
        if (cleanUsername.isEmpty() || password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Введите логин и пароль"))
        }

        return try {
            val account = dao.findAccountByUsername(lowerUsername)
                ?: return Result.failure(IllegalStateException("Пользователь «$cleanUsername» не найден"))

            if (account.passwordHash.isEmpty()) {
                context.localSessionDataStore.edit { prefs ->
                    prefs[KEY_ACTIVE_USER_ID] = account.userId
                }
                return Result.success(LocalUserSession(account.userId, account.username, account.displayName))
            }

            val saltBytes = Base64.decode(account.passwordSalt, Base64.NO_WRAP)
            val expectedBytes = Base64.decode(account.passwordHash, Base64.NO_WRAP)
            val actualBytes = hashPasswordBytes(password, saltBytes)

            if (!MessageDigest.isEqual(expectedBytes, actualBytes)) {
                return Result.failure(IllegalStateException("Неверный пароль"))
            }

            context.localSessionDataStore.edit { prefs ->
                prefs[KEY_ACTIVE_USER_ID] = account.userId
            }
            Result.success(LocalUserSession(account.userId, account.username, account.displayName))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.localizedMessage ?: "Ошибка входа"))
        }
    }

    suspend fun signOutLocal() {
        context.localSessionDataStore.edit { prefs ->
            prefs.remove(KEY_ACTIVE_USER_ID)
        }
    }

    private fun hashPassword(password: String, salt: ByteArray): String =
        Base64.encodeToString(hashPasswordBytes(password, salt), Base64.NO_WRAP)

    private fun hashPasswordBytes(password: String, salt: ByteArray): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        var current = salt + password.toByteArray(Charsets.UTF_8)
        repeat(HASH_ROUNDS) {
            digest.reset()
            digest.update(current)
            current = digest.digest()
        }
        return current
    }
}
