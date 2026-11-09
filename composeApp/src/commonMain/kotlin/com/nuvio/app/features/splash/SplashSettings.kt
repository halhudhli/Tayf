package com.nuvio.app.features.splash

import com.nuvio.app.features.luxo.LuxoPrefsStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import kotlinx.serialization.json.Json

/** A tap on the splash asks the gate to move on. */
object SplashSkip {
    var requested by androidx.compose.runtime.mutableStateOf(false)
}

object SplashSettingsRepository {
    private const val storageKey = "splash_settings_v1"
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private val _state = MutableStateFlow(SplashSettings())
    val state: StateFlow<SplashSettings> = _state.asStateFlow()
    private var loaded = false

    fun ensureLoaded() {
        if (loaded) return
        loaded = true
        LuxoPrefsStorage.load(storageKey)?.let { payload ->
            runCatching { json.decodeFromString(SplashSettings.serializer(), payload) }
                .onSuccess { _state.value = it.sanitized() }
        }
        // Apply the Tayf identity once; keep previously saved alternatives selectable.
        if (LuxoPrefsStorage.load(TAYF_APPLIED_KEY) != "1") {
            val cur = _state.value
            _state.value = cur.copy(
                style = SplashBackgroundStyle.MAWJ,
                logoFont = SplashLogoFont.DEFAULT,
                backgroundColor = 0x0B0D18,
                accentColor = 0xA78BFA,
                durationMs = TAYF_INTRO_DURATION_MS,
                shortenWhenReady = false,
            ).sanitized()
            LuxoPrefsStorage.save(storageKey, json.encodeToString(SplashSettings.serializer(), _state.value))
            LuxoPrefsStorage.save(TAYF_APPLIED_KEY, "1")
        }
        if (LuxoPrefsStorage.load(STUDIO_APPLIED_KEY) != "1") {
            _state.value = _state.value.withApprovedStudioIntro(alreadyApplied = false).sanitized()
            LuxoPrefsStorage.save(storageKey, json.encodeToString(SplashSettings.serializer(), _state.value))
            LuxoPrefsStorage.save(STUDIO_APPLIED_KEY, "1")
        }
        if (LuxoPrefsStorage.load("tayf_portal_intro_applied_v1") != "1") {
            _state.value = _state.value.withPortalIntro(alreadyApplied = false).sanitized()
            LuxoPrefsStorage.save(storageKey, json.encodeToString(SplashSettings.serializer(), _state.value))
            LuxoPrefsStorage.save("tayf_portal_intro_applied_v1", "1")
        }
    }

    private const val STUDIO_APPLIED_KEY = "tayf_approved_cosmic_studio_v1"

    private const val TAYF_APPLIED_KEY = "tayf_cinematic_intro_v2"

    fun update(transform: (SplashSettings) -> SplashSettings) {
        ensureLoaded()
        val next = transform(_state.value).sanitized()
        _state.value = next
        LuxoPrefsStorage.save(storageKey, json.encodeToString(SplashSettings.serializer(), next))
    }

    fun reset() = update { SplashSettings() }

    /** How long the launch intro is held before the app may continue. */
    fun introDurationMs(): Long {
        ensureLoaded()
        val settings = _state.value
        return settings.effectiveIntroDurationMs()
    }

    /** Called once by the launch composition, never by the Settings preview. */
    fun launchIntroVariant(): TayfIntroVariant {
        ensureLoaded()
        val settings = _state.value
        if (!settings.enabled || settings.style != SplashBackgroundStyle.MAWJ) return TayfIntroVariant.PRISM
        val previous = LuxoPrefsStorage.load(LAST_TAYF_INTRO_KEY)?.let { name ->
            TayfIntroVariant.entries.firstOrNull { it.name == name }
        }
        val selected = chooseTayfIntro(settings.tayfIntro, previous)
        LuxoPrefsStorage.save(LAST_TAYF_INTRO_KEY, selected.name)
        return selected
    }

    private const val LAST_TAYF_INTRO_KEY = "tayf_last_launch_intro_v1"

    private fun SplashSettings.sanitized() = copy(
        logoScale = logoScale.coerceIn(0.5f, 1.8f),
        speed = speed.coerceIn(0.25f, 3f),
        density = density.coerceIn(0.2f, 2.5f),
        durationMs = if (style == SplashBackgroundStyle.MAWJ) TAYF_INTRO_DURATION_MS else durationMs.coerceIn(SplashSettings.MIN_DURATION_MS, SplashSettings.MAX_DURATION_MS),
        shortenWhenReady = shortenWhenReady && style != SplashBackgroundStyle.MAWJ,
    )
}
