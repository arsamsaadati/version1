package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.RateSourcePreference
import com.example.i18n.LocalAppStrings
import com.example.i18n.formatLiraAmount
import com.example.i18n.formatMoney
import com.example.i18n.formatTomanFromLira
import com.example.ui.theme.BlueprintCutWarning
import com.example.ui.theme.BlueprintMarkerGold
import com.example.ui.theme.BlueprintSafeGreen
import com.example.ui.theme.NumericLabelStyle
import com.example.util.JalaliCalendar
import com.example.viewmodel.AccountUiState
import com.example.viewmodel.CbiBanksUiState
import com.example.viewmodel.NetworkRouteUiState
import com.example.viewmodel.PersonalFinanceUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Minimalist Executive Commercial Dashboard.
 * Connects to EVERY app module (Market Ticker, Craftsman Ledger, Target Fund, Personal Mastermind,
 * AI Friend/Lawyer Counselor, CBI Banks Monitor, Reports/Calendar/Gallery, Offline Archive, Settings)
 * EXCEPT Tile Layout / Mosaic Cutting — strictly isolated per user instruction.
 */
@Composable
fun DashboardScreen(
  accountState: AccountUiState,
  personalState: PersonalFinanceUiState,
  cbiBanksState: CbiBanksUiState,
  networkState: NetworkRouteUiState,
  onRefreshLiveMarket: () -> Unit,
  onDownloadAllOffline: () -> Unit,
  onOpenAccounting: () -> Unit,
  onOpenPersonalOverview: () -> Unit,
  onOpenPersonalGoals: () -> Unit,
  onOpenAiCounselor: () -> Unit,
  onOpenReports: () -> Unit,
  onOpenBanks: () -> Unit,
  onOpenSettings: () -> Unit,
  onStartSmartVpn: () -> Unit = {},
  onStopSmartVpn: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val today = remember { JalaliCalendar.today() }
  val rate = accountState.effectiveLiraRateToman
  val live = accountState.cachedLiveRate
  val activePref = RateSourcePreference.fromCode(accountState.settings.rateSourceMode)
  val sourceChipText =
    live.sourceLabel.ifBlank {
      when (activePref) {
        RateSourcePreference.TGJU -> strings.rateSourceTgjuLabel
        RateSourcePreference.ALANCHAND -> strings.rateSourceAlanchandLabel
        RateSourcePreference.BOTH -> strings.rateSourceBothLabel
      }
    }

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("executive_dashboard_screen"),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // 1. Minimalist Executive Header
    item {
      StaggeredReveal(delayMillis = 0) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
            ) {
              Text(
                text = strings.dashExecutiveBadge,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
              )
            }
            Text(
              text = strings.dashSubtitle,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              horizontalAlignment = Alignment.End,
            ) {
              Text(
                text = today.jalaliStr,
                style = NumericLabelStyle,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = today.gregorianDisplay,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }

    // 1.5. Smart Auto-Geo Split-Tunnel VPN Quick Control
    item {
      val vpnStats = networkState.vpnStats
      val toggleSmartVpn =
        rememberSmartVpnToggleAction(
          isRunning = vpnStats.isRunning,
          onStart = onStartSmartVpn,
          onStop = onStopSmartVpn,
        )
      Surface(
        shape = RoundedCornerShape(18.dp),
        color =
          (if (vpnStats.isRunning) BlueprintSafeGreen else MaterialTheme.colorScheme.primary)
            .copy(alpha = 0.09f),
        border =
          BorderStroke(
            width = 1.dp,
            color =
              (if (vpnStats.isRunning) BlueprintSafeGreen else MaterialTheme.colorScheme.primary)
                .copy(alpha = 0.38f),
          ),
        modifier = Modifier.fillMaxWidth().testTag("dashboard_smart_vpn_card"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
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
                  else strings.vpnQuickPillLabel,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color =
                  if (vpnStats.isRunning) BlueprintSafeGreen
                  else MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text =
                  if (vpnStats.isRunning) {
                    "${strings.vpnIrDirectCountLabel}: ${vpnStats.iranDirectCount} • ${strings.vpnGlobalRoutedCountLabel}: ${vpnStats.globalProxiedCount}"
                  } else {
                    strings.vpnAutoGeoSubtitle
                  },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          Spacer(Modifier.width(8.dp))
          Button(
            onClick = toggleSmartVpn,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.height(48.dp).testTag("dashboard_vpn_toggle_btn"),
          ) {
            Icon(Icons.Outlined.VpnKey, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(
              text = if (vpnStats.isRunning) strings.vpnDisconnectBtn else strings.vpnConnectBtn,
              style = MaterialTheme.typography.labelSmall,
            )
          }
        }
      }
    }

    // 2. Live Market Ticker (TRY / USD / Gold 18K)
    item {
      StaggeredReveal(delayMillis = 40) {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.24f)),
          modifier = Modifier.fillMaxWidth().testTag("dashboard_market_ticker_card"),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f),
              ) {
                LivePulseDot()
                Text(
                  text = strings.liveMarketPulseTitle,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                )
              }
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
              ) {
                Text(
                  text = sourceChipText,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
              IconButton(
                onClick = onRefreshLiveMarket,
                enabled = !accountState.isFetchingRate && accountState.isOnline,
                modifier = Modifier.testTag("dashboard_refresh_market_btn"),
              ) {
                if (accountState.isFetchingRate) {
                  CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                  Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = strings.refreshRateBtn,
                    tint = MaterialTheme.colorScheme.primary,
                  )
                }
              }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              MarketQuoteTile(
                label = strings.liveTryLabel,
                value = "${formatMoney(rate)} ${strings.tomanUnit}",
                accent = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
              )
              MarketQuoteTile(
                label = strings.liveUsdLabel,
                value =
                  if (live.usdRateToman > 0L) "${formatMoney(live.usdRateToman)} ${strings.tomanUnit}"
                  else "—",
                accent = BlueprintSafeGreen,
                modifier = Modifier.weight(1f),
              )
              MarketQuoteTile(
                label = strings.liveGold18Label,
                value =
                  if (live.gold18Toman > 0L) "${formatMoney(live.gold18Toman)} ${strings.tomanUnit}"
                  else "—",
                accent = BlueprintMarkerGold,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }
    }

    // 3. Executive Twin Ledgers: Craftsman Balance vs Independent Personal Net Worth
    item {
      StaggeredReveal(delayMillis = 80) {
        val personalSummary = personalState.summary
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          ExecutiveMetricCard(
            title = strings.dashWorkLedgerTitle,
            primaryMetric = "${formatLiraAmount(accountState.netBalanceLira)} ${strings.liraUnit}",
            secondaryMetric = "${formatMoney(accountState.netBalanceToman)} ${strings.tomanUnit}",
            footer = "${accountState.totalWorkedDays} ${strings.workedDaysUnit}",
            icon = Icons.Outlined.AccountBalanceWallet,
            accent = MaterialTheme.colorScheme.primary,
            onClick = onOpenAccounting,
            testTag = "dashboard_craftsman_ledger_card",
            modifier = Modifier.weight(1f),
          )
          val personalFooter =
            buildString {
              append("${strings.personalDebtsLabel}: ${personalSummary.openDebtCount}")
              append(" • ${strings.personalReceivablesLabel}: ${personalSummary.openReceivableCount}")
              if (personalSummary.overdueCount + personalSummary.dueSoonCount > 0) {
                append(" • ⏰ ${personalSummary.overdueCount + personalSummary.dueSoonCount}")
              }
            }
          ExecutiveMetricCard(
            title = strings.dashPersonalNetTitle,
            primaryMetric = "${formatMoney(personalSummary.netWorthToman)} ${strings.tomanUnit}",
            secondaryMetric =
              "${strings.personalCashLabel}: ${formatMoney(personalSummary.cashAvailableToman)}",
            footer = personalFooter,
            icon = Icons.Outlined.Psychology,
            accent =
              if (personalSummary.netWorthToman >= 0L) BlueprintSafeGreen else BlueprintCutWarning,
            onClick = onOpenPersonalOverview,
            testTag = "dashboard_personal_net_card",
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    // 4. Target Fund + Top Personal Purchase Goal Pulse
    item {
      StaggeredReveal(delayMillis = 120) {
        val tf = accountState.targetFundProgress
        val topPurchaseGoal = personalState.summary.goalProjections.firstOrNull()

        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.24f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(
              onClick = onOpenReports,
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
              modifier = Modifier.fillMaxWidth().testTag("dashboard_target_fund_card"),
            ) {
              Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.TrackChanges,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(18.dp),
                    )
                    Text(
                      text = strings.targetFundTitle,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                  Text(
                    text = "${(tf.moneyProgress * 100f).roundToInt()}%",
                    style = NumericLabelStyle,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold,
                  )
                }
                LinearProgressIndicator(
                  progress = { tf.moneyProgress },
                  modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                )
                Text(
                  text =
                    "${formatLiraAmount(tf.currentLira)} / ${formatLiraAmount(tf.goalLira)} ${strings.liraUnit} (≈ ${formatTomanFromLira(tf.goalLira, rate)} ${strings.tomanUnit}) • ${tf.estimatedWorkDaysLeft} ${strings.workedDaysUnit}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Surface(
              onClick = onOpenPersonalGoals,
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
              modifier = Modifier.fillMaxWidth().testTag("dashboard_personal_goal_card"),
            ) {
              Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.ShoppingBag,
                      contentDescription = null,
                      tint = BlueprintMarkerGold,
                      modifier = Modifier.size(18.dp),
                    )
                    Text(
                      text = topPurchaseGoal?.goal?.title ?: strings.personalGoalsTitle,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                  Text(
                    text =
                      if (topPurchaseGoal != null) "${(topPurchaseGoal.progressFraction * 100f).roundToInt()}%"
                      else strings.dashOpenModuleBtn,
                    style = NumericLabelStyle,
                    color = BlueprintMarkerGold,
                    fontWeight = FontWeight.Bold,
                  )
                }
                if (topPurchaseGoal != null) {
                  LinearProgressIndicator(
                    progress = { topPurchaseGoal.progressFraction },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                  )
                  Text(
                    text =
                      "${formatMoney(topPurchaseGoal.goal.savedToman)} / ${formatMoney(topPurchaseGoal.goal.targetToman)} ${strings.tomanUnit}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                } else {
                  Text(
                    text = strings.personalNoGoalsText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }
    }

    // 5. AI Counselor Spotlight Card
    item {
      StaggeredReveal(delayMillis = 160) {
        Surface(
          onClick = onOpenAiCounselor,
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
          modifier = Modifier.fillMaxWidth().testTag("dashboard_ai_counselor_card"),
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(44.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Outlined.AutoAwesome,
                  contentDescription = strings.dashAiShortcutTitle,
                  tint = MaterialTheme.colorScheme.onPrimary,
                )
              }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = strings.dashAiShortcutTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text =
                  "${strings.aiModeFriendLabel} • ${strings.aiModeLawyerLabel} • ${personalState.memories.size} ${strings.offlineItemsUnit}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }
    }

    // 6. Quick Hub (Banks, Reports/Calendar/Gallery, Settings) — Zero Tile Layout links
    item {
      StaggeredReveal(delayMillis = 200) {
        val lastCbiCheck =
          remember(cbiBanksState.snapshot.lastCheckedMillis, strings) {
            val ts = cbiBanksState.snapshot.lastCheckedMillis
            if (ts <= 0L) strings.cbiNeverCheckedLabel
            else SimpleDateFormat("HH:mm", Locale.US).format(Date(ts))
          }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = strings.dashQuickHubTitle,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          DashboardShortcutRow(
            title = strings.dashBanksShortcutTitle,
            subtitle =
              "${strings.cbiActiveBanksCountLabel}: ${cbiBanksState.snapshot.banks.size} • ${strings.cbiLastCheckLabel} $lastCbiCheck",
            icon = Icons.Outlined.AccountBalance,
            onClick = onOpenBanks,
            testTag = "dashboard_banks_shortcut",
          )
          DashboardShortcutRow(
            title = strings.dashReportsShortcutTitle,
            subtitle = "${accountState.totalWorkedDays} ${strings.workedDaysUnit} • ${accountState.sitePhotos.size} ${strings.photosSubTab}",
            icon = Icons.Outlined.Assessment,
            onClick = onOpenReports,
            testTag = "dashboard_reports_shortcut",
          )
          DashboardShortcutRow(
            title = strings.dashSettingsShortcutTitle,
            subtitle =
              "${strings.ipHealthyNodesCountLabel}: ${networkState.diagnostics.healthyCount} • ${strings.rateSourceLabel}: $sourceChipText",
            icon = Icons.Outlined.Settings,
            onClick = onOpenSettings,
            testTag = "dashboard_settings_shortcut",
          )
        }
      }
    }

    // 7. Granular Per-Section Offline Package Card
    item {
      StaggeredReveal(delayMillis = 240) {
        GranularOfflineArchiveCard(
          statuses = personalState.archiveStatuses,
          isArchiving = personalState.isArchivingOffline,
          lastArchiveMillis = personalState.lastArchiveMillis,
          onDownloadAllOffline = onDownloadAllOffline,
        )
      }
    }

    item { Spacer(Modifier.height(12.dp)) }
  }
}

@Composable
private fun MarketQuoteTile(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = value,
        style = NumericLabelStyle,
        fontWeight = FontWeight.ExtraBold,
        color = accent,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun ExecutiveMetricCard(
  title: String,
  primaryMetric: String,
  secondaryMetric: String,
  footer: String,
  icon: ImageVector,
  accent: Color,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
    modifier = modifier.testTag(testTag),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        Text(
          text = title,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = primaryMetric,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.ExtraBold,
        color = accent,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = secondaryMetric,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = footer,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun DashboardShortcutRow(
  title: String,
  subtitle: String,
  icon: ImageVector,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
    modifier = Modifier.fillMaxWidth().testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(20.dp),
      )
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(14.dp),
      )
    }
  }
}
