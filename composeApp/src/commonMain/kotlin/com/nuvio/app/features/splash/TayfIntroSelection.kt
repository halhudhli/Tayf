package com.nuvio.app.features.splash

import kotlinx.serialization.Serializable
import kotlin.random.Random

@Serializable
enum class TayfIntroVariant { PRISM, ORBIT, HORIZON, CONSTELLATION, RANDOM }

internal val tayfConcreteIntros = listOf(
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
