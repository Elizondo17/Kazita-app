package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.TRASH_CONFIRM_KEYWORD
import com.example.data.model.TrashEntryItem
import com.example.data.model.TrashItemType
import com.example.data.model.TrashRestoreOutcome
import com.example.ui.theme.LocalKazitaBrand
import com.example.ui.viewmodel.KazitaViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TrashScreen(
    viewModel: KazitaViewModel,
    onBack: () -> Unit = {}
) {
    val brand = LocalKazitaBrand.current
    val store by viewModel.activeStore.collectAsStateWithLifecycle()
    val trashItems by viewModel.activeStoreTrashItems.collectAsStateWithLifecycle()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedTypeName by rememberSaveable { mutableStateOf("ALL") }
    var pendingHardDeleteItem by remember { mutableStateOf<TrashEntryItem?>(null) }
    var showEmptyTrashDialog by remember { mutableStateOf(false) }
    var emptyConfirmText by remember { mutableStateOf("") }
    var blockedRestore by remember { mutableStateOf<TrashRestoreOutcome.Blocked?>(null) }

    val selectedType = remember(selectedTypeName) {
        if (selectedTypeName == "ALL") null
        else TrashItemType.entries.firstOrNull { it.name == selectedTypeName }
    }

    val countsByType = remember(trashItems) {
        trashItems.groupingBy { it.type }.eachCount()
    }

    val filteredItems = remember(trashItems, searchQuery, selectedType) {
        val q = searchQuery.trim().lowercase()
        trashItems.filter { item ->
            val matchesType = selectedType == null || item.type == selectedType
            val matchesQuery = q.isBlank() ||
                item.searchText.contains(q) ||
                item.type.label.lowercase().contains(q) ||
                item.title.lowercase().contains(q) ||
                item.subtitle.lowercase().contains(q)
            matchesType && matchesQuery
        }
    }

    val dateFormatter = remember {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("es-AR"))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .widthIn(max = 720.dp)
    ) {
        // Retention banner + Empty Trash button
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = brand.surfaceVariant,
            border = BorderStroke(1.dp, brand.border),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteSweep,
                    contentDescription = null,
                    tint = brand.accent,
                    modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.trash_items_count, trashItems.size),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = brand.textPrimary
                    )
                    Text(
                        text = stringResource(R.string.trash_retention_banner),
                        style = MaterialTheme.typography.bodySmall,
                        color = brand.textSecondary
                    )
                }
                if (trashItems.isNotEmpty()) {
                    OutlinedButton(
                        onClick = {
                            emptyConfirmText = ""
                            showEmptyTrashDialog = true
                        },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("trash_empty_all_button")
                    ) {
                        Text(
                            text = stringResource(R.string.trash_action_empty_all),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Search input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(stringResource(R.string.trash_search_placeholder)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.trash_cancel_cta)
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("trash_search_input")
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Type filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedType == null,
                onClick = { selectedTypeName = "ALL" },
                label = {
                    Text("${stringResource(R.string.trash_filter_all)} (${trashItems.size})")
                },
                modifier = Modifier.testTag("trash_filter_all")
            )
            TrashItemType.entries.forEach { type ->
                val count = countsByType[type] ?: 0
                if (count > 0 || selectedType == type) {
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { selectedTypeName = type.name },
                        label = { Text("${type.pluralLabel} ($count)") },
                        modifier = Modifier.testTag("trash_filter_${type.name.lowercase()}")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (trashItems.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteSweep,
                    contentDescription = null,
                    tint = brand.textSecondary.copy(alpha = 0.5f),
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.trash_empty_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = brand.textPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.trash_empty_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = brand.textSecondary
                )
            }
        } else if (filteredItems.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.trash_no_results),
                    style = MaterialTheme.typography.bodyMedium,
                    color = brand.textSecondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = filteredItems,
                    key = { "${it.type.name}:${it.id}" }
                ) { entry ->
                    val protectedGiftCode = if (entry.type == TrashItemType.SALE) {
                        store?.id?.let { sid -> viewModel.findProtectedGiftCardForSale(sid, entry.id)?.code }
                    } else null
                    TrashItemCard(
                        entry = entry,
                        formattedDate = if (entry.deletedAtMs > 0L) {
                            dateFormatter.format(Date(entry.deletedAtMs))
                        } else "-",
                        protectedGiftCardCode = protectedGiftCode,
                        onRestore = {
                            val outcome = viewModel.restoreTrashItem(entry.type, entry.id)
                            if (outcome is TrashRestoreOutcome.Blocked) {
                                blockedRestore = outcome
                            }
                        },
                        onDeleteForever = { pendingHardDeleteItem = entry }
                    )
                }
            }
        }
    }

    // Confirm single permanent delete
    pendingHardDeleteItem?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingHardDeleteItem = null },
            title = { Text(stringResource(R.string.trash_delete_forever_title)) },
            text = { Text(stringResource(R.string.trash_delete_forever_body, item.title)) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.permanentlyDeleteTrashItem(item.type, item.id)
                        pendingHardDeleteItem = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.testTag("trash_confirm_hard_delete_btn")
                ) {
                    Text(stringResource(R.string.trash_confirm_delete_cta))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingHardDeleteItem = null }) {
                    Text(stringResource(R.string.trash_cancel_cta))
                }
            }
        )
    }

    // Confirm empty trash requiring keyword ELIMINAR
    if (showEmptyTrashDialog) {
        val matchesKeyword = emptyConfirmText.trim() == TRASH_CONFIRM_KEYWORD
        AlertDialog(
            onDismissRequest = { showEmptyTrashDialog = false },
            title = { Text(stringResource(R.string.trash_empty_confirm_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.trash_empty_confirm_body, trashItems.size))
                    OutlinedTextField(
                        value = emptyConfirmText,
                        onValueChange = { emptyConfirmText = it },
                        label = { Text(stringResource(R.string.trash_confirm_keyword_label)) },
                        singleLine = true,
                        isError = emptyConfirmText.isNotEmpty() && !matchesKeyword,
                        supportingText = {
                            if (emptyConfirmText.isNotEmpty() && !matchesKeyword) {
                                Text(stringResource(R.string.trash_confirm_keyword_error))
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("trash_empty_confirm_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (viewModel.emptyTrash(emptyConfirmText)) {
                            showEmptyTrashDialog = false
                            emptyConfirmText = ""
                        }
                    },
                    enabled = matchesKeyword,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.testTag("trash_empty_confirm_btn")
                ) {
                    Text(stringResource(R.string.trash_confirm_delete_cta))
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmptyTrashDialog = false }) {
                    Text(stringResource(R.string.trash_cancel_cta))
                }
            }
        )
    }

    // Restore conflict dialog with alternatives
    blockedRestore?.let { blocked ->
        AlertDialog(
            onDismissRequest = { blockedRestore = null },
            title = { Text(stringResource(R.string.trash_restore_blocked_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = blocked.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = blocked.reason,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (blocked.canRestoreWithoutStock && blocked.canRestoreWithoutClient) {
                        Button(
                            onClick = {
                                viewModel.restoreTrashItem(
                                    type = blocked.type,
                                    id = blocked.id,
                                    skipStockEffects = true,
                                    skipClientEffects = true
                                )
                                blockedRestore = null
                            },
                            modifier = Modifier.testTag("trash_restore_skip_both_btn")
                        ) {
                            Text(stringResource(R.string.trash_restore_without_both))
                        }
                    } else if (blocked.canRestoreWithoutStock) {
                        Button(
                            onClick = {
                                viewModel.restoreTrashItem(
                                    type = blocked.type,
                                    id = blocked.id,
                                    skipStockEffects = true,
                                    skipClientEffects = false
                                )
                                blockedRestore = null
                            },
                            modifier = Modifier.testTag("trash_restore_skip_stock_btn")
                        ) {
                            Text(stringResource(R.string.trash_restore_without_stock))
                        }
                    } else if (blocked.canRestoreWithoutClient) {
                        Button(
                            onClick = {
                                viewModel.restoreTrashItem(
                                    type = blocked.type,
                                    id = blocked.id,
                                    skipStockEffects = false,
                                    skipClientEffects = true
                                )
                                blockedRestore = null
                            },
                            modifier = Modifier.testTag("trash_restore_skip_client_btn")
                        ) {
                            Text(stringResource(R.string.trash_restore_without_client))
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { blockedRestore = null }) {
                    Text(stringResource(R.string.trash_cancel_cta))
                }
            }
        )
    }
}

@Composable
private fun TrashItemCard(
    entry: TrashEntryItem,
    formattedDate: String,
    protectedGiftCardCode: String? = null,
    onRestore: () -> Unit,
    onDeleteForever: () -> Unit
) {
    val brand = LocalKazitaBrand.current
    val daysLabel = when {
        entry.daysRemaining <= 0 -> stringResource(R.string.trash_days_expired)
        entry.daysRemaining == 1 -> stringResource(R.string.trash_days_remaining_one)
        else -> stringResource(R.string.trash_days_remaining_many, entry.daysRemaining)
    }
    val actorLabel = entry.deletedBy.ifBlank { "-" }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = brand.surface),
        border = BorderStroke(1.dp, brand.border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("trash_item_card_${entry.type.name.lowercase()}_${entry.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = brand.surfaceVariant,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = trashIconForType(entry.type),
                        contentDescription = entry.type.label,
                        tint = brand.accent,
                        modifier = Modifier
                            .padding(9.dp)
                            .size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = brand.surfaceVariant
                        ) {
                            Text(
                                text = entry.type.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = brand.accent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = daysLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (entry.daysRemaining <= 3) {
                                MaterialTheme.colorScheme.error
                            } else {
                                brand.textSecondary
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = entry.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = brand.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (entry.subtitle.isNotBlank()) {
                        Text(
                            text = entry.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = brand.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (entry.effectsSummary.isNotBlank()) {
                        Text(
                            text = entry.effectsSummary,
                            style = MaterialTheme.typography.labelSmall,
                            color = brand.textPrimary
                        )
                    }
                    if (!protectedGiftCardCode.isNullOrBlank()) {
                        Text(
                            text = stringResource(R.string.gift_card_trash_origin_guard, protectedGiftCardCode),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.testTag("trash_gift_card_guard_${entry.id}")
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.trash_deleted_meta, formattedDate, actorLabel),
                        style = MaterialTheme.typography.labelSmall,
                        color = brand.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onDeleteForever,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.testTag("trash_delete_btn_${entry.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteForever,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.trash_action_delete_forever))
                }
                Button(
                    onClick = onRestore,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = brand.accent,
                        contentColor = brand.onAccent
                    ),
                    modifier = Modifier.testTag("trash_restore_btn_${entry.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.RestoreFromTrash,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.trash_action_restore))
                }
            }
        }
    }
}

private fun trashIconForType(type: TrashItemType): ImageVector = when (type) {
    TrashItemType.PRODUCT -> Icons.Default.Inventory2
    TrashItemType.CLIENT -> Icons.Default.People
    TrashItemType.PRE_ORDER -> Icons.Default.ShoppingBag
    TrashItemType.SALE -> Icons.AutoMirrored.Filled.ReceiptLong
    TrashItemType.PROMOTION -> Icons.Default.LocalOffer
    TrashItemType.DISCOUNT_CODE -> Icons.Default.ConfirmationNumber
    TrashItemType.EXPENSE -> Icons.Default.Wallet
}
