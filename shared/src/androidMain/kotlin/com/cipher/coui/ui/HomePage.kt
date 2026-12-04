package com.cipher.coui.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollBy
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.zIndex
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.cipher.coui.data.VaultData
import com.cipher.coui.data.VaultEntry
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.Checkbox
import io.github.suqi8.coui.kmp.basic.Chip
import io.github.suqi8.coui.kmp.basic.EmptyState
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.RadioButton
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextField
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.TextFieldMode
import io.github.suqi8.coui.kmp.basic.TopAppBarSearchBar
import io.github.suqi8.coui.kmp.basic.rememberTopAppBarSearchState
import io.github.suqi8.coui.kmp.basic.topAppBarSearchContent
import io.github.suqi8.coui.kmp.basic.topAppBarSearchResults
import io.github.suqi8.coui.kmp.effect.rememberSpringChainState
import io.github.suqi8.coui.kmp.effect.springChain
import io.github.suqi8.coui.kmp.effect.springChainItem
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Copy
import io.github.suqi8.coui.kmp.icon.extended.Hide
import io.github.suqi8.coui.kmp.icon.extended.Lock
import io.github.suqi8.coui.kmp.icon.extended.Ok
import io.github.suqi8.coui.kmp.icon.extended.Show
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.basic.DropdownEntry
import io.github.suqi8.coui.kmp.basic.DropdownItem
import io.github.suqi8.coui.kmp.menu.OverlayDropdownMenu
import io.github.suqi8.coui.kmp.squircle.SquircleShape
import io.github.suqi8.coui.kmp.theme.COUIRoundCorner
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.utils.rememberCOUIFlingBehavior
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.launch

private const val CATEGORY_ALL = "__all__"
private const val CATEGORY_UNCATEGORIZED = "__uncategorized__"

