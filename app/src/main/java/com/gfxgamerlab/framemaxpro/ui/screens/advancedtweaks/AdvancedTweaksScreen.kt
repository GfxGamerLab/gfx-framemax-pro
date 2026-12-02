package com.gfxgamerlab.framemaxpro.ui.screens.advancedtweaks

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gfxgamerlab.framemaxpro.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedTweaksScreen(
    uiState: AdvancedTweaksUiState,
    onEvent: (AdvancedTweaksUiEvent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.advanced_tweaks_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = stringResource(R.string.advanced_tweaks_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF9E9E9E),
                            fontSize = 11.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0F1015)
                )
            )
        },
        containerColor = Color(0xFF0F1015)
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 60 / 90 / 120 FPS Force Selectors
            item {
                Column {
                    Text(
                        text = "FORCE RENDERING REFRESH RATE",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF9E9E9E),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(60, 90, 120).forEach { fps ->
                            val isSelected = uiState.forcedFpsTarget == fps
                            val accentColor = MaterialTheme.colorScheme.primary
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onEvent(AdvancedTweaksUiEvent.SelectForcedFps(fps)) },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) accentColor.copy(alpha = 0.22f) else Color(0xFF13151D).copy(alpha = 0.88f)
                                ),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    brush = if (isSelected) {
                                        androidx.compose.ui.graphics.Brush.verticalGradient(
                                            listOf(accentColor, accentColor.copy(alpha = 0.5f))
                                        )
                                    } else {
                                        androidx.compose.ui.graphics.Brush.verticalGradient(
                                            listOf(Color.White.copy(0.12f), Color(0xFF1E2028))
                                        )
                                    }
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 8.dp else 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp, horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Speed,
                                        contentDescription = null,
                                        tint = if (isSelected) accentColor else Color.Gray,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "$fps FPS",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = if (isSelected) Color.White else Color.Gray
                                    )
                                    Text(
                                        text = if (isSelected) "ACTIVE" else "SELECT",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) accentColor else Color.Gray.copy(alpha = 0.6f),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Toggles Section
            item {
                Text(
                    text = stringResource(R.string.advanced_tweaks_active_mode),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF9E9E9E),
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                TweakSwitchCard(
                    title = stringResource(R.string.advanced_tweaks_vmtouch_title),
                    subtitle = stringResource(R.string.advanced_tweaks_vmtouch_desc),
                    icon = Icons.Default.Memory,
                    iconTint = Color(0xFF818CF8),
                    checked = uiState.vmtouchEnabled,
                    onCheckedChange = { onEvent(AdvancedTweaksUiEvent.ToggleVmtouch(it)) }
                )
            }

            item {
                TweakSwitchCard(
                    title = stringResource(R.string.advanced_tweaks_touch_title),
                    subtitle = stringResource(R.string.advanced_tweaks_touch_desc),
                    icon = Icons.Default.Speed,
                    iconTint = Color(0xFF34D399),
                    checked = uiState.touchBoostEnabled,
                    onCheckedChange = { onEvent(AdvancedTweaksUiEvent.ToggleTouchBoost(it)) }
                )
            }

            item {
                TweakSwitchCard(
                    title = stringResource(R.string.advanced_tweaks_network_title),
                    subtitle = stringResource(R.string.advanced_tweaks_network_desc),
                    icon = Icons.Default.NetworkCheck,
                    iconTint = Color(0xFF60A5FA),
                    checked = uiState.networkQosEnabled,
                    onCheckedChange = { onEvent(AdvancedTweaksUiEvent.ToggleNetworkQos(it)) }
                )
            }

            // Common & Generic Commands Mirrored Section
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "COMMON & GENERIC COMMANDS",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF9E9E9E),
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                TweakSwitchCard(
                    title = "Bypass Thermal Throttling",
                    subtitle = "cmd thermalservice override-status 0",
                    icon = Icons.Default.Thermostat,
                    iconTint = Color(0xFFEF4444),
                    checked = uiState.disableThermalThrottling,
                    onCheckedChange = { onEvent(AdvancedTweaksUiEvent.ToggleDisableThermalThrottling(it)) }
                )
            }

            item {
                TweakSwitchCard(
                    title = "RAM Cache Pre-Trimming",
                    subtitle = "am trim-memory <pkg> RUNNING_CRITICAL",
                    icon = Icons.Default.Memory,
                    iconTint = Color(0xFF10B981),
                    checked = uiState.ramCachePreTrimEnabled,
                    onCheckedChange = { onEvent(AdvancedTweaksUiEvent.ToggleRamCachePreTrim(it)) }
                )
            }

            item {
                TweakSwitchCard(
                    title = "Disable Phantom Process Killer",
                    subtitle = "device_config put activity_manager max_phantom_processes 2147483647",
                    icon = Icons.Default.Security,
                    iconTint = Color(0xFF3B82F6),
                    checked = uiState.disablePhantomProcKiller,
                    onCheckedChange = { onEvent(AdvancedTweaksUiEvent.ToggleDisablePhantomProcKiller(it)) }
                )
            }

            item {
                TweakSwitchCard(
                    title = "Cgroup CPU Priority Lock",
                    subtitle = "cmd activity set-bg-restriction-level <pkg> unrestricted",
                    icon = Icons.Default.Speed,
                    iconTint = Color(0xFFF59E0B),
                    checked = uiState.cpuPriorityLock,
                    onCheckedChange = { onEvent(AdvancedTweaksUiEvent.ToggleCpuPriorityLock(it)) }
                )
            }

            item {
                TweakSwitchCard(
                    title = "Fixed Performance Governor",
                    subtitle = "cmd performance_hint set-fixed-performance-mode-enabled true",
                    icon = Icons.Default.Bolt,
                    iconTint = Color(0xFFEC4899),
                    checked = uiState.fixedPerformanceMode,
                    onCheckedChange = { onEvent(AdvancedTweaksUiEvent.ToggleFixedPerformanceMode(it)) }
                )
            }

            item {
                TweakSwitchCard(
                    title = "Network & Doze Firewall",
                    subtitle = "dumpsys deviceidle whitelist +<pkg>",
                    icon = Icons.Default.Wifi,
                    iconTint = Color(0xFF06B6D4),
                    checked = uiState.networkFirewall,
                    onCheckedChange = { onEvent(AdvancedTweaksUiEvent.ToggleNetworkFirewall(it)) }
                )
            }

            item {
                TweakSwitchCard(
                    title = "Peak Refresh Rate Lock",
                    subtitle = "settings put system peak_refresh_rate / min_refresh_rate",
                    icon = Icons.Default.Refresh,
                    iconTint = Color(0xFF8B5CF6),
                    checked = uiState.refreshRateLock,
                    onCheckedChange = { onEvent(AdvancedTweaksUiEvent.ToggleRefreshRateLock(it)) }
                )
            }

            // System Status Section
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.advanced_tweaks_system_status),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF9E9E9E),
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                val accentColor = MaterialTheme.colorScheme.primary
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF13151D).copy(alpha = 0.88f)),
                    border = BorderStroke(
                        1.5.dp,
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.6f),
                                accentColor.copy(alpha = 0.15f),
                                Color(0xFF1E2028)
                            )
                        )
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatusRow(
                            label = stringResource(R.string.advanced_tweaks_arch),
                            value = uiState.architectureName,
                            isOk = uiState.isArchitectureSupported,
                            okText = stringResource(R.string.advanced_tweaks_supported),
                            errorText = stringResource(R.string.advanced_tweaks_unsupported)
                        )
                        StatusRow(
                            label = stringResource(R.string.advanced_tweaks_api),
                            value = "API ${uiState.apiLevel}",
                            isOk = uiState.apiLevel >= 26,
                            okText = "Compatible",
                            errorText = "API < 26"
                        )
                        StatusRow(
                            label = stringResource(R.string.advanced_tweaks_privilege),
                            value = if (uiState.isShizukuReady) "Shizuku / Root Active" else "Standard (Limited)",
                            isOk = uiState.isShizukuReady,
                            okText = "Ready",
                            errorText = "Not Connected"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TweakSwitchCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    val accentColor = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF13151D).copy(alpha = 0.88f))
            .border(
                width = 1.5.dp,
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.6f),
                        accentColor.copy(alpha = 0.15f),
                        Color(0xFF1E2028)
                    )
                ),
                shape = shape
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconTint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF9E9E9E),
                    fontSize = 11.sp
                )
            }

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFF22C55E)
                )
            )
        }
    }
}

@Composable
private fun StatusRow(
    label: String,
    value: String,
    isOk: Boolean,
    okText: String,
    errorText: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF9E9E9E)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = (if (isOk) Color(0xFF22C55E) else MaterialTheme.colorScheme.error).copy(alpha = 0.16f)
            ) {
                Text(
                    text = if (isOk) okText else errorText,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isOk) Color(0xFF22C55E) else MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
