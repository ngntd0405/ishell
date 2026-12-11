package com.ngntd.ishell

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ngntd.dynamicisland.DynamicIslandEntry
import com.ngntd.dynamicisland.DynamicIslandRuntimeStatus
import com.ngntd.liveactivity.model.LiveActivity
import com.ngntd.liveactivity.model.LiveActivityAction
import com.ngntd.liveactivity.model.LiveActivityId
import com.ngntd.liveactivity.model.LiveActivityMetadata
import com.ngntd.liveactivity.model.LiveActivityPriority
import com.ngntd.liveactivity.model.LiveActivityProgress
import com.ngntd.liveactivity.model.LiveActivityStatus
import com.ngntd.liveactivity.model.LiveActivityType
import com.ngntd.sharedruntime.liveactivity.LiveActivityRuntimeHost
import com.ngntd.standbydroid.StandByEntry

class MainActivity : ComponentActivity() {
    private var refreshRuntimeStatus: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MaterialTheme {
                var dynamicIslandStatus by remember {
                    mutableStateOf(DynamicIslandEntry.getRuntimeStatus(this@MainActivity))
                }

                DisposableEffect(Unit) {
                    refreshRuntimeStatus = {
                        dynamicIslandStatus = DynamicIslandEntry.getRuntimeStatus(this@MainActivity)
                    }
                    onDispose { refreshRuntimeStatus = null }
                }

                IShellHostScreen(
                    showDebugActions = BuildConfig.DEBUG,
                    dynamicIslandStatus = dynamicIslandStatus,
                    onOpenDynamicIsland = {
                        startActivity(DynamicIslandEntry.createIntent(this@MainActivity))
                    },
                    onOpenDynamicIslandSettings = {
                        startActivity(DynamicIslandEntry.createSettingsIntent(this@MainActivity))
                    },
                    onOpenAccessibilitySettings = {
                        startActivity(DynamicIslandEntry.createAccessibilitySettingsIntent(this@MainActivity))
                    },
                    onOpenNotificationSettings = {
                        startActivity(DynamicIslandEntry.createNotificationListenerSettingsIntent())
                    },
                    onStartDynamicIslandRuntime = {
                        val result = DynamicIslandEntry.startIslandRuntime(this@MainActivity)
                        dynamicIslandStatus = result.status
                        result.followUpIntent?.let { startActivity(it) }
                        result.message
                    },
                    onStopDynamicIslandRuntime = {
                        val result = DynamicIslandEntry.stopIslandRuntime(this@MainActivity)
                        dynamicIslandStatus = result.status
                        result.message
                    },
                    onRefreshDynamicIslandStatus = {
                        dynamicIslandStatus = DynamicIslandEntry.getRuntimeStatus(this@MainActivity)
                        "Dynamic Island status refreshed"
                    },
                    onOpenStandBy = {
                        startActivity(StandByEntry.createIntent(this@MainActivity))
                    },
                    onSeedDemo = {
                        if (seedDemoActivities()) {
                            "Demo Live Activity seeded"
                        } else {
                            "Demo seeder unavailable"
                        }
                    },
                    onClearDemo = {
                        if (clearDemoActivities()) {
                            "Demo Live Activities cleared"
                        } else {
                            "Demo seeder unavailable"
                        }
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshRuntimeStatus?.invoke()
    }

    private fun seedDemoActivities(): Boolean {
        if (!BuildConfig.DEBUG) return false

        clearDemoActivities()

        val nowMillis = System.currentTimeMillis()
        LiveActivityRuntimeHost.manager.start(
            LiveActivity(
                id = TIMER_ID,
                type = LiveActivityType.Timer,
                title = "Focus timer",
                subtitle = "Deep work session",
                status = LiveActivityStatus.Created,
                priority = LiveActivityPriority.High,
                createdAtMillis = nowMillis,
                updatedAtMillis = nowMillis,
                progress = LiveActivityProgress.Percent(0.42f),
                metadata = LiveActivityMetadata(
                    sourcePackage = "com.ngntd.ishell",
                    sourceName = "iShell",
                    iconKey = "timer"
                ),
                actions = setOf(
                    LiveActivityAction.Open,
                    LiveActivityAction.Pause,
                    LiveActivityAction.Cancel
                )
            )
        )

        return true
    }

    private fun clearDemoActivities(): Boolean {
        if (!BuildConfig.DEBUG) return false

        LiveActivityRuntimeHost.manager.cancel(TIMER_ID)
        return true
    }

    @Composable
    private fun IShellHostScreen(
        showDebugActions: Boolean,
        dynamicIslandStatus: DynamicIslandRuntimeStatus,
        onOpenDynamicIsland: () -> Unit,
        onOpenDynamicIslandSettings: () -> Unit,
        onOpenAccessibilitySettings: () -> Unit,
        onOpenNotificationSettings: () -> Unit,
        onStartDynamicIslandRuntime: () -> String,
        onStopDynamicIslandRuntime: () -> String,
        onRefreshDynamicIslandStatus: () -> String,
        onOpenStandBy: () -> Unit,
        onSeedDemo: () -> String,
        onClearDemo: () -> String
    ) {
        var statusMessage by remember { mutableStateOf("") }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 36.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "iShell",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Runtime dashboard for Dynamic Island, StandBy, and shared Live Activities.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                DynamicIslandRuntimeSection(
                    status = dynamicIslandStatus,
                    onOpenDynamicIsland = onOpenDynamicIsland,
                    onOpenDynamicIslandSettings = onOpenDynamicIslandSettings,
                    onOpenAccessibilitySettings = onOpenAccessibilitySettings,
                    onOpenNotificationSettings = onOpenNotificationSettings,
                    onStartRuntime = {
                        statusMessage = onStartDynamicIslandRuntime()
                        Toast.makeText(this@MainActivity, statusMessage, Toast.LENGTH_SHORT).show()
                    },
                    onStopRuntime = {
                        statusMessage = onStopDynamicIslandRuntime()
                        Toast.makeText(this@MainActivity, statusMessage, Toast.LENGTH_SHORT).show()
                    },
                    onRefreshStatus = {
                        statusMessage = onRefreshDynamicIslandStatus()
                        Toast.makeText(this@MainActivity, statusMessage, Toast.LENGTH_SHORT).show()
                    },
                    onOpenStandBy = onOpenStandBy
                )

                if (showDebugActions) {
                    DebugRuntimeActionsSection(
                        onSeedDemo = {
                            statusMessage = onSeedDemo()
                            Toast.makeText(this@MainActivity, statusMessage, Toast.LENGTH_SHORT).show()
                        },
                        onClearDemo = {
                            statusMessage = onClearDemo()
                            Toast.makeText(this@MainActivity, statusMessage, Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                if (statusMessage.isNotBlank()) {
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    @Composable
    private fun DynamicIslandRuntimeSection(
        status: DynamicIslandRuntimeStatus,
        onOpenDynamicIsland: () -> Unit,
        onOpenDynamicIslandSettings: () -> Unit,
        onOpenAccessibilitySettings: () -> Unit,
        onOpenNotificationSettings: () -> Unit,
        onStartRuntime: () -> Unit,
        onStopRuntime: () -> Unit,
        onRefreshStatus: () -> Unit,
        onOpenStandBy: () -> Unit
    ) {
        val uiState = DynamicIslandHostRuntimeUiState.from(status)
        val diagnostics = rememberRuntimeDiagnosticsSnapshot()

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SectionHeader(
                title = "Runtime status",
                subtitle = "Enable the two Android Settings entries, then start the existing Dynamic Island runtime."
            )

            HostStatusCard(uiState, diagnostics)

            SectionHeader(
                title = "Runtime actions",
                subtitle = "These actions open Settings or start visible app experiences. Nothing is enabled silently."
            )

            HostActionCard(
                title = "Open Dynamic Island settings",
                subtitle = "Adjust Dynamic Island appearance and feature toggles.",
                accent = Color(0xFF2563EB),
                icon = Icons.AutoMirrored.Filled.OpenInNew,
                onClick = onOpenDynamicIsland
            )

            HostActionCard(
                title = "Open module settings",
                subtitle = "Open the migrated Dynamic Island settings activity.",
                accent = Color(0xFF4F46E5),
                icon = Icons.Filled.Settings,
                onClick = onOpenDynamicIslandSettings
            )

            HostActionCard(
                title = "Open Accessibility Settings",
                subtitle = "Enable iShell Dynamic Island Service.",
                accent = Color(0xFF7C3AED),
                icon = Icons.Filled.Settings,
                onClick = onOpenAccessibilitySettings
            )

            HostActionCard(
                title = "Open Notification Access",
                subtitle = "Enable iShell Notification Listener.",
                accent = Color(0xFF0891B2),
                icon = Icons.Filled.Notifications,
                onClick = onOpenNotificationSettings
            )

            HostActionCard(
                title = "Start Dynamic Island Runtime",
                subtitle = "Starts the existing controller after user-granted permissions are ready.",
                accent = Color(0xFF16A34A),
                icon = Icons.Filled.PlayArrow,
                onClick = onStartRuntime
            )

            if (uiState.showStopRuntimeAction) {
                HostActionCard(
                    title = "Stop Dynamic Island Runtime",
                    subtitle = "Stops the connected runtime without clearing shared Live Activities.",
                    accent = Color(0xFFDC2626),
                    icon = Icons.Filled.Stop,
                    onClick = onStopRuntime
                )
            }

            HostActionCard(
                title = "Refresh runtime status",
                subtitle = "Re-check Accessibility, Notification Access, and runtime connection.",
                accent = Color(0xFF475569),
                icon = Icons.Filled.Refresh,
                onClick = onRefreshStatus
            )

            HostActionCard(
                title = "Open iShell StandBy",
                subtitle = "Open StandBy with the same shared Live Activity state.",
                accent = Color(0xFF059669),
                icon = Icons.Filled.ViewAgenda,
                onClick = onOpenStandBy
            )
        }
    }

    @Composable
    private fun HostStatusCard(
        uiState: DynamicIslandHostRuntimeUiState,
        diagnostics: LiveActivityRuntimeDiagnosticsSnapshot
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Current state",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                StatusRow("iShell Dynamic Island Service", uiState.accessibilityLabel)
                StatusRow("iShell Notification Listener", uiState.notificationAccessLabel)
                StatusRow("Overlay", uiState.overlayPermissionLabel)
                StatusRow("Runtime", uiState.runtimeLabel)
                StatusRow("Active live activities", diagnostics.activeActivityCount.toString())
                StatusRow("First live activity id", diagnostics.firstActivityId ?: "None")
                StatusRow("Dynamic Island state", "Has activity: ${diagnostics.islandHasActivity.toYesNo()}")
                StatusRow("StandBy state", "Has cards: ${diagnostics.standByHasCards.toYesNo()}")
                Text(
                    text = uiState.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    @Composable
    private fun DebugRuntimeActionsSection(
        onSeedDemo: () -> Unit,
        onClearDemo: () -> Unit
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionHeader(
                title = "Debug demo tools",
                subtitle = "Developer-only actions for validating the shared Live Activity pipeline."
            )

            HostActionCard(
                title = "Seed Demo Live Activity",
                subtitle = "Publishes ishell-demo-timer through LiveActivityRuntimeHost.manager.",
                accent = Color(0xFFF59E0B),
                icon = Icons.Filled.PlayArrow,
                onClick = onSeedDemo
            )

            HostActionCard(
                title = "Clear Demo Live Activities",
                subtitle = "Cancels only the debug demo activity.",
                accent = Color(0xFFDC2626),
                icon = Icons.Filled.Clear,
                onClick = onClearDemo
            )
        }
    }

    @Composable
    private fun rememberRuntimeDiagnosticsSnapshot(): LiveActivityRuntimeDiagnosticsSnapshot {
        val manager = remember { LiveActivityRuntimeHost.manager }
        val activities by manager.observeAll().collectAsState()
        val islandState by manager.observeForIsland().collectAsState()
        val standByState by manager.observeForStandBy().collectAsState()
        val firstActivity = activities.firstOrNull()
        return LiveActivityRuntimeDiagnosticsSnapshot(
            activeActivityCount = activities.size,
            firstActivityId = firstActivity?.id?.value,
            firstActivityTitle = firstActivity?.title,
            islandHasActivity = islandState.primaryActivity != null ||
                islandState.compact != null ||
                islandState.expanded != null,
                standByHasCards = standByState.cards.isNotEmpty()
        )
    }

    @Composable
    private fun SectionHeader(title: String, subtitle: String) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    @Composable
    private fun StatusRow(label: String, value: String) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    @Composable
    private fun HostActionCard(
        title: String,
        subtitle: String,
        accent: Color,
        icon: ImageVector,
        onClick: () -> Unit
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 76.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            onClick = onClick
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    private companion object {
        val TIMER_ID = LiveActivityId("ishell-demo-timer")
    }
}

private fun Boolean.toYesNo(): String = if (this) "yes" else "no"