@Composable
fun HomePage(
    language: String,
    vault: VaultData,
    onVaultChange: (VaultData) -> Unit,
    onOpenCategories: () -> Unit,
    editBarState: HomeEditBarState,
) {
    var searching by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf(CATEGORY_ALL) }
    val searchState = rememberTopAppBarSearchState(active = searching)
    val listState = rememberLazyListState()
    val liveEntries = remember(vault.entries) { vault.entries.filter { it.deletedAt == null }.toList() }
    val categories = remember(vault.categories) { vault.categories.distinct() }

    LaunchedEffect(categories) {
        if (selectedCategory != CATEGORY_ALL &&
            selectedCategory != CATEGORY_UNCATEGORIZED &&
            selectedCategory !in categories
        ) {
            selectedCategory = CATEGORY_ALL
        }
    }

    val categoryFilteredEntries = remember(liveEntries, selectedCategory) {
        when (selectedCategory) {
            CATEGORY_ALL -> liveEntries
            CATEGORY_UNCATEGORIZED -> liveEntries.filter { it.category.isBlank() }.toList()
            else -> liveEntries.filter { it.category == selectedCategory }.toList()
        }
    }
    val filteredEntries = remember(categoryFilteredEntries, query) {
        val q = query.trim()
        if (q.isEmpty()) categoryFilteredEntries else categoryFilteredEntries.filter {
            it.title.contains(q, true) ||
                it.username.contains(q, true) ||
                it.website.contains(q, true) ||
                it.note.contains(q, true) ||
                it.category.contains(q, true)
        }
    }
    val selectedIds = remember { mutableStateListOf<String>() }
    var reorderMode by rememberSaveable { mutableStateOf(false) }
    var editMode by rememberSaveable { mutableStateOf(false) }
    var showEditor by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<VaultEntry?>(null) }
    var detailEntry by remember { mutableStateOf<VaultEntry?>(null) }
    var lastDetailEntry by remember { mutableStateOf<VaultEntry?>(null) }
    if (detailEntry != null) lastDetailEntry = detailEntry
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showBatchCategoryDialog by remember { mutableStateOf(false) }

    val allSelected = categoryFilteredEntries.isNotEmpty() &&
        categoryFilteredEntries.all { it.id in selectedIds }

    fun toggleSelectAll() {
        if (allSelected) {
            selectedIds.clear()
        } else {
            selectedIds.clear()
            selectedIds.addAll(categoryFilteredEntries.map { it.id })
        }
    }

    val pageScope = rememberCoroutineScope()

    SideEffect {
        editBarState.active = editMode
        editBarState.reorderMode = reorderMode
        editBarState.hasSelection = selectedIds.isNotEmpty()
        editBarState.onRequestAdd = {
            editingEntry = null
            showEditor = true
        }
        editBarState.onEnterReorder = {
            reorderMode = true
            selectedIds.clear()
            searching = false
            query = ""
            selectedCategory = CATEGORY_ALL
        }
        editBarState.onRequestBatchCategory = {
            if (selectedIds.isNotEmpty()) showBatchCategoryDialog = true
        }
        editBarState.onRequestDelete = {
            if (selectedIds.isNotEmpty()) showDeleteConfirm = true
        }
        editBarState.onExitEdit = {
            editMode = false
            reorderMode = false
            selectedIds.clear()
        }
        editBarState.onScrollToTop = { pageScope.launch { listState.animateScrollToItem(0) } }
        editBarState.onFinishReorder = {
            reorderMode = false
            editMode = false
            selectedIds.clear()
        }
    }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = editMode,
        onBackCompleted = {
            reorderMode = false
            editMode = false
            selectedIds.clear()
        },
    )

    fun saveEntry(entry: VaultEntry) {
        val updatedEntries = if (vault.entries.any { it.id == entry.id }) {
            vault.entries.map { if (it.id == entry.id) entry.copy(updatedAt = System.currentTimeMillis()) else it }
        } else {
            vault.entries + entry
        }
        val updatedCategories = if (entry.category.isNotBlank() && entry.category !in vault.categories) {
            vault.categories + entry.category
        } else {
            vault.categories
        }
        onVaultChange(VaultData(entries = updatedEntries, categories = updatedCategories))
        showEditor = false
        editingEntry = null
    }

    fun commitOrder(orderedLive: List<VaultEntry>) {
        val deleted = vault.entries.filter { it.deletedAt != null }.toList()
        onVaultChange(vault.copy(entries = orderedLive + deleted))
    }

    val copyManager = LocalClipboardManager.current
    val scrollBehavior = COUIScrollBehavior()

    CouiPageScaffold(
        title = when {
            reorderMode -> s("reorder", language)
            editMode -> "${s("selected", language)} ${selectedIds.size}"
            else -> s("app", language)
        },
        subtitle = if (reorderMode) s("drag_hint", language) else "",
        topBarSearchState = searchState,
        scrollBehavior = scrollBehavior,
        topBarContainer = { topBar ->
            Box(
                modifier = Modifier.pointerInput(listState) {
                    detectTapGestures(
                        onDoubleTap = {
                            pageScope.launch { listState.animateScrollToItem(0) }
                        },
                    )
                },
            ) {
                topBar()
                if (editMode && !reorderMode && categoryFilteredEntries.isNotEmpty()) {
                    val collapsed = scrollBehavior.state.collapsedFraction.coerceIn(0f, 1f)
                    IconButton(
                        onClick = ::toggleSelectAll,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .statusBarsPadding()
                            .padding(top = lerp(50.dp, 2.dp, collapsed), end = 12.dp),
                    ) {
                        Icon(
                            imageVector = if (allSelected) NavIcons.SelectAllFilled else NavIcons.SelectAllOutlined,
                            contentDescription = if (allSelected) s("unselect_all", language) else s("select_all", language),
                            tint = if (allSelected) COUITheme.colorScheme.primary else COUITheme.colorScheme.labelPrimary,
                        )
                    }
                }
            }
        },
        topBarBottomContent = {
            if (!editMode) {
                TopAppBarSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    expanded = searching,
                    onExpandedChange = { active -> searching = active; if (!active) query = "" },
                    cancelText = s("cancel", language),
                    label = s("search", language),
                )
            }
        },
    ) { scope ->
        val isSearchResults = searching && query.isNotBlank()
        val entriesToShow = if (isSearchResults) filteredEntries else categoryFilteredEntries
        val listModifier = when {
            isSearchResults -> Modifier.topAppBarSearchResults(searchState)
            searching -> Modifier
            else -> Modifier.topAppBarSearchContent(searchState)
        }
        HomeList(
            scope = scope,
            modifier = listModifier,
            entries = entriesToShow,
            allLiveEntries = liveEntries,
            categories = categories,
            selectedCategory = selectedCategory,
            onSelectCategory = { selectedCategory = it },
            onOpenCategories = onOpenCategories,
            language = language,
            editMode = editMode,
            selectedIds = selectedIds,
            reorderMode = reorderMode,
            isSearchResults = isSearchResults,
            listState = listState,
            onClick = { entry ->
                if (editMode) {
                    if (entry.id in selectedIds) selectedIds.remove(entry.id) else selectedIds.add(entry.id)
                } else {
                    detailEntry = entry
                }
            },
            onLongClick = { entry ->
                if (!editMode) editMode = true
                if (entry.id !in selectedIds) selectedIds.add(entry.id)
            },
            onCommitOrder = ::commitOrder,
        )
    }

    CouiBlurredDialog(
        show = showDeleteConfirm,
        title = s("delete", language),
        summary = s("confirm_delete", language),
        onDismissRequest = { showDeleteConfirm = false },
    ) {
        DialogButtonBar(
            negative = DialogButtonBarAction(text = s("cancel", language)) { showDeleteConfirm = false },
            positive = null,
            neutral = DialogButtonBarAction(text = s("delete", language)) {
                val now = System.currentTimeMillis()
                val updated = vault.entries.map { if (it.id in selectedIds) it.copy(deletedAt = now) else it }
                onVaultChange(vault.copy(entries = updated))
                selectedIds.clear()
                showDeleteConfirm = false
                editMode = false
                reorderMode = false
            },
        )
    }


    BatchCategoryDialog(
        show = showBatchCategoryDialog,
        language = language,
        categories = categories,
        onDismiss = { showBatchCategoryDialog = false },
        onConfirm = { targetCategory ->
            val now = System.currentTimeMillis()
            val updated = vault.entries.map {
                if (it.id in selectedIds) it.copy(category = targetCategory, updatedAt = now) else it
            }
            onVaultChange(vault.copy(entries = updated))
            selectedIds.clear()
            showBatchCategoryDialog = false
            editMode = false
            reorderMode = false
        },
    )

    EntryEditorDialog(
        show = showEditor,
        language = language,
        entry = editingEntry,
        categories = categories,
        defaultCategory = if (selectedCategory != CATEGORY_ALL && selectedCategory != CATEGORY_UNCATEGORIZED) selectedCategory else "",
        onDismiss = { showEditor = false; editingEntry = null },
        onSave = ::saveEntry,
    )

    lastDetailEntry?.let { entry ->
        EntryDetailDialog(
            show = detailEntry != null,
            language = language,
            entry = entry,
            onDismiss = { detailEntry = null },
            onCopy = { text -> copyManager.setText(AnnotatedString(text)) },
            onEdit = { editingEntry = entry; detailEntry = null; showEditor = true },
        )
    }
}

