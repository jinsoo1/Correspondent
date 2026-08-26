package com.jsworld.android.correspondent.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.jsworld.android.correspondent.BuildConfig
import com.jsworld.android.correspondent.R
import com.jsworld.android.correspondent.domain.model.CharacterType
import com.jsworld.android.correspondent.domain.model.RegionInfo
import com.jsworld.android.correspondent.presentation.model.SettingsUiState
import com.jsworld.android.correspondent.domain.model.TemperatureSensitivity
import com.jsworld.android.correspondent.core.AdConfig
import kotlinx.coroutines.delay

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
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    // 출퇴근 모드를 켜는 순간 알림 권한을 요청한다.
    val onCommuteEnabled: (Boolean) -> Unit = { enabled ->
        if (enabled &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        onCommuteEnabledChange(enabled)
    }

    Scaffold(
        modifier = modifier.fillMaxSize().navigationBarsPadding(),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = { Text("설정") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "뒤로가기"
                        )
                    }
                }
            )
        },
        bottomBar = {
            AdBanner(
                productionAdUnitId = AdConfig.PROD_SETTINGS_BANNER
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = innerPadding.calculateTopPadding() + 16.dp,
                end = 16.dp,
                bottom = innerPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item {
                NoticeSettingSection(
                    onClick = onNoticeClick
                )
            }

            item {
                CharacterSettingSection(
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
                RegionSettingSection(
                    regionName = uiState.selectedRegionName,
                    onClick = onRegionClick
                )
            }

            item {
                CommuteSettingSection(
                    uiState = uiState,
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
                AppInfoSection(
                    versionName = uiState.appVersion
                )
            }
        }
    }
}

@Composable
fun CharacterSettingSection(
    selectedCharacter: CharacterType,
    onCharacterSelected: (CharacterType) -> Unit
) {
    SettingSectionCard(
        title = "캐릭터 선택"
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
    OutlinedCard(
        onClick = onClick,
        modifier = modifier,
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
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CharacterImage(
                selectedCharacter = characterType,
                modifier = Modifier.size(88.dp)
            )

            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = if (selected) "선택됨" else " ",
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    Color.Transparent
                }
            )
        }
    }
}

@Composable
fun TemperatureSensitivitySection(
    selectedSensitivity: TemperatureSensitivity,
    onSensitivitySelected: (TemperatureSensitivity) -> Unit
) {
    SettingSectionCard(title = "온도 민감도") {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SensitivityRadioItem(
                title = "더위를 많이 타요",
                selected = selectedSensitivity == TemperatureSensitivity.HEAT_SENSITIVE,
                onClick = {
                    onSensitivitySelected(TemperatureSensitivity.HEAT_SENSITIVE)
                }
            )

            SensitivityRadioItem(
                title = "보통이에요",
                selected = selectedSensitivity == TemperatureSensitivity.NORMAL,
                onClick = {
                    onSensitivitySelected(TemperatureSensitivity.NORMAL)
                }
            )

            SensitivityRadioItem(
                title = "추위를 많이 타요",
                selected = selectedSensitivity == TemperatureSensitivity.COLD_SENSITIVE,
                onClick = {
                    onSensitivitySelected(TemperatureSensitivity.COLD_SENSITIVE)
                }
            )
        }
    }
}

@Composable
fun SensitivityRadioItem(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = null
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
fun RegionSettingSection(
    regionName: String,
    onClick: () -> Unit
) {
    SettingSectionCard(title = "지역 설정") {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onClick)
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "선택 지역",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = regionName,
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null
            )
        }
    }
}

