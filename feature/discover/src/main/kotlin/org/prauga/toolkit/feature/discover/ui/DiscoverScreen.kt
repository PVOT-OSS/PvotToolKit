// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.toolkit.feature.discover.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prauga.pvot.coreui.PvotSectionHeader
import com.prauga.pvot.coreui.R as CoreUiR
import com.prauga.pvot.designsystem.R as PvotR
import com.prauga.pvot.designsystem.components.PvotCard
import com.prauga.pvot.designsystem.components.PvotSkeleton
import com.prauga.pvot.designsystem.components.PvotStatus
import com.prauga.pvot.designsystem.components.PvotStatusDot
import com.prauga.pvot.designsystem.components.list.PvotListGroup
import com.prauga.pvot.designsystem.components.list.PvotListGroupScope
import com.prauga.pvot.designsystem.components.list.PvotListRow
import com.prauga.pvot.designsystem.components.list.PvotPreferenceRow
import com.prauga.pvot.designsystem.components.progress.PvotLinearProgress
import com.prauga.pvot.designsystem.motion.pvotReveal
import com.prauga.pvot.designsystem.theme.PvotAppTheme
import com.prauga.pvot.designsystem.theme.PvotShapes
import com.prauga.pvot.designsystem.theme.PvotSpacing
import org.prauga.toolkit.core.designsystem.component.ReadoutRow
import org.prauga.toolkit.core.designsystem.component.TabScreen
import org.prauga.toolkit.core.designsystem.format.rememberUnitFormatter
import org.prauga.toolkit.core.designsystem.link.openArticle
import org.prauga.toolkit.core.model.BatteryHealth
import org.prauga.toolkit.core.model.BatteryVitals
import org.prauga.toolkit.core.model.BootState
import org.prauga.toolkit.core.model.CpuVitals
import org.prauga.toolkit.core.model.CustomRom
import org.prauga.toolkit.core.model.DeviceIdentity
import org.prauga.toolkit.core.model.DeviceProfile
import org.prauga.toolkit.core.model.MemoryVitals
import org.prauga.toolkit.core.model.NetworkVitals
import org.prauga.toolkit.core.model.OsBuild
import org.prauga.toolkit.core.model.SleepStats
import org.prauga.toolkit.core.model.SocInfo
import org.prauga.toolkit.core.model.StorageVitals
import org.prauga.toolkit.core.model.ThermalStatus
import org.prauga.toolkit.core.model.Vitals
import org.prauga.toolkit.feature.discover.R

private const val LIST_SEPARATOR = ", "
private const val PERCENT = 100f
private val IdentityHeight = 152.dp
private val VitalsHeight = 300.dp
private val HeadlineHeight = 44.dp

@Composable
internal fun DiscoverScreen(
    onOpenDevice: () -> Unit,
    onOpenMonitoring: () -> Unit,
    onOpenNews: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DiscoverViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val toolbarColor = MaterialTheme.colorScheme.surface.toArgb()
    val openDevice by rememberUpdatedState(onOpenDevice)
    val openMonitoring by rememberUpdatedState(onOpenMonitoring)
    val openNews by rememberUpdatedState(onOpenNews)
    val currentToolbarColor by rememberUpdatedState(toolbarColor)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                DiscoverEffect.OpenDevice -> openDevice()
                DiscoverEffect.OpenMonitoring -> openMonitoring()
                DiscoverEffect.OpenNews -> openNews()
                is DiscoverEffect.OpenArticle ->
                    context.openArticle(effect.url, currentToolbarColor)
            }
        }
    }

    DiscoverContent(state = state, onEvent = viewModel::onEvent, modifier = modifier)
}

