package com.cipher.coui.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cipher.coui.data.VaultData
import com.cipher.coui.data.VaultEntry
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.EmptyState
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.effect.rememberSpringChainState
import io.github.suqi8.coui.kmp.effect.springChain
import io.github.suqi8.coui.kmp.effect.springChainItem
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Delete
import io.github.suqi8.coui.kmp.icon.extended.Undo
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.utils.rememberCOUIFlingBehavior
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic

@Composable
fun TrashPage(
    language: String,
    vault: VaultData,
    onBack: () -> Unit,
    onVaultChange: (VaultData) -> Unit,
) {
    val entries = remember(vault.entries) { vault.entries.filter { it.deletedAt != null } }
    var showClearConfirm by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<VaultEntry?>(null) }
    var lastPendingDelete by remember { mutableStateOf<VaultEntry?>(null) }
    if (pendingDelete != null) lastPendingDelete = pendingDelete

    val listState = rememberLazyListState()
    val springChain = rememberSpringChainState(listState)

    CouiPageScaffold(
        title = s("trash", language),
        onBack = onBack,
        actions = {
            if (entries.isNotEmpty()) {
                IconButton(onClick = { showClearConfirm = true }) {
                    Icon(
                        COUIIcons.Delete,
                        contentDescription = s("clear_trash", language),
                        tint = COUITheme.colorScheme.error,
                    )
                }
            }
        },
    ) { scope ->
        if (entries.isEmpty()) {
            Box(
                Modifier.fillMaxSize().padding(scope.contentPadding).padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                EmptyState(
                    title = s("trash_empty", language),
                    illustration = {
                        Icon(
                            imageVector = COUIIcons.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = COUITheme.colorScheme.labelTertiary,
                        )
                    },
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .scrollEndHaptic()
                    .nestedScroll(scope.scrollBehavior.nestedScrollConnection)
                    .springChain(springChain)
                    .fillMaxHeight(),
                contentPadding = scope.contentPadding,
                flingBehavior = rememberCOUIFlingBehavior(),
            ) {
                itemsIndexed(entries, key = { _, entry -> entry.id }) { index, entry ->
                    TrashEntryCard(
                        language = language,
                        entry = entry,
                        modifier = Modifier.springChainItem(springChain, index),
                        onRestore = {
                            onVaultChange(vault.copy(entries = vault.entries.map { if (it.id == entry.id) it.copy(deletedAt = null) else it }))
                        },
                        onDelete = { pendingDelete = entry },
                    )
                }
                item(key = "trash_list_tail") { Spacer(Modifier.height(24.dp)) }
            }
        }
    }

    CouiBlurredDialog(
        show = showClearConfirm,
        title = s("clear_trash", language),
        summary = s("clear_trash_confirm", language),
        onDismissRequest = { showClearConfirm = false },
    ) {
        DialogButtonBar(
            negative = DialogButtonBarAction(text = s("cancel", language)) { showClearConfirm = false },
            positive = null,
            neutral = DialogButtonBarAction(text = s("permanent_delete", language)) {
                onVaultChange(vault.copy(entries = vault.entries.filter { it.deletedAt == null }))
                showClearConfirm = false
            },
        )
    }

    lastPendingDelete?.let { entry ->
        CouiBlurredDialog(
            show = pendingDelete != null,
            title = s("permanent_delete", language),
            summary = when (language) {
                "en" -> "Permanently delete \"${entry.title}\"? This cannot be undone."
                "zh-TW" -> "確定永久刪除「${entry.title}」？此操作無法復原。"
                else -> "确定永久删除“${entry.title}”？此操作无法撤销。"
            },
            onDismissRequest = { pendingDelete = null },
        ) {
            DialogButtonBar(
                negative = DialogButtonBarAction(text = s("cancel", language)) { pendingDelete = null },
                positive = null,
                neutral = DialogButtonBarAction(text = s("permanent_delete", language)) {
                    onVaultChange(vault.copy(entries = vault.entries.filterNot { it.id == entry.id }))
                    pendingDelete = null
                },
            )
        }
    }
}

@Composable
private fun TrashEntryCard(
    language: String,
    entry: VaultEntry,
    modifier: Modifier = Modifier,
    onRestore: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        modifier = modifier.padding(horizontal = 16.dp).padding(bottom = 12.dp),
        insideMargin = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(entry.title, style = COUITheme.textStyles.headlineXS, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (entry.username.isNotBlank()) {
                    Text(entry.username, color = COUITheme.colorScheme.labelSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            IconButton(onClick = onRestore) { Icon(COUIIcons.Undo, s("restore", language)) }
            IconButton(onClick = onDelete) {
                Icon(
                    COUIIcons.Delete,
                    contentDescription = s("permanent_delete", language),
                    tint = COUITheme.colorScheme.error,
                )
            }
        }
    }
}
