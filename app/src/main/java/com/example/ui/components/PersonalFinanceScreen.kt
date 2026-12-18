package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TipsAndUpdates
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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AiConsultationMode
import com.example.data.AiMemoryCategory
import com.example.data.AiMemoryNote
import com.example.data.CachedLiveRate
import com.example.data.PaymentInstrument
import com.example.data.PersonalAccount
import com.example.data.PersonalEntryType
import com.example.data.PersonalFinanceEntry
import com.example.data.PersonalPurchaseGoal
import com.example.engine.AiSpecialtyPackId
import com.example.engine.PersonalFinanceAnalytics
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.formatMoney
import com.example.ui.theme.BlueprintCutWarning
import com.example.ui.theme.BlueprintMarkerGold
import com.example.ui.theme.BlueprintSafeGreen
import com.example.ui.theme.NumericLabelStyle
import com.example.util.VoiceAssistantController
import com.example.viewmodel.AiAdvisorStatus
import com.example.viewmodel.NetworkRouteUiState
import com.example.viewmodel.PersonalFinanceUiState

@Composable
fun PersonalFinanceScreen(
  uiState: PersonalFinanceUiState,
  networkState: NetworkRouteUiState,
  liveMarket: CachedLiveRate,
  effectiveLiraRate: Long,
  initialSubTab: Int = 0,
  onSaveAccount: (PersonalAccount) -> Unit = {},
  onDeleteAccount: (String) -> Unit = {},
  onSaveEntry: (PersonalFinanceEntry) -> Unit,
  onToggleEntrySettled: (PersonalFinanceEntry) -> Unit,
  onDeleteEntry: (String) -> Unit,
  onSaveGoal: (PersonalPurchaseGoal) -> Unit,
  onAddSavingsToGoal: (PersonalPurchaseGoal, Long) -> Unit,
  onDeleteGoal: (String) -> Unit,
  onSelectAiMode: (AiConsultationMode) -> Unit,
  onTeachMemory: (AiMemoryCategory, String, String, Boolean) -> Unit,
  onTogglePinMemory: (AiMemoryNote) -> Unit,
  onDeleteMemory: (String) -> Unit,
  onDownloadSpecialtyPack: (AiSpecialtyPackId) -> Unit = {},
  onRemoveSpecialtyPack: (AiSpecialtyPackId) -> Unit = {},
  onDownloadAllSpecialtyPacks: () -> Unit = {},
  onSaveCategoryBudgets: (Map<String, Long>) -> Unit = {},
  onSendAdvisorMessage: (String) -> Unit,
  onRetryAi: () -> Unit = {},
  onClearChat: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  var subTab by remember(initialSubTab) { mutableIntStateOf(initialSubTab.coerceIn(0, 3)) }
  var editingEntry by remember { mutableStateOf<PersonalFinanceEntry?>(null) }
  var editingAccount by remember { mutableStateOf<PersonalAccount?>(null) }
  var editingGoal by remember { mutableStateOf<PersonalPurchaseGoal?>(null) }
  var addSavingsGoal by remember { mutableStateOf<PersonalPurchaseGoal?>(null) }
  var showMemorySheet by remember { mutableStateOf(false) }
  var showSpecialtyPacksDialog by remember { mutableStateOf(false) }
  var showBudgetsDialog by remember { mutableStateOf(false) }
  var showInvoiceDialog by remember { mutableStateOf(false) }

  Column(modifier = modifier.fillMaxSize().testTag("personal_finance_screen")) {
    SingleChoiceSegmentedButtonRow(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
      val tabs =
        listOf(
          strings.personalSubOverview,
          strings.personalSubAccounts,
          strings.personalSubBrain,
          strings.personalSubAiChat,
        )
      tabs.forEachIndexed { idx, label ->
        SegmentedButton(
          selected = subTab == idx,
          onClick = { subTab = idx },
          shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabs.size),
          modifier = Modifier.testTag("personal_subtab_$idx"),
        ) {
          Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

    when (subTab) {
      0 ->
        PersonalLedgerOverview(
          uiState = uiState,
          onAddEntryClick = { editingEntry = PersonalFinanceEntry() },
          onEditEntry = { editingEntry = it },
          onToggleSettled = onToggleEntrySettled,
          onDeleteEntry = onDeleteEntry,
          modifier = Modifier.weight(1f),
        )
      1 ->
        PersonalAccountsAndPartiesTab(
          uiState = uiState,
          onAddAccountClick = { editingAccount = PersonalAccount() },
          onEditAccount = { editingAccount = it },
          onDeleteAccount = onDeleteAccount,
          onTransferClick = {
            editingEntry =
              PersonalFinanceEntry(entryType = PersonalEntryType.TRANSFER.code)
          },
          onAddEntryForParty = { partyName ->
            editingEntry =
              PersonalFinanceEntry(
                entryType = PersonalEntryType.RECEIVABLE.code,
                counterparty = partyName,
              )
          },
          onToggleEntrySettled = onToggleEntrySettled,
          modifier = Modifier.weight(1f),
        )
      2 ->
        PersonalMastermindGoalsTab(
          uiState = uiState,
          liveMarket = liveMarket,
          onAddGoalClick = { editingGoal = PersonalPurchaseGoal() },
          onEditGoal = { editingGoal = it },
          onAddSavingsClick = { addSavingsGoal = it },
          onDeleteGoal = onDeleteGoal,
          onManageBudgets = { showBudgetsDialog = true },
          onOpenInvoiceBuilder = { showInvoiceDialog = true },
          onAskAiForGoalPlan = {
            subTab = 3
            onSendAdvisorMessage(strings.aiQuickAnalyzeGoal)
          },
          modifier = Modifier.weight(1f),
        )
      3 ->
        AiCareerCounselorTab(
          uiState = uiState,
          networkState = networkState,
          liveMarket = liveMarket,
          onSelectMode = onSelectAiMode,
          onOpenMemorySheet = { showMemorySheet = true },
          onOpenSpecialtyPacks = { showSpecialtyPacksDialog = true },
          onSend = onSendAdvisorMessage,
          onRetry = onRetryAi,
          onClearChat = onClearChat,
          modifier = Modifier.weight(1f),
        )
    }
  }

  editingEntry?.let { entry ->
    PersonalEntryEditorDialog(
      initial = entry,
      effectiveLiraRate = effectiveLiraRate,
      accounts = uiState.accounts,
      onDismiss = { editingEntry = null },
      onSave = {
        onSaveEntry(it)
        editingEntry = null
      },
    )
  }

  editingAccount?.let { acc ->
    PersonalAccountEditorDialog(
      initial = acc,
      effectiveLiraRate = effectiveLiraRate,
      onDismiss = { editingAccount = null },
      onSave = {
        onSaveAccount(it)
        editingAccount = null
      },
    )
  }

  editingGoal?.let { goal ->
    PersonalGoalEditorDialog(
      initial = goal,
      effectiveLiraRate = effectiveLiraRate,
      onDismiss = { editingGoal = null },
      onSave = {
        onSaveGoal(it)
        editingGoal = null
      },
    )
  }

  addSavingsGoal?.let { goal ->
    AddGoalSavingsDialog(
      goal = goal,
      onDismiss = { addSavingsGoal = null },
      onConfirmAdd = { delta ->
        onAddSavingsToGoal(goal, delta)
        addSavingsGoal = null
      },
    )
  }

  if (showMemorySheet) {
    AiMemorySheetDialog(
      memories = uiState.memories,
      onTeachMemory = onTeachMemory,
      onTogglePin = onTogglePinMemory,
      onDeleteMemory = onDeleteMemory,
      onDismiss = { showMemorySheet = false },
    )
  }

  if (showSpecialtyPacksDialog) {
    AiSpecialtyPacksManagerDialog(
      packs = uiState.specialtyPacks,
      onDownloadPack = onDownloadSpecialtyPack,
      onRemovePack = onRemoveSpecialtyPack,
      onDownloadAllPacks = onDownloadAllSpecialtyPacks,
      onDismiss = { showSpecialtyPacksDialog = false },
    )
  }

  if (showBudgetsDialog) {
    val initialMap =
      remember(uiState.summary.budgetStatuses) {
        uiState.summary.budgetStatuses.associate { it.category.code to it.budgetCapToman }
      }
    CategoryBudgetsDialog(
      initialBudgets = initialMap,
      onDismiss = { showBudgetsDialog = false },
      onSave = { updated ->
        onSaveCategoryBudgets(updated)
        showBudgetsDialog = false
      },
    )
  }

  if (showInvoiceDialog) {
    CommercialInvoiceDialog(
      liraRate = effectiveLiraRate,
      onDismiss = { showInvoiceDialog = false },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PersonalLedgerOverview(
  uiState: PersonalFinanceUiState,
  onAddEntryClick: () -> Unit,
  onEditEntry: (PersonalFinanceEntry) -> Unit,
  onToggleSettled: (PersonalFinanceEntry) -> Unit,
  onDeleteEntry: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val summary = uiState.summary
  var filterType by remember { mutableStateOf<PersonalEntryType?>(null) }
  var searchQuery by remember { mutableStateOf("") }

  val accountsById = remember(uiState.accounts) { uiState.accounts.associateBy { it.id } }

  val filteredEntries =
    remember(uiState.entries, filterType, searchQuery) {
      val q = searchQuery.trim()
      uiState.entries.filter { e ->
        val typeOk = filterType == null || PersonalEntryType.fromCode(e.entryType) == filterType
        val queryOk =
          q.isEmpty() ||
            e.title.contains(q, ignoreCase = true) ||
            (e.counterparty?.contains(q, ignoreCase = true) == true) ||
            (e.referenceNo?.contains(q, ignoreCase = true) == true) ||
            (e.note?.contains(q, ignoreCase = true) == true)
        typeOk && queryOk
      }
    }

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("personal_ledger_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Outlined.Psychology,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
          )
          Column {
            Text(
              text = strings.personalHeaderTitle,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = strings.personalIndependentNote,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          PersonalKpiCard(
            title = strings.personalCashLabel,
            amountToman = summary.cashAvailableToman,
            accent =
              if (summary.cashAvailableToman >= 0L) BlueprintSafeGreen else BlueprintCutWarning,
            modifier = Modifier.weight(1f),
          )
          PersonalKpiCard(
            title = strings.personalNetWorthLabel,
            amountToman = summary.netWorthToman,
            accent = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
          )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          PersonalKpiCard(
            title = "${strings.personalDebtsLabel} (${summary.openDebtCount})",
            amountToman = summary.openDebtToman,
            accent = BlueprintCutWarning,
            modifier = Modifier.weight(1f),
          )
          PersonalKpiCard(
            title = "${strings.personalReceivablesLabel} (${summary.openReceivableCount})",
            amountToman = summary.openReceivableToman,
            accent = BlueprintMarkerGold,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    item {
      Button(
        onClick = onAddEntryClick,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("personal_add_entry_btn"),
      ) {
        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(strings.personalAddEntryBtn, fontWeight = FontWeight.Bold)
      }
    }

    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text(strings.personalSearchHint) },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("personal_search_input"),
      )
    }

    item {
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(
          selected = filterType == null,
          onClick = { filterType = null },
          label = { Text(strings.filterAll, style = MaterialTheme.typography.labelSmall) },
        )
        PersonalEntryType.entries.forEach { t ->
          if (t != PersonalEntryType.TRANSFER || uiState.entries.any { it.entryType == PersonalEntryType.TRANSFER.code } || uiState.accounts.size >= 2) {
            FilterChip(
              selected = filterType == t,
              onClick = { filterType = if (filterType == t) null else t },
              label = { Text(t.localizedLabel(strings), style = MaterialTheme.typography.labelSmall) },
            )
          }
        }
      }
    }

    if (filteredEntries.isEmpty()) {
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = strings.personalNoEntriesText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(18.dp),
          )
        }
      }
    } else {
      items(filteredEntries, key = { it.id }) { entry ->
        PersonalEntryCard(
          entry = entry,
          accountName = entry.accountId?.let { accountsById[it]?.name },
          toAccountName = entry.toAccountId?.let { accountsById[it]?.name },
          onEdit = { onEditEntry(entry) },
          onToggleSettled = { onToggleSettled(entry) },
          onDelete = { onDeleteEntry(entry.id) },
        )
      }
    }
  }
}

