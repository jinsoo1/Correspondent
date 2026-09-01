package com.jsworld.android.correspondent.presentation.screen

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.jsworld.android.correspondent.core.AdConfig
import com.jsworld.android.correspondent.domain.model.CharacterType
import com.jsworld.android.correspondent.domain.model.RegionInfo
import com.jsworld.android.correspondent.domain.model.TemperatureSensitivity
import com.jsworld.android.correspondent.domain.model.WeatherCharacterState
import com.jsworld.android.correspondent.presentation.component.AppCard
import com.jsworld.android.correspondent.presentation.component.AppSectionCard
import com.jsworld.android.correspondent.presentation.component.SettingNavigationRow
import com.jsworld.android.correspondent.presentation.component.SettingPickerRow
import com.jsworld.android.correspondent.presentation.component.SettingRadioRow
import com.jsworld.android.correspondent.presentation.component.SettingRow
import com.jsworld.android.correspondent.presentation.component.SettingSwitchRow
import com.jsworld.android.correspondent.presentation.component.WeatherCharacterImage
import com.jsworld.android.correspondent.presentation.model.SettingsUiState
import com.jsworld.android.correspondent.presentation.theme.Radius
import com.jsworld.android.correspondent.presentation.theme.Sizes
import com.jsworld.android.correspondent.presentation.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onBackClick: () -> Unit,
    onNoticeClick: () -> Unit,
    onCharacterSelected: (CharacterType) -> Unit,
    onTemperatureSensitivitySelected: (TemperatureSensitivity) -> Unit,
    onRegionClick: () -> Unit,
    onCommuteEnabledChange: (Boolean) -> Unit,
    onCommuteDepartureRegionSelected: (String) -> Unit,
    onCommuteArrivalRegionSelected: (String) -> Unit,
    onCommuteDepartureTimeSelected: (String) -> Unit,
    onCommuteArrivalTimeSelected: (String) -> Unit,
    onCommuteDurationSelected: (Int?) -> Unit,
    onCommuteMorningNotifyChange: (Boolean) -> Unit,
    onCommuteEveningNotifyChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var hasNotificationPermission by remember { mutableStateOf(context.canPostNotifications()) }
    var permissionDenied by remember { mutableStateOf(false) }

    // 시스템 설정에서 알림을 껐다 켜고 돌아올 수 있어, 화면에 돌아올 때마다 다시 확인한다.
    LifecycleResumeEffect(Unit) {
        hasNotificationPermission = context.canPostNotifications()
        onPauseOrDispose { }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
        permissionDenied = !granted
        // 허용된 뒤에만 실제로 켠다. 거부하면 꺼진 상태를 유지한다.
        if (granted) onCommuteEnabledChange(true)
    }

    // 알림 권한이 없으면 켜도 알림이 오지 않으므로, 권한을 먼저 받고 나서 켠다.
    val onCommuteEnabled: (Boolean) -> Unit = { enabled ->
        when {
            !enabled -> onCommuteEnabledChange(false)
            hasNotificationPermission -> onCommuteEnabledChange(true)
            else -> notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Text(
                        text = "설정",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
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
            AdBanner(productionAdUnitId = AdConfig.PROD_SETTINGS_BANNER)
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = Spacing.screenHorizontal,
                top = innerPadding.calculateTopPadding() + Spacing.sm,
                end = Spacing.screenHorizontal,
                bottom = innerPadding.calculateBottomPadding() + Spacing.xxl
            ),
            verticalArrangement = Arrangement.spacedBy(Spacing.betweenCards)
        ) {
            item {
                AppCard {
                    SettingNavigationRow(
                        title = "앱 소식",
                        subtitle = "업데이트 · 안내사항을 확인할 수 있어요",
                        leadingIcon = Icons.Default.Campaign,
                        onClick = onNoticeClick
                    )
                }
            }

            item {
                CharacterSection(
                    selectedCharacter = uiState.selectedCharacter,
                    onCharacterSelected = onCharacterSelected
                )
            }

            item {
                TemperatureSensitivitySection(
                    selectedSensitivity = uiState.temperatureSensitivity,
                    onSensitivitySelected = onTemperatureSensitivitySelected
                )
            }

            item {
                AppCard {
                    SettingNavigationRow(
                        title = "지역 설정",
                        subtitle = uiState.selectedRegionName.ifBlank { "선택한 지역이 없어요" },
                        leadingIcon = Icons.Default.LocationOn,
                        onClick = onRegionClick
                    )
                }
            }

            item {
                CommuteSection(
                    uiState = uiState,
                    hasNotificationPermission = hasNotificationPermission,
                    permissionDenied = permissionDenied,
                    onOpenNotificationSettings = { context.openAppNotificationSettings() },
                    onEnabledChange = onCommuteEnabled,
                    onDepartureRegionSelected = onCommuteDepartureRegionSelected,
                    onArrivalRegionSelected = onCommuteArrivalRegionSelected,
                    onDepartureTimeSelected = onCommuteDepartureTimeSelected,
                    onArrivalTimeSelected = onCommuteArrivalTimeSelected,
                    onDurationSelected = onCommuteDurationSelected,
                    onMorningNotifyChange = onCommuteMorningNotifyChange,
                    onEveningNotifyChange = onCommuteEveningNotifyChange
                )
            }

            item {
                AppCard {
                    SettingRow(
                        title = "버전",
                        trailing = {
                            Text(
                                text = uiState.appVersion,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 캐릭터
// ─────────────────────────────────────────────────────────────

@Composable
private fun CharacterSection(
    selectedCharacter: CharacterType,
    onCharacterSelected: (CharacterType) -> Unit,
    modifier: Modifier = Modifier
) {
    AppSectionCard(
        title = "캐릭터 선택",
        subtitle = "말풍선으로 날씨를 알려줄 캐릭터예요",
        modifier = modifier
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            CharacterSelectItem(
                title = "남자 캐릭터",
                characterType = CharacterType.MALE,
                selected = selectedCharacter == CharacterType.MALE,
                onClick = { onCharacterSelected(CharacterType.MALE) },
                modifier = Modifier.weight(1f)
            )

            CharacterSelectItem(
                title = "여자 캐릭터",
                characterType = CharacterType.FEMALE,
                selected = selectedCharacter == CharacterType.FEMALE,
                onClick = { onCharacterSelected(CharacterType.FEMALE) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun CharacterSelectItem(
    title: String,
    characterType: CharacterType,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(Radius.lg),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            WeatherCharacterImage(
                characterType = characterType,
                weatherState = WeatherCharacterState.SUNNY,
                modifier = Modifier.size(88.dp)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                // 선택 표시를 공백 문자 + 투명색으로 자리만 잡던 것을,
                // 선택됐을 때만 나오는 체크 아이콘으로 바꿨다.
                if (selected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "선택됨",
                        modifier = Modifier.size(Sizes.iconSm),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 온도 민감도
// ─────────────────────────────────────────────────────────────

@Composable
private fun TemperatureSensitivitySection(
    selectedSensitivity: TemperatureSensitivity,
    onSensitivitySelected: (TemperatureSensitivity) -> Unit,
    modifier: Modifier = Modifier
) {
    AppSectionCard(
        title = "온도 민감도",
        subtitle = "추천 기준 온도를 사용자에 맞게 보정해요",
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        SettingRadioRow(
            title = "더위를 많이 타요",
            selected = selectedSensitivity == TemperatureSensitivity.HEAT_SENSITIVE,
            onClick = { onSensitivitySelected(TemperatureSensitivity.HEAT_SENSITIVE) }
        )

        SettingRadioRow(
            title = "보통이에요",
            selected = selectedSensitivity == TemperatureSensitivity.NORMAL,
            onClick = { onSensitivitySelected(TemperatureSensitivity.NORMAL) }
        )

        SettingRadioRow(
            title = "추위를 많이 타요",
            selected = selectedSensitivity == TemperatureSensitivity.COLD_SENSITIVE,
            onClick = { onSensitivitySelected(TemperatureSensitivity.COLD_SENSITIVE) }
        )
    }
}

// ─────────────────────────────────────────────────────────────
// 출퇴근 모드
// ─────────────────────────────────────────────────────────────

@Composable
private fun CommuteSection(
    uiState: SettingsUiState,
    hasNotificationPermission: Boolean,
    permissionDenied: Boolean,
    onOpenNotificationSettings: () -> Unit,
    onEnabledChange: (Boolean) -> Unit,
    onDepartureRegionSelected: (String) -> Unit,
    onArrivalRegionSelected: (String) -> Unit,
    onDepartureTimeSelected: (String) -> Unit,
    onArrivalTimeSelected: (String) -> Unit,
    onDurationSelected: (Int?) -> Unit,
    onMorningNotifyChange: (Boolean) -> Unit,
    onEveningNotifyChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val canUseCommute = uiState.favoriteRegions.size >= 2
    // 권한이 없으면 알림이 오지 않으므로 실제로 켜진 상태로 보지 않는다.
    val effectivelyEnabled = canUseCommute && uiState.commuteEnabled && hasNotificationPermission

    AppSectionCard(
        title = "출퇴근 모드",
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        SettingSwitchRow(
            title = "출퇴근 모드",
            subtitle = "아침엔 집, 낮·저녁엔 회사 날씨로 코디를 맞춰줘요",
            checked = effectivelyEnabled,
            onCheckedChange = onEnabledChange,
            enabled = canUseCommute
        )

        when {
            !canUseCommute -> {
                CommuteNotice(
                    text = "즐겨찾기 지역을 2곳 이상 추가하면 출퇴근 모드를 사용할 수 있어요."
                )
            }

            !hasNotificationPermission && (uiState.commuteEnabled || permissionDenied) -> {
                // 권한을 거부했거나 나중에 껐을 때. 한 번 거부하면 다시 물어도 창이 안 뜨므로
                // 시스템 설정으로 보내는 것이 확실하다.
                CommuteNotice(
                    text = "알림 권한이 없어 출퇴근 알림을 보낼 수 없어요. 알림을 허용하면 켤 수 있습니다.",
                    isError = true
                )

                TextButton(
                    onClick = onOpenNotificationSettings,
                    contentPadding = PaddingValues(horizontal = Spacing.xs)
                ) {
                    Text("알림 설정 열기")
                }
            }

            effectivelyEnabled -> {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = Spacing.sm),
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                RegionPickerRow(
                    title = "집 (아침)",
                    selectedName = uiState.commuteDepartureRegionName,
                    regions = uiState.favoriteRegions,
                    onSelect = onDepartureRegionSelected
                )

                RegionPickerRow(
                    title = "회사·학교 (낮·저녁)",
                    selectedName = uiState.commuteArrivalRegionName,
                    regions = uiState.favoriteRegions,
                    onSelect = onArrivalRegionSelected
                )

                TimePickerRow(
                    title = "출근 시각",
                    time = uiState.commuteDepartureTime,
                    onTimeSelected = onDepartureTimeSelected
                )

                TimePickerRow(
                    title = "퇴근 시각",
                    time = uiState.commuteArrivalTime,
                    onTimeSelected = onArrivalTimeSelected
                )

                DurationPickerRow(
                    minutes = uiState.commuteDurationMinutes,
                    onSelected = onDurationSelected
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = Spacing.sm),
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                SettingSwitchRow(
                    title = "출근 알림",
                    subtitle = "출근 시간 약 30분 전에 알려드려요",
                    checked = uiState.commuteMorningNotify,
                    onCheckedChange = onMorningNotifyChange
                )

                SettingSwitchRow(
                    title = "퇴근 알림",
                    subtitle = "퇴근 시간 약 30분 전에 알려드려요",
                    checked = uiState.commuteEveningNotify,
                    onCheckedChange = onEveningNotifyChange
                )

                uiState.commuteLastAttempt?.let { lastAttempt ->
                    Text(
                        text = "마지막 알림 시도: $lastAttempt",
                        modifier = Modifier.padding(top = Spacing.sm),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun CommuteNotice(
    text: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Radius.md),
        color = if (isError) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        }
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(Spacing.md),
            style = MaterialTheme.typography.bodySmall,
            color = if (isError) {
                MaterialTheme.colorScheme.onErrorContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}

@Composable
private fun RegionPickerRow(
    title: String,
    selectedName: String,
    regions: List<RegionInfo>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        SettingPickerRow(
            title = title,
            value = selectedName,
            onClick = { expanded = true }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            regions.forEach { region ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "${region.level1} ${region.level2}",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    onClick = {
                        onSelect(region.id)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun TimePickerRow(
    title: String,
    time: String,
    onTimeSelected: (String) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    SettingPickerRow(
        title = title,
        value = time,
        onClick = { showDialog = true }
    )

    if (showDialog) {
        FifteenMinTimePickerDialog(
            initialTime = time,
            onConfirm = {
                onTimeSelected(it)
                showDialog = false
            },
            onDismiss = { showDialog = false }
        )
    }
}

@Composable
private fun DurationPickerRow(
    minutes: Int?,
    onSelected: (Int?) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    SettingPickerRow(
        title = "출퇴근 소요 시간",
        subtitle = "설정하면 도착 시간대 비·눈 예보까지 판단해 알려드려요",
        value = minutes?.let { "${it}분" } ?: "미설정",
        onClick = { showDialog = true }
    )

    if (showDialog) {
        DurationPickerDialog(
            initialMinutes = minutes,
            onConfirm = {
                onSelected(it)
                showDialog = false
            },
            onDismiss = { showDialog = false }
        )
    }
}

// ─────────────────────────────────────────────────────────────
// 선택 창
// ─────────────────────────────────────────────────────────────

@Composable
private fun DurationPickerDialog(
    initialMinutes: Int?,
    onConfirm: (Int?) -> Unit,
    onDismiss: () -> Unit
) {
    var minutes by remember { mutableIntStateOf(initialMinutes ?: 30) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(Radius.lg),
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("소요 시간 선택") },
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NumberDropdown(
                    value = minutes,
                    options = (1..12).map { it * 10 },
                    suffix = "분",
                    onSelect = { minutes = it }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(minutes) }) {
                Text("확인")
            }
        },
        dismissButton = {
            Row {
                if (initialMinutes != null) {
                    TextButton(onClick = { onConfirm(null) }) { Text("설정 안 함") }
                }
                TextButton(onClick = onDismiss) { Text("취소") }
            }
        }
    )
}

@Composable
private fun FifteenMinTimePickerDialog(
    initialTime: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val parts = initialTime.split(":")
    val initHour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 8
    val initMinute = parts.getOrNull(1)?.toIntOrNull() ?: 0

    var hour by remember { mutableIntStateOf(initHour) }
    var minute by remember { mutableIntStateOf((initMinute / 15) * 15) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(Radius.lg),
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("시각 선택") },
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NumberDropdown(
                    value = hour,
                    options = (0..23).toList(),
                    suffix = "시",
                    onSelect = { hour = it }
                )

                Spacer(Modifier.width(Spacing.md))

                NumberDropdown(
                    value = minute,
                    options = listOf(0, 15, 30, 45),
                    suffix = "분",
                    onSelect = { minute = it }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm("%02d:%02d".format(hour, minute)) }) {
                Text("확인")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("취소") }
        }
    )
}

@Composable
private fun NumberDropdown(
    value: Int,
    options: List<Int>,
    suffix: String,
    onSelect: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(
            onClick = { expanded = true },
            shape = RoundedCornerShape(Radius.pill)
        ) {
            Text("%02d%s".format(value, suffix))
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { number ->
                DropdownMenuItem(
                    text = { Text("%02d%s".format(number, suffix)) },
                    onClick = {
                        onSelect(number)
                        expanded = false
                    }
                )
            }
        }
    }
}

// API 33 미만은 런타임 권한이 없어 항상 허용으로 본다.
private fun android.content.Context.canPostNotifications(): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

// 앱의 알림 설정 화면으로 보낸다.
private fun android.content.Context.openAppNotificationSettings() {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { startActivity(intent) }
}
