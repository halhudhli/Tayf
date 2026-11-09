package com.nuvio.app.features.splash

import kotlinx.serialization.Serializable
import kotlin.random.Random

@Serializable
enum class TayfIntroVariant { PRISM, ORBIT, HORIZON, CONSTELLATION, RANDOM, STUDIO, COSMIC, PORTAL }

internal val tayfConcreteIntros = listOf(
    TayfIntroVariant.PORTAL, TayfIntroVariant.COSMIC, TayfIntroVariant.STUDIO,
    TayfIntroVariant.PRISM, TayfIntroVariant.ORBIT,
    TayfIntroVariant.HORIZON, TayfIntroVariant.CONSTELLATION,
)

/** Keep selection stable for a whole scene. RANDOM never chooses the last concrete scene. */
internal fun chooseTayfIntro(
    requested: TayfIntroVariant,
    previous: TayfIntroVariant? = null,
    random: Random = Random.Default,
): TayfIntroVariant = if (requested != TayfIntroVariant.RANDOM) requested else
    tayfConcreteIntros.filter { it != previous }.random(random)

internal val tayfIntroOptions = tayfConcreteIntros + TayfIntroVariant.RANDOM

/** Apply the owner's approved studio design once, keeping opt-out and other preferences. */
internal fun SplashSettings.withApprovedStudioIntro(alreadyApplied: Boolean): SplashSettings =
    if (alreadyApplied) this else copy(
        style = SplashBackgroundStyle.MAWJ,
        tayfIntro = TayfIntroVariant.COSMIC,
        durationMs = TAYF_INTRO_DURATION_MS,
        shortenWhenReady = false,
    )