@Composable
private fun PersonalKpiCard(
  title: String,
  amountToman: Long,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.32f)),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = "${formatMoney(amountToman)} ${strings.tomanUnit}",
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
private fun PersonalEntryCard(
  entry: PersonalFinanceEntry,
  accountName: String? = null,
  toAccountName: String? = null,
  onEdit: () -> Unit,
  onToggleSettled: () -> Unit,
  onDelete: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val type = PersonalEntryType.fromCode(entry.entryType)
  val cat = com.example.data.PersonalCategory.fromCode(entry.category)
  val inst = PaymentInstrument.fromCode(entry.paymentInstrument)
  val accent =
    when (type) {
      PersonalEntryType.BALANCE_IN -> BlueprintSafeGreen
      PersonalEntryType.EXPENSE -> MaterialTheme.colorScheme.secondary
      PersonalEntryType.DEBT -> BlueprintCutWarning
      PersonalEntryType.RECEIVABLE -> BlueprintMarkerGold
      PersonalEntryType.TRANSFER -> MaterialTheme.colorScheme.primary
    }

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
    modifier = Modifier.fillMaxWidth().testTag("personal_entry_card_${entry.id}"),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = entry.title.ifBlank { type.localizedLabel(strings) },
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
          val metaParts =
            buildList {
              add(type.localizedLabel(strings))
              if (type == PersonalEntryType.EXPENSE || type == PersonalEntryType.BALANCE_IN) {
                add(cat.localizedLabel(strings))
              }
              if (type == PersonalEntryType.TRANSFER && !accountName.isNullOrBlank() && !toAccountName.isNullOrBlank()) {
                add("$accountName → $toAccountName")
              } else {
                if (!accountName.isNullOrBlank()) add(accountName)
                if (!entry.paymentInstrument.isNullOrBlank()) add(inst.localizedLabel(strings))
              }
              if (!entry.counterparty.isNullOrBlank()) add(entry.counterparty)
              if (!entry.referenceNo.isNullOrBlank()) add("#${entry.referenceNo}")
              if (entry.jalaliDateStr.isNotBlank()) add(entry.jalaliDateStr)
              if (!entry.jalaliDueDateStr.isNullOrBlank()) add("⏰ ${entry.jalaliDueDateStr}")
            }
          Text(
            text = metaParts.joinToString(" • "),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = "${formatMoney(entry.amountToman)} ${strings.tomanUnit}",
            style = NumericLabelStyle,
            fontWeight = FontWeight.ExtraBold,
            color = accent,
          )
          if (type == PersonalEntryType.DEBT || type == PersonalEntryType.RECEIVABLE) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = (if (entry.settled) BlueprintSafeGreen else accent).copy(alpha = 0.14f),
            ) {
              Text(
                text = if (entry.settled) strings.personalSettledBadge else strings.personalOpenBadge,
                style = MaterialTheme.typography.labelSmall,
                color = if (entry.settled) BlueprintSafeGreen else accent,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
              )
            }
          }
        }
      }

      if (!entry.note.isNullOrBlank()) {
        Text(
          text = entry.note,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        if (type == PersonalEntryType.DEBT || type == PersonalEntryType.RECEIVABLE) {
          IconButton(onClick = onToggleSettled) {
            Icon(
              imageVector =
                if (entry.settled) Icons.Outlined.CheckCircle
                else Icons.Outlined.RadioButtonUnchecked,
              contentDescription = strings.personalMarkSettledLabel,
              tint = if (entry.settled) BlueprintSafeGreen else accent,
            )
          }
        }
        IconButton(onClick = onEdit) {
          Icon(Icons.Outlined.Edit, contentDescription = strings.editLabel)
        }
        IconButton(onClick = onDelete) {
          Icon(
            Icons.Outlined.DeleteOutline,
            contentDescription = strings.deleteLabel,
            tint = MaterialTheme.colorScheme.error,
          )
        }
      }
    }
  }
}

