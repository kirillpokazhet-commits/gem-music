/*
 * Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package org.spotube.spotube.modules.home


import org.spotube.spotube.core.ui.theming.engine.AppComponents
import org.spotube.spotube.core.ui.theming.engine.AppSlots
import org.spotube.spotube.core.ui.theming.engine.AppState
import org.spotube.spotube.core.ui.theming.engine.ScreensSlots
import org.spotube.spotube.core.ui.theming.appBackground
import org.spotube.spotube.core.ui.theming.AppIcon
import org.spotube.millennium.composables.MillenniumButton
import org.spotube.millennium.composables.MillenniumIconButton
import org.spotube.millennium.composables.MillenniumIconButtonStyle
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape

import org.spotube.spotube.core.ui.theming.AppTheme
import com.composeunstyled.Text
import org.spotube.millennium.composables.MillenniumPullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composeunstyled.currentWindowWidthBreakpoint
import org.spotube.plugin_interfaces.plugin_apis.metadata.browse.MetadataBrowseGenre
import org.spotube.plugin_interfaces.plugin_apis.metadata.browse.MetadataBrowseItem
import org.spotube.plugin_interfaces.plugin_apis.metadata.browse.MetadataBrowseSection
import org.spotube.plugin_interfaces.plugin_apis.metadata.track.MetadataTrack
import org.spotube.spotube.PlatformType
import org.spotube.spotube.core.ui.component.AlbumCard
import org.spotube.spotube.core.ui.component.ApplicationMainBar
import org.spotube.spotube.core.ui.component.ArtistCard
import org.spotube.spotube.core.ui.component.ErrorDisplay
import org.spotube.spotube.core.ui.component.LoginRequiredDisplay
import org.spotube.spotube.core.ui.component.PlaylistCard
import org.spotube.spotube.core.ui.component.TrackCard
import org.spotube.spotube.core.ui.component.UserCard
import org.spotube.spotube.core.ui.component.FeaturedCarousel
import org.spotube.spotube.core.ui.component.VerticalScrollbar
import org.spotube.spotube.core.ui.component.cards.PlayableCard
import org.spotube.spotube.core.ui.component.dragScrollable
import org.spotube.spotube.core.ui.misc.SkeletonTree
import org.spotube.spotube.core.navigation.NavigationCommands
import org.spotube.spotube.core.navigation.Routes
import org.spotube.spotube.modules.plugin.MetadataAuthUiState
import org.spotube.spotube.modules.plugin.MetadataAuthViewModel
import org.spotube.spotube.modules.shell.ConnectStatusBanner
import org.spotube.spotube.resources.iconsax.IconsaxSoundTwotone
import org.spotube.spotube.getPlatform
import org.spotube.spotube.modules.shell.LocalAppShellBottomInset
import org.spotube.spotube.resources.iconsax.Iconsax
import org.spotube.spotube.resources.iconsax.IconsaxHeart2
import org.spotube.spotube.resources.iconsax.IconsaxMirroringScreen
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import spotube.composeapp.generated.resources.Res
import spotube.composeapp.generated.resources.common_retry
import spotube.composeapp.generated.resources.devices_title
import spotube.composeapp.generated.resources.home_title_browse
import spotube.composeapp.generated.resources.jam_screen_title
import spotube.composeapp.generated.resources.media_liked_tracks
import spotube.composeapp.generated.resources.search_see_all
import spotube.composeapp.generated.resources.spotube_logo
import spotube.composeapp.generated.resources.welcome_app_name
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.spotube.millennium.adaptive.WindowBreakpoints
import org.spotube.spotube.resources.iconsax.IconsaxMirrorScreenRegular

@Composable
fun HomeScreen(
    viewModel: HomeScreenViewModel,
    authViewModel: MetadataAuthViewModel = koinViewModel()
) {
    val navigationCommands = koinInject<NavigationCommands>()
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    // AppSidebar (which holds the Jam/Devices tabs) only appears at Expanded+; show the
    // top-bar actions whenever the sidebar is absent so Medium-width screens don't lose them (#3273).
    val isSmallScreen = currentWindowWidthBreakpoint() isBelow WindowBreakpoints.Expanded
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val recentLikedTracks by viewModel.recentLikedTracks.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    val selectedGenreId = when (val s = state) {
        is HomeScreenState.Data -> s.selectedGenreId
        else -> null
    }

    // Only reset scroll when the user switches genres; do not clobber restored scroll on back navigation.
    var lastGenreId by rememberSaveable { mutableStateOf(selectedGenreId) }
    LaunchedEffect(selectedGenreId) {
        if (selectedGenreId != lastGenreId) {
            lastGenreId = selectedGenreId
            listState.scrollToItem(0)
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo }
            .map { layoutInfo ->
                val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index
                val totalItems = layoutInfo.totalItemsCount
                Pair(lastVisibleIndex, totalItems)
            }
            .distinctUntilChanged()
            .collect { (lastVisibleIndex, totalItems) ->
                if (
                    lastVisibleIndex != null &&
                    totalItems > 0 &&
                    lastVisibleIndex >= totalItems - 2
                ) {
                    viewModel.loadMoreData()
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .appBackground()
    ) {
        ApplicationMainBar(
            backButton = false,
            title = {
                if (isSmallScreen) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.spotube_logo),
                            contentDescription = null,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(7.dp))
                        )
                        Text(
                            text = stringResource(Res.string.welcome_app_name),
                            style = AppTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = AppTheme.colors.onSurface
                        )
                    }
                } else {
                    Text(
                        stringResource(Res.string.home_title_browse),
                        style = AppTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }

            },
            actions = {
                if (isSmallScreen) {
                    MillenniumIconButton(
                        onClick = { navigationCommands.navigateTo(Routes.Devices) },
                        modifier = Modifier.size(44.dp),
                        style = MillenniumIconButtonStyle.Quiet
                    ) {
                        AppIcon(
                            imageVector = Iconsax.IconsaxMirrorScreenRegular,
                            contentDescription = stringResource(Res.string.devices_title),
                            size = 22.dp
                        )
                    }
                    MillenniumIconButton(
                        onClick = { navigationCommands.navigateTo(Routes.Jam) },
                        modifier = Modifier.size(44.dp),
                        style = MillenniumIconButtonStyle.Quiet
                    ) {
                        AppIcon(
                            imageVector = Iconsax.IconsaxSoundTwotone,
                            contentDescription = stringResource(Res.string.jam_screen_title),
                            size = 22.dp
                        )
                    }
                }
            })
        if (isSmallScreen) {
            ConnectStatusBanner(
                onOpenRemote = { navigationCommands.navigateTo(Routes.RemoteControl) },
                onOpenJam = { navigationCommands.navigateTo(Routes.Jam) }
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            if (!isSmallScreen) {
                HomeContent(
                    listState = listState,
                    state = state,
                    recentLikedTracks = recentLikedTracks,
                    authState = authState,
                    onLogin = authViewModel::login,
                    onRetry = { viewModel.refresh() },
                    onGenreSelected = { viewModel.selectGenre(it) },
                    onOpenLikedTracks = { navigationCommands.navigateTo(Routes.SavedTracks) })
            } else {
                MillenniumPullToRefreshBox(
                    isRefreshing = state is HomeScreenState.Loading,
                    onRefresh = {
                        viewModel.refresh()
                    },
                    modifier = Modifier.fillMaxSize()
                ) {
                    HomeContent(
                        listState = listState,
                        state = state,
                        recentLikedTracks = recentLikedTracks,
                        authState = authState,
                        onLogin = authViewModel::login,
                        onRetry = { viewModel.refresh() },
                        onGenreSelected = { viewModel.selectGenre(it) },
                        onOpenLikedTracks = { navigationCommands.navigateTo(Routes.SavedTracks) })
                }
            }

            VerticalScrollbar(
                listState = listState,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
            )
        }
    }
}

@Composable
private fun HomeContent(
    listState: androidx.compose.foundation.lazy.LazyListState,
    state: HomeScreenState,
    recentLikedTracks: List<MetadataTrack>,
    authState: MetadataAuthUiState,
    onLogin: () -> Unit,
    onRetry: () -> Unit,
    onGenreSelected: (String) -> Unit,
    onOpenLikedTracks: () -> Unit
) {
    val shellBottomInset = LocalAppShellBottomInset.current
    val screen = AppComponents.slot(ScreensSlots.ScreenRoot)[AppState.Default]
    val contentPadding = remember(shellBottomInset, screen) {
        PaddingValues(top = screen.topPadding, bottom = screen.bottomPadding + shellBottomInset)
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(screen.sectionSpacing)
    ) {
        when (state) {
            is HomeScreenState.Loading -> {
                if (authState.loginRequired) {
                    item {
                        LoginRequiredDisplay(
                            pluginName = authState.pluginName,
                            onLogin = onLogin,
                            isLoggingIn = authState.isLoggingIn,
                            modifier = Modifier.padding(vertical = 48.dp)
                        )
                    }
                } else {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            repeat(3) {
                                SkeletonTree(true) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(180.dp)
                                                .padding(horizontal = 16.dp)
                                        )
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            contentPadding = PaddingValues(horizontal = 16.dp)
                                        ) {
                                            items(4) {
                                                PlayableCard(
                                                    title = "Item Title",
                                                    subtitle = "Subtitle",
                                                    imageURL = "https://placehold.co/600x400"
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            is HomeScreenState.Error -> {
                item {
                    ErrorDisplay(
                        errorMessage = state.message,
                        onRetry = onRetry
                    )
                }
            }

            is HomeScreenState.Data -> {
                if (state.featuredItems.isNotEmpty()) {
                    item {
                        FeaturedCarousel(items = state.featuredItems)
                    }
                }

                if (recentLikedTracks.isNotEmpty()) {
                    item {
                        HomeLikedTracksSection(
                            tracks = recentLikedTracks,
                            onSeeAll = onOpenLikedTracks
                        )
                    }
                }

                if (state.genres.isNotEmpty()) {
                    item {
                        GenreTabs(
                            genres = state.genres,
                            selectedGenreId = state.selectedGenreId,
                            onGenreSelected = onGenreSelected
                        )
                    }
                }

                val currentSections = state.selectedGenreId?.let { state.browseSections[it] }

                if (state.selectedGenreId == null && state.featuredItems.isEmpty() && recentLikedTracks.isEmpty()) {
                    item {
                        if (authState.loginRequired) {
                            LoginRequiredDisplay(
                                pluginName = authState.pluginName,
                                onLogin = onLogin,
                                isLoggingIn = authState.isLoggingIn,
                                modifier = Modifier.padding(vertical = 48.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                MillenniumButton(onClick = onRetry) {
                                    Text(
                                        text = stringResource(Res.string.common_retry),
                                        singleLine = true,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                } else if (state.selectedGenreId != null && currentSections == null) {
                    item {
                        SkeletonTree(true) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .padding(horizontal = 16.dp)
                                )
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp)
                                ) {
                                    items(4) {
                                        PlayableCard(
                                            title = "Item Title",
                                            subtitle = "Subtitle",
                                            imageURL = "https://placehold.co/600x400"
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else if (currentSections != null) {
                    items(currentSections) { section ->
                        HomeSection(
                            title = section.title,
                            subtitle = section.description,
                            items = section.items
                        )
                    }
                }

                if (state is HomeScreenState.Data.LoadingMore) {
                    item {
                        SkeletonTree(true) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .padding(horizontal = 16.dp)
                                )
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp)
                                ) {
                                    items(4) {
                                        PlayableCard(
                                            title = "Item Title",
                                            subtitle = "Subtitle",
                                            imageURL = "https://placehold.co/600x400"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

    }
}

@Composable
private fun HomeLikedTracksSection(
    tracks: List<MetadataTrack>,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rowState = rememberLazyListState()
    val header = AppComponents.slot(ScreensSlots.SectionHeader)[AppState.Default]

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(header.spacing)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = header.horizontalPadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(Res.string.media_liked_tracks),
                style = header.titleStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(Res.string.search_see_all),
                style = AppTheme.typography.labelLarge,
                color = AppTheme.colors.primary,
                singleLine = true,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onSeeAll)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }

        LazyRow(
            state = rowState,
            modifier = Modifier.dragScrollable(rowState),
            contentPadding = PaddingValues(horizontal = header.horizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(header.itemSpacing),
            verticalAlignment = Alignment.Top
        ) {
            items(tracks, key = { it.id }) { track ->
                TrackCard(track = track)
            }
        }
    }
}

@Composable
private fun HomeSection(
    title: String,
    subtitle: String? = null,
    items: List<MetadataBrowseItem>,
    modifier: Modifier = Modifier
) {
    val rowState = rememberLazyListState()
    val header = AppComponents.slot(ScreensSlots.SectionHeader)[AppState.Default]

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(header.spacing)
    ) {
        Text(
            text = title,
            style = header.titleStyle,
            modifier = Modifier.padding(horizontal = header.horizontalPadding)
        )

        LazyRow(
            state = rowState,
            modifier = Modifier.dragScrollable(rowState),
            contentPadding = PaddingValues(horizontal = header.horizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(header.itemSpacing),
            verticalAlignment = Alignment.Top
        ) {
            items(items) { browseItem ->
                when (browseItem) {
                    is MetadataBrowseItem.Album -> AlbumCard(album = browseItem.data)
                    is MetadataBrowseItem.Artist -> ArtistCard(artist = browseItem.data)
                    is MetadataBrowseItem.Playlist -> PlaylistCard(playlist = browseItem.data)
                    is MetadataBrowseItem.Track -> TrackCard(track = browseItem.data)
                    is MetadataBrowseItem.User -> UserCard(user = browseItem.data)
                }
            }
        }
    }
}

@Composable
private fun GenreTabs(
    genres: List<MetadataBrowseGenre>,
    selectedGenreId: String?,
    onGenreSelected: (String) -> Unit
) {
    val rowState = rememberLazyListState()

    LazyRow(
        state = rowState,
        modifier = Modifier.dragScrollable(rowState),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(genres) { genre ->
            val isSelected = selectedGenreId == genre.id
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (isSelected) AppTheme.colors.primary else AppTheme.colors.surfaceContainerHigh
                    )
                    .semantics {
                        role = Role.Button
                        selected = isSelected
                    }
                    .clickable(onClick = { onGenreSelected(genre.id) })
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = genre.name,
                    style = AppTheme.typography.labelLarge.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = if (isSelected) AppTheme.colors.onPrimary else AppTheme.colors.onSurface,
                    singleLine = true,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
