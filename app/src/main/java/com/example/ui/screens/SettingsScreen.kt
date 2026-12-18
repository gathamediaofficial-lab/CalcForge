package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Subscript
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.ViewWeek
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.StartupTabPreference
import com.example.domain.AngleMode
import com.example.ui.components.MinimalDropdownOption
import com.example.ui.components.MinimalDropdownSelector
import com.example.ui.theme.LocalCalcColors
import com.example.ui.viewmodel.CalculatorUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    calcState: CalculatorUiState,
    onToggleDarkMode: () -> Unit,
    onToggleAngleMode: () -> Unit,
    onToggleScientificDefault: () -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleNaturalDisplay: () -> Unit,
    onSelectStartupTab: (StartupTabPreference) -> Unit,
    onToggleVisibleBottomTab: (StartupTabPreference) -> Unit,
    onResetVisibleBottomTabs: () -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val calcColors = LocalCalcColors.current
    var showPrivacyDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (onBack != null) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.settings_title).uppercase(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        letterSpacing = 1.6.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Section 1: Preferences
        item {
            SectionHeader(stringResource(R.string.settings_section_preferences))
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = calcColors.displayBackground,
                border = BorderStroke(1.dp, calcColors.displayBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SettingSwitchRow(
                        icon = Icons.Outlined.DarkMode,
                        title = stringResource(R.string.settings_dark_mode),
                        subtitle = stringResource(R.string.settings_dark_mode_sub),
                        checked = calcState.isDarkMode,
                        onCheckedChange = { onToggleDarkMode() },
                        testTag = "settings_dark_mode_switch"
                    )
                    HorizontalDivider(color = calcColors.subtleDivider)

                    // Default Angle Unit pill toggle row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            SettingIconBadge(Icons.Outlined.Functions)
                            Column {
                                Text(
                                    text = stringResource(R.string.settings_angle_mode),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.settings_angle_mode_sub),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            onClick = onToggleAngleMode,
                            shape = RoundedCornerShape(50),
                            color = calcColors.sciKeyContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("settings_angle_mode_pill")
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (calcState.angleMode == AngleMode.DEG) {
                                        stringResource(R.string.mode_deg)
                                    } else {
                                        stringResource(R.string.mode_rad)
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = calcColors.sciKeyContent
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = calcColors.subtleDivider)

                    SettingSwitchRow(
                        icon = Icons.Outlined.Functions,
                        title = stringResource(R.string.settings_sci_default),
                        subtitle = stringResource(R.string.settings_sci_default_sub),
                        checked = calcState.isScientificExpanded,
                        onCheckedChange = { onToggleScientificDefault() },
                        testTag = "settings_sci_switch"
                    )

                    HorizontalDivider(color = calcColors.subtleDivider)

                    SettingSwitchRow(
                        icon = Icons.Outlined.Vibration,
                        title = stringResource(R.string.settings_haptics),
                        subtitle = stringResource(R.string.settings_haptics_sub),
                        checked = calcState.hapticsEnabled,
                        onCheckedChange = { onToggleHaptics() },
                        testTag = "settings_haptics_switch"
                    )

                    HorizontalDivider(color = calcColors.subtleDivider)

                    SettingSwitchRow(
                        icon = Icons.Outlined.Subscript,
                        title = stringResource(R.string.settings_natural_display),
                        subtitle = stringResource(R.string.settings_natural_display_sub),
                        checked = calcState.naturalDisplayEnabled,
                        onCheckedChange = { onToggleNaturalDisplay() },
                        testTag = "settings_natural_display_switch"
                    )

                    HorizontalDivider(color = calcColors.subtleDivider)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SettingIconBadge(Icons.Outlined.Home)
                            Column {
                                Text(
                                    text = stringResource(R.string.settings_startup_tab),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.settings_startup_tab_sub),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        val tabLabels = mapOf(
                            StartupTabPreference.CALCULATOR to stringResource(R.string.startup_tab_calculator),
                            StartupTabPreference.CONVERTER to stringResource(R.string.startup_tab_converter),
                            StartupTabPreference.TOOLS to stringResource(R.string.startup_tab_tools),
                            StartupTabPreference.SOLVER to stringResource(R.string.startup_tab_solver),
                            StartupTabPreference.HISTORY to stringResource(R.string.startup_tab_history)
                        )
                        val enabledStartupOptions = StartupTabPreference.entries.filter {
                            it in calcState.visibleBottomTabs
                        }.ifEmpty { listOf(StartupTabPreference.CALCULATOR) }
                        val safeStartup = if (calcState.startupTab in enabledStartupOptions) {
                            calcState.startupTab
                        } else {
                            enabledStartupOptions.first()
                        }
                        MinimalDropdownSelector(
                            selectedLabel = tabLabels.getValue(safeStartup),
                            leadingIcon = Icons.Outlined.Home,
                            prefix = stringResource(R.string.settings_startup_tab_prefix),
                            selectedValue = safeStartup,
                            options = enabledStartupOptions.map { tab ->
                                MinimalDropdownOption(tab, tabLabels.getValue(tab))
                            },
                            onSelect = onSelectStartupTab,
                            testTag = "settings_startup_tab_dropdown",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    HorizontalDivider(color = calcColors.subtleDivider)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                SettingIconBadge(Icons.Outlined.ViewWeek)
                                Column {
                                    Text(
                                        text = stringResource(R.string.settings_bottom_bar_tabs),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = stringResource(R.string.settings_bottom_bar_tabs_sub),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (calcState.visibleBottomTabs.size < StartupTabPreference.entries.size) {
                                TextButton(
                                    onClick = onResetVisibleBottomTabs,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("settings_bottom_bar_reset")
                                ) {
                                    Text(stringResource(R.string.settings_bottom_bar_reset))
                                }
                            }
                        }

                        val shortTabLabels = mapOf(
                            StartupTabPreference.CALCULATOR to stringResource(R.string.nav_calculator),
                            StartupTabPreference.CONVERTER to stringResource(R.string.nav_converter),
                            StartupTabPreference.TOOLS to stringResource(R.string.nav_tools),
                            StartupTabPreference.SOLVER to stringResource(R.string.nav_solver),
                            StartupTabPreference.HISTORY to stringResource(R.string.nav_history)
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StartupTabPreference.entries.forEach { tab ->
                                val isVisible = tab in calcState.visibleBottomTabs
                                val isLastActive = isVisible && calcState.visibleBottomTabs.size <= 1
                                Surface(
                                    onClick = { if (!isLastActive) onToggleVisibleBottomTab(tab) },
                                    shape = RoundedCornerShape(50),
                                    color = if (isVisible) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (isVisible) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        }
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .heightIn(min = 48.dp)
                                        .testTag("settings_bottom_tab_${tab.name.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (isVisible) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = shortTabLabels.getValue(tab),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isVisible) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = stringResource(
                                R.string.settings_bottom_bar_count,
                                calcState.visibleBottomTabs.size,
                                StartupTabPreference.entries.size
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Section 2: Privacy Policy & Offline Guarantee
        item {
            SectionHeader(stringResource(R.string.settings_section_privacy))
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = calcColors.displayBackground,
                border = BorderStroke(1.dp, calcColors.positiveAccent.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = calcColors.positiveAccent.copy(alpha = 0.16f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.VerifiedUser,
                                    contentDescription = null,
                                    tint = calcColors.positiveAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = calcColors.positiveAccent.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = stringResource(R.string.settings_privacy_badge),
                                style = MaterialTheme.typography.labelMedium,
                                color = calcColors.positiveAccent,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.settings_privacy_summary),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Button(
                        onClick = { showPrivacyDialog = true },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("settings_read_privacy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PrivacyTip,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.settings_read_privacy),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Section 3: About CalcForge
        item {
            SectionHeader(stringResource(R.string.settings_section_about))
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = calcColors.displayBackground,
                border = BorderStroke(1.dp, calcColors.displayBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_about_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.calcforge_app_icon_1795409433245),
                            contentDescription = stringResource(R.string.app_name),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.about_version),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.about_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = calcColors.positiveAccent
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.privacy_dialog_title),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = stringResource(R.string.privacy_policy_full),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showPrivacyDialog = false },
                    modifier = Modifier.testTag("privacy_dialog_close")
                ) {
                    Text(stringResource(R.string.cd_close))
                }
            }
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(
            letterSpacing = 1.2.sp,
            fontWeight = FontWeight.Bold
        ),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 6.dp)
    )
}

@Composable
private fun SettingIconBadge(icon: ImageVector) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.size(38.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            SettingIconBadge(icon)
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
