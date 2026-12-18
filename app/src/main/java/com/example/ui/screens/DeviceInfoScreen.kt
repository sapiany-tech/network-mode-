package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.BatteryManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SettingsApplications
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ConnectionState
import com.example.data.DeviceInfoProvider
import com.example.data.DeviceSystemInfo
import com.example.ui.components.GlassCard
import com.example.ui.components.InfoMetricRow
import com.example.ui.components.SectionHeader
import com.example.ui.components.UsageProgressBar
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.RoseError
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAccent
import java.util.Locale

@Composable
fun DeviceInfoScreen(
    deviceInfo: DeviceSystemInfo?,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onCopiedMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val unknown = stringResource(R.string.home_unknown)
    val copiedToast = stringResource(R.string.device_copied_msg)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        if (deviceInfo == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = CyanGlow)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header with refresh and copy buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.device_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(R.string.device_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                copyDeviceSummary(context, deviceInfo)
                                onCopiedMessage(copiedToast)
                            },
                            modifier = Modifier.testTag("device_copy_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = stringResource(R.string.device_copy_cd),
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("device_refresh_button")
                        ) {
                            if (isRefreshing) {
                                CircularProgressIndicator(
                                    color = CyanGlow,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(R.string.device_refresh_cd),
                                    tint = CyanGlow,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                // 1. Device Identity
                GlassCard(accentBorder = ElectricBlue.copy(alpha = 0.5f)) {
                    SectionHeader(
                        icon = Icons.Rounded.PhoneAndroid,
                        title = stringResource(R.string.device_sec_identity),
                        accentColor = ElectricBlue
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    InfoMetricRow(stringResource(R.string.dev_manufacturer), deviceInfo.manufacturer.ifBlank { unknown })
                    InfoMetricRow(stringResource(R.string.dev_brand), deviceInfo.brand.ifBlank { unknown })
                    InfoMetricRow(stringResource(R.string.dev_device), deviceInfo.deviceName.ifBlank { unknown }, useMonoValue = true)
                    InfoMetricRow(stringResource(R.string.dev_model), deviceInfo.model.ifBlank { unknown }, useMonoValue = true, showDivider = false)
                }

                // 2. Android & UI
                GlassCard(accentBorder = EmeraldSuccess.copy(alpha = 0.5f)) {
                    SectionHeader(
                        icon = Icons.Rounded.Android,
                        title = stringResource(R.string.device_sec_android),
                        accentColor = EmeraldSuccess
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    InfoMetricRow(stringResource(R.string.dev_android_ver), deviceInfo.androidVersion.ifBlank { unknown }, useMonoValue = true)
                    InfoMetricRow(stringResource(R.string.dev_api_level), "API ${deviceInfo.apiLevel}", useMonoValue = true)
                    InfoMetricRow(stringResource(R.string.dev_ui_ver), deviceInfo.uiLabel.ifBlank { unknown })
                    if (deviceInfo.securityPatch.isNotBlank()) {
                        InfoMetricRow(stringResource(R.string.dev_security_patch), deviceInfo.securityPatch, useMonoValue = true)
                    }
                    InfoMetricRow(stringResource(R.string.dev_build_num), deviceInfo.buildNumber.ifBlank { unknown }, useMonoValue = true, showDivider = false)
                }

                // 3. CPU & Architecture
                GlassCard(accentBorder = CyanGlow.copy(alpha = 0.5f)) {
                    SectionHeader(
                        icon = Icons.Rounded.Memory,
                        title = stringResource(R.string.device_sec_cpu),
                        accentColor = CyanGlow
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    if (deviceInfo.socName.isNotBlank()) {
                        InfoMetricRow(stringResource(R.string.dev_soc), deviceInfo.socName, useMonoValue = true)
                    }
                    InfoMetricRow(stringResource(R.string.dev_hardware), deviceInfo.hardware.ifBlank { unknown }, useMonoValue = true)
                    InfoMetricRow(stringResource(R.string.dev_board), deviceInfo.board.ifBlank { unknown }, useMonoValue = true)
                    InfoMetricRow(stringResource(R.string.dev_abi), deviceInfo.abis.ifBlank { unknown }, useMonoValue = true)
                    InfoMetricRow(stringResource(R.string.dev_cores), deviceInfo.cpuCores.toString(), useMonoValue = true)
                    InfoMetricRow(
                        stringResource(R.string.dev_freq_range),
                        deviceInfo.freqRangeLabel ?: stringResource(R.string.dev_freq_restricted),
                        useMonoValue = deviceInfo.freqRangeLabel != null,
                        showDivider = false
                    )
                }

                // 4. RAM
                val ramUsed = (deviceInfo.totalRamBytes - deviceInfo.availableRamBytes).coerceAtLeast(0L)
                val ramFraction = if (deviceInfo.totalRamBytes > 0L) ramUsed.toFloat() / deviceInfo.totalRamBytes else 0f
                GlassCard(accentBorder = VioletAccent.copy(alpha = 0.55f)) {
                    SectionHeader(
                        icon = Icons.Rounded.SettingsApplications,
                        title = stringResource(R.string.device_sec_memory),
                        accentColor = VioletAccent
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    UsageProgressBar(
                        usedFraction = ramFraction,
                        color = if (ramFraction > 0.85f) AmberWarning else VioletAccent
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    InfoMetricRow(stringResource(R.string.dev_total), DeviceInfoProvider.formatBytes(deviceInfo.totalRamBytes), useMonoValue = true)
                    InfoMetricRow(stringResource(R.string.dev_available), DeviceInfoProvider.formatBytes(deviceInfo.availableRamBytes), useMonoValue = true)
                    InfoMetricRow(stringResource(R.string.dev_used), "${(ramFraction * 100).toInt()}% (${DeviceInfoProvider.formatBytes(ramUsed)})", useMonoValue = true, showDivider = false)
                }

                // 5. Internal Storage
                val storageUsed = (deviceInfo.totalStorageBytes - deviceInfo.availableStorageBytes).coerceAtLeast(0L)
                val storageFraction = if (deviceInfo.totalStorageBytes > 0L) storageUsed.toFloat() / deviceInfo.totalStorageBytes else 0f
                GlassCard(accentBorder = ElectricBlue.copy(alpha = 0.55f)) {
                    SectionHeader(
                        icon = Icons.Rounded.Storage,
                        title = stringResource(R.string.device_sec_storage),
                        accentColor = ElectricBlue
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    UsageProgressBar(
                        usedFraction = storageFraction,
                        color = if (storageFraction > 0.88f) RoseError else ElectricBlue
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    InfoMetricRow(stringResource(R.string.dev_total), DeviceInfoProvider.formatBytes(deviceInfo.totalStorageBytes), useMonoValue = true)
                    InfoMetricRow(stringResource(R.string.dev_available), DeviceInfoProvider.formatBytes(deviceInfo.availableStorageBytes), useMonoValue = true)
                    InfoMetricRow(stringResource(R.string.dev_used), "${(storageFraction * 100).toInt()}% (${DeviceInfoProvider.formatBytes(storageUsed)})", useMonoValue = true, showDivider = false)
                }

                // 6. Display
                GlassCard(accentBorder = CyanGlow.copy(alpha = 0.45f)) {
                    SectionHeader(
                        icon = Icons.Rounded.DisplaySettings,
                        title = stringResource(R.string.device_sec_display),
                        accentColor = CyanGlow
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    InfoMetricRow(stringResource(R.string.dev_resolution), "${deviceInfo.widthPx} × ${deviceInfo.heightPx} px", useMonoValue = true)
                    InfoMetricRow(stringResource(R.string.dev_density), "${deviceInfo.densityDpi} dpi (${String.format(Locale.US, "%.2fx", deviceInfo.densityFactor)})", useMonoValue = true)
                    InfoMetricRow(stringResource(R.string.dev_refresh_rate), "${deviceInfo.refreshRateHz} Hz", useMonoValue = true, showDivider = false)
                }

                // 7. Battery
                val batLevel = deviceInfo.batteryLevel
                val batColor = when {
                    batLevel in 0..20 -> RoseError
                    batLevel in 21..45 -> AmberWarning
                    else -> EmeraldSuccess
                }
                GlassCard(accentBorder = batColor.copy(alpha = 0.55f)) {
                    SectionHeader(
                        icon = Icons.Rounded.BatteryChargingFull,
                        title = stringResource(R.string.device_sec_battery),
                        accentColor = batColor
                    )
                    if (batLevel >= 0) {
                        Spacer(modifier = Modifier.height(10.dp))
                        UsageProgressBar(
                            usedFraction = batLevel / 100f,
                            color = batColor
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    InfoMetricRow(
                        stringResource(R.string.dev_bat_level),
                        if (batLevel >= 0) "$batLevel%" else unknown,
                        useMonoValue = true
                    )
                    InfoMetricRow(stringResource(R.string.dev_bat_status), mapBatteryStatus(deviceInfo.batteryStatusCode))
                    InfoMetricRow(stringResource(R.string.dev_bat_health), mapBatteryHealth(deviceInfo.batteryHealthCode))
                    InfoMetricRow(stringResource(R.string.dev_bat_source), mapPowerSource(deviceInfo.batteryPluggedCode))
                    if (deviceInfo.batteryTempCelsius > 0f) {
                        InfoMetricRow(stringResource(R.string.dev_bat_temp), String.format(Locale.US, "%.1f °C", deviceInfo.batteryTempCelsius), useMonoValue = true)
                    }
                    if (deviceInfo.batteryVoltageMv > 0) {
                        InfoMetricRow(stringResource(R.string.dev_bat_voltage), "${deviceInfo.batteryVoltageMv} mV", useMonoValue = true)
                    }
                    InfoMetricRow(stringResource(R.string.dev_bat_tech), deviceInfo.batteryTechnology.ifBlank { unknown }, showDivider = false)
                }

                // 8. Network & SIM Slots
                val net = deviceInfo.networkStatus
                GlassCard(accentBorder = CyanGlow.copy(alpha = 0.5f)) {
                    SectionHeader(
                        icon = Icons.Rounded.CellTower,
                        title = stringResource(R.string.device_sec_network),
                        accentColor = CyanGlow
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val connLabel = when (net.connectionState) {
                        ConnectionState.CONNECTED_CELLULAR -> stringResource(R.string.home_status_connected)
                        ConnectionState.CONNECTED_WIFI -> stringResource(R.string.home_status_wifi)
                        ConnectionState.AIRPLANE_MODE -> stringResource(R.string.home_status_airplane)
                        ConnectionState.DISCONNECTED -> stringResource(R.string.home_status_disconnected)
                    }
                    InfoMetricRow(stringResource(R.string.dev_net_active), connLabel)
                    InfoMetricRow(stringResource(R.string.dev_net_type), net.networkTypeLabel.ifBlank { unknown }, useMonoValue = true)
                    InfoMetricRow(stringResource(R.string.dev_net_operator), net.operatorName.ifBlank { unknown })
                    InfoMetricRow(
                        stringResource(R.string.dev_net_roaming),
                        if (net.isRoaming) stringResource(R.string.dev_net_yes) else stringResource(R.string.dev_net_no),
                        showDivider = net.activeSims.isNotEmpty()
                    )
                    net.activeSims.forEachIndexed { idx, sim ->
                        val simLabel = listOf(sim.carrierName, sim.displayName, sim.countryIso)
                            .filter { it.isNotBlank() }
                            .distinct()
                            .joinToString(" • ")
                            .ifBlank { unknown }
                        InfoMetricRow(
                            label = stringResource(R.string.dev_net_sim_slot, sim.slotIndex),
                            value = simLabel,
                            showDivider = idx != net.activeSims.lastIndex
                        )
                    }
                }

                // 9. Kernel & Build
                GlassCard(accentBorder = VioletAccent.copy(alpha = 0.45f)) {
                    SectionHeader(
                        icon = Icons.Rounded.Terminal,
                        title = stringResource(R.string.device_sec_kernel),
                        accentColor = VioletAccent
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    InfoMetricRow(stringResource(R.string.dev_kernel_ver), deviceInfo.kernelVersion.ifBlank { unknown }, useMonoValue = true)
                    InfoMetricRow(stringResource(R.string.dev_kernel_arch), deviceInfo.osArch.ifBlank { unknown }, useMonoValue = true)
                    InfoMetricRow(stringResource(R.string.dev_build_date), deviceInfo.buildDate.ifBlank { unknown }, useMonoValue = true)
                    InfoMetricRow(stringResource(R.string.dev_bootloader), deviceInfo.bootloader.ifBlank { unknown }, useMonoValue = true, showDivider = false)
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun mapBatteryStatus(code: Int): String = when (code) {
    BatteryManager.BATTERY_STATUS_CHARGING -> stringResource(R.string.bat_charging)
    BatteryManager.BATTERY_STATUS_DISCHARGING -> stringResource(R.string.bat_discharging)
    BatteryManager.BATTERY_STATUS_FULL -> stringResource(R.string.bat_full)
    BatteryManager.BATTERY_STATUS_NOT_CHARGING -> stringResource(R.string.bat_not_charging)
    else -> stringResource(R.string.home_unknown)
}

@Composable
private fun mapBatteryHealth(code: Int): String = when (code) {
    BatteryManager.BATTERY_HEALTH_GOOD -> stringResource(R.string.bat_good)
    BatteryManager.BATTERY_HEALTH_OVERHEAT -> stringResource(R.string.bat_overheat)
    BatteryManager.BATTERY_HEALTH_DEAD -> stringResource(R.string.bat_dead)
    BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> stringResource(R.string.bat_over_voltage)
    BatteryManager.BATTERY_HEALTH_COLD -> stringResource(R.string.bat_cold)
    else -> stringResource(R.string.home_unknown)
}

@Composable
private fun mapPowerSource(code: Int): String = when (code) {
    BatteryManager.BATTERY_PLUGGED_AC -> stringResource(R.string.bat_ac)
    BatteryManager.BATTERY_PLUGGED_USB -> stringResource(R.string.bat_usb)
    BatteryManager.BATTERY_PLUGGED_WIRELESS -> stringResource(R.string.bat_wireless)
    else -> stringResource(R.string.bat_battery)
}

private fun copyDeviceSummary(context: Context, info: DeviceSystemInfo) {
    val summary = buildString {
        appendLine("Network Mode - Device Summary")
        appendLine("Device: ${info.manufacturer} ${info.model} (${info.deviceName})")
        appendLine("Android: ${info.androidVersion} (API ${info.apiLevel})")
        appendLine("Build: ${info.buildNumber}")
        appendLine("Hardware: ${info.hardware} | Cores: ${info.cpuCores}")
        appendLine("RAM: ${DeviceInfoProvider.formatBytes(info.availableRamBytes)} / ${DeviceInfoProvider.formatBytes(info.totalRamBytes)}")
        appendLine("Storage: ${DeviceInfoProvider.formatBytes(info.availableStorageBytes)} / ${DeviceInfoProvider.formatBytes(info.totalStorageBytes)}")
        appendLine("Display: ${info.widthPx}x${info.heightPx} @ ${info.densityDpi}dpi (${info.refreshRateHz}Hz)")
        if (info.batteryLevel >= 0) appendLine("Battery: ${info.batteryLevel}%")
        if (info.networkStatus.operatorName.isNotBlank()) appendLine("Carrier: ${info.networkStatus.operatorName}")
        if (info.networkStatus.networkTypeLabel.isNotBlank()) appendLine("Network: ${info.networkStatus.networkTypeLabel}")
        appendLine("Kernel: ${info.kernelVersion}")
    }
    try {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Device Summary", summary))
    } catch (_: Throwable) {
        // Ignore gracefully
    }
}