@Composable
private fun HomeList(
    scope: CouiPageContentScope,
    modifier: Modifier = Modifier,
    entries: List<VaultEntry>,
    allLiveEntries: List<VaultEntry>,
    categories: List<String>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    onOpenCategories: () -> Unit,
    language: String,
    editMode: Boolean,
    selectedIds: List<String>,
    reorderMode: Boolean,
    isSearchResults: Boolean,
    listState: LazyListState,
    onClick: (VaultEntry) -> Unit,
    onLongClick: (VaultEntry) -> Unit,
    onCommitOrder: (List<VaultEntry>) -> Unit,
) {
    val workingEntries = remember { mutableStateListOf<VaultEntry>() }
    var draggingId by remember { mutableStateOf<String?>(null) }
    val dragOffsetAnim = remember { Animatable(0f) }
    var dragOffsetPx by remember { mutableFloatStateOf(0f) }
    val coroutineScope = rememberCoroutineScope()
    val latestOnCommitOrder by rememberUpdatedState(onCommitOrder)
    val springChain = rememberSpringChainState(listState)

    LaunchedEffect(entries, draggingId) {
        if (draggingId == null) {
            workingEntries.clear()
            workingEntries.addAll(entries)
        }
    }

    val uncategorizedCount = remember(allLiveEntries) { allLiveEntries.count { it.category.isBlank() } }
    val showCategoryBar = !editMode && !reorderMode && !isSearchResults && categories.isNotEmpty() && allLiveEntries.isNotEmpty()

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .scrollEndHaptic()
            .nestedScroll(scope.scrollBehavior.nestedScrollConnection)
            .springChain(springChain)
            .fillMaxHeight()
            .then(modifier),
        contentPadding = scope.contentPadding,
        verticalArrangement = Arrangement.spacedBy(0.dp),
        flingBehavior = rememberCOUIFlingBehavior(),
        userScrollEnabled = draggingId == null,
    ) {
        item(key = "home_category_bar") {
            AnimatedVisibility(
                visible = showCategoryBar,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                ) {
                    item(key = CATEGORY_ALL) {
                        Chip(
                            selected = selectedCategory == CATEGORY_ALL,
                            onClick = { onSelectCategory(CATEGORY_ALL) },
                            label = s("category_all", language),
                            modifier = Modifier.onLongPressNavigate(onOpenCategories),
                        )
                    }
                    items(categories, key = { "cat_$it" }) { cat ->
                        Chip(
                            selected = selectedCategory == cat,
                            onClick = { onSelectCategory(cat) },
                            label = cat,
                            modifier = Modifier.onLongPressNavigate(onOpenCategories),
                        )
                    }
                    if (uncategorizedCount > 0 || selectedCategory == CATEGORY_UNCATEGORIZED) {
                        item(key = CATEGORY_UNCATEGORIZED) {
                            Chip(
                                selected = selectedCategory == CATEGORY_UNCATEGORIZED,
                                onClick = { onSelectCategory(CATEGORY_UNCATEGORIZED) },
                                label = s("category_uncategorized", language),
                                modifier = Modifier.onLongPressNavigate(onOpenCategories),
                            )
                        }
                    }
                }
            }
        }

        if (workingEntries.isEmpty()) {
            item(key = "home_empty_state") {
                Box(
                    Modifier.fillParentMaxHeight(0.7f).fillMaxWidth().padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val emptyTitle = when {
                        isSearchResults -> s("no_results", language)
                        allLiveEntries.isNotEmpty() -> s("empty_category", language)
                        else -> s("empty", language)
                    }
                    val emptySubtitle = if (!isSearchResults && allLiveEntries.isEmpty()) s("empty_hint", language) else null
                    EmptyState(
                        title = emptyTitle,
                        subtitle = emptySubtitle,
                        illustration = {
                            Icon(
                                imageVector = COUIIcons.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = COUITheme.colorScheme.labelTertiary,
                            )
                        },
                    )
                }
            }
        } else {
            val rowOffset = if (showCategoryBar) 1 else 0
            itemsIndexed(workingEntries, key = { _, entry -> entry.id }) { index, entry ->
                val isDragging = draggingId == entry.id
                val scale by animateFloatAsState(
                    targetValue = if (isDragging) 1.02f else 1f,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "drag-scale",
                )
                var handleCoords: LayoutCoordinates? = remember(entry.id) { null }
                val handleDragModifier = if (reorderMode) {
                    Modifier
                        .onGloballyPositioned { handleCoords = it }
                        .pointerInput(entry.id, reorderMode) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            down.consume()
                            draggingId = entry.id
                            dragOffsetPx = 0f
                            coroutineScope.launch { dragOffsetAnim.snapTo(0f) }
                            var lastWindowY = handleCoords?.localToWindow(down.position)?.y ?: down.position.y

                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    change.consume()
                                    break
                                }
                                val currentWindowY = handleCoords?.localToWindow(change.position)?.y ?: change.position.y
                                val deltaY = currentWindowY - lastWindowY
                                lastWindowY = currentWindowY
                                change.consume()
                                if (deltaY != 0f) {
                                    dragOffsetPx += deltaY
                                    coroutineScope.launch { dragOffsetAnim.snapTo(dragOffsetPx) }

                                    val currentIdx = workingEntries.indexOfFirst { it.id == entry.id }
                                    if (currentIdx >= 0) {
                                        val currentItemInfo = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == entry.id }
                                        val itemSize = currentItemInfo?.size?.toFloat() ?: 88.dp.toPx()

                                        if (dragOffsetPx > itemSize * 0.5f && currentIdx < workingEntries.lastIndex) {
                                            val nextIdx = currentIdx + 1
                                            val neighborSize = listState.layoutInfo.visibleItemsInfo
                                                .firstOrNull { it.key == workingEntries[nextIdx].id }
                                                ?.size?.toFloat() ?: itemSize
                                            val moved = workingEntries.removeAt(currentIdx)
                                            workingEntries.add(nextIdx, moved)
                                            dragOffsetPx -= neighborSize
                                            coroutineScope.launch { dragOffsetAnim.snapTo(dragOffsetPx) }
                                        } else if (dragOffsetPx < -itemSize * 0.5f && currentIdx > 0) {
                                            val prevIdx = currentIdx - 1
                                            val neighborSize = listState.layoutInfo.visibleItemsInfo
                                                .firstOrNull { it.key == workingEntries[prevIdx].id }
                                                ?.size?.toFloat() ?: itemSize
                                            val moved = workingEntries.removeAt(currentIdx)
                                            workingEntries.add(prevIdx, moved)
                                            dragOffsetPx += neighborSize
                                            coroutineScope.launch { dragOffsetAnim.snapTo(dragOffsetPx) }
                                        }

                                        if (currentItemInfo != null) {
                                            val viewportStart = listState.layoutInfo.viewportStartOffset
                                            val viewportEnd = listState.layoutInfo.viewportEndOffset
                                            val itemTop = currentItemInfo.offset + dragOffsetPx
                                            val itemBottom = itemTop + currentItemInfo.size
                                            val edgeMargin = 72.dp.toPx()
                                            val scrollDelta = when {
                                                itemBottom > viewportEnd - edgeMargin -> 14f
                                                itemTop < viewportStart + edgeMargin -> -14f
                                                else -> 0f
                                            }
                                            if (scrollDelta != 0f) {
                                                coroutineScope.launch { listState.scrollBy(scrollDelta) }
                                            }
                                        }
                                    }
                                }
                            }

                            val finalList = workingEntries.toList()
                            coroutineScope.launch {
                                dragOffsetAnim.animateTo(
                                    0f,
                                    animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
                                )
                                dragOffsetPx = 0f
                                draggingId = null
                                latestOnCommitOrder(finalList)
                            }
                        }
                    }
                } else {
                    Modifier
                }

                val isSelected = entry.id in selectedIds
                Card(
                    modifier = Modifier
                        .then(if (!isDragging) Modifier.animateItem() else Modifier)
                        .then(if (!isDragging) Modifier.springChainItem(springChain, index + rowOffset) else Modifier)
                        .zIndex(if (isDragging) 10f else 0f)
                        .graphicsLayer {
                            translationY = if (isDragging) dragOffsetAnim.value else 0f
                            scaleX = scale
                            scaleY = scale
                        }
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp),
                    insideMargin = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                    onClick = if (reorderMode) null else ({ onClick(entry) }),
                    onLongPress = if (reorderMode) null else ({ onLongClick(entry) }),
                    holdDownState = isSelected || isDragging,
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    entry.title,
                                    style = COUITheme.textStyles.headlineXS,
                                    color = COUITheme.colorScheme.labelPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                if (entry.category.isNotBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .clip(SquircleShape(8.dp, COUIRoundCorner.Large.Weight))
                                            .background(COUITheme.colorScheme.labelPrimary.copy(alpha = 0.06f))
                                            .padding(horizontal = 8.dp, vertical = 2.dp),
                                    ) {
                                        Text(
                                            text = entry.category,
                                            style = COUITheme.textStyles.bodyXS,
                                            color = COUITheme.colorScheme.labelSecondary,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                            if (entry.username.isNotBlank()) {
                                Text(
                                    entry.username,
                                    style = COUITheme.textStyles.bodyM,
                                    color = COUITheme.colorScheme.labelSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (entry.website.isNotBlank()) {
                                Text(
                                    entry.website,
                                    style = COUITheme.textStyles.bodyS,
                                    color = COUITheme.colorScheme.labelTertiary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                "••••••••",
                                style = COUITheme.textStyles.bodyS,
                                color = COUITheme.colorScheme.labelTertiary,
                            )
                        }
                        AnimatedVisibility(
                            visible = reorderMode,
                            enter = fadeIn() + expandHorizontally(),
                            exit = fadeOut() + shrinkHorizontally(),
                        ) {
                            ReorderGripHandle(
                                isDragging = isDragging,
                                modifier = handleDragModifier,
                            )
                        }
                        AnimatedVisibility(
                            visible = editMode && !reorderMode,
                            enter = fadeIn() + expandHorizontally(),
                            exit = fadeOut() + shrinkHorizontally(),
                        ) {
                            Checkbox(
                                state = ToggleableState(isSelected),
                                onClick = null,
                            )
                        }
                    }
                }
            }
        }
        item(key = "home_list_tail") { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun ReorderGripHandle(
    isDragging: Boolean,
    modifier: Modifier = Modifier,
) {
    val bgColor = if (isDragging) {
        COUITheme.colorScheme.primary.copy(alpha = 0.14f)
    } else {
        COUITheme.colorScheme.labelPrimary.copy(alpha = 0.06f)
    }
    val barColor = if (isDragging) {
        COUITheme.colorScheme.primary
    } else {
        COUITheme.colorScheme.labelSecondary
    }
    Box(
        modifier = modifier
            .size(42.dp)
            .clip(SquircleShape(11.dp, COUIRoundCorner.Large.Weight))
            .background(bgColor),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(16.dp)) {
            val barWidth = size.width
            val barHeight = 2.dp.toPx()
            val radius = barHeight / 2f
            val ys = listOf(size.height * 0.22f, size.height * 0.50f, size.height * 0.78f)
            ys.forEach { cy ->
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(0f, cy - barHeight / 2f),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(radius, radius),
                )
            }
        }
    }
}

