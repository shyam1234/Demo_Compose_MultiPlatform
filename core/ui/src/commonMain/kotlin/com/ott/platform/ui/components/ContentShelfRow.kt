package com.ott.platform.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ott.platform.designsystem.OttColors
import com.ott.platform.designsystem.OttDimens
import com.ott.platform.domain.model.Channel
import com.ott.platform.domain.model.ContentShelf
import com.ott.platform.domain.model.RailContentType
import com.ott.platform.domain.model.ShelfCardStyle

@Composable
fun ContentShelfRow(
    shelf: ContentShelf,
    onChannelClick: (Channel) -> Unit,
    modifier: Modifier = Modifier,
    isTv: Boolean = false,
    onPlay: ((Channel) -> Unit)? = null,
) {
    val openChannel: (Channel) -> Unit = remember(onChannelClick, onPlay) {
        { channel ->
            if (onPlay != null && channel.canPlay) {
                onPlay(channel)
            } else {
                onChannelClick(channel)
            }
        }
    }

    when {
        shelf.isDiscoveryDock -> {
            DiscoveryDockShelf(
                shelf = shelf,
                onChannelActivate = openChannel,
                isTv = isTv,
                modifier = modifier,
            )
        }
        shelf.isThematic -> {
            ThematicShelf(
                shelf = shelf,
                onChannelActivate = openChannel,
                isTv = isTv,
                modifier = modifier,
            )
        }
        else -> {
            StandardShelf(
                shelf = shelf,
                onChannelActivate = openChannel,
                isTv = isTv,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun DiscoveryDockShelf(
    shelf: ContentShelf,
    onChannelActivate: (Channel) -> Unit,
    isTv: Boolean,
    modifier: Modifier = Modifier,
) {
    val horizontal = if (isTv) OttDimens.ScreenPadding else OttDimens.PhoneScreenPadding
    val tabs = shelf.discoveryDockTabs
    var selectedTabId by remember(shelf.id, tabs.map { it.id }) {
        mutableStateOf(tabs.firstOrNull()?.id.orEmpty())
    }
    val activeTab = tabs.firstOrNull { it.id == selectedTabId } ?: tabs.firstOrNull()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("shelf_discovery_dock_${shelf.id}"),
    ) {
        ShelfTitle(title = shelf.title, isTv = isTv, horizontal = horizontal)

        if (tabs.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = horizontal, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.testTag("discovery_dock_tabs_${shelf.id}"),
            ) {
                items(tabs, key = { it.id }) { tab ->
                    val selected = tab.id == activeTab?.id
                    FocusablePillButton(
                        label = tab.title,
                        onClick = { selectedTabId = tab.id },
                        style = if (selected) PillStyle.Primary else PillStyle.Secondary,
                        compact = !isTv,
                    )
                }
            }
        }

        if (activeTab != null) {
            if (activeTab.isThematic) {
                ThematicShelfBody(
                    shelf = activeTab,
                    onChannelActivate = onChannelActivate,
                    isTv = isTv,
                    showTitle = false,
                )
            } else {
                ShelfItemsRow(
                    shelf = activeTab,
                    onChannelActivate = onChannelActivate,
                    isTv = isTv,
                )
            }
        }
    }
}

@Composable
private fun ThematicShelf(
    shelf: ContentShelf,
    onChannelActivate: (Channel) -> Unit,
    isTv: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("shelf_thematic_${shelf.id}"),
    ) {
        ThematicShelfBody(
            shelf = shelf,
            onChannelActivate = onChannelActivate,
            isTv = isTv,
            showTitle = true,
        )
    }
}

/**
 * Thematic / branded rail matching the discovery-dock design:
 *
 * Height is driven by **content first** (poster + title/subtitle). CMS banner aspect is only
 * a floor on wide screens — never a ceiling that shrinks phone/tablet rails or clips metadata.
 *
 * Background art uses uniform [ContentScale.Crop] + [Alignment.CenterStart]:
 * - no vertical/horizontal stretch
 * - left brand/logo stays visible
 * - art always covers the full placeholder (including the trailing edge)
 *
 * Cards start at 40% width; focus restores last focused card (focusRestorer).
 */
@Composable
private fun ThematicShelfBody(
    shelf: ContentShelf,
    onChannelActivate: (Channel) -> Unit,
    isTv: Boolean,
    showTitle: Boolean,
) {
    val horizontal = if (isTv) OttDimens.ScreenPadding else OttDimens.PhoneScreenPadding
    val innerPad = if (isTv) OttDimens.ThematicRailInnerPadding else OttDimens.PhoneThematicRailInnerPadding
    val corner = if (isTv) OttDimens.ThematicRailCorner else OttDimens.PhoneThematicRailCorner
    // Square off the trailing edge so a full-bleed right side stays flush with the viewport.
    val containerShape = RoundedCornerShape(
        topStart = corner,
        bottomStart = corner,
        topEnd = 0.dp,
        bottomEnd = 0.dp,
    )
    val firstCardFocus = remember(shelf.id) { FocusRequester() }
    val listState = rememberLazyListState()
    val cardHeight = when (shelf.cardStyle) {
        ShelfCardStyle.Portrait -> if (isTv) OttDimens.TvPortraitCardHeight else OttDimens.PortraitCardHeight
        ShelfCardStyle.Square -> if (isTv) OttDimens.TvSquareCardSize else OttDimens.SquareCardSize
        ShelfCardStyle.Banner -> if (isTv) OttDimens.TvBannerCardHeight else OttDimens.BannerCardHeight
        ShelfCardStyle.Landscape -> if (isTv) OttDimens.TvCardHeight else OttDimens.CardHeight
    }
    // Match ChannelCard focusHalo so rings stay inside the rail slot.
    val focusInset = if (isTv) 16.dp else 12.dp
    // In-panel padding around the card column (poster + metadata).
    val contentPad = if (isTv) 18.dp else 14.dp
    // LazyRow clips children — rail height must fit poster + metadata or titles are cut.
    val contentBlockHeight = cardHeight + OttDimens.CardTitleHeight + contentPad * 2
    val bgAspect = shelf.backgroundImageAspectRatio
        ?.takeIf { it > 0.1f }
        ?: OttDimens.ThematicRailDefaultAspect

    if (showTitle) {
        ShelfTitle(
            title = shelf.title,
            isTv = isTv,
            horizontal = horizontal,
            accent = true,
        )
        Spacer(Modifier.height(if (isTv) 10.dp else 6.dp))
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            // Leading screen inset only — branded panel runs to the trailing edge.
            .padding(start = horizontal)
            .graphicsLayer { clip = false }
            .focusGroup()
            .focusRestorer()
            .testTag("thematic_container_${shelf.id}"),
    ) {
        val panelWidth = maxWidth
        val bgArtHeight = panelWidth / bgAspect
        // Content floor (phone/tablet) + CMS art floor (wide TV). Never shrink below content.
        val panelInnerHeight = maxOf(contentBlockHeight, bgArtHeight)
        val railHeight = panelInnerHeight + focusInset * 2

        val logoGutter = panelWidth * OttDimens.ThematicCardStartFraction
        val cardStartGap = if (isTv) 16.dp else 10.dp

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(railHeight)
                .graphicsLayer { clip = false },
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .padding(vertical = focusInset)
                    .clip(containerShape)
                    .background(Color(0xFF0B2748).copy(alpha = 0.92f)),
            ) {
                if (!shelf.backgroundImageUrl.isNullOrBlank()) {
                    RemoteImage(
                        url = shelf.backgroundImageUrl,
                        contentDescription = null,
                        // Uniform scale to cover the placeholder — no stretch. CenterStart
                        // keeps the CMS logo; trailing source pixels may clip on tall/narrow
                        // panels so the placeholder itself stays fully filled edge-to-edge.
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.CenterStart,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.Transparent,
                                    OttDimens.ThematicCardStartFraction to Color.Transparent,
                                    0.52f to Color(0x18081C36),
                                    0.70f to Color(0x44050F1E),
                                    1.0f to Color(0x77050F1E),
                                ),
                            ),
                        ),
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth()
                    .padding(start = logoGutter)
                    .graphicsLayer { clip = false },
                contentAlignment = Alignment.CenterStart,
            ) {
                ShelfItemsRow(
                    shelf = shelf,
                    onChannelActivate = onChannelActivate,
                    isTv = isTv,
                    listState = listState,
                    contentPadding = PaddingValues(
                        start = cardStartGap,
                        end = innerPad + if (isTv) 12.dp else 8.dp,
                        top = contentPad,
                        bottom = contentPad,
                    ),
                    fillWidth = true,
                    firstItemFocusRequester = firstCardFocus,
                )
            }
        }
    }
}

