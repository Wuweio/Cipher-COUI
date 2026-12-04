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
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cipher.coui.data.VaultData
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.EmptyState
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextField
import io.github.suqi8.coui.kmp.basic.TextFieldMode
import io.github.suqi8.coui.kmp.effect.rememberSpringChainState
import io.github.suqi8.coui.kmp.effect.springChain
import io.github.suqi8.coui.kmp.effect.springChainItem
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.AddFolder
import io.github.suqi8.coui.kmp.icon.extended.Delete
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.utils.rememberCOUIFlingBehavior
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic

@Composable
fun CategoriesPage(
    language: String,
    vault: VaultData,
    onBack: () -> Unit,
    onAddCategory: (String) -> Unit,
    onDeleteCategory: (String) -> Unit,
) {
    var name by remember { mutableStateOf(TextFieldValue()) }
    var pendingDelete by remember { mutableStateOf<String?>(null) }
    var lastPendingDelete by remember { mutableStateOf<String?>(null) }
    if (pendingDelete != null) lastPendingDelete = pendingDelete

    val listState = rememberLazyListState()
    val springChain = rememberSpringChainState(listState)
    val categories = vault.categories
    val liveEntries = remember(vault.entries) { vault.entries.filter { it.deletedAt == null } }

    CouiPageScaffold(
        title = s("category_manage", language),
        onBack = onBack,
    ) { scope ->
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
            item(key = "cat_add_card") {
                Card(
                    modifier = Modifier
                        .springChainItem(springChain, 0)
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 16.dp),
                    insideMargin = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextField(
                            value = name,
                            onValueChange = { name = it },
                            modifier = Modifier.weight(1f),
                            label = s("category_name", language),
                            singleLine = true,
                            backgroundMode = TextFieldMode.Rectangle,
                        )
                        Button(
                            onClick = {
                                val trimmed = name.text.trim()
                                if (trimmed.isNotEmpty()) {
                                    onAddCategory(trimmed)
                                    name = TextFieldValue()
                                }
                            },
                            minHeight = 46.dp,
                            colors = ButtonDefaults.buttonColorsPrimary(),
                            pressScaleEnabled = true,
                        ) { Text(s("category_add", language)) }
                    }
                }
            }

            if (categories.isEmpty()) {
                item(key = "cat_empty") {
                    Box(
                        Modifier.fillParentMaxHeight(0.6f).fillMaxWidth().padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        EmptyState(
                            title = s("category_empty", language),
                            subtitle = s("category_delete_hint", language),
                            illustration = {
                                Icon(
                                    imageVector = COUIIcons.AddFolder,
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp),
                                    tint = COUITheme.colorScheme.labelTertiary,
                                )
                            },
                        )
                    }
                }
            } else {
                itemsIndexed(categories, key = { _, cat -> cat }) { index, cat ->
                    val count = liveEntries.count { it.category == cat }
                    Card(
                        modifier = Modifier
                            .springChainItem(springChain, index + 1)
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 12.dp),
                        insideMargin = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    cat,
                                    style = COUITheme.textStyles.headlineXS,
                                    color = COUITheme.colorScheme.labelPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    when (language) {
                                        "en" -> "$count items"
                                        "zh-TW" -> "$count 筆密碼"
                                        else -> "$count 条密码"
                                    },
                                    style = COUITheme.textStyles.bodyS,
                                    color = COUITheme.colorScheme.labelSecondary,
                                )
                            }
                            IconButton(onClick = { pendingDelete = cat }) {
                                Icon(
                                    COUIIcons.Delete,
                                    contentDescription = s("delete", language),
                                    tint = COUITheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }
            }
            item(key = "cat_list_tail") { Spacer(Modifier.height(24.dp)) }
        }
    }

    lastPendingDelete?.let { cat ->
        CouiBlurredDialog(
            show = pendingDelete != null,
            title = cat,
            summary = s("category_delete_confirm", language),
            onDismissRequest = { pendingDelete = null },
        ) {
            DialogButtonBar(
                negative = DialogButtonBarAction(text = s("cancel", language)) { pendingDelete = null },
                positive = null,
                neutral = DialogButtonBarAction(text = s("delete", language)) {
                    onDeleteCategory(cat)
                    pendingDelete = null
                },
            )
        }
    }
}
