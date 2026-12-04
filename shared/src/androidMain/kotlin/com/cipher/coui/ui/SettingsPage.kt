package com.cipher.coui.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.cipher.coui.data.VaultStore
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardListGroup
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextField
import io.github.suqi8.coui.kmp.basic.TextFieldMode
import io.github.suqi8.coui.kmp.effect.rememberSpringChainState
import io.github.suqi8.coui.kmp.effect.springChain
import io.github.suqi8.coui.kmp.effect.springChainItem
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.basic.DropdownEntry
import io.github.suqi8.coui.kmp.basic.DropdownItem
import io.github.suqi8.coui.kmp.menu.OverlayDropdownMenu
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import io.github.suqi8.coui.kmp.preference.OverlayDropdownPreference
import io.github.suqi8.coui.kmp.preference.PreferenceCategory
import io.github.suqi8.coui.kmp.preference.SwitchPreference
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.utils.rememberCOUIFlingBehavior
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsPage(
    language: String,
    colorModeName: String,
    biometricEnabled: Boolean,
    privacyEnabled: Boolean,
    hasMaster: Boolean,
    lockTimeout: String,
    trashCount: Int,
    categories: List<String>,
    onThemeChange: (String) -> Unit,
    onBiometricChange: (Boolean) -> Unit,
    onPrivacyChange: (Boolean) -> Unit,
    onLockTimeoutChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit,
    onMasterSaved: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenTrash: () -> Unit,
    onExportEncrypted: () -> Unit,
    onImportEncrypted: () -> Unit,
    onImport: () -> Unit,
    onExport: () -> Unit,
) {
    var showMasterDialog by remember { mutableStateOf(false) }
    var showExportConfirm by remember { mutableStateOf(false) }
    var showGithubConfirm by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current
    val listState = rememberLazyListState()
    val springChain = rememberSpringChainState(listState)

    CouiPageScaffold(title = s("settings", language)) { scope ->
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
            item(key = "appearance_title") {
                PreferenceCategory(
                    title = s("appearance", language),
                    modifier = Modifier.springChainItem(springChain, 0),
                )
            }
            item(key = "appearance_card") {
                Card(
                    Modifier
                        .springChainItem(springChain, 1)
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 16.dp),
                ) {
                    CardListGroup {
                        val modes = listOf(s("system", language), s("light", language), s("dark", language))
                        val index = when (colorModeName) { "Light" -> 1; "Dark" -> 2; else -> 0 }
                        item(key = "theme") {
                            OverlayDropdownPreference(
                                title = s("theme", language),
                                items = modes,
                                selectedIndex = index,
                                onSelectedIndexChange = { onThemeChange(listOf("System", "Light", "Dark")[it]) },
                            )
                        }
                        item(key = "language") {
                            val languages = listOf("简体中文", "繁體中文", "English")
                            val languageIndex = when (language) { "zh-TW" -> 1; "en" -> 2; else -> 0 }
                            OverlayDropdownPreference(
                                title = s("language", language),
                                items = languages,
                                selectedIndex = languageIndex,
                                onSelectedIndexChange = { onLanguageChange(listOf("zh-CN", "zh-TW", "en")[it]) },
                            )
                        }
                    }
                }
            }

            item(key = "security_title") {
                PreferenceCategory(
                    title = s("security", language),
                    modifier = Modifier.springChainItem(springChain, 2),
                )
            }
            item(key = "security_card") {
                Card(
                    Modifier
                        .springChainItem(springChain, 3)
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 16.dp),
                ) {
                    CardListGroup {
                        item(key = "master") {
                            ArrowPreference(
                                title = s("master", language),
                                summary = if (hasMaster) s("enabled", language) else s("master_hint", language),
                                onClick = { showMasterDialog = true },
                            )
                        }
                        item(key = "lock_timeout") {
                            val timeoutKeys = listOf("cold_start", "immediate", "1m", "5m", "screen_off")
                            val timeoutItems = listOf(
                                s("lock_cold_start", language),
                                s("lock_immediate", language),
                                s("lock_1m", language),
                                s("lock_5m", language),
                                s("lock_screen_off", language),
                            )
                            val timeoutIndex = timeoutKeys.indexOf(lockTimeout).coerceAtLeast(0)
                            OverlayDropdownPreference(
                                title = s("lock_timeout", language),
                                items = timeoutItems,
                                selectedIndex = timeoutIndex,
                                enabled = hasMaster,
                                onSelectedIndexChange = { onLockTimeoutChange(timeoutKeys[it]) },
                            )
                        }
                        item(key = "biometric") {
                            SwitchPreference(
                                checked = biometricEnabled,
                                onCheckedChange = onBiometricChange,
                                title = s("biometric", language),
                                enabled = hasMaster,
                                summary = if (!hasMaster) s("master_hint", language) else null,
                            )
                        }
                        item(key = "privacy") {
                            SwitchPreference(
                                checked = privacyEnabled,
                                onCheckedChange = onPrivacyChange,
                                title = s("privacy", language),
                                summary = s("privacy_hint", language),
                            )
                        }
                    }
                }
            }

            item(key = "data_title") {
                PreferenceCategory(
                    title = when (language) {
                        "en" -> "Data"
                        "zh-TW" -> "資料管理"
                        else -> "数据管理"
                    },
                    modifier = Modifier.springChainItem(springChain, 4),
                )
            }
            item(key = "data_card") {
                Card(
                    Modifier
                        .springChainItem(springChain, 5)
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 16.dp),
                ) {
                    CardListGroup {
                        item(key = "categories") {
                            ArrowPreference(
                                title = s("category_manage", language),
                                summary = if (categories.isEmpty()) {
                                    s("category_empty", language)
                                } else if (language == "en") {
                                    "${categories.size} categories"
                                } else if (language == "zh-TW") {
                                    "${categories.size} 個分類"
                                } else {
                                    "${categories.size} 个分类"
                                },
                                onClick = onOpenCategories,
                            )
                        }
                        item(key = "trash") {
                            ArrowPreference(
                                title = s("trash", language),
                                summary = if (language == "en") "$trashCount items" else if (language == "zh-TW") "$trashCount 項" else "$trashCount 项",
                                onClick = onOpenTrash,
                            )
                        }
                        item(key = "export_menu") {
                            val exportEntry = remember(language) {
                                DropdownEntry(
                                    items = listOf(
                                        DropdownItem(
                                            text = s("export_encrypted", language),
                                            summary = ".cipher",
                                            onClick = onExportEncrypted,
                                        ),
                                        DropdownItem(
                                            text = s("export", language),
                                            summary = ".csv",
                                            onClick = { showExportConfirm = true },
                                        ),
                                    ),
                                )
                            }
                            OverlayDropdownMenu(
                                entry = exportEntry,
                                title = s("export_data", language),
                            )
                        }
                        item(key = "import_menu") {
                            val importEntry = remember(language) {
                                DropdownEntry(
                                    items = listOf(
                                        DropdownItem(
                                            text = s("import_encrypted", language),
                                            summary = ".cipher",
                                            onClick = onImportEncrypted,
                                        ),
                                        DropdownItem(
                                            text = s("import", language),
                                            summary = ".csv",
                                            onClick = onImport,
                                        ),
                                    ),
                                )
                            }
                            OverlayDropdownMenu(
                                entry = importEntry,
                                title = s("import_data", language),
                            )
                        }
                    }
                }
            }

            item(key = "about_title") {
                PreferenceCategory(
                    title = s("about", language),
                    modifier = Modifier.springChainItem(springChain, 6),
                )
            }
            item(key = "about_card") {
                Card(
                    Modifier
                        .springChainItem(springChain, 7)
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 16.dp),
                ) {
                    CardListGroup {
                        item(key = "about_author") {
                            ArrowPreference(
                                title = s("about_author", language),
                                endActions = {
                                    Text(
                                        if (language == "en") "Wuwei" else "無未",
                                        color = COUITheme.colorScheme.labelSecondary,
                                        style = COUITheme.textStyles.bodyM,
                                    )
                                },
                                onClick = { showGithubConfirm = true },
                            )
                        }
                        item(key = "about_version") {
                            BasicComponent(
                                title = s("about_version", language),
                                endActions = {
                                    Text(
                                        "1.1.9",
                                        color = COUITheme.colorScheme.labelSecondary,
                                        style = COUITheme.textStyles.bodyM,
                                    )
                                },
                            )
                        }
                        item(key = "about_ui") {
                            BasicComponent(
                                title = s("about_ui", language),
                                endActions = {
                                    Text(
                                        "COUI 2.1.0",
                                        color = COUITheme.colorScheme.labelSecondary,
                                        style = COUITheme.textStyles.bodyM,
                                    )
                                },
                            )
                        }
                    }
                }
            }

            item(key = "bottom_note") {
                Text(
                    when (language) {
                        "en" -> "Passwords are stored only on this device and encrypted with Android Keystore. Back up your vault before uninstalling."
                        "zh-TW" -> "密碼僅儲存在本機，並由 Android Keystore 加密，解除安裝 APP 時請注意備份。"
                        else -> "密码仅保存在本机，并由Android Keystore加密，卸载APP时请注意备份。"
                    },
                    modifier = Modifier
                        .springChainItem(springChain, 8)
                        .padding(horizontal = 22.dp, vertical = 8.dp),
                    color = COUITheme.colorScheme.labelTertiary,
                    style = COUITheme.textStyles.bodyS,
                )
            }
            item(key = "settings_list_tail") { Spacer(Modifier.height(24.dp)) }
        }
    }

    MasterPasswordDialog(
        show = showMasterDialog,
        language = language,
        hasMaster = hasMaster,
        onDismiss = { showMasterDialog = false },
        onSaved = { onMasterSaved(); showMasterDialog = false },
    )

    CouiBlurredDialog(
        show = showExportConfirm,
        title = s("export", language),
        summary = s("export_warning_detail", language),
        onDismissRequest = { showExportConfirm = false },
    ) {
        DialogButtonBar(
            negative = DialogButtonBarAction(text = s("cancel", language)) { showExportConfirm = false },
            positive = DialogButtonBarAction(text = s("export_confirm", language), recommended = true) {
                showExportConfirm = false
                onExport()
            },
        )
    }

    CouiBlurredDialog(
        show = showGithubConfirm,
        title = s("github_open_title", language),
        summary = s("github_open_hint", language),
        onDismissRequest = { showGithubConfirm = false },
    ) {
        DialogButtonBar(
            negative = DialogButtonBarAction(text = s("cancel", language)) { showGithubConfirm = false },
            positive = DialogButtonBarAction(text = s("github_open_confirm", language), recommended = true) {
                showGithubConfirm = false
                runCatching { uriHandler.openUri("https://github.com/Wuweio/Cipher-COUI") }
            },
        )
    }
}

