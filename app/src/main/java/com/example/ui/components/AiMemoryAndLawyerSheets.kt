package com.example.ui.components

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AiConsultationMode
import com.example.data.AiMemoryCategory
import com.example.data.AiMemoryNote
import com.example.data.CleanIpRole
import com.example.data.CleanProxyProtocol
import com.example.data.IpRouteMode
import com.example.engine.AiSpecialtyPackId
import com.example.engine.AiSpecialtyPackState
import com.example.engine.ArchiveSectionId
import com.example.engine.OfflineAiSpecialtyEngine
import com.example.engine.SectionArchiveStatus
import com.example.i18n.AppStrings
import com.example.i18n.LocalAppStrings
import com.example.ui.theme.BlueprintCutWarning
import com.example.ui.theme.BlueprintMarkerGold
import com.example.ui.theme.BlueprintSafeGreen
import com.example.ui.theme.NumericLabelStyle
import com.example.viewmodel.NetworkRouteUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun AiConsultationMode.localizedTitle(strings: AppStrings): String =
  when (this) {
    AiConsultationMode.FRIEND_COACH -> strings.aiModeFriendLabel
    AiConsultationMode.FINANCE_MASTERMIND -> strings.aiModeFinanceLabel
    AiConsultationMode.IRANIAN_LAWYER -> strings.aiModeLawyerLabel
    AiConsultationMode.CAREER_GROWTH -> strings.aiModeCareerLabel
  }

fun AiMemoryCategory.localizedTitle(strings: AppStrings): String =
  when (this) {
    AiMemoryCategory.TRAIT -> strings.aiCatTrait
    AiMemoryCategory.BEHAVIOR -> strings.aiCatBehavior
    AiMemoryCategory.TAUGHT_RULE -> strings.aiCatTaughtRule
    AiMemoryCategory.LEGAL_MATTER -> strings.aiCatLegalMatter
    AiMemoryCategory.PERSONAL_FACT -> strings.aiCatPersonalFact
  }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiMemorySheetDialog(
  memories: List<AiMemoryNote>,
  onTeachMemory: (AiMemoryCategory, String, String, Boolean) -> Unit,
  onTogglePin: (AiMemoryNote) -> Unit,
  onDeleteMemory: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val strings = LocalAppStrings.current
  var selectedCat by remember { mutableStateOf(AiMemoryCategory.TAUGHT_RULE) }
  var title by remember { mutableStateOf("") }
  var content by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.Psychology,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
        Text(strings.aiMemorySheetTitle, style = MaterialTheme.typography.titleMedium)
      }
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = strings.aiMemorySheetSubtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          AiMemoryCategory.entries.forEach { cat ->
            FilterChip(
              selected = selectedCat == cat,
              onClick = { selectedCat = cat },
              label = { Text(cat.localizedTitle(strings), style = MaterialTheme.typography.labelSmall) },
            )
          }
        }

        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text(strings.aiMemoryTitleHint, style = MaterialTheme.typography.labelSmall) },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("ai_memory_title_input"),
        )
        OutlinedTextField(
          value = content,
          onValueChange = { content = it },
          label = { Text(strings.aiMemoryContentHint, style = MaterialTheme.typography.labelSmall) },
          minLines = 2,
          maxLines = 3,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("ai_memory_content_input"),
        )
        Button(
          onClick = {
            if (title.isNotBlank() && content.isNotBlank()) {
              onTeachMemory(selectedCat, title, content, true)
              title = ""
              content = ""
            }
          },
          enabled = title.isNotBlank() && content.isNotBlank(),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("ai_memory_save_btn"),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(strings.aiMemorySaveBtn, style = MaterialTheme.typography.labelMedium)
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

        if (memories.isEmpty()) {
          Text(
            text = strings.aiMemoryEmptyText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(memories, key = { it.id }) { note ->
              val cat = AiMemoryCategory.fromCode(note.category)
              val isLearned = note.source == "AI_LEARNED"
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(
                  modifier = Modifier.padding(10.dp),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = note.title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                      )
                      Text(
                        text =
                          "${cat.localizedTitle(strings)} • ${if (isLearned) strings.aiMemoryAutoLearnedBadge else strings.aiMemoryUserTaughtBadge}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isLearned) BlueprintMarkerGold else MaterialTheme.colorScheme.primary,
                      )
                    }
                    Row {
                      IconButton(onClick = { onTogglePin(note) }) {
                        Icon(
                          imageVector =
                            if (note.pinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                          contentDescription = null,
                          tint =
                            if (note.pinned) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                          modifier = Modifier.size(18.dp),
                        )
                      }
                      IconButton(onClick = { onDeleteMemory(note.id) }) {
                        Icon(
                          imageVector = Icons.Outlined.DeleteOutline,
                          contentDescription = strings.deleteLabel,
                          tint = MaterialTheme.colorScheme.error,
                          modifier = Modifier.size(18.dp),
                        )
                      }
                    }
                  }
                  Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancelLabel) }
    },
  )
}