@Composable
private fun EntryEditorDialog(
    show: Boolean,
    language: String,
    entry: VaultEntry?,
    categories: List<String>,
    defaultCategory: String,
    onDismiss: () -> Unit,
    onSave: (VaultEntry) -> Unit,
) {
    var title by remember { mutableStateOf(TextFieldValue()) }
    var username by remember { mutableStateOf(TextFieldValue()) }
    var password by remember { mutableStateOf(TextFieldValue()) }
    var website by remember { mutableStateOf(TextFieldValue()) }
    var note by remember { mutableStateOf(TextFieldValue()) }
    var category by remember { mutableStateOf("") }

    LaunchedEffect(show, entry?.id) {
        if (show) {
            title = TextFieldValue(entry?.title.orEmpty())
            username = TextFieldValue(entry?.username.orEmpty())
            password = TextFieldValue(entry?.password.orEmpty())
            website = TextFieldValue(entry?.website.orEmpty())
            note = TextFieldValue(entry?.note.orEmpty())
            category = entry?.category ?: defaultCategory
        }
    }

    CouiBlurredDialog(
        show = show,
        title = if (entry == null) s("add", language) else s("edit", language),
        onDismissRequest = onDismiss,
        customContent = {
            val categoryDropdownEntry = remember(categories, category, language) {
                DropdownEntry(
                    items = listOf(
                        DropdownItem(
                            text = s("category_uncategorized", language),
                            selected = category.isBlank(),
                            onClick = { category = "" },
                        ),
                    ) + categories.map { cat ->
                        DropdownItem(
                            text = cat,
                            selected = category == cat,
                            onClick = { category = cat },
                        )
                    },
                )
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextField(title, { title = it }, modifier = Modifier.fillMaxWidth(), label = s("title", language), singleLine = true, showClearButton = true, backgroundMode = TextFieldMode.Line)
                TextField(username, { username = it }, modifier = Modifier.fillMaxWidth(), label = s("username", language), singleLine = true, showClearButton = true, backgroundMode = TextFieldMode.Line)
                TextField(password, { password = it }, modifier = Modifier.fillMaxWidth(), label = s("password", language), singleLine = true, showPasswordToggle = true, initialPasswordVisible = true, backgroundMode = TextFieldMode.Line)
                TextField(website, { website = it }, modifier = Modifier.fillMaxWidth(), label = s("website", language), singleLine = true, showClearButton = true, backgroundMode = TextFieldMode.Line)
                OverlayDropdownMenu(
                    entry = categoryDropdownEntry,
                    title = s("category", language),
                    summary = if (category.isBlank()) s("category_uncategorized", language) else category,
                    insideMargin = PaddingValues(horizontal = 0.dp, vertical = 10.dp),
                )
                HorizontalDivider()
                TextField(note, { note = it }, modifier = Modifier.fillMaxWidth(), label = s("note", language), minLines = 2, showClearButton = true, backgroundMode = TextFieldMode.Line)
            }
        },
    ) {
        DialogButtonBar(
            negative = DialogButtonBarAction(text = s("cancel", language)) { onDismiss() },
            positive = DialogButtonBarAction(text = s("save", language), recommended = true) {
                if (title.text.isNotBlank() && password.text.isNotEmpty()) {
                    onSave(
                        (entry ?: VaultEntry(id = java.util.UUID.randomUUID().toString(), title = title.text, password = password.text)).copy(
                            title = title.text.trim(),
                            username = username.text,
                            password = password.text,
                            website = website.text.trim(),
                            category = category.trim(),
                            note = note.text,
                        ),
                    )
                }
            },
        )
    }
}

