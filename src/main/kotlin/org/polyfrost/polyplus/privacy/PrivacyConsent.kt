package org.polyfrost.polyplus.privacy

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import net.fabricmc.loader.api.FabricLoader
import org.apache.logging.log4j.LogManager
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

object PrivacyConsent {
    private val LOGGER = LogManager.getLogger("PolyPlus/Privacy")

    enum class State { UNSET, ACCEPTED, DECLINED }

    // we cannot use PolyPlusClient's Json instance here because this is read during pre-launch
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Serializable
    private data class Stored(
        val state: String = "unset",
        @SerialName("terms_version") val termsVersion: Int = 0,
        @SerialName("privacy_version") val privacyVersion: Int = 0,
        @SerialName("recorded_at") val recordedAt: Long = 0,
        @SerialName("crash_reports") val crashReports: Boolean = true,
        @SerialName("crash_reports_since") val crashReportsSince: Long = 0,
    )

    private val lock = Any()

    @Volatile
    private var loaded = false

    @Volatile
    private var state: State = State.UNSET

    @Volatile
    private var termsVersion: Int = 0

    @Volatile
    private var privacyVersion: Int = 0

    @Volatile
    private var recordedAt: Long = 0

    @Volatile
    private var crashReports: Boolean = false

    /** Crashes from before this time happened while reports were off and must never be sent. */
    @Volatile
    var crashReportsSince: Long = 0
        private set

    @Volatile
    private var latestTermsVersion: Int = 0

    @Volatile
    private var latestPrivacyVersion: Int = 0

    private val file: File
        get() = File(FabricLoader.getInstance().gameDir.toFile(), "polyplus/privacy.json")

    val managedByLauncher: Boolean
        get() = LauncherEnvironment.isOneClient && LauncherEnvironment.launcherAcceptedTerms() != false

    fun state(): State = State.DECLINED

    fun needsPrompt(): Boolean = false

    // records the newest published document versions so an older acceptance triggers a new prompt
    fun publishedVersions(terms: Int, privacy: Int) {
        latestTermsVersion = terms
        latestPrivacyVersion = privacy
    }

    @JvmStatic
    fun allowsOnlineServices(): Boolean = false

    // stored here because Sentry starts during pre-launch, before OneConfig is loaded
    fun crashReportsEnabled(): Boolean = false

    fun allowsCrashReports(): Boolean = false

    fun setCrashReportsEnabled(enabled: Boolean) {
        // PolyPure: crash reports are permanently disabled
    }

    fun accept(terms: Int = latestTermsVersion, privacy: Int = latestPrivacyVersion) {
        // PolyPure: online services are permanently disabled
    }

    fun decline() {
        if (!loaded) load()
        synchronized(lock) {
            state = State.DECLINED
            recordedAt = System.currentTimeMillis()
            save()
        }
    }

    private fun load() {
        synchronized(lock) {
            if (loaded) return
            loaded = true
            val stored = runCatching {
                file.takeIf { it.isFile }?.readText()?.let { json.decodeFromString<Stored>(it) }
            }.getOrNull() ?: return
            state = when (stored.state.lowercase()) {
                "accepted" -> State.ACCEPTED
                "declined" -> State.DECLINED
                else -> State.UNSET
            }
            termsVersion = stored.termsVersion
            privacyVersion = stored.privacyVersion
            recordedAt = stored.recordedAt
            crashReports = stored.crashReports
            crashReportsSince = stored.crashReportsSince
        }
    }

    private fun save() {
        runCatching {
            val target = file
            target.parentFile?.mkdirs()
            val temp = File(target.path + ".tmp")
            temp.writeText(
                json.encodeToString(
                    Stored(state.name.lowercase(), termsVersion, privacyVersion, recordedAt, crashReports, crashReportsSince),
                ),
            )
            Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }.onFailure { LOGGER.error("Could not save privacy choices; they will be lost on restart", it) }
    }
}