@Composable
private fun PersonalMastermindGoalsTab(
  uiState: PersonalFinanceUiState,
  liveMarket: CachedLiveRate,
  onAddGoalClick: () -> Unit,
  onEditGoal: (PersonalPurchaseGoal) -> Unit,
  onAddSavingsClick: (PersonalPurchaseGoal) -> Unit,
  onDeleteGoal: (String) -> Unit,
  onManageBudgets: () -> Unit,
  onOpenInvoiceBuilder: () -> Unit,
  onAskAiForGoalPlan: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val isTr = strings.language == AppLanguage.TURKISH
  val summary = uiState.summary

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("personal_mastermind_tab"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      CommercialBalanceSheetCard(
        uiState = uiState,
        liveMarket = liveMarket,
        onOpenInvoiceBuilder = onOpenInvoiceBuilder,
      )
    }

    // Monthly Category Budgets & Overspend Alerts Card
    item {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.32f)),
        modifier = Modifier.fillMaxWidth().testTag("category_budgets_card"),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = strings.commBudgetsTitle,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.weight(1f),
            )
            OutlinedButton(
              onClick = onManageBudgets,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.height(48.dp).testTag("manage_budgets_btn"),
            ) {
              Text(strings.commBudgetsManageBtn, style = MaterialTheme.typography.labelSmall)
            }
          }

          if (summary.budgetStatuses.isEmpty()) {
            Text(
              text = strings.commBudgetsEmptyHint,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          } else {
            summary.budgetStatuses.forEach { b ->
              val barColor =
                when {
                  b.isOverBudget -> BlueprintCutWarning
                  b.usageFraction >= 0.8f -> BlueprintMarkerGold
                  else -> BlueprintSafeGreen
                }
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = b.category.localizedLabel(strings),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                  )
                  Text(
                    text =
                      "${formatMoney(b.spentThisMonthToman)} / ${formatMoney(b.budgetCapToman)} ${strings.tomanUnit}",
                    style = NumericLabelStyle,
                    color = barColor,
                    fontWeight = FontWeight.Bold,
                  )
                }
                LinearProgressIndicator(
                  progress = { b.usageFraction.coerceIn(0f, 1f) },
                  color = barColor,
                  modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                  Text(
                    text =
                      if (b.isOverBudget) strings.commBudgetOverBadge
                      else "${strings.commBudgetRemainingLabel}: ${formatMoney(b.remainingToman)} ${strings.tomanUnit}",
                    style = MaterialTheme.typography.labelSmall,
                    color = barColor,
                    fontWeight = if (b.isOverBudget) FontWeight.Bold else FontWeight.Normal,
                  )
                  Text(
                    text = "${(b.usageFraction * 100f).toInt()}%",
                    style = NumericLabelStyle,
                    color = barColor,
                  )
                }
              }
            }
          }
        }
      }
    }

    item {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.TipsAndUpdates,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = strings.personalMastermindTitle,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
          }

          Text(
            text =
              "${strings.personalMastermindPotentialLabel} ${formatMoney(summary.reducibleSavingsPotentialToman)} ${strings.tomanUnit}",
            style = NumericLabelStyle,
            color = BlueprintSafeGreen,
            fontWeight = FontWeight.Bold,
          )

          if (summary.categoryBreakdown.isNotEmpty()) {
            summary.categoryBreakdown.take(5).forEach { catItem ->
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = catItem.category.localizedLabel(strings),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                  )
                  Text(
                    text =
                      "${formatMoney(catItem.totalToman)} ${strings.tomanUnit} (${(catItem.shareFraction * 100f).toInt()}%)",
                    style = NumericLabelStyle,
                  )
                }
                LinearProgressIndicator(
                  progress = { catItem.shareFraction.coerceIn(0f, 1f) },
                  modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                )
                if (catItem.suggestedCutPercent > 0 && catItem.potentialSavingsToman > 0L) {
                  Text(
                    text =
                      "• ${strings.personalTrimSuggestionPrefix} -${catItem.suggestedCutPercent}% = +${formatMoney(catItem.potentialSavingsToman)} ${strings.tomanUnit}",
                    style = MaterialTheme.typography.labelSmall,
                    color = BlueprintSafeGreen,
                  )
                }
              }
            }
          }

          OutlinedButton(
            onClick = onAskAiForGoalPlan,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("mastermind_ask_ai_btn"),
          ) {
            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(strings.aiQuickAnalyzeGoal)
          }
        }
      }
    }

    item {
      Button(
        onClick = onAddGoalClick,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("personal_add_goal_btn"),
      ) {
        Icon(Icons.Rounded.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(strings.personalAddGoalBtn, fontWeight = FontWeight.Bold)
      }
    }

    if (summary.goalProjections.isEmpty()) {
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = strings.personalNoGoalsText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(18.dp),
          )
        }
      }
    } else {
      items(summary.goalProjections, key = { it.goal.id }) { proj ->
        val goal = proj.goal
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
          modifier = Modifier.fillMaxWidth().testTag("personal_goal_card_${goal.id}"),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = goal.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
              )
              if (proj.canBuyNowFromCash) {
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = BlueprintSafeGreen.copy(alpha = 0.14f),
                ) {
                  Text(
                    text = strings.personalReadyToBuyBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = BlueprintSafeGreen,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
              }
            }

            LinearProgressIndicator(
              progress = { proj.progressFraction },
              modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(
                text = "${formatMoney(goal.savedToman)} / ${formatMoney(goal.targetToman)} ${strings.tomanUnit}",
                style = NumericLabelStyle,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "${(proj.progressFraction * 100f).toInt()}%",
                style = NumericLabelStyle,
                fontWeight = FontWeight.Bold,
              )
            }

            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                  text =
                    "${strings.personalPaceCurrentLabel}: ${PersonalFinanceAnalytics.formatMonthsHuman(proj.estimatedMonthsAtCurrentPace, isTr)}",
                  style = MaterialTheme.typography.labelSmall,
                )
                Text(
                  text =
                    "${strings.personalPaceOptimizedLabel}: ${PersonalFinanceAnalytics.formatMonthsHuman(proj.estimatedMonthsWithOptimization, isTr)}",
                  style = MaterialTheme.typography.labelSmall,
                  color = BlueprintSafeGreen,
                  fontWeight = FontWeight.Bold,
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              OutlinedButton(
                onClick = { onAddSavingsClick(goal) },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(48.dp).testTag("goal_add_savings_btn_${goal.id}"),
              ) {
                Icon(Icons.Rounded.Savings, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(strings.personalAddSavingsBtn, style = MaterialTheme.typography.labelSmall)
              }
              Row {
                IconButton(onClick = { onEditGoal(goal) }) {
                  Icon(Icons.Outlined.Edit, contentDescription = strings.editLabel)
                }
                IconButton(onClick = { onDeleteGoal(goal.id) }) {
                  Icon(
                    Icons.Outlined.DeleteOutline,
                    contentDescription = strings.deleteLabel,
                    tint = MaterialTheme.colorScheme.error,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiCareerCounselorTab(
  uiState: PersonalFinanceUiState,
  networkState: NetworkRouteUiState,
  liveMarket: CachedLiveRate,
  onSelectMode: (AiConsultationMode) -> Unit,
  onOpenMemorySheet: () -> Unit,
  onOpenSpecialtyPacks: () -> Unit,
  onSend: (String) -> Unit,
  onRetry: () -> Unit,
  onClearChat: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val context = LocalContext.current
  val messages = uiState.messages
  val aiStatus = uiState.aiStatus
  var inputText by remember { mutableStateOf("") }
  val listState = rememberLazyListState()
  val isBusy = aiStatus is AiAdvisorStatus.Loading || aiStatus is AiAdvisorStatus.Streaming

  val voiceController = remember(context) { VoiceAssistantController(context) }
  val voiceState by voiceController.state.collectAsStateWithLifecycle()
  var lastSpokenAiId by remember { mutableStateOf<String?>(null) }

  DisposableEffect(voiceController) {
    onDispose { voiceController.release() }
  }

  val startVoiceListening = {
    voiceController.startListening(strings.language) { transcript ->
      if (transcript.isNotBlank() && !isBusy) {
        onSend(transcript)
      }
    }
  }

  val micPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      if (granted) {
        startVoiceListening()
      }
    }

  val toggleMicAction = {
    if (voiceState.isListening) {
      voiceController.stopListening()
    } else {
      val hasPerm =
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
          PackageManager.PERMISSION_GRANTED
      if (hasPerm) {
        startVoiceListening()
      } else {
        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
      }
    }
  }

  // Hands-free voice loop: auto-speak newest AI message when ready
  LaunchedEffect(messages.lastOrNull()?.id, aiStatus, voiceState.handsFreeLoop) {
    val latest = messages.lastOrNull()
    if (voiceState.handsFreeLoop && latest != null && !latest.isFromUser && aiStatus == AiAdvisorStatus.Idle) {
      if (lastSpokenAiId != latest.id) {
        lastSpokenAiId = latest.id
        voiceController.speakText(
          messageId = latest.id,
          text = latest.text,
          language = strings.language,
        )
      }
    }
  }

  LaunchedEffect(messages.size, aiStatus) {
    val total = messages.size + if (aiStatus != AiAdvisorStatus.Idle) 1 else 0
    if (total > 0) listState.animateScrollToItem(total - 1)
  }

  val downloadedPacksCount = remember(uiState.specialtyPacks) { uiState.specialtyPacks.count { it.isDownloaded } }

  Column(modifier = modifier.fillMaxSize().testTag("ai_counselor_tab")) {
    Surface(
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = strings.aiCounselorTitle,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            val routeSummary =
              if (!uiState.isOnline) strings.statusOfflineSaved
              else if (networkState.diagnostics.globalAiReachable) "${strings.ipGlobalAiRouteLabel}: ${strings.ipRouteReachable}"
              else "${strings.ipGlobalAiRouteLabel}: ${networkState.diagnostics.activeGlobalRouteLabel.ifBlank { strings.ipRouteBlocked }}"
            Text(
              text = "$routeSummary • ${strings.liveTryLabel}: ${formatMoney(liveMarket.liraRateToman)}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          if (messages.isNotEmpty()) {
            IconButton(onClick = onClearChat, modifier = Modifier.testTag("ai_clear_chat_btn")) {
              Icon(Icons.Rounded.Refresh, contentDescription = strings.aiClearChatLabel)
            }
          }
        }

        // Action pills: Teach Memory + Offline Specialty Packs + Hands-Free Voice Loop
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          OutlinedButton(
            onClick = onOpenMemorySheet,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.height(48.dp).testTag("ai_teach_memory_btn"),
          ) {
            Icon(Icons.Outlined.BookmarkAdded, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(
              text = "${strings.aiTeachMemoryBtn} (${uiState.memories.size})",
              style = MaterialTheme.typography.labelSmall,
              maxLines = 1,
            )
          }
          OutlinedButton(
            onClick = onOpenSpecialtyPacks,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.height(48.dp).testTag("ai_specialty_packs_btn"),
          ) {
            Icon(Icons.Outlined.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(
              text = "${strings.aiSpecialtyPacksBtn} ($downloadedPacksCount/${uiState.specialtyPacks.size})",
              style = MaterialTheme.typography.labelSmall,
              maxLines = 1,
            )
          }
          FilterChip(
            selected = voiceState.handsFreeLoop,
            onClick = {
              val next = !voiceState.handsFreeLoop
              voiceController.setHandsFreeLoop(next)
              if (!next) voiceController.stopSpeaking()
            },
            leadingIcon = {
              Icon(Icons.Rounded.GraphicEq, contentDescription = null, modifier = Modifier.size(16.dp))
            },
            label = { Text(strings.aiVoiceHandsFreeLabel, style = MaterialTheme.typography.labelSmall) },
            modifier = Modifier.testTag("ai_handsfree_chip"),
          )
        }

        // Persona Switcher
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          AiConsultationMode.entries.forEach { mode ->
            FilterChip(
              selected = uiState.selectedAiMode == mode,
              onClick = { onSelectMode(mode) },
              label = { Text(mode.localizedTitle(strings), style = MaterialTheme.typography.labelSmall) },
              modifier = Modifier.testTag("ai_mode_chip_${mode.code}"),
            )
          }
        }
      }
    }

    if (voiceState.isListening) {
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          LivePulseDot(color = MaterialTheme.colorScheme.primary)
          Text(
            text =
              voiceState.partialTranscript.ifBlank { strings.aiVoiceListeningLabel },
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
      }
    }

    if (messages.isEmpty() && aiStatus == AiAdvisorStatus.Idle) {
      val starterPrompts =
        when (uiState.selectedAiMode) {
          AiConsultationMode.IRANIAN_LAWYER ->
            listOf(
              strings.aiQuickLawyerContract,
              strings.aiQuickLawyerCheck,
              strings.aiQuickDebtPlan,
            )
          AiConsultationMode.FRIEND_COACH ->
            listOf(
              strings.aiQuickFriendAnalyze,
              strings.aiQuickAnalyzeGoal,
              strings.aiQuickLawyerContract,
            )
          AiConsultationMode.FINANCE_MASTERMIND ->
            listOf(
              strings.aiQuickAnalyzeGoal,
              strings.aiQuickDebtPlan,
              strings.aiQuickFriendAnalyze,
            )
          AiConsultationMode.CAREER_GROWTH ->
            listOf(
              strings.aiQuickCareerAdvice,
              strings.aiQuickLawyerContract,
              strings.aiQuickAnalyzeGoal,
            )
        }
      FlowRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        starterPrompts.forEach { prompt ->
          FilterChip(
            selected = false,
            onClick = { onSend(prompt) },
            enabled = !isBusy,
            label = { Text(prompt, style = MaterialTheme.typography.labelSmall) },
          )
        }
      }
    }

    LazyColumn(
      state = listState,
      modifier = Modifier.weight(1f).fillMaxWidth(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      items(messages, key = { it.id }) { msg ->
        val isSpeakingThis = voiceState.isSpeaking && voiceState.speakingMessageId == msg.id
        ChatBubble(
          text = msg.text,
          isFromUser = msg.isFromUser,
          status = msg.status,
          isSpeaking = isSpeakingThis,
          onToggleSpeak =
            if (!msg.isFromUser) {
              {
                if (isSpeakingThis) voiceController.stopSpeaking()
                else voiceController.speakText(msg.id, msg.text, strings.language)
              }
            } else null,
        )
      }
      when (aiStatus) {
        AiAdvisorStatus.Loading -> {
          item {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.padding(4.dp),
            ) {
              CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
              Text(
                text = strings.aiThinkingLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        is AiAdvisorStatus.Streaming -> {
          item { ChatBubble(text = aiStatus.partialText, isFromUser = false, status = "SYNCED") }
        }
        is AiAdvisorStatus.Error -> {
          item {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.errorContainer,
              modifier = Modifier.fillMaxWidth().testTag("ai_error_banner"),
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = aiStatus.message,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = strings.aiErrorOnlineHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f),
                    modifier = Modifier.weight(1f),
                  )
                  Spacer(Modifier.width(8.dp))
                  OutlinedButton(
                    onClick = onRetry,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(48.dp).testTag("ai_retry_btn"),
                  ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.aiRetryBtn, style = MaterialTheme.typography.labelSmall)
                  }
                }
              }
            }
          }
        }
        AiAdvisorStatus.Idle -> Unit
      }
    }

    Surface(
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Surface(
          onClick = toggleMicAction,
          enabled = !isBusy,
          shape = CircleShape,
          color =
            if (voiceState.isListening) BlueprintCutWarning
            else MaterialTheme.colorScheme.secondaryContainer,
          modifier = Modifier.size(48.dp).testTag("ai_voice_mic_btn"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = if (voiceState.isListening) Icons.Rounded.MicOff else Icons.Rounded.Mic,
              contentDescription = strings.aiVoiceMicHint,
              tint =
                if (voiceState.isListening) Color.White
                else MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.size(20.dp),
            )
          }
        }
        OutlinedTextField(
          value = inputText,
          onValueChange = { inputText = it },
          placeholder = {
            Text(strings.aiInputPlaceholder, style = MaterialTheme.typography.bodySmall)
          },
          maxLines = 3,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.weight(1f).testTag("ai_chat_input"),
        )
        Surface(
          onClick = {
            val clean = inputText.trim()
            if (clean.isNotEmpty() && !isBusy) {
              inputText = ""
              onSend(clean)
            }
          },
          enabled = inputText.isNotBlank() && !isBusy,
          shape = CircleShape,
          color =
            if (inputText.isNotBlank() && !isBusy) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.size(48.dp).testTag("ai_send_btn"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Send,
              contentDescription = strings.aiSendBtnLabel,
              tint =
                if (inputText.isNotBlank() && !isBusy) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ChatBubble(
  text: String,
  isFromUser: Boolean,
  status: String = "SYNCED",
  isSpeaking: Boolean = false,
  onToggleSpeak: (() -> Unit)? = null,
) {
  val strings = LocalAppStrings.current
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = if (isFromUser) Arrangement.End else Arrangement.Start,
  ) {
    Surface(
      shape =
        RoundedCornerShape(
          topStart = 18.dp,
          topEnd = 18.dp,
          bottomStart = if (isFromUser) 18.dp else 4.dp,
          bottomEnd = if (isFromUser) 4.dp else 18.dp,
        ),
      color =
        if (isFromUser) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surface,
      border =
        if (isFromUser) null
        else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
      modifier = Modifier.widthIn(max = 330.dp),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Text(
          text = text,
          style = MaterialTheme.typography.bodyMedium,
          color =
            if (isFromUser) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurface,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (status == "PENDING_OFFLINE" || status == "OFFLINE_DRAFT") {
            Text(
              text =
                if (status == "PENDING_OFFLINE") strings.aiPendingQueueBadge
                else strings.aiOfflineDraftBadge,
              style = MaterialTheme.typography.labelSmall,
              color = BlueprintMarkerGold,
              fontWeight = FontWeight.Medium,
              modifier = Modifier.weight(1f),
            )
          } else {
            Spacer(Modifier.weight(1f))
          }
          if (onToggleSpeak != null) {
            IconButton(onClick = onToggleSpeak) {
              Icon(
                imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = if (isSpeaking) strings.aiVoiceStopBtn else strings.aiVoiceSpeakBtn,
                tint = if (isSpeaking) BlueprintCutWarning else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }
    }
  }
}
