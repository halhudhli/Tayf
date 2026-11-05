package com.nuvio.app

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.*
import com.nuvio.app.features.settings.AppBrandWordmark
import com.nuvio.app.features.profiles.NuvioProfile
import org.jetbrains.compose.resources.painterResource

/** Opaque, adaptive chrome: no backdrop capture, refraction or full-screen blur pass. */
@Composable
internal fun TayfTabsDestination(
    selectedTab: AppScreenTab,
    initialHomeReady: Boolean,
    rootRouteActive: Boolean,
    showLiveTv: Boolean,
    requests: AppTabRequests,
    state: AppTabState,
    actions: (Boolean) -> AppTabActions,
    onTabSelected: (AppScreenTab) -> Unit,
    onProfileSelected: (NuvioProfile) -> Unit,
    onAddProfileRequested: () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 840.dp
        val tabActions = remember(actions, wide) { actions(wide) }
        var tonightOpen by remember { mutableStateOf(false) }
        val items = mainFloatingNavigationItems(
            highlightedTab = selectedTab,
            showLiveTv = showLiveTv,
            onTabSelected = onTabSelected,
            onProfileSelected = onProfileSelected,
            onAddProfileRequested = onAddProfileRequested,
            backdrop = null,
            onTabLongPressed = { tab ->
                when (tab) {
                    AppScreenTab.Home -> tonightOpen = true
                    AppScreenTab.Search -> { onTabSelected(tab); onTabSelected(tab) }
                    AppScreenTab.Library -> tabActions.onDownloadsClick()
                    else -> onTabSelected(tab)
                }
            },
        )
        CompositionLocalProvider(
            LocalNuvioBottomNavigationOverlayPadding provides 0.dp,
            LocalNuvioTabletNavLayout provides wide,
        ) {
            Row(Modifier.fillMaxSize().alpha(if (initialHomeReady) 1f else 0f).background(MaterialTheme.nuvio.colors.background)) {
                if (wide && rootRouteActive) TayfNavigation(items, rail = true)
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    Box(Modifier.weight(1f)) {
                        AppTabHost(
                            selectedTab = selectedTab,
                            requests = requests,
                            state = state,
                            actions = tabActions,
                            modifier = Modifier.fillMaxSize().then(
                                if (initialHomeReady) Modifier else Modifier.background(MaterialTheme.nuvio.colors.background),
                            ),
                        )
                    }
                    if (!wide && rootRouteActive) TayfNavigation(items, rail = false)
                }
            }
        }
        if (tonightOpen) com.nuvio.app.features.luxo.LuxoTonightSheet(
            onDismiss = { tonightOpen = false },
            onOpen = { picked -> tonightOpen = false; tabActions.onPosterClick?.invoke(picked) },
        )
    }
}

@Composable
internal fun TayfNavigation(
    items: List<FloatingNavigationItem>,
    rail: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.nuvio.colors
    if (rail) {
        Column(
            modifier.width(104.dp).fillMaxHeight().background(colors.surface)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical))
                .verticalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppBrandWordmark(Modifier.height(36.dp))
            Spacer(Modifier.height(20.dp))
            items.forEach { TayfNavigationItem(it, rail = true, modifier = Modifier.fillMaxWidth()) }
        }
    } else {
        BoxWithConstraints(modifier.fillMaxWidth().background(colors.surface)
            .windowInsetsPadding(WindowInsets.navigationBars)) {
            val itemWidth = (maxWidth / items.size.coerceAtLeast(1)).coerceIn(64.dp, 100.dp)
            val scroll = rememberScrollState()
            val selected = items.indexOfFirst { it.selected }.coerceAtLeast(0)
            val density = LocalDensity.current
            val viewport = maxWidth
            LaunchedEffect(selected, viewport, itemWidth) {
                val target = with(density) { (itemWidth * selected + itemWidth / 2 - viewport / 2).roundToPx() }
                scroll.animateScrollTo(target.coerceAtLeast(0))
            }
            Row(
                Modifier.align(Alignment.Center).horizontalScroll(scroll).padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items.forEach { TayfNavigationItem(it, rail = false, modifier = Modifier.width(itemWidth)) }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TayfNavigationItem(item: FloatingNavigationItem, rail: Boolean, modifier: Modifier) {
    val colors = MaterialTheme.nuvio.colors
    val tint = if (item.selected) colors.accent else colors.textSecondary
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier.clip(shape).background(if (item.selected) colors.accent.copy(alpha = 0.12f) else Color.Transparent)
            .combinedClickable(onClick = item.onClick, onLongClick = item.onLongClick)
            .padding(horizontal = 4.dp, vertical = if (rail) 12.dp else 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.size(26.dp), contentAlignment = Alignment.Center) {
            when {
                item.content != null -> item.content.invoke(item.onClick, tint)
                item.icon != null -> Icon(item.icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
                item.drawable != null -> Icon(painterResource(item.drawable), contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
            }
            if (item.badge > 0) Text(
                text = if (item.badge > 99) "99+" else item.badge.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onAccent,
                modifier = Modifier.align(Alignment.TopEnd).clip(RoundedCornerShape(6.dp)).background(colors.accent).padding(horizontal = 3.dp),
            )
        }
        Text(item.label, style = MaterialTheme.typography.labelSmall,
            fontWeight = if (item.selected) FontWeight.Bold else FontWeight.Medium,
            color = tint, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun BoxScope.TayfSettingsNavigation(
    wide: Boolean,
    showLiveTv: Boolean,
    onTabSelected: (AppScreenTab) -> Unit,
    onProfileSelected: (NuvioProfile) -> Unit,
    onAddProfileRequested: () -> Unit,
    onBottomOverlayChanged: (Dp) -> Unit,
    onStartOverlayChanged: (Dp) -> Unit,
) {
    val items = mainFloatingNavigationItems(AppScreenTab.Settings, showLiveTv, onTabSelected, onProfileSelected, onAddProfileRequested, null)
    val density = LocalDensity.current
    SideEffect { onStartOverlayChanged(if (wide) 104.dp else 0.dp) }
    TayfInterface(modifier = Modifier.align(if (wide) Alignment.CenterStart else Alignment.BottomCenter).onSizeChanged {
        onBottomOverlayChanged(if (wide) 0.dp else with(density) { it.height.toDp() })
    }) {
        TayfNavigation(items, rail = wide)
    }
}
