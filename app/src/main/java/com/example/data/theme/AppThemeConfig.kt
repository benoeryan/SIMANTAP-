package com.example.data.theme

import android.content.Context
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

@Serializable
data class AppThemeConfig(
    @SerialName("brand_name")
    val brandName: String = "SIMANTAP",
    val tagline: String = "LPK IJEF CORP",
    @SerialName("primary_color")
    val primaryColor: String = DEFAULT_PRIMARY,
    @SerialName("secondary_color")
    val secondaryColor: String = DEFAULT_SECONDARY,
    @SerialName("surface_color")
    val surfaceColor: String = DEFAULT_SURFACE,
    @SerialName("logo_light_url")
    val logoLightUrl: String = "",
    @SerialName("logo_dark_url")
    val logoDarkUrl: String = "",
    @SerialName("hero_banner_url")
    val heroBannerUrl: String = "",
    @SerialName("login_bg_url")
    val loginBgUrl: String = "",
    @SerialName("announcement_banner_url")
    val announcementBannerUrl: String = "",
    @SerialName("card_placeholder_job_url")
    val cardPlaceholderJobUrl: String = "",
    @SerialName("updated_at_iso")
    val updatedAtIso: String = ""
) {
    companion object {
        const val DEFAULT_PRIMARY = "#DC2626"
        const val DEFAULT_SECONDARY = "#0F172A"
        const val DEFAULT_SURFACE = "#F8FAFC"

        fun default(): AppThemeConfig = AppThemeConfig()
    }
}

object ThemeColorUtils {
    private val hexRegex = Regex("^#[0-9A-Fa-f]{6}$")

    fun normalizeHex(raw: String, fallback: String): String {
        val cleaned = raw.trim().let { if (it.startsWith("#")) it else "#$it" }.uppercase()
        return if (hexRegex.matches(cleaned)) cleaned else fallback
    }

    fun isValidHex(raw: String): Boolean {
        val cleaned = raw.trim().let { if (it.startsWith("#")) it else "#$it" }
        return hexRegex.matches(cleaned)
    }

    fun parseColor(hex: String, fallback: Color): Color {
        val normalized = hex.trim().let { if (it.startsWith("#")) it else "#$it" }
        if (!hexRegex.matches(normalized)) return fallback
        return try {
            Color(android.graphics.Color.parseColor(normalized))
        } catch (_: IllegalArgumentException) {
            fallback
        }
    }

    private fun linearizeChannel(channel: Float): Double {
        return if (channel <= 0.03928f) {
            (channel / 12.92f).toDouble()
        } else {
            ((channel + 0.055f) / 1.055f).toDouble().pow(2.4)
        }
    }

    fun relativeLuminance(color: Color): Double {
        return 0.2126 * linearizeChannel(color.red) +
            0.7152 * linearizeChannel(color.green) +
            0.0722 * linearizeChannel(color.blue)
    }