@Composable
private fun StandardShelf(
    shelf: ContentShelf,
    onChannelActivate: (Channel) -> Unit,
    isTv: Boolean,
    modifier: Modifier = Modifier,
) {
    val horizontal = if (isTv) OttDimens.ScreenPadding else OttDimens.PhoneScreenPadding
    Column(
        modifier = modifier
            .fillMaxWidth()
            .focusGroup()
            .focusRestorer()
            .testTag("shelf_${shelf.id}"),
    ) {
        Text(
            text = shelf.title,
            style = if (isTv) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleMedium,
            color = OttColors.OnSurface,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = horizontal),
        )
        ShelfItemsRow(
            shelf = shelf,
            onChannelActivate = onChannelActivate,
            isTv = isTv,
        )
    }
}

@Composable
private fun ShelfTitle(
    title: String,
    isTv: Boolean,
    horizontal: Dp,
    accent: Boolean = false,
) {
    Text(
        text = title,
        style = if (isTv) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleMedium,
        color = if (accent) OttColors.AccentSoft else OttColors.OnSurface,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = horizontal),
    )
}

@Composable
private fun ShelfItemsRow(
    shelf: ContentShelf,
    onChannelActivate: (Channel) -> Unit,
    isTv: Boolean,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues? = null,
    fillWidth: Boolean = true,
    listState: LazyListState = rememberLazyListState(),
    firstItemFocusRequester: FocusRequester? = null,
) {
    val horizontal = if (isTv) OttDimens.ScreenPadding else OttDimens.PhoneScreenPadding
    val gap = when (shelf.cardStyle) {
        ShelfCardStyle.Portrait -> if (isTv) 22.dp else 12.dp
        ShelfCardStyle.Square -> if (isTv) 20.dp else 12.dp
        ShelfCardStyle.Banner -> if (isTv) 24.dp else 14.dp
        ShelfCardStyle.Landscape -> if (isTv) OttDimens.RowGap else OttDimens.PhoneRowGap
    }
    val padding = contentPadding ?: PaddingValues(
        start = horizontal,
        // Extra end inset so the last card isn't clipped at the viewport edge.
        end = horizontal + if (isTv) 24.dp else 12.dp,
        // Extra room so focused scale + title/subtitle are not clipped by LazyColumn/LazyRow.
        top = if (isTv) 22.dp else 10.dp,
        bottom = if (isTv) 40.dp else 22.dp,
    )
    // Horizontal scroll is owned solely by ChannelCard bringIntoView — no animateScrollToItem.
    val rowModifier = modifier
        .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
        .graphicsLayer { clip = false }
        .focusGroup()
        .focusRestorer()

    if (shelf.items.isEmpty()) {
        Box(
            modifier = rowModifier
                .padding(padding)
                .height(if (isTv) 48.dp else 36.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = "No titles in this rail",
                color = OttColors.OnSurfaceMuted,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        return
    }

    if (shelf.contentType == RailContentType.Grid && shelf.items.size >= 4) {
        val columns = remember(shelf.items) { shelf.items.chunked(2) }
        LazyRow(
            state = listState,
            modifier = rowModifier,
            contentPadding = padding,
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            itemsIndexed(columns, key = { idx, col -> "${shelf.id}_col_${idx}_${col.first().id.value}" }) { colIndex, columnItems ->
                Column(verticalArrangement = Arrangement.spacedBy(if (isTv) 18.dp else 12.dp)) {
                    columnItems.forEachIndexed { rowIndex, channel ->
                        val isFirst = colIndex == 0 && rowIndex == 0
                        ChannelCard(
                            channel = channel,
                            onClick = { onChannelActivate(channel) },
                            style = shelf.cardStyle,
                            contentType = shelf.contentType,
                            rawDisplayType = shelf.rawDisplayType,
                            isTv = isTv,
                            modifier = Modifier.then(
                                if (isFirst && firstItemFocusRequester != null) {
                                    Modifier.focusRequester(firstItemFocusRequester)
                                } else {
                                    Modifier
                                },
                            ),
                        )
                    }
                }
            }
        }
    } else {
        LazyRow(
            state = listState,
            modifier = rowModifier,
            contentPadding = padding,
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            itemsIndexed(shelf.items, key = { idx, item -> "${shelf.id}_${idx}_${item.id.value}" }) { index, channel ->
                ChannelCard(
                    channel = channel,
                    onClick = { onChannelActivate(channel) },
                    style = shelf.cardStyle,
                    contentType = shelf.contentType,
                    rawDisplayType = shelf.rawDisplayType,
                    rank = if (shelf.contentType == RailContentType.Top10) index + 1 else null,
                    isTv = isTv,
                    modifier = Modifier.then(
                        if (index == 0 && firstItemFocusRequester != null) {
                            Modifier.focusRequester(firstItemFocusRequester)
                        } else {
                            Modifier
                        },
                    ),
                )
            }
        }
    }
}