@Composable
private fun EntryDetailDialog(
    show: Boolean,
    language: String,
    entry: VaultEntry,
    onDismiss: () -> Unit,
    onCopy: (String) -> Unit,
    onEdit: () -> Unit,
) {
    var showPassword by remember { mutableStateOf(false) }
    LaunchedEffect(show, entry.id) {
        if (show) showPassword = false
    }
    CouiBlurredDialog(
        show = show,
        title = s("detail", language),
        onDismissRequest = onDismiss,
        customContent = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
            ) {
                Column(Modifier.fillMaxWidth()) {
                        DetailValueRow(s("title", language), entry.title)
                        if (entry.category.isNotBlank()) {
                            HorizontalDivider()
                            DetailValueRow(s("category", language), entry.category)
                        }
                        if (entry.username.isNotBlank()) {
                            HorizontalDivider()
                            DetailValueRow(s("username", language), entry.username, onCopy)
                        }
                        HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    s("password", language),
                                    color = COUITheme.colorScheme.labelTertiary,
                                    style = COUITheme.textStyles.bodyS,
                                )
                                Text(
                                    if (showPassword) entry.password else "••••••••••••",
                                    color = COUITheme.colorScheme.labelPrimary,
                                    style = COUITheme.textStyles.headlineXS,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            DetailActionButton(
                                onClick = { showPassword = !showPassword },
                                icon = if (showPassword) COUIIcons.Hide else COUIIcons.Show,
                                contentDescription = null,
                                tint = COUITheme.colorScheme.labelPrimary,
                            )
                            DetailCopyButton(
                                onCopy = { onCopy(entry.password) },
                                contentDescription = s("copy", language),
                            )
                        }
                        if (entry.website.isNotBlank()) {
                            HorizontalDivider()
                            DetailValueRow(s("website", language), entry.website, onCopy)
                        }
                        if (entry.note.isNotBlank()) {
                            HorizontalDivider()
                            DetailValueRow(s("note", language), entry.note)
                        }
                }
                Spacer(Modifier.height(10.dp))
            }
        },
    ) {
        DialogButtonBar(
            negative = DialogButtonBarAction(text = s("cancel", language)) { onDismiss() },
            positive = DialogButtonBarAction(text = s("edit", language), recommended = true) { onEdit() },
        )
    }
}