@Composable
private fun DiscoverContent(
    state: DiscoverUiState,
    onEvent: (DiscoverEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    TabScreen(title = stringResource(R.string.discover_title), modifier = modifier) {
        item(key = "identity") {
            val identity = state.profile?.identity
            if (identity == null) {
                PvotSkeleton(Modifier.fillMaxWidth().height(IdentityHeight), PvotShapes.Card)
            } else {
                IdentityCard(identity, onClick = { onEvent(DiscoverEvent.DeviceClicked) })
            }
        }
        item(key = "vitals") {
            VitalsGroup(
                vitals = state.vitals,
                onOpenMonitoring = { onEvent(DiscoverEvent.MonitoringClicked) },
            )
        }
        item(key = "news") { NewsGroup(headlines = state.headlines, onEvent = onEvent) }
        item(key = "update") { UpdateGroup() }
    }
}

@Composable
private fun IdentityCard(identity: DeviceIdentity, onClick: () -> Unit) {
    PvotCard(modifier = Modifier.fillMaxWidth().pvotReveal(0), onClick = onClick) {
        Column(
            modifier = Modifier.padding(PvotSpacing.L),
            verticalArrangement = Arrangement.spacedBy(PvotSpacing.L),
        ) {
            DeviceName(identity)
            KernelSummary(identity)
        }
    }
}

@Composable
private fun DeviceName(identity: DeviceIdentity) {
    val format = rememberUnitFormatter()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(PvotSpacing.XS),
        ) {
            Text(
                text = identity.displayName ?: format.unknown,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text =
                    stringResource(
                        R.string.discover_identity_meta,
                        identity.codename ?: format.unknown,
                        identity.androidRelease ?: format.unknown,
                        identity.sdkInt,
                    ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            painter = painterResource(PvotR.drawable.pvot_ic_chevron_right),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun KernelSummary(identity: DeviceIdentity) {
    Column(verticalArrangement = Arrangement.spacedBy(PvotSpacing.XS)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(PvotSpacing.S),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PvotStatusDot(
                if (identity.isStormBreakerKernel) PvotStatus.Good else PvotStatus.Neutral
            )
            Text(
                text =
                    stringResource(
                        if (identity.isStormBreakerKernel) R.string.discover_kernel_running
                        else R.string.discover_kernel_stock
                    ),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        identity.kernelRelease?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Deliberately a placeholder rather than a fake "up to date". */
@Composable
private fun UpdateGroup() {
    PvotListGroup(title = stringResource(R.string.discover_update)) {
        item {
            PvotListRow(
                title = { Text(stringResource(R.string.discover_update_unavailable_title)) },
                supportingText = {
                    Text(stringResource(R.string.discover_update_unavailable_body))
                },
            )
        }
    }
}

@Composable
private fun VitalsGroup(vitals: Vitals?, onOpenMonitoring: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(PvotSpacing.S)) {
        PvotSectionHeader(stringResource(R.string.discover_vitals))
        if (vitals == null) {
            PvotSkeleton(Modifier.fillMaxWidth().height(VitalsHeight), PvotShapes.Card)
        } else {
            VitalTiles(vitals)
            PvotListGroup { cpuRows(vitals, onOpenMonitoring) }
            if (vitals.cpu?.temperatureC == null) {
                Text(
                    text = stringResource(R.string.discover_thermal_locked),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun VitalTiles(vitals: Vitals) {
    val format = rememberUnitFormatter()
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(PvotSpacing.S),
    ) {
        vitals.battery?.let { battery ->
            VitalTile(
                label = stringResource(R.string.discover_battery),
                value = format.percent(battery.percent),
                detail = batteryDetail(battery),
                fraction = battery.percent / PERCENT,
            )
        }
        vitals.memory?.let { memory ->
            VitalTile(
                label = stringResource(R.string.discover_memory),
                value = format.percent(memory.usedFraction),
                detail =
                    stringResource(
                        R.string.discover_memory_value,
                        format.bytes(memory.usedBytes),
                        format.bytes(memory.totalBytes),
                    ),
                fraction = memory.usedFraction,
            )
        }
    }
}

@Composable
private fun RowScope.VitalTile(label: String, value: String, detail: String, fraction: Float) {
    PvotCard(Modifier.weight(1f).fillMaxHeight()) {
        Column(
            modifier = Modifier.padding(PvotSpacing.L).semantics(mergeDescendants = true) {},
            verticalArrangement = Arrangement.spacedBy(PvotSpacing.S),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            PvotLinearProgress(
                progress = { fraction },
                modifier = Modifier.fillMaxWidth().clearAndSetSemantics {},
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun batteryDetail(battery: BatteryVitals): String {
    val status =
        stringResource(
            if (battery.charging) R.string.discover_battery_charging
            else R.string.discover_battery_discharging
        )
    val format = rememberUnitFormatter()
    return battery.temperatureC?.let {
        stringResource(R.string.discover_battery_temperature, status, format.temperature(it))
    } ?: status
}

private fun PvotListGroupScope.cpuRows(vitals: Vitals, onOpenMonitoring: () -> Unit) {
    vitals.cpu?.let { cpu ->
        item {
            ReadoutRow(label = stringResource(R.string.discover_cpu), value = cpuFrequency(cpu))
        }
        if (cpu.governors.isNotEmpty()) {
            item {
                ReadoutRow(
                    label = stringResource(R.string.discover_governor),
                    value = cpu.governors.joinToString(LIST_SEPARATOR),
                )
            }
        }
    }
    item {
        PvotPreferenceRow(
            title = stringResource(R.string.discover_view_monitoring),
            onClick = onOpenMonitoring,
        )
    }
}

@Composable
private fun cpuFrequency(cpu: CpuVitals): String {
    val format = rememberUnitFormatter()
    val current = cpu.perCoreKhz.filterNotNull().maxOrNull() ?: return format.unknown
    val max = cpu.maxKhz ?: return format.frequency(current)
    return stringResource(
        R.string.discover_cpu_value,
        format.frequency(current),
        format.frequency(max),
    )
}

@Composable
private fun NewsGroup(headlines: HeadlinesState, onEvent: (DiscoverEvent) -> Unit) {
    PvotListGroup(title = stringResource(R.string.discover_news)) {
        when (headlines) {
            HeadlinesState.Loading ->
                repeat(HEADLINE_COUNT) {
                    item {
                        PvotSkeleton(
                            Modifier.fillMaxWidth().padding(PvotSpacing.S).height(HeadlineHeight)
                        )
                    }
                }
            HeadlinesState.Failed ->
                item {
                    PvotPreferenceRow(
                        title = stringResource(R.string.discover_news_failed),
                        onClick = { onEvent(DiscoverEvent.RetryHeadlinesClicked) },
                        value = stringResource(CoreUiR.string.pvot_retry),
                        showChevron = false,
                    )
                }
            is HeadlinesState.Ready ->
                headlines.posts.forEach { post ->
                    item {
                        PvotPreferenceRow(
                            title = post.title,
                            onClick = { onEvent(DiscoverEvent.HeadlineClicked(post.url)) },
                            summary = post.tag,
                        )
                    }
                }
        }
        item {
            PvotPreferenceRow(
                title = stringResource(R.string.discover_news_all),
                onClick = { onEvent(DiscoverEvent.NewsArchiveClicked) },
            )
        }
    }
}

@Preview
@Composable
private fun DiscoverPreview() {
    val identity =
        DeviceIdentity(
            codename = "billie",
            model = "BE2029",
            manufacturer = "OnePlus",
            androidRelease = "14",
            sdkInt = 34,
            kernelRelease = "4.19.322-StormBreaker",
            isStormBreakerKernel = true,
        )
    PvotAppTheme {
        DiscoverContent(
            state =
                DiscoverUiState(
                    profile =
                        DeviceProfile(
                            identity = identity,
                            os =
                                OsBuild(
                                    androidRelease = "14",
                                    sdkInt = 34,
                                    securityPatch = "2026-08-05",
                                    buildId = "UP1A.231005.007",
                                    fingerprint = null,
                                    tags = "release-keys",
                                    type = "user",
                                    rom = CustomRom("LineageOS", "21.0"),
                                ),
                            boot =
                                BootState(
                                    bootloaderUnlocked = true,
                                    verifiedBootState = "orange",
                                    encryption = "file",
                                ),
                            soc =
                                SocInfo("lito", "qcom", "Qualcomm", "SM7225", listOf("arm64-v8a")),
                            cpu = null,
                            gpu = null,
                            suBinaryPresent = true,
                        ),
                    vitals =
                        Vitals(
                            cpu =
                                CpuVitals(
                                    listOf(1_804_800, 820_000),
                                    2_208_000,
                                    listOf("schedutil"),
                                    null,
                                ),
                            load = null,
                            memory = MemoryVitals(6_600_000_000, 12_000_000_000),
                            battery =
                                BatteryVitals(
                                    72,
                                    31.4f,
                                    false,
                                    -420_000,
                                    3_100_000,
                                    BatteryHealth.GOOD,
                                    "Li-ion",
                                    4438,
                                    3,
                                    5052,
                                ),
                            storage = StorageVitals(84_000_000_000, 128_000_000_000, "f2fs"),
                            network = NetworkVitals(1_200_000_000, 240_000_000),
                            thermal = ThermalStatus.NONE,
                            uptimeMillis = 9_000_000,
                            sleep = SleepStats(9_000_000, 3_400_000),
                        ),
                ),
            onEvent = {},
        )
    }
}