@Composable
fun rememberSmartVpnToggleAction(
  isRunning: Boolean,
  onStart: () -> Unit,
  onStop: () -> Unit,
): () -> Unit {
  val context = LocalContext.current
  val consentLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
      if (result.resultCode == Activity.RESULT_OK) {
        onStart()
      }
    }
  return remember(isRunning, context, onStart, onStop) {
    {
      if (isRunning) {
        onStop()
      } else {
        val prep =
          try {
            VpnService.prepare(context)
          } catch (_: Throwable) {
            null
          }
        if (prep != null) {
          consentLauncher.launch(prep)
        } else {
          onStart()
        }
      }
    }
  }
}

private fun formatTunnelBytes(bytes: Long): String =
  when {
    bytes >= 1_048_576L -> String.format(Locale.US, "%.1f MB", bytes / 1_048_576.0)
    bytes >= 1024L -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
    else -> "$bytes B"
  }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartIpRouterCard(
  networkState: NetworkRouteUiState,
  onSelectRouteMode: (IpRouteMode) -> Unit,
  onToggleAutoMaintain: (Boolean) -> Unit,
  onRefreshProbeNow: () -> Unit,
  onAddCustomNode: (String, Int, CleanProxyProtocol, CleanIpRole) -> Unit,
  onDeleteNode: (String) -> Unit,
  onStartSmartVpn: () -> Unit = {},
  onStopSmartVpn: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val context = LocalContext.current
  val diag = networkState.diagnostics
  val vpnStats = networkState.vpnStats
  var showAddDialog by remember { mutableStateOf(false) }
  val toggleSmartVpn =
    rememberSmartVpnToggleAction(
      isRunning = vpnStats.isRunning,
      onStart = onStartSmartVpn,
      onStop = onStopSmartVpn,
    )

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
    modifier = modifier.fillMaxWidth().testTag("smart_ip_router_card"),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Outlined.Hub, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(
          text = strings.ipRouterTitle,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
      }
      Text(
        text = strings.ipRouterSubtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      // Genuine Android VpnService Split-Tunnel Control Banner
      Surface(
        shape = RoundedCornerShape(14.dp),
        color =
          (if (vpnStats.isRunning) BlueprintSafeGreen else MaterialTheme.colorScheme.primary)
            .copy(alpha = 0.10f),
        border =
          BorderStroke(
            width = 1.2.dp,
            color =
              (if (vpnStats.isRunning) BlueprintSafeGreen else MaterialTheme.colorScheme.primary)
                .copy(alpha = 0.45f),
          ),
        modifier = Modifier.fillMaxWidth().testTag("smart_vpn_control_card"),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              LivePulseDot(
                color = if (vpnStats.isRunning) BlueprintSafeGreen else BlueprintMarkerGold,
              )
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text =
                    if (vpnStats.isRunning) strings.vpnTunnelConnectedTitle
                    else strings.vpnTunnelDisconnectedTitle,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color =
                    if (vpnStats.isRunning) BlueprintSafeGreen
                    else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = strings.vpnAutoGeoSubtitle,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Spacer(Modifier.width(8.dp))
            Button(
              onClick = toggleSmartVpn,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.height(48.dp).testTag("smart_vpn_toggle_btn"),
            ) {
              Icon(Icons.Outlined.VpnKey, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text(
                text =
                  if (vpnStats.isRunning) strings.vpnDisconnectBtn
                  else strings.vpnConnectBtn,
                style = MaterialTheme.typography.labelSmall,
              )
            }
          }

          if (vpnStats.isRunning) {
            HorizontalDivider(color = BlueprintSafeGreen.copy(alpha = 0.25f))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = "${strings.vpnIrDirectCountLabel}: ${vpnStats.iranDirectCount}",
                style = NumericLabelStyle,
                color = BlueprintSafeGreen,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "${strings.vpnGlobalRoutedCountLabel}: ${vpnStats.globalProxiedCount}",
                style = NumericLabelStyle,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "↑${formatTunnelBytes(vpnStats.txBytes)} ↓${formatTunnelBytes(vpnStats.rxBytes)}",
                style = NumericLabelStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            if (vpnStats.lastRoutedHost.isNotBlank()) {
              Text(
                text = "${strings.vpnLastDecisionLabel}: ${vpnStats.lastRoutedHost} → ${vpnStats.lastDecisionLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          if (!vpnStats.lastError.isNullOrBlank()) {
            Text(
              text = vpnStats.lastError,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.error,
            )
          }
        }
      }

      // Live Status Pills: VPN State + IR Route + Global AI Route
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color =
            (if (diag.isVpnActive) BlueprintMarkerGold else BlueprintSafeGreen).copy(alpha = 0.14f),
        ) {
          Text(
            text =
              when {
                vpnStats.isRunning -> strings.vpnTunnelConnectedTitle
                diag.isVpnActive -> strings.ipVpnDetectedBadge
                else -> strings.ipDirectNetworkBadge
              },
            style = MaterialTheme.typography.labelSmall,
            color =
              when {
                vpnStats.isRunning -> BlueprintSafeGreen
                diag.isVpnActive -> BlueprintMarkerGold
                else -> BlueprintSafeGreen
              },
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
          )
        }
        Surface(
          shape = RoundedCornerShape(10.dp),
          color =
            (if (diag.iranRouteReachable) BlueprintSafeGreen else BlueprintCutWarning).copy(alpha = 0.14f),
        ) {
          Text(
            text =
              "${strings.ipIranPortalRouteLabel}: ${if (diag.iranRouteReachable) strings.ipRouteReachable else strings.ipRouteBlocked}",
            style = MaterialTheme.typography.labelSmall,
            color = if (diag.iranRouteReachable) BlueprintSafeGreen else BlueprintCutWarning,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
          )
        }
        Surface(
          shape = RoundedCornerShape(10.dp),
          color =
            (if (diag.globalAiReachable) BlueprintSafeGreen else BlueprintCutWarning).copy(alpha = 0.14f),
        ) {
          Text(
            text =
              "${strings.ipGlobalAiRouteLabel}: ${if (diag.globalAiReachable) strings.ipRouteReachable else strings.ipRouteBlocked}",
            style = MaterialTheme.typography.labelSmall,
            color = if (diag.globalAiReachable) BlueprintSafeGreen else BlueprintCutWarning,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
          )
        }
      }

      // Routing mode selector chips
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        val modes =
          listOf(
            IpRouteMode.AUTO_SMART to strings.ipModeAutoSmart,
            IpRouteMode.DIRECT_NON_VPN to strings.ipModeDirectNonVpn,
            IpRouteMode.CLEAN_PROXY to strings.ipModeCleanProxy,
            IpRouteMode.SYSTEM_DEFAULT to strings.ipModeSystemDefault,
          )
        modes.forEach { (mode, label) ->
          FilterChip(
            selected = diag.routeMode == mode,
            onClick = { onSelectRouteMode(mode) },
            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
            modifier = Modifier.testTag("ip_mode_chip_${mode.code}"),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = strings.ipAutoMaintainSwitch,
          style = MaterialTheme.typography.bodySmall,
          modifier = Modifier.weight(1f),
        )
        Switch(
          checked = networkState.autoMaintainCleanIps,
          onCheckedChange = onToggleAutoMaintain,
          modifier = Modifier.testTag("ip_auto_maintain_switch"),
        )
      }

      // Clean IPs summary & verified top nodes
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text =
              "${strings.ipHealthyNodesCountLabel}: ${diag.healthyCount} / ${diag.nodes.size} " +
                "(IR: ${diag.healthyIranCount} • Global: ${diag.healthyGlobalCount})",
            style = NumericLabelStyle,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
          if (diag.nodes.isEmpty()) {
            Text(
              text = strings.ipNoNodesText,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          } else {
            diag.nodes.take(8).forEach { node ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${node.displayEndpoint} (${node.protocol.code})",
                    style = NumericLabelStyle,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  val sourceTag = if (node.source.isNotBlank()) " • ${node.source}" else ""
                  Text(
                    text =
                      "${if (node.role == CleanIpRole.IRAN_PORTAL) "IR" else "GLOBAL"} • " +
                        (if (node.isHealthy && node.latencyMs > 0L) "${node.latencyMs} ms" else "Offline") +
                        sourceTag,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (node.isHealthy) BlueprintSafeGreen else BlueprintCutWarning,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                IconButton(onClick = { onDeleteNode(node.id) }) {
                  Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = strings.deleteLabel,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = onRefreshProbeNow,
          enabled = !diag.isRefreshing && networkState.isOnline,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).height(48.dp).testTag("ip_refresh_probe_btn"),
        ) {
          if (diag.isRefreshing) {
            CircularProgressIndicator(
              color = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(16.dp),
              strokeWidth = 2.dp,
            )
          } else {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(strings.ipRefreshProbeBtn, style = MaterialTheme.typography.labelSmall, maxLines = 1)
          }
        }
        OutlinedButton(
          onClick = { showAddDialog = true },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).height(48.dp).testTag("ip_add_custom_btn"),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text(strings.ipAddCustomNodeBtn, style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
      }

      OutlinedButton(
        onClick = {
          try {
            context.startActivity(Intent(Settings.ACTION_VPN_SETTINGS))
          } catch (_: Exception) {
            try {
              context.startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS))
            } catch (_: Exception) {}
          }
        },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("ip_open_device_vpn_btn"),
      ) {
        Icon(Icons.Outlined.VpnKey, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(strings.ipOpenDeviceVpnBtn, style = MaterialTheme.typography.labelSmall)
      }
    }
  }

  if (showAddDialog) {
    AddCustomIpNodeDialog(
      onDismiss = { showAddDialog = false },
      onSave = { host, port, proto, role ->
        onAddCustomNode(host, port, proto, role)
        showAddDialog = false
      },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddCustomIpNodeDialog(
  onDismiss: () -> Unit,
  onSave: (String, Int, CleanProxyProtocol, CleanIpRole) -> Unit,
) {
  val strings = LocalAppStrings.current
  var host by remember { mutableStateOf("") }
  var portText by remember { mutableStateOf("8080") }
  var protocol by remember { mutableStateOf(CleanProxyProtocol.HTTP) }
  var role by remember { mutableStateOf(CleanIpRole.GLOBAL_EDGE) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(strings.ipAddCustomNodeBtn) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = host,
          onValueChange = { host = it },
          label = { Text(strings.ipCustomHostHint, style = MaterialTheme.typography.labelSmall) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = portText,
          onValueChange = { portText = it.filter { ch -> ch.isDigit() } },
          label = { Text(strings.ipCustomPortHint, style = MaterialTheme.typography.labelSmall) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf(CleanProxyProtocol.HTTP, CleanProxyProtocol.SOCKS).forEach { p ->
            FilterChip(
              selected = protocol == p,
              onClick = { protocol = p },
              label = { Text(p.code, style = MaterialTheme.typography.labelSmall) },
            )
          }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          FilterChip(
            selected = role == CleanIpRole.IRAN_PORTAL,
            onClick = { role = CleanIpRole.IRAN_PORTAL },
            label = { Text(strings.ipRoleIranLabel, style = MaterialTheme.typography.labelSmall) },
          )
          FilterChip(
            selected = role == CleanIpRole.GLOBAL_EDGE,
            onClick = { role = CleanIpRole.GLOBAL_EDGE },
            label = { Text(strings.ipRoleGlobalLabel, style = MaterialTheme.typography.labelSmall) },
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val p = portText.toIntOrNull() ?: 0
          if (host.isNotBlank() && p in 1..65535) {
            onSave(host.trim(), p, protocol, role)
          }
        },
      ) {
        Text(strings.saveLabel)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancelLabel) }
    },
  )
}

@Composable
fun GranularOfflineArchiveCard(
  statuses: List<SectionArchiveStatus>,
  isArchiving: Boolean,
  lastArchiveMillis: Long,
  onDownloadAllOffline: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val timeLabel =
    remember(lastArchiveMillis, strings) {
      if (lastArchiveMillis <= 0L) strings.cbiNeverCheckedLabel
      else SimpleDateFormat("HH:mm • yyyy/MM/dd", Locale.US).format(Date(lastArchiveMillis))
    }

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
    modifier = modifier.fillMaxWidth().testTag("granular_offline_archive_card"),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.CloudDownload,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = strings.offlineArchiveTitle,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
      }
      Text(
        text = strings.offlineArchiveSubtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      statuses.forEach { st ->
        val label =
          when (st.id) {
            ArchiveSectionId.WORK_LEDGER -> strings.offlineSectionWork
            ArchiveSectionId.PERSONAL_FINANCE -> strings.offlineSectionPersonal
            ArchiveSectionId.MARKET_AND_BANKS -> strings.offlineSectionMarketBanks
            ArchiveSectionId.AI_COMPANION -> strings.offlineSectionAiLegal
          }
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
              )
              Text(
                text =
                  if (st.ready) {
                    val kb = (st.sizeBytes / 1024.0).coerceAtLeast(0.5)
                    "${st.itemCount} ${strings.offlineItemsUnit} • ${String.format(Locale.US, "%.1f", kb)} KB"
                  } else {
                    strings.offlineNotDownloadedBadge
                  },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            if (st.ready) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = null,
                  tint = BlueprintSafeGreen,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = strings.offlineReadyBadge,
                  style = MaterialTheme.typography.labelSmall,
                  color = BlueprintSafeGreen,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }

      Text(
        text = "${strings.offlineLastSavedLabel} $timeLabel",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Button(
        onClick = onDownloadAllOffline,
        enabled = !isArchiving,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("offline_download_all_btn"),
      ) {
        if (isArchiving) {
          CircularProgressIndicator(
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
          )
          Spacer(Modifier.width(8.dp))
          Text(strings.offlineDownloadingLabel, style = MaterialTheme.typography.labelMedium)
        } else {
          Icon(Icons.Outlined.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(strings.offlineDownloadAllBtn, style = MaterialTheme.typography.labelMedium)
        }
      }
    }
  }
}

fun AiSpecialtyPackId.localizedTitle(strings: AppStrings): String =
  when (this) {
    AiSpecialtyPackId.IRANIAN_LAW_PRO -> strings.aiPackLawTitle
    AiSpecialtyPackId.COMMERCIAL_ACCOUNTANT -> strings.aiPackAccTitle
    AiSpecialtyPackId.TILE_ENGINEER_MASTER -> strings.aiPackTileTitle
    AiSpecialtyPackId.PERSONAL_LIFE_FINANCE_COACH -> strings.aiPackCoachTitle
    AiSpecialtyPackId.TURKEY_IRAN_TRADE_BILINGUAL -> strings.aiPackTradeTitle
  }

fun AiSpecialtyPackId.localizedSubtitle(strings: AppStrings): String =
  when (this) {
    AiSpecialtyPackId.IRANIAN_LAW_PRO -> strings.aiPackLawDesc
    AiSpecialtyPackId.COMMERCIAL_ACCOUNTANT -> strings.aiPackAccDesc
    AiSpecialtyPackId.TILE_ENGINEER_MASTER -> strings.aiPackTileDesc
    AiSpecialtyPackId.PERSONAL_LIFE_FINANCE_COACH -> strings.aiPackCoachDesc
    AiSpecialtyPackId.TURKEY_IRAN_TRADE_BILINGUAL -> strings.aiPackTradeDesc
  }

@Composable
fun AiSpecialtyPacksCard(
  packs: List<AiSpecialtyPackState>,
  onDownloadPack: (AiSpecialtyPackId) -> Unit,
  onRemovePack: (AiSpecialtyPackId) -> Unit,
  onDownloadAllPacks: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
    modifier = modifier.fillMaxWidth().testTag("ai_specialty_packs_card"),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Outlined.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(
          text = strings.aiSpecialtyPacksTitle,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
      }
      Text(
        text = strings.aiSpecialtyPacksSubtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      SpecialtyPackListItems(
        packs = packs,
        onDownloadPack = onDownloadPack,
        onRemovePack = onRemovePack,
      )
      Button(
        onClick = onDownloadAllPacks,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("ai_packs_download_all_btn"),
      ) {
        Icon(Icons.Outlined.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(strings.aiPackDownloadAllBtn, style = MaterialTheme.typography.labelMedium)
      }
    }
  }
}

@Composable
fun AiSpecialtyPacksManagerDialog(
  packs: List<AiSpecialtyPackState>,
  onDownloadPack: (AiSpecialtyPackId) -> Unit,
  onRemovePack: (AiSpecialtyPackId) -> Unit,
  onDownloadAllPacks: () -> Unit,
  onDismiss: () -> Unit,
) {
  val strings = LocalAppStrings.current
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Outlined.CloudDownload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(strings.aiSpecialtyPacksTitle, style = MaterialTheme.typography.titleMedium)
      }
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().heightIn(max = 500.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = strings.aiSpecialtyPacksSubtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyColumn(
          modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(packs, key = { it.id.id }) { pack ->
            SpecialtyPackRow(
              pack = pack,
              onDownload = { onDownloadPack(pack.id) },
              onRemove = { onRemovePack(pack.id) },
            )
          }
        }
        Button(
          onClick = onDownloadAllPacks,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
          Icon(Icons.Outlined.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(strings.aiPackDownloadAllBtn, style = MaterialTheme.typography.labelMedium)
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancelLabel) }
    },
  )
}