@Composable
fun AppInfoSection(
    versionName: String
) {
    SettingSectionCard(title = "앱 정보") {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "버전",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = versionName,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun CommuteSettingSection(
    uiState: SettingsUiState,
    onEnabledChange: (Boolean) -> Unit,
    onDepartureRegionSelected: (String) -> Unit,
    onArrivalRegionSelected: (String) -> Unit,
    onDepartureTimeSelected: (String) -> Unit,
    onArrivalTimeSelected: (String) -> Unit,
    onDurationSelected: (Int?) -> Unit,
    onMorningNotifyChange: (Boolean) -> Unit,
    onEveningNotifyChange: (Boolean) -> Unit
) {
    val canUseCommute = uiState.favoriteRegions.size >= 2

    SettingSectionCard(title = "출퇴근 모드") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("출퇴근 모드", style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = "아침엔 집, 낮·저녁엔 회사 날씨로 코디를 맞춰줘요",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = canUseCommute && uiState.commuteEnabled,
                onCheckedChange = onEnabledChange,
                enabled = canUseCommute
            )
        }

        if (!canUseCommute) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = "즐겨찾기 지역을 2곳 이상 추가하면 출퇴근 모드를 사용할 수 있어요.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else if (uiState.commuteEnabled) {
            Spacer(Modifier.height(12.dp))

            run {
                RegionDropdownField(
                    label = "집 (아침)",
                    selectedName = uiState.commuteDepartureRegionName,
                    regions = uiState.favoriteRegions,
                    onSelect = onDepartureRegionSelected
                )
                Spacer(Modifier.height(8.dp))
                RegionDropdownField(
                    label = "회사·학교 (낮·저녁)",
                    selectedName = uiState.commuteArrivalRegionName,
                    regions = uiState.favoriteRegions,
                    onSelect = onArrivalRegionSelected
                )
                Spacer(Modifier.height(8.dp))
                TimeField(
                    label = "출근 시각",
                    time = uiState.commuteDepartureTime,
                    onTimeSelected = onDepartureTimeSelected
                )
                Spacer(Modifier.height(8.dp))
                TimeField(
                    label = "퇴근 시각",
                    time = uiState.commuteArrivalTime,
                    onTimeSelected = onArrivalTimeSelected
                )
                Spacer(Modifier.height(8.dp))
                DurationField(
                    minutes = uiState.commuteDurationMinutes,
                    onSelected = onDurationSelected
                )
                Spacer(Modifier.height(8.dp))
                CommuteToggleRow(
                    label = "출근 알림",
                    subtitle = "출근 시간 약 30분 전에 알려드려요",
                    checked = uiState.commuteMorningNotify,
                    onCheckedChange = onMorningNotifyChange
                )
                Spacer(Modifier.height(8.dp))
                CommuteToggleRow(
                    label = "퇴근 알림",
                    subtitle = "퇴근 시간 약 30분 전에 알려드려요",
                    checked = uiState.commuteEveningNotify,
                    onCheckedChange = onEveningNotifyChange
                )

                uiState.commuteLastAttempt?.let { lastAttempt ->
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "마지막 알림 시도: $lastAttempt",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun CommuteToggleRow(
    label: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun RegionDropdownField(
    label: String,
    selectedName: String,
    regions: List<RegionInfo>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Box {
            OutlinedButton(onClick = { expanded = true }) {
                Text(selectedName)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                regions.forEach { region ->
                    DropdownMenuItem(
                        text = { Text("${region.level1} ${region.level2}") },
                        onClick = {
                            onSelect(region.id)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeField(
    label: String,
    time: String,
    onTimeSelected: (String) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        OutlinedButton(onClick = { showDialog = true }) {
            Text(time)
        }
    }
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
private fun DurationField(
    minutes: Int?,
    onSelected: (Int?) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("출퇴근 소요 시간", style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "설정하면 도착 시간대 비·눈 예보까지 판단해 알려드려요",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        OutlinedButton(onClick = { showDialog = true }) {
            Text(minutes?.let { "${it}분" } ?: "미설정")
        }
    }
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

@Composable
private fun DurationPickerDialog(
    initialMinutes: Int?,
    onConfirm: (Int?) -> Unit,
    onDismiss: () -> Unit
) {
    var minutes by remember { mutableStateOf(initialMinutes ?: 30) }

    AlertDialog(
        onDismissRequest = onDismiss,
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

    var hour by remember { mutableStateOf(initHour) }
    var minute by remember { mutableStateOf((initMinute / 15) * 15) }

    AlertDialog(
        onDismissRequest = onDismiss,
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
                Spacer(Modifier.width(12.dp))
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
        OutlinedButton(onClick = { expanded = true }) {
            Text("%02d%s".format(value, suffix))
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { n ->
                DropdownMenuItem(
                    text = { Text("%02d%s".format(n, suffix)) },
                    onClick = {
                        onSelect(n)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun SettingSectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
                content()
            }
        )
    }
}

@Composable
fun NoticeSettingSection(
    onClick: () -> Unit
) {
    SettingSectionCard(title = "공지사항") {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onClick)
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Campaign,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "앱 소식 확인하기",
                    style = MaterialTheme.typography.bodyLarge
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "업데이트, 안내사항을 확인할 수 있어요",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}