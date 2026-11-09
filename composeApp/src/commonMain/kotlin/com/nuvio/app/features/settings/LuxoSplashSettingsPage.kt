@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package com.nuvio.app.features.settings

import com.nuvio.app.features.splash.SplashLogoFont
import com.nuvio.app.features.splash.TayfIntroVariant
import com.nuvio.app.features.splash.tayfIntroOptions
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.RadioButton
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.features.luxo.lx
import com.nuvio.app.features.splash.LuxoSplashScreen
import com.nuvio.app.features.splash.SplashBackgroundStyle
import com.nuvio.app.features.splash.SplashLogoAnimation
import com.nuvio.app.features.splash.SplashLogoVariant
import com.nuvio.app.features.splash.SplashSettings
import com.nuvio.app.features.splash.SplashSettingsRepository
import com.nuvio.app.features.splash.rgbColor
import kotlin.math.roundToInt

internal fun LazyListScope.luxoSplashSettingsContent(isTablet: Boolean) {
    item(key = "luxo_splash_settings") {
        LuxoSplashSettingsBody(isTablet = isTablet)
    }
}

private val backgroundSwatches = listOf(
    0x0D0D0D, 0x000000, 0x0B1020, 0x101828, 0x1A1033, 0x0E1F1A, 0x2A0E14, 0x1C1C22,
)

private val accentSwatches = listOf(
    0xC9CDD4, 0xFFFFFF, 0xE7C27D, 0xF2A7B5, 0xD98E5F, 0x4FD1A5, 0x6EC8FF, 0xB78CFF,
)

@Composable
private fun LuxoSplashSettingsBody(isTablet: Boolean) {
    val observatory = com.nuvio.app.core.ui.rememberTayfSurfaceStyle()
    val settings by remember {
        SplashSettingsRepository.ensureLoaded()
        SplashSettingsRepository.state
    }.collectAsStateWithLifecycle()
    var replayKey by remember { mutableIntStateOf(0) }
    val update: ((SplashSettings) -> SplashSettings) -> Unit = { SplashSettingsRepository.update(it) }

    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        // ------------------------------------------------ live preview
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isTablet) 300.dp else 230.dp)
                    .clip(observatory.shape(22.dp))
                    .border(1.dp, observatory.ink(Color.White).copy(alpha = 0.08f), observatory.shape(22.dp)),
            ) {
                LuxoSplashScreen(
                    settings = settings.copy(enabled = true),
                    replayKey = replayKey,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = lx("معاينة مباشرة", "Live preview"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = { replayKey++ }) {
                    Text(if (settings.style == SplashBackgroundStyle.MAWJ && settings.tayfIntro == TayfIntroVariant.RANDOM)
                        lx("جرّب افتتاحية أخرى", "Try another intro") else lx("إعادة تشغيل الحركة", "Replay animation"))
                }
            }
        }

        SettingsSection(title = lx("افتتاحيات طيف", "Tayf intros"), isTablet = isTablet) {
            SettingsGroup(isTablet = isTablet) {
                Text(
                    lx("كل افتتاحية مدتها خمس ثوانٍ. اختر النسخة الفضائية، أو الأصلية بلا فضاء، أو أحد الأنماط الأخرى.",
                        "Each intro lasts five seconds. Choose the cosmic version, the original without space, or another style."),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(Modifier.selectableGroup()) {
                    tayfIntroOptions.forEach { variant ->
                        TayfIntroChoice(
                            variant = variant,
                            selected = settings.style == SplashBackgroundStyle.MAWJ && settings.tayfIntro == variant,
                            onSelect = {
                                update { it.copy(style = SplashBackgroundStyle.MAWJ, tayfIntro = variant) }
                                replayKey++
                            },
                        )
                    }
                }
                if (settings.style == SplashBackgroundStyle.MAWJ) {
                    SettingsGroupDivider(isTablet)
                    SettingsSwitchRow(
                        title = lx("إظهار عبارة الافتتاحية", "Show intro tagline"),
                        description = lx("عبارة قصيرة ترافق شعار طيف", "A short phrase alongside the Tayf wordmark"),
                        checked = settings.showTagline,
                        isTablet = isTablet,
                        onCheckedChange = { enabled -> update { it.copy(showTagline = enabled) } },
                    )
                }
            }
        }

        // ------------------------------------------------ general
        SettingsSection(title = lx("عام", "General"), isTablet = isTablet) {
            SettingsGroup(isTablet = isTablet) {
                SettingsSwitchRow(
                    title = lx("إظهار شاشة البداية", "Show launch screen"),
                    description = lx(
                        "عند الإيقاف يفتح التطبيق على طول بدون الشاشة المتحركة",
                        "When off, the app opens straight away without the animated screen",
                    ),
                    checked = settings.enabled,
                    isTablet = isTablet,
                    onCheckedChange = { checked -> update { it.copy(enabled = checked) } },
                )
                SettingsGroupDivider(isTablet = isTablet)
                SettingsSwitchRow(
                    title = lx("توهّج خلف الشعار", "Glow behind logo"),
                    checked = settings.glow,
                    isTablet = isTablet,
                    onCheckedChange = { checked -> update { it.copy(glow = checked) } },
                )
                SettingsGroupDivider(isTablet = isTablet)
                SettingsSwitchRow(
                    title = lx("ألوان تتموج داخل الحروف 🌊", "Colours flowing inside the letters 🌊"),
                    description = lx("انعكاسات بنفسجية وسماوية داخل شعار طيف", "Purple and cyan reflections inside the Tayf wordmark"),
                    checked = settings.flowingLetters,
                    isTablet = isTablet,
                    onCheckedChange = { checked -> update { it.copy(flowingLetters = checked) } },
                )
                SettingsGroupDivider(isTablet = isTablet)
                SettingsSwitchRow(
                    title = lx("التخطي بضغطة", "Tap to skip"),
                    description = lx("الضغط على الشاشة ينهيها مباشرة", "A tap ends it straight away"),
                    checked = settings.tapToSkip,
                    isTablet = isTablet,
                    onCheckedChange = { checked -> update { it.copy(tapToSkip = checked) } },
                )
                SettingsGroupDivider(isTablet = isTablet)
                if (settings.style != SplashBackgroundStyle.MAWJ) {
                    SettingsSwitchRow(
                    title = lx("الاختصار لو جهز التطبيق", "End early when ready"),
                    description = lx("تنتهي بعد ثانية ونص إذا كان التطبيق جاهز قبل المدة المختارة", "Ends after 1.5 s if the app is ready before the chosen time"),
                    checked = settings.shortenWhenReady,
                    isTablet = isTablet,
                    onCheckedChange = { checked -> update { it.copy(shortenWhenReady = checked) } },
                )
                }
            }
        }

        val usesApprovedArtwork = settings.style == SplashBackgroundStyle.MAWJ &&
            settings.tayfIntro in listOf(TayfIntroVariant.COSMIC, TayfIntroVariant.STUDIO)
        SettingsSection(title = lx("الخلفية والألوان", "Background & colours"), isTablet = isTablet) {
            SettingsGroup(isTablet = isTablet) {
                LuxoBlock(isTablet) {
                    LuxoLabel(lx("طيف والخلفيات الإضافية", "Tayf & additional backgrounds"))
                    LuxoChips(
                        options = SplashBackgroundStyle.entries,
                        selected = settings.style,
                        label = { it.label() },
                        onSelect = { style -> update { it.copy(style = style) } },
                    )
                }
                if (!usesApprovedArtwork) {
                    SettingsGroupDivider(isTablet)
                    LuxoBlock(isTablet) {
                        LuxoColorChooser(
                            title = lx("لون الخلفية", "Background colour"),
                            color = settings.backgroundColor,
                            swatches = backgroundSwatches,
                            pickerIndex = 0,
                            onColor = { color -> update { it.copy(backgroundColor = color) } },
                        )
                    }
                    SettingsGroupDivider(isTablet)
                    LuxoBlock(isTablet) {
                        LuxoColorChooser(
                            title = lx("لون النجوم / الموجات / الجزيئات", "Stars / waves / particles colour"),
                            color = settings.accentColor,
                            swatches = accentSwatches,
                            pickerIndex = 1,
                            onColor = { color -> update { it.copy(accentColor = color) } },
                        )
                    }
                }
            }
        }

        if (settings.style == SplashBackgroundStyle.MAWJ) {
            SettingsSection(title = lx("شعار طيف", "Tayf wordmark"), isTablet = isTablet) {
                SettingsGroup(isTablet) {
                    LuxoBlock(isTablet) {
                        LuxoSlider(
                            title = lx("حجم الشعار", "Logo size"),
                            valueLabel = "${(settings.logoScale * 100).roundToInt()}%",
                            value = settings.logoScale,
                            range = 0.5f..1.8f,
                            onChange = { value -> update { it.copy(logoScale = value) } },
                        )
                    }
                }
            }
        } else {
        // ------------------------------------------------ logo
        SettingsSection(title = lx("الشعار", "Logo"), isTablet = isTablet) {
            SettingsGroup(isTablet = isTablet) {
                LuxoBlock(isTablet) {
                    LuxoLabel(lx("لون الشعار", "Logo finish"))
                    LuxoChips(
                        options = SplashLogoVariant.entries,
                        selected = settings.logoVariant,
                        label = { it.label() },
                        onSelect = { variant -> update { it.copy(logoVariant = variant) } },
                    )
                }
                SettingsGroupDivider(isTablet = isTablet)
                LuxoBlock(isTablet) {
                    LuxoLabel(lx("كلمة Tayf", "The Tayf word"))
                    Text(
                        text = lx(
                            "اختر «الشعار» لصورة الشعار، أو خط تنكتب فيه كلمة Tayf.",
                            "Pick “Logo” for the logo image, or a font to write Tayf in.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    LuxoChips(
                        options = SplashLogoFont.entries,
                        selected = settings.logoFont,
                        label = { it.label() },
                        onSelect = { font ->
                            update { it.copy(logoFont = font) }
                            replayKey++
                        },
                    )
                }
                if (settings.logoFont != SplashLogoFont.DEFAULT) {
                    SettingsGroupDivider(isTablet = isTablet)
                    LuxoBlock(isTablet) {
                        LuxoColorChooser(
                            title = lx("لون كلمة Tayf", "Tayf colour"),
                            color = settings.logoTextColor,
                            swatches = accentSwatches,
                            pickerIndex = 2,
                            onColor = { color -> update { it.copy(logoTextColor = color) } },
                        )
                    }
                }
                SettingsGroupDivider(isTablet = isTablet)
                LuxoBlock(isTablet) {
                    LuxoLabel(lx("حركة ظهور الشعار", "Logo entrance"))
                    LuxoChips(
                        options = SplashLogoAnimation.entries,
                        selected = settings.logoAnimation,
                        label = { it.label() },
                        onSelect = { animation ->
                            update { it.copy(logoAnimation = animation) }
                            replayKey++
                        },
                    )
                }
                SettingsGroupDivider(isTablet = isTablet)
                LuxoBlock(isTablet) {
                    LuxoSlider(
                        title = lx("حجم الشعار", "Logo size"),
                        valueLabel = "${(settings.logoScale * 100).roundToInt()}%",
                        value = settings.logoScale,
                        range = 0.5f..1.8f,
                        onChange = { value -> update { it.copy(logoScale = value) } },
                    )
                }
            }
        }

        }

        // ------------------------------------------------ motion & timing
        SettingsSection(title = lx("الحركة والمدة", "Motion & timing"), isTablet = isTablet) {
            SettingsGroup(isTablet = isTablet) {
                LuxoBlock(isTablet) {
                    LuxoSlider(
                        title = lx("سرعة الحركة", "Animation speed"),
                        valueLabel = "×${(settings.speed * 10).roundToInt() / 10f}",
                        value = settings.speed,
                        range = 0.25f..3f,
                        onChange = { value -> update { it.copy(speed = value) } },
                    )
                }
                SettingsGroupDivider(isTablet = isTablet)
                LuxoBlock(isTablet) {
                    LuxoSlider(
                        title = lx("الكثافة (عدد النجوم والجزيئات)", "Density (stars & particles)"),
                        valueLabel = "${(settings.density * 100).roundToInt()}%",
                        value = settings.density,
                        range = 0.2f..2.5f,
                        onChange = { value -> update { it.copy(density = value) } },
                    )
                }
                SettingsGroupDivider(isTablet = isTablet)
                LuxoBlock(isTablet) {
                    if (settings.style == SplashBackgroundStyle.MAWJ) {
                        Text(lx("افتتاحية طيف السينمائية: ٥ ثوانٍ كاملة", "Tayf cinematic intro: 5 full seconds"))
                    } else {
                    LuxoSlider(
                        title = lx("مدة ظهور الشاشة", "How long it stays"),
                        valueLabel = lx(
                            "${(settings.durationMs / 100) / 10f} ث",
                            "${(settings.durationMs / 100) / 10f}s",
                        ),
                        value = settings.durationMs.toFloat(),
                        range = SplashSettings.MIN_DURATION_MS.toFloat()..SplashSettings.MAX_DURATION_MS.toFloat(),
                        onChange = { value -> update { it.copy(durationMs = ((value / 100f).roundToInt() * 100)) } },
                    )
                    }
                }
            }
        }

        OutlinedButton(
            onClick = {
                SplashSettingsRepository.reset()
                replayKey++
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(lx("استرجاع الإعدادات الافتراضية", "Restore defaults"))
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun TayfIntroChoice(variant: TayfIntroVariant, selected: Boolean, onSelect: () -> Unit) {
    val (title, description) = when (variant) {
        TayfIntroVariant.PORTAL -> lx("بوابة طيف — الشعار المداري", "Tayf portal — orbital emblem") to lx("يتكوّن المدار ثم يظهر اسم طيف خلال خمس ثوانٍ", "The emblem assembles before the wordmark in five seconds")
        TayfIntroVariant.COSMIC -> lx("طيف الفضائي — التصميم المختار", "Cosmic Tayf — approved artwork") to lx("الصورة الفضائية مع طيف يتحرك حول الاسم ولمعة داخل الحروف", "The approved space artwork with flowing spectral light and letter reflections")
        TayfIntroVariant.STUDIO -> lx("طيف الأصلي — بلا فضاء", "Original Tayf — no space") to lx("نفس الصورة الأولى وحركة الضوء، للرجوع للتصميم الهادئ", "The original artwork with moving light and no space background")
        TayfIntroVariant.PRISM -> lx("الانكسار السينمائي", "Cinematic prism") to lx("شرائح ضوء تتشكل في كلمة طيف", "Refracted light forms the complete Tayf word")
        TayfIntroVariant.ORBIT -> lx("مدارات طيف", "Tayf orbits") to lx("مدارات ضوئية تتلاقى حول الشعار", "Light orbits converge around the wordmark")
        TayfIntroVariant.HORIZON -> lx("الأفق الضوئي", "Luminous horizon") to lx("خط ضوء يفتح أفقًا وتنهض منه طيف", "A horizon opens and Tayf rises into view")
        TayfIntroVariant.CONSTELLATION -> lx("كوكبة طيف", "Tayf constellation") to lx("نجوم وخيوط مضيئة تتجمع حول الاسم", "Stars and fine light trails gather around the name")
        TayfIntroVariant.RANDOM -> lx("افتتاحية مختلفة كل مرة", "Alternate intros") to lx("اختيار عشوائي دون تكرار الافتتاحية السابقة", "Random selection without immediately repeating an intro")
    }
    Row(
        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 76.dp)
            .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = .08f) else Color.Transparent)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RadioButton(selected = selected, onClick = null)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// ---------------------------------------------------------------- labels

@Composable
private fun SplashBackgroundStyle.label(): String = when (this) {
    SplashBackgroundStyle.MAWJ -> lx("طيف السينمائي ✨", "Tayf cinematic ✨")
    SplashBackgroundStyle.STARS -> lx("نجوم", "Stars")
    SplashBackgroundStyle.WAVES -> lx("موجات ضوئية", "Light waves")
    SplashBackgroundStyle.PARTICLES -> lx("جزيئات", "Particles")
    SplashBackgroundStyle.GRADIENT -> lx("تدرّج متحرك", "Moving gradient")
    SplashBackgroundStyle.SOLID -> lx("لون سادة", "Solid colour")
    SplashBackgroundStyle.AURORA_RIBBONS -> lx("شفق ✨", "Aurora ✨")
    SplashBackgroundStyle.FILM -> lx("شريط فيلم 🎞️", "Film strip 🎞️")
    SplashBackgroundStyle.CURTAIN -> lx("ستارة سينما 🎭", "Cinema curtain 🎭")
    SplashBackgroundStyle.NEON -> lx("نبض نيون 💡", "Neon pulse 💡")
    SplashBackgroundStyle.PROJECTOR -> lx("ضوء العارض 📽️", "Projector beam 📽️")
    SplashBackgroundStyle.SPOTLIGHTS -> lx("كشافات العرض الأول 🔦", "Premiere spotlights 🔦")
    SplashBackgroundStyle.FILM_LEADER -> lx("عدّاد الفيلم القديم ⏱️", "Film leader ⏱️")
    SplashBackgroundStyle.RAIN -> lx("مطر 🌧️", "Rain 🌧️")
    SplashBackgroundStyle.BOKEH -> lx("أضواء ضبابية ✨", "Bokeh ✨")
    SplashBackgroundStyle.WARP -> lx("قفزة فضائية 🚀", "Warp 🚀")
    SplashBackgroundStyle.OLD_FILM -> lx("بكرة قديمة 🎞️", "Old reel 🎞️")
}

@Composable
private fun SplashLogoAnimation.label(): String = when (this) {
    SplashLogoAnimation.FADE -> lx("تلاشي", "Fade")
    SplashLogoAnimation.ZOOM -> lx("تكبير", "Zoom")
    SplashLogoAnimation.PULSE -> lx("نبض", "Pulse")
    SplashLogoAnimation.NONE -> lx("بدون", "None")
    SplashLogoAnimation.SLIDE_UP -> lx("صعود", "Slide up")
    SplashLogoAnimation.DROP -> lx("سقوط وارتداد", "Drop")
    SplashLogoAnimation.FLIP -> lx("قلب", "Flip")
    SplashLogoAnimation.SPIN -> lx("دوران", "Spin")
    SplashLogoAnimation.FLICKER -> lx("وميض العارض", "Flicker")
}

@Composable
private fun SplashLogoVariant.label(): String = when (this) {
    SplashLogoVariant.SILVER -> lx("فضي", "Silver")
    SplashLogoVariant.ORIGINAL -> lx("الأصلي", "Original")
    SplashLogoVariant.GOLD -> lx("ذهبي", "Gold")
    SplashLogoVariant.ROSE_GOLD -> lx("ذهبي وردي", "Rose gold")
    SplashLogoVariant.COPPER -> lx("نحاسي", "Copper")
    SplashLogoVariant.EMERALD -> lx("زمردي", "Emerald")
    SplashLogoVariant.ARCTIC_BLUE -> lx("أزرق ثلجي", "Arctic blue")
    SplashLogoVariant.GRAPHITE -> lx("جرافيت", "Graphite")
}

@Composable
private fun SplashLogoFont.label(): String = when (this) {
    SplashLogoFont.MAWJ -> lx("طيف (ثمانية)", "Tayf (Thmanyah)")
    SplashLogoFont.DEFAULT -> lx("الشعار", "Logo")
    SplashLogoFont.CINZEL -> "Cinzel"
    SplashLogoFont.BEBAS -> "Bebas"
    SplashLogoFont.BARLOW -> "Barlow"
    SplashLogoFont.POPPINS -> "Poppins"
}

// ---------------------------------------------------------------- shared Luxo settings widgets

@Composable
internal fun LuxoBlock(isTablet: Boolean, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = if (isTablet) 20.dp else 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        content()
    }
}

@Composable
internal fun LuxoLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
internal fun <T> LuxoChips(
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelect(option) },
                label = { Text(label(option)) },
            )
        }
    }
}

@Composable
internal fun LuxoSlider(
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LuxoLabel(title)
        Text(
            text = valueLabel,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
    Slider(
        value = value.coerceIn(range.start, range.endInclusive),
        onValueChange = onChange,
        valueRange = range,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun LuxoColorChooser(
    title: String,
    color: Int,
    swatches: List<Int>,
    pickerIndex: Int,
    onColor: (Int) -> Unit,
) {
    val observatory = com.nuvio.app.core.ui.rememberTayfSurfaceStyle()
    var showCustom by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LuxoLabel(title)
        TextButton(onClick = { showCustom = !showCustom }) {
            Text(if (showCustom) lx("إخفاء", "Hide") else lx("لون مخصص", "Custom"))
        }
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        swatches.forEach { swatch ->
            val isSelected = swatch == color
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(rgbColor(swatch))
                    .border(
                        width = if (isSelected) 3.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else observatory.ink(Color.White).copy(alpha = 0.18f),
                        shape = CircleShape,
                    )
                    .clickable { onColor(swatch) },
            )
        }
    }
    if (showCustom) {
        ThemeColorPicker(
            color = color,
            colorIndex = pickerIndex,
            onColorChanged = onColor,
        )
    }
}