@Composable
private fun SpecialtyPackListItems(
  packs: List<AiSpecialtyPackState>,
  onDownloadPack: (AiSpecialtyPackId) -> Unit,
  onRemovePack: (AiSpecialtyPackId) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    packs.forEach { pack ->
      SpecialtyPackRow(
        pack = pack,
        onDownload = { onDownloadPack(pack.id) },
        onRemove = { onRemovePack(pack.id) },
      )
    }
  }
}

@Composable
private fun SpecialtyPackRow(
  pack: AiSpecialtyPackState,
  onDownload: () -> Unit,
  onRemove: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val catalogCount = remember(pack.id) { OfflineAiSpecialtyEngine.catalogArticleCount(pack.id) }
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    border =
      BorderStroke(
        width = 1.dp,
        color =
          if (pack.isDownloaded) BlueprintSafeGreen.copy(alpha = 0.45f)
          else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
      ),
    modifier = Modifier.fillMaxWidth().testTag("ai_pack_row_${pack.id.id}"),
  ) {
    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = pack.id.localizedTitle(strings),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = pack.id.localizedSubtitle(strings),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          val statusMeta =
            if (pack.isDownloaded) {
              val kb = (pack.sizeBytes / 1024.0).coerceAtLeast(0.5)
              "${pack.articleCount} ${strings.aiPackArticlesUnit} • ${String.format(Locale.US, "%.1f", kb)} KB"
            } else {
              "$catalogCount ${strings.aiPackArticlesUnit} • ${strings.offlineNotDownloadedBadge}"
            }
          Text(
            text = statusMeta,
            style = MaterialTheme.typography.labelSmall,
            color = if (pack.isDownloaded) BlueprintSafeGreen else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (pack.isDownloaded) FontWeight.Bold else FontWeight.Normal,
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          OutlinedButton(
            onClick = onDownload,
            enabled = !pack.isDownloading,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.height(48.dp).testTag("ai_pack_dl_${pack.id.id}"),
          ) {
            Text(
              text = if (pack.isDownloaded) strings.aiPackUpdateBtn else strings.aiPackDownloadBtn,
              style = MaterialTheme.typography.labelSmall,
            )
          }
          if (pack.isDownloaded) {
            IconButton(onClick = onRemove) {
              Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = strings.aiPackDeleteBtn,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }
      if (pack.isDownloading) {
        LinearProgressIndicator(
          progress = { pack.progress.coerceIn(0.05f, 1f) },
          modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
        )
      }
    }
  }
}