@Composable
private fun MasterPasswordDialog(
    show: Boolean,
    language: String,
    hasMaster: Boolean,
    onDismiss: () -> Unit,
    onSaved: () -> Unit,
) {
    var current by remember { mutableStateOf(TextFieldValue()) }
    var fresh by remember { mutableStateOf(TextFieldValue()) }
    var confirm by remember { mutableStateOf(TextFieldValue()) }
    var error by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(show) {
        if (show) {
            current = TextFieldValue()
            fresh = TextFieldValue()
            confirm = TextFieldValue()
            error = ""
            saving = false
        }
    }

    CouiBlurredDialog(
        show = show,
        title = if (hasMaster) s("master_change", language) else s("master_set", language),
        onDismissRequest = onDismiss,
        customContent = {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (hasMaster) {
                    TextField(current, { current = it; error = "" }, modifier = Modifier.fillMaxWidth(), label = s("master_current", language), singleLine = true, showPasswordToggle = true, backgroundMode = TextFieldMode.Line)
                }
                TextField(fresh, { fresh = it; error = "" }, modifier = Modifier.fillMaxWidth(), label = s("master_new", language), singleLine = true, showPasswordToggle = true, backgroundMode = TextFieldMode.Line)
                TextField(confirm, { confirm = it; error = "" }, modifier = Modifier.fillMaxWidth(), label = s("master_confirm", language), singleLine = true, showPasswordToggle = true, backgroundMode = TextFieldMode.Line)
                if (error.isNotEmpty()) {
                    Text(error, color = COUITheme.colorScheme.error, style = COUITheme.textStyles.bodyS)
                }
            }
        },
    ) {
        DialogButtonBar(
            negative = DialogButtonBarAction(text = s("cancel", language), enabled = !saving) { onDismiss() },
            positive = DialogButtonBarAction(text = s("save", language), enabled = !saving, recommended = true) {
                if (saving) return@DialogButtonBarAction
                when {
                    fresh.text.length < 4 -> error = s("master_min_length", language)
                    fresh.text != confirm.text -> error = s("master_mismatch", language)
                    else -> {
                        saving = true
                        val currentValue = current.text
                        val freshValue = fresh.text
                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                runCatching {
                                    if (hasMaster && !VaultStore.verifyMasterPassword(currentValue.toCharArray())) {
                                        throw IllegalArgumentException(s("master_incorrect", language))
                                    }
                                    VaultStore.setMasterPassword(freshValue.toCharArray())
                                    check(VaultStore.hasMasterPassword()) { s("master_save_failed", language) }
                                }
                            }
                            saving = false
                            result.onSuccess { onSaved() }.onFailure {
                                error = it.localizedMessage ?: s("master_save_failed", language)
                            }
                        }
                    }
                }
            },
            neutral = if (hasMaster) {
                DialogButtonBarAction(text = s("master_disable", language), enabled = !saving) {
                    if (saving) return@DialogButtonBarAction
                    saving = true
                    val currentValue = current.text
                    scope.launch {
                        val result = withContext(Dispatchers.IO) {
                            runCatching {
                                if (!VaultStore.verifyMasterPassword(currentValue.toCharArray())) {
                                    throw IllegalArgumentException(s("master_incorrect", language))
                                }
                                VaultStore.clearMasterPassword()
                            }
                        }
                        saving = false
                        result.onSuccess { onSaved() }.onFailure {
                            error = it.localizedMessage ?: s("master_update_failed", language)
                        }
                    }
                }
            } else {
                null
            },
        )
    }
}