    fun contrastRatio(foreground: Color, background: Color): Double {
        val l1 = relativeLuminance(foreground)
        val l2 = relativeLuminance(background)
        return (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
    }

    fun bestOnColor(background: Color): Color {
        val whiteRatio = contrastRatio(Color.White, background)
        val slateRatio = contrastRatio(Color(0xFF0F172A), background)
        return if (whiteRatio >= slateRatio) Color.White else Color(0xFF0F172A)
    }

    fun contrastGrade(ratio: Double): String = when {
        ratio >= 7.0 -> "AAA"
        ratio >= 4.5 -> "AA"
        ratio >= 3.0 -> "AA Large"
        else -> "Rendah"
    }
}

class ThemeConfigRepository(private val context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    private val cacheFile: File
        get() = File(context.applicationContext.filesDir, "app_theme_config.json")

    private val _themeConfig = MutableStateFlow(loadLocalCache())
    val themeConfig: StateFlow<AppThemeConfig> = _themeConfig.asStateFlow()

    private fun loadLocalCache(): AppThemeConfig {
        return try {
            if (cacheFile.exists()) {
                json.decodeFromString<AppThemeConfig>(cacheFile.readText())
            } else {
                AppThemeConfig.default()
            }
        } catch (_: Exception) {
            AppThemeConfig.default()
        }
    }

    private fun writeLocalCache(config: AppThemeConfig) {
        try {
            cacheFile.writeText(json.encodeToString(AppThemeConfig.serializer(), config))
        } catch (_: Exception) {
            // Non-fatal cache write failure
        }
    }

    fun resetToDefaultLocal(): AppThemeConfig {
        val defaults = AppThemeConfig.default()
        writeLocalCache(defaults)
        _themeConfig.value = defaults
        return defaults
    }

    private fun firestoreDb(): FirebaseFirestore =
        FirebaseFirestore.getInstance(context.applicationContext.getString(R.string.firestore_database_id))

    suspend fun syncFromCloud(userId: String): Result<AppThemeConfig> {
        if (userId.isBlank() || Firebase.auth.currentUser?.uid != userId) {
            return Result.success(_themeConfig.value)
        }
        val path = "users/$userId/app_theme_config/active"
        return try {
            val snap = firestoreDb().document(path).get().await()
            if (!snap.exists()) {
                return Result.success(_themeConfig.value)
            }
            val loaded = AppThemeConfig(
                brandName = (snap.getString("brandName") ?: "SIMANTAP").take(60),
                tagline = (snap.getString("tagline") ?: "LPK IJEF CORP").take(80),
                primaryColor = ThemeColorUtils.normalizeHex(
                    snap.getString("primaryColor") ?: AppThemeConfig.DEFAULT_PRIMARY,
                    AppThemeConfig.DEFAULT_PRIMARY
                ),
                secondaryColor = ThemeColorUtils.normalizeHex(
                    snap.getString("secondaryColor") ?: AppThemeConfig.DEFAULT_SECONDARY,
                    AppThemeConfig.DEFAULT_SECONDARY
                ),
                surfaceColor = ThemeColorUtils.normalizeHex(
                    snap.getString("surfaceColor") ?: AppThemeConfig.DEFAULT_SURFACE,
                    AppThemeConfig.DEFAULT_SURFACE
                ),
                logoLightUrl = (snap.getString("logoLightUrl") ?: "").take(500),
                logoDarkUrl = (snap.getString("logoDarkUrl") ?: "").take(500),
                heroBannerUrl = (snap.getString("heroBannerUrl") ?: "").take(500),
                loginBgUrl = (snap.getString("loginBgUrl") ?: "").take(500),
                announcementBannerUrl = (snap.getString("announcementBannerUrl") ?: "").take(500),
                cardPlaceholderJobUrl = (snap.getString("cardPlaceholderJobUrl") ?: "").take(500)
            )
            writeLocalCache(loaded)
            _themeConfig.value = loaded
            Result.success(loaded)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun publishConfig(config: AppThemeConfig, userId: String): Result<Unit> {
        val sanitized = config.copy(
            brandName = config.brandName.trim().ifBlank { "SIMANTAP" }.take(60),
            tagline = config.tagline.trim().ifBlank { "LPK IJEF CORP" }.take(80),
            primaryColor = ThemeColorUtils.normalizeHex(config.primaryColor, AppThemeConfig.DEFAULT_PRIMARY),
            secondaryColor = ThemeColorUtils.normalizeHex(config.secondaryColor, AppThemeConfig.DEFAULT_SECONDARY),
            surfaceColor = ThemeColorUtils.normalizeHex(config.surfaceColor, AppThemeConfig.DEFAULT_SURFACE),
            logoLightUrl = config.logoLightUrl.trim().take(500),
            logoDarkUrl = config.logoDarkUrl.trim().take(500),
            heroBannerUrl = config.heroBannerUrl.trim().take(500),
            loginBgUrl = config.loginBgUrl.trim().take(500),
            announcementBannerUrl = config.announcementBannerUrl.trim().take(500),
            cardPlaceholderJobUrl = config.cardPlaceholderJobUrl.trim().take(500)
        )
        // Always update local cache & live theme immediately
        writeLocalCache(sanitized)
        _themeConfig.value = sanitized

        if (userId.isBlank() || Firebase.auth.currentUser?.uid != userId) {
            return Result.success(Unit)
        }
        val path = "users/$userId/app_theme_config/active"
        return try {
            val docRef = firestoreDb().document(path)
            val exists = docRef.get().await().exists()
            val payload = mutableMapOf<String, Any>(
                "userId" to userId,
                "brandName" to sanitized.brandName,
                "tagline" to sanitized.tagline,
                "primaryColor" to sanitized.primaryColor,
                "secondaryColor" to sanitized.secondaryColor,
                "surfaceColor" to sanitized.surfaceColor,
                "logoLightUrl" to sanitized.logoLightUrl,
                "logoDarkUrl" to sanitized.logoDarkUrl,
                "heroBannerUrl" to sanitized.heroBannerUrl,
                "loginBgUrl" to sanitized.loginBgUrl,
                "announcementBannerUrl" to sanitized.announcementBannerUrl,
                "cardPlaceholderJobUrl" to sanitized.cardPlaceholderJobUrl,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (exists) {
                payload.remove("userId")
                docRef.update(payload).await()
            } else {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
