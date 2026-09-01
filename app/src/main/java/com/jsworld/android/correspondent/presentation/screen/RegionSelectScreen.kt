package com.jsworld.android.correspondent.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jsworld.android.correspondent.core.AdConfig
import com.jsworld.android.correspondent.domain.model.RegionInfo
import com.jsworld.android.correspondent.presentation.component.AppBadge
import com.jsworld.android.correspondent.presentation.component.SectionHeader
import com.jsworld.android.correspondent.presentation.model.RegionSelectUiState
import com.jsworld.android.correspondent.presentation.theme.Radius
import com.jsworld.android.correspondent.presentation.theme.Sizes
import com.jsworld.android.correspondent.presentation.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegionSelectScreen(
    uiState: RegionSelectUiState,
    onBack: () -> Unit,
    onSelectLevel1: (String) -> Unit,
    onSelectRegion: (RegionInfo) -> Unit,
    onToggleFavorite: (RegionInfo) -> Unit,
    onConsumeFavoriteLimitMessage: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.favoriteLimitMessage) {
        val message = uiState.favoriteLimitMessage

        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onConsumeFavoriteLimitMessage()
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Text(
                        text = uiState.selectedLevel1 ?: "지역 선택",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "뒤로가기",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        },
        bottomBar = {
            AdBanner(productionAdUnitId = AdConfig.PROD_REGION_SELECT_BANNER)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            RegionSearchField(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange,
                modifier = Modifier.padding(
                    horizontal = Spacing.screenHorizontal,
                    vertical = Spacing.sm
                )
            )

            when {
                uiState.isLoading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }

                uiState.isSearching -> SearchResultList(
                    results = uiState.searchResults,
                    selectedRegionId = uiState.selectedRegionId,
                    favoriteRegionIds = uiState.favoriteRegionIds,
                    onSelectRegion = onSelectRegion,
                    onToggleFavorite = onToggleFavorite
                )

                uiState.selectedLevel1 == null -> Level1RegionList(
                    level1List = uiState.level1List,
                    selectedRegionLevel1 = uiState.selectedRegionLevel1,
                    favoriteRegions = uiState.favoriteRegions,
                    onSelectLevel1 = onSelectLevel1,
                    onSelectRegion = onSelectRegion,
                    onToggleFavorite = onToggleFavorite
                )

                else -> Level2RegionList(
                    regions = uiState.level2List,
                    selectedRegionId = uiState.selectedRegionId,
                    favoriteRegionIds = uiState.favoriteRegionIds,
                    onSelectRegion = onSelectRegion,
                    onToggleFavorite = onToggleFavorite
                )
            }
        }
    }
}

@Composable
private fun RegionSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text("지역 이름으로 찾기 (예: 영등포)") },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "검색어 지우기",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(Radius.pill),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedBorderColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Composable
private fun SearchResultList(
    results: List<RegionInfo>,
    selectedRegionId: String?,
    favoriteRegionIds: Set<String>,
    onSelectRegion: (RegionInfo) -> Unit,
    onToggleFavorite: (RegionInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    if (results.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = Spacing.xxl, vertical = Spacing.xxxl),
            // 검색창 바로 아래에 답이 오도록 위쪽에 붙인다.
            contentAlignment = Alignment.TopCenter
        ) {
            Text(
                text = "찾는 지역이 없어요.\n시·군·구 이름으로 검색해보세요.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = Spacing.screenHorizontal,
            end = Spacing.screenHorizontal,
            top = Spacing.xs,
            bottom = Spacing.xxl
        ),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        items(items = results, key = { "search_${it.id}" }) { region ->
            RegionRow(
                title = region.level2,
                subtitle = region.level1,
                isSelected = region.id == selectedRegionId,
                onClick = { onSelectRegion(region) },
                trailing = {
                    FavoriteIconButton(
                        isFavorite = region.id in favoriteRegionIds,
                        onClick = { onToggleFavorite(region) }
                    )
                }
            )
        }
    }
}

@Composable
private fun Level1RegionList(
    level1List: List<String>,
    selectedRegionLevel1: String?,
    favoriteRegions: List<RegionInfo>,
    onSelectLevel1: (String) -> Unit,
    onSelectRegion: (RegionInfo) -> Unit,
    onToggleFavorite: (RegionInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = Spacing.screenHorizontal,
            end = Spacing.screenHorizontal,
            top = Spacing.xs,
            bottom = Spacing.xxl
        ),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        if (favoriteRegions.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    SectionHeader(text = "즐겨찾기 지역")

                    AppBadge(text = "${favoriteRegions.size}/3")
                }
            }

            items(items = favoriteRegions, key = { "favorite_${it.id}" }) { region ->
                RegionRow(
                    title = region.level2,
                    subtitle = region.level1,
                    isSelected = false,
                    leadingIcon = true,
                    onClick = { onSelectRegion(region) },
                    trailing = {
                        FavoriteIconButton(
                            isFavorite = true,
                            onClick = { onToggleFavorite(region) }
                        )
                    }
                )
            }
        }

        item {
            SectionHeader(text = "전체 지역")
        }

        items(items = level1List, key = { it }) { level1 ->
            RegionRow(
                title = level1,
                subtitle = null,
                isSelected = level1 == selectedRegionLevel1,
                onClick = { onSelectLevel1(level1) },
                trailing = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier.size(Sizes.iconMd),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            )
        }
    }
}

@Composable
private fun Level2RegionList(
    regions: List<RegionInfo>,
    selectedRegionId: String?,
    favoriteRegionIds: Set<String>,
    onSelectRegion: (RegionInfo) -> Unit,
    onToggleFavorite: (RegionInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = Spacing.screenHorizontal,
            end = Spacing.screenHorizontal,
            top = Spacing.xs,
            bottom = Spacing.xxl
        ),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        item {
            Text(
                text = "별을 눌러 자주 보는 지역을 최대 3개까지 저장할 수 있어요.",
                modifier = Modifier.padding(
                    horizontal = Spacing.xs,
                    vertical = Spacing.xs
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(items = regions, key = { it.id }) { region ->
            RegionRow(
                title = region.level2,
                subtitle = if (region.id == selectedRegionId) "현재 선택된 지역" else null,
                isSelected = region.id == selectedRegionId,
                onClick = { onSelectRegion(region) },
                trailing = {
                    FavoriteIconButton(
                        isFavorite = region.id in favoriteRegionIds,
                        onClick = { onToggleFavorite(region) }
                    )
                }
            )
        }
    }
}

/**
 * 지역 목록의 한 줄.
 *
 * 시도 · 시군구 · 즐겨찾기 · 검색 결과가 서로 다른 카드 모양이었다.
 * 높이와 여백이 같은 한 가지 행으로 모은다.
 */
@Composable
private fun RegionRow(
    title: String,
    subtitle: String?,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: Boolean = false,
    trailing: (@Composable () -> Unit)? = null
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Radius.md),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Sizes.minTouchTarget + Spacing.xs)
                .padding(start = Spacing.lg, end = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            if (leadingIcon) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(Spacing.sm)
                            .size(Sizes.iconSm),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )

                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }

            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "선택됨",
                    modifier = Modifier.size(Sizes.iconMd),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            if (trailing != null) trailing()
        }
    }
}

@Composable
private fun FavoriteIconButton(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Default.Star else Icons.Outlined.StarBorder,
            contentDescription = if (isFavorite) "즐겨찾기 삭제" else "즐겨찾기 추가",
            modifier = Modifier.size(Sizes.iconLg),
            tint = if (isFavorite) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline
            }
        )
    }
}