@Composable
private fun DetailValueRow(label: String, value: String, onCopy: ((String) -> Unit)? = null) {
    if (value.isBlank()) return
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                label,
                color = COUITheme.colorScheme.labelTertiary,
                style = COUITheme.textStyles.bodyS,
            )
            Text(
                value,
                color = COUITheme.colorScheme.labelPrimary,
                style = COUITheme.textStyles.headlineXS,
            )
        }
        if (onCopy != null) {
            DetailCopyButton(
                onCopy = { onCopy(value) },
                contentDescription = "Copy",
            )
        }
    }
}

@Composable
private fun DetailCopyButton(
    onCopy: () -> Unit,
    contentDescription: String?,
) {
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied) {
            delay(1200)
            copied = false
        }
    }
    DetailActionButton(
        onClick = {
            onCopy()
            copied = true
        },
        icon = if (copied) COUIIcons.Ok else COUIIcons.Copy,
        contentDescription = contentDescription,
        tint = if (copied) COUITheme.colorScheme.success else COUITheme.colorScheme.labelPrimary,
    )
}

@Composable
private fun DetailActionButton(
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String?,
    tint: Color,
) {
    Button(
        onClick = onClick,
        minWidth = 38.dp,
        minHeight = 38.dp,
        cornerRadius = 12.dp,
        insideMargin = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(),
        pressScaleEnabled = true,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(18.dp),
            tint = tint,
        )
    }
}

@Composable
private fun BatchCategoryDialog(
    show: Boolean,
    language: String,
    categories: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var selected by remember { mutableStateOf("") }
    LaunchedEffect(show) {
        if (show) selected = ""
    }
    val options = remember(categories, language) {
        listOf("" to s("category_uncategorized", language)) + categories.map { it to it }
    }
    CouiBlurredDialog(
        show = show,
        title = s("batch_category_title", language),
        summary = s("batch_category_hint", language),
        onDismissRequest = onDismiss,
        customContent = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
            ) {
                options.forEachIndexed { idx, (key, label) ->
                    if (idx > 0) HorizontalDivider()
                    BasicComponent(
                        title = label,
                        onClick = { selected = key },
                        endActions = {
                            RadioButton(
                                selected = selected == key,
                                onClick = { selected = key },
                            )
                        },
                    )
                }
            }
        },
    ) {
        DialogButtonBar(
            negative = DialogButtonBarAction(text = s("cancel", language)) { onDismiss() },
            positive = DialogButtonBarAction(text = s("save", language), recommended = true) {
                onConfirm(selected)
            },
        )
    }
}

private fun Modifier.onLongPressNavigate(onLongPress: () -> Unit): Modifier = pointerInput(onLongPress) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        val timeout = viewConfiguration.longPressTimeoutMillis
        var timedOut = false
        withTimeoutOrNull(timeout) {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed || (change.position - down.position).getDistance() > viewConfiguration.touchSlop) {
                    break
                }
            }
            false
        } ?: run { timedOut = true }
        if (timedOut) {
            onLongPress()
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                change.consume()
                if (!change.pressed) break
            }
        }
    }
}
