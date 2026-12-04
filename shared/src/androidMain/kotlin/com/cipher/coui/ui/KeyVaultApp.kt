package com.cipher.coui.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.cipher.coui.data.VaultData
import com.cipher.coui.data.VaultStore
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.FloatingActionButton
import io.github.suqi8.coui.kmp.basic.FloatingEditToolbar
import io.github.suqi8.coui.kmp.basic.FloatingEditToolbarItem
import io.github.suqi8.coui.kmp.basic.FloatingNavigationBar
import io.github.suqi8.coui.kmp.basic.FloatingNavigationBarDefaults
import io.github.suqi8.coui.kmp.basic.FloatingNavigationBarItem
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.Surface
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextField
import io.github.suqi8.coui.kmp.basic.TextFieldMode
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.effect.LocalCOUIMaterialEffectEnabled
import io.github.suqi8.coui.kmp.effect.LocalMaterialBackdrop
import io.github.suqi8.coui.kmp.effect.LocalPopupMaterialBlur
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Add
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.icon.extended.Delete
import io.github.suqi8.coui.kmp.icon.extended.Lock
import io.github.suqi8.coui.kmp.icon.extended.Ok
import io.github.suqi8.coui.kmp.icon.extended.Folder
import io.github.suqi8.coui.kmp.icon.extended.Settings
import io.github.suqi8.coui.kmp.icon.extended.Sort
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.nav.core.NavDisplay
import io.github.suqi8.coui.kmp.nav.core.NavKey
import io.github.suqi8.coui.kmp.nav.core.rememberNavController
import io.github.suqi8.coui.kmp.nav.transition.NavTransitions
import io.github.suqi8.coui.kmp.squircle.SquircleShape
import io.github.suqi8.coui.kmp.theme.COUIRoundCorner
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.ColorSchemeMode
import io.github.suqi8.coui.kmp.theme.ThemeController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import java.io.IOException
import kotlin.math.abs

@Serializable
private sealed interface Destination : NavKey {
    @Serializable data object Main : Destination
    @Serializable data object Trash : Destination
    @Serializable data object Categories : Destination
}

@Stable
class HomeEditBarState {
    var active by mutableStateOf(false)
    var reorderMode by mutableStateOf(false)
    var hasSelection by mutableStateOf(false)
    var onRequestAdd: () -> Unit = {}
    var onRequestBatchCategory: () -> Unit = {}
    var onEnterReorder: () -> Unit = {}
    var onRequestDelete: () -> Unit = {}
    var onExitEdit: () -> Unit = {}
    var onFinishReorder: () -> Unit = {}
    var onScrollToTop: () -> Unit = {}
}

@Stable
private class MainTabPagerState(
    val pagerState: PagerState,
    private val coroutineScope: CoroutineScope,
) {
    var selectedPage by mutableIntStateOf(pagerState.currentPage)
        private set

    var isNavigating by mutableStateOf(false)
        private set

    private var navJob: Job? = null

    fun animateToPage(targetIndex: Int) {
        if (targetIndex == selectedPage) return
        navJob?.cancel()
        selectedPage = targetIndex
        isNavigating = true
        navJob = coroutineScope.launch {
            val myJob = coroutineContext.job
            try {
                pagerState.scroll(MutatePriority.UserInput) {
                    val distance = abs(targetIndex - pagerState.currentPage).coerceAtLeast(2)
                    val duration = 100 * distance + 100
                    val layoutInfo = pagerState.layoutInfo
                    val pageSize = layoutInfo.pageSize + layoutInfo.pageSpacing
                    val currentDistanceInPages = targetIndex - pagerState.currentPage - pagerState.currentPageOffsetFraction
                    val scrollPixels = currentDistanceInPages * pageSize

                    var previousValue = 0f
                    animate(
                        initialValue = 0f,
                        targetValue = scrollPixels,
                        animationSpec = tween(easing = EaseInOut, durationMillis = duration),
                    ) { currentValue, _ ->
                        previousValue += scrollBy(currentValue - previousValue)
                    }
                }
                if (pagerState.currentPage != targetIndex) {
                    pagerState.scrollToPage(targetIndex)
                }
            } finally {
                if (navJob == myJob) {
                    isNavigating = false
                    if (pagerState.currentPage != targetIndex) {
                        selectedPage = pagerState.currentPage
                    }
                }
            }
        }
    }

    fun syncPage() {
        if (!isNavigating && selectedPage != pagerState.currentPage) {
            selectedPage = pagerState.currentPage
        }
    }
}

@Composable
fun KeyVaultApp(activity: FragmentActivity) {
    val loadResult = remember { runCatching { VaultStore.load() } }
    var vault by remember { mutableStateOf(loadResult.getOrNull() ?: VaultData()) }
    var language by remember { mutableStateOf(VaultStore.getString("language", "zh-CN")) }
    var colorModeName by remember { mutableStateOf(VaultStore.getString("color_mode", "System")) }
    var biometricEnabled by remember { mutableStateOf(VaultStore.getBool("biometric_enabled")) }
    var privacyEnabled by remember { mutableStateOf(VaultStore.getBool("privacy_enabled")) }
    var lockTimeout by remember { mutableStateOf(VaultStore.getString("lock_timeout", "cold_start")) }
    var locked by remember { mutableStateOf(runCatching { VaultStore.hasMasterPassword() }.getOrDefault(false)) }
    var masterConfigured by remember { mutableStateOf(runCatching { VaultStore.hasMasterPassword() }.getOrDefault(false)) }
    var authAttempted by remember { mutableStateOf(false) }
    var backgroundAtMs by remember { mutableStateOf<Long?>(null) }
    var isAppActive by remember { mutableStateOf(true) }
    val homeEditBarState = remember { HomeEditBarState() }
    val appScope = rememberCoroutineScope()

    // Encrypted backup states
    var showExportBackupDialog by remember { mutableStateOf(false) }
    var pendingExportBackupPassword by remember { mutableStateOf<CharArray?>(null) }
    var pendingImportBackupUri by remember { mutableStateOf<Uri?>(null) }

    val controller = remember(colorModeName) {
        ThemeController(
            colorSchemeMode = when (colorModeName) {
                "Light" -> ColorSchemeMode.Light
                "Dark" -> ColorSchemeMode.Dark
                else -> ColorSchemeMode.System
            },
        )
    }

    DisposableEffect(activity, privacyEnabled) {
        if (privacyEnabled) {
            activity.window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.setRecentsScreenshotEnabled(!privacyEnabled)
        }

        onDispose {
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)

        }
    }

    DisposableEffect(activity, lockTimeout) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isAppActive = true
                Lifecycle.Event.ON_PAUSE -> isAppActive = false
                else -> {}
            }
            val hasMaster = runCatching { VaultStore.hasMasterPassword() }.getOrDefault(false)
            if (!hasMaster) {
                backgroundAtMs = null
                return@LifecycleEventObserver
            }
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    when (lockTimeout) {
                        "immediate" -> {
                            locked = true
                            authAttempted = false
                            homeEditBarState.onExitEdit()
                        }
                        "1m", "5m" -> {
                            backgroundAtMs = SystemClock.elapsedRealtime()
                        }
                    }
                }
                Lifecycle.Event.ON_START -> {
                    val leftAt = backgroundAtMs
                    backgroundAtMs = null
                    val thresholdMs = when (lockTimeout) {
                        "1m" -> 60_000L
                        "5m" -> 300_000L
                        else -> null
                    }
                    if (leftAt != null && thresholdMs != null && SystemClock.elapsedRealtime() - leftAt >= thresholdMs) {
                        locked = true
                        authAttempted = false
                        homeEditBarState.onExitEdit()
                    }
                }
                else -> {}
            }
        }
        activity.lifecycle.addObserver(observer)
        onDispose { activity.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(activity, lockTimeout, masterConfigured) {
        if (lockTimeout == "screen_off" && masterConfigured) {
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context?, intent: Intent?) {
                    if (intent?.action == Intent.ACTION_SCREEN_OFF &&
                        runCatching { VaultStore.hasMasterPassword() }.getOrDefault(false)
                    ) {
                        locked = true
                        authAttempted = false
                        homeEditBarState.onExitEdit()
                    }
                }
            }
            ContextCompat.registerReceiver(
                activity,
                receiver,
                IntentFilter(Intent.ACTION_SCREEN_OFF),
                ContextCompat.RECEIVER_NOT_EXPORTED,
            )
            onDispose { activity.unregisterReceiver(receiver) }
        } else {
            onDispose {}
        }
    }

    fun applyLanguage(tag: String) {
        language = tag
        VaultStore.setString("language", tag)
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
    }

    fun updateVault(newVault: VaultData) {
        VaultStore.save(newVault)
        vault = newVault
    }

    fun addCustomCategory(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || trimmed in vault.categories) return
        updateVault(vault.copy(categories = vault.categories + trimmed))
    }

    fun deleteCustomCategory(name: String) {
        val updatedEntries = vault.entries.map {
            if (it.category == name) it.copy(category = "", updatedAt = System.currentTimeMillis()) else it
        }
        val updatedCategories = vault.categories.filterNot { it == name }
        updateVault(VaultData(entries = updatedEntries, categories = updatedCategories))
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri: Uri? ->
        if (uri != null) {
            val result = runCatching {
                activity.contentResolver.openOutputStream(uri)?.use { VaultStore.exportCsv(vault, it) }
                    ?: throw IOException("Unable to open output stream")
            }
            val msg = if (result.isSuccess) {
                s("export_success", language)
            } else {
                "${s("export_failed", language)}: ${result.exceptionOrNull()?.localizedMessage.orEmpty()}"
            }
            Toast.makeText(activity, msg, Toast.LENGTH_LONG).show()
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            val result = runCatching {
                activity.contentResolver.openInputStream(uri)?.use { input ->
                    val imported = VaultStore.importCsv(input, vault)
                    val count = imported.entries.size - vault.entries.size
                    updateVault(imported)
                    count
                } ?: throw IOException("Unable to read selected file")
            }
            val message = result.fold(
                onSuccess = { count -> when (language) {
                    "en" -> "Imported $count password(s)"
                    "zh-TW" -> "已匯入 $count 筆密碼"
                    else -> "已导入 $count 条密码"
                } },
                onFailure = { error -> when (language) {
                    "en" -> "Import failed: ${error.localizedMessage ?: "Unknown error"}"
                    "zh-TW" -> "匯入失敗：${error.localizedMessage ?: "未知錯誤"}"
                    else -> "导入失败：${error.localizedMessage ?: "未知错误"}"
                } },
            )
            Toast.makeText(activity, message, Toast.LENGTH_LONG).show()
        }
    }

    val exportEncryptedLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri: Uri? ->
        val pwd = pendingExportBackupPassword
        pendingExportBackupPassword = null
        if (uri != null && pwd != null) {
            appScope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        activity.contentResolver.openOutputStream(uri)?.use { output ->
                            VaultStore.exportEncrypted(vault, pwd, output)
                        } ?: throw IOException("Unable to open output stream")
                    }
                }
                val msg = if (result.isSuccess) {
                    s("backup_export_success", language)
                } else {
                    "${s("export_failed", language)}: ${result.exceptionOrNull()?.localizedMessage.orEmpty()}"
                }
                Toast.makeText(activity, msg, Toast.LENGTH_LONG).show()
            }
        } else {
            pwd?.fill('\u0000')
        }
    }

    val importEncryptedLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            pendingImportBackupUri = uri
        }
    }

    COUITheme(controller = controller) {
        CompositionLocalProvider(LocalCOUIMaterialEffectEnabled provides true) {
        val isDarkTheme = COUITheme.colorScheme.isDark
        SideEffect {
            val lightBars = !isDarkTheme
            WindowInsetsControllerCompat(activity.window, activity.window.decorView).apply {
                isAppearanceLightStatusBars = lightBars
                isAppearanceLightNavigationBars = lightBars
            }
        }
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0),
        ) {
            Box(Modifier.fillMaxSize()) {
                if (loadResult.isFailure) {
                    DataRecoveryNotice(language, loadResult.exceptionOrNull()?.localizedMessage.orEmpty())
                } else {
                    AnimatedContent(
                        targetState = locked,
                        transitionSpec = {
                            (fadeIn(tween(300)) + scaleIn(initialScale = 0.96f, animationSpec = tween(300))) togetherWith
                                (fadeOut(tween(220)) + scaleOut(targetScale = 1.03f, animationSpec = tween(220)))
                        },
                        label = "lock-transition",
                    ) { isLocked ->
                        if (isLocked) {
                            LockPage(
                                language = language,
                                biometricAvailable = biometricEnabled && biometricCanAuthenticate(activity),
                                onVerifyPassword = { password -> VaultStore.verifyMasterPassword(password.toCharArray()) },
                                onUnlocked = { locked = false },
                                onBiometric = {
                                    runCatching {
                                        authenticate(
                                            activity = activity,
                                            language = language,
                                            onSuccess = { locked = false },
                                            onError = { msg -> Toast.makeText(activity, msg, Toast.LENGTH_LONG).show() },
                                        )
                                    }.onFailure {
                                        Toast.makeText(activity, it.localizedMessage ?: s("biometric_unavailable", language), Toast.LENGTH_LONG).show()
                                    }
                                },
                                autoBiometric = biometricEnabled && !authAttempted,
                                onAutoBiometricStarted = { authAttempted = true },
                            )
                        } else {
                            val nav = rememberNavController<Destination>(Destination.Main)
                            NavDisplay(
                                navController = nav,
                                modifier = Modifier.fillMaxSize(),
                                transition = remember { NavTransitions.COUIDefault },
                                onBack = {
                                    if (!nav.pop()) {
                                        activity.finish()
                                    }
                                },
                            ) {
                                entry<Destination.Main> {
                                    val pagerState = rememberPagerState(pageCount = { 3 })
                                    val scope = rememberCoroutineScope()
                                    val mainPagerState = remember(pagerState, scope) { MainTabPagerState(pagerState, scope) }
                                    LaunchedEffect(pagerState.currentPage) {
                                        mainPagerState.syncPage()
                                        if (pagerState.currentPage != 0 && homeEditBarState.active) {
                                            homeEditBarState.onExitEdit()
                                        }
                                    }

                                    val shellBackdrop = rememberPageBackdrop()
                                    Box(Modifier.fillMaxSize()) {
                                        CompositionLocalProvider(
                                        LocalPageBackdrop provides shellBackdrop,
                                        LocalPopupMaterialBlur provides rememberPopupMaterialBlur(shellBackdrop),
                                    ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .then(if (shellBackdrop != null) Modifier.layerBackdrop(shellBackdrop) else Modifier),
                                            ) {
                                                HorizontalPager(
                                                    state = pagerState,
                                                    modifier = Modifier.fillMaxSize(),
                                                    verticalAlignment = Alignment.Top,
                                                    userScrollEnabled = !homeEditBarState.active,
                                                    beyondViewportPageCount = 1,
                                                ) { page ->
                                                    when (page) {
                                                        0 -> HomePage(
                                                            language = language,
                                                            vault = vault,
                                                            onVaultChange = ::updateVault,
                                                            onOpenCategories = { nav.push(Destination.Categories) },
                                                            editBarState = homeEditBarState,
                                                        )
                                                        1 -> GeneratePage(language)
                                                        else -> SettingsPage(
                                                            language = language,
                                                            colorModeName = colorModeName,
                                                            biometricEnabled = biometricEnabled,
                                                            privacyEnabled = privacyEnabled,
                                                            hasMaster = masterConfigured,
                                                            lockTimeout = lockTimeout,
                                                            trashCount = vault.entries.count { it.deletedAt != null },
                                                            categories = vault.categories,
                                                            onThemeChange = { colorModeName = it; VaultStore.setString("color_mode", it) },
                                                            onBiometricChange = { enabled ->
                                                                if (!enabled || biometricCanAuthenticate(activity)) {
                                                                    biometricEnabled = enabled
                                                                    VaultStore.setBool("biometric_enabled", enabled)
                                                                } else {
                                                                    Toast.makeText(activity, s("biometric_unavailable", language), Toast.LENGTH_LONG).show()
                                                                }
                                                            },
                                                            onPrivacyChange = { privacyEnabled = it; VaultStore.setBool("privacy_enabled", it) },
                                                            onLockTimeoutChange = { lockTimeout = it; VaultStore.setString("lock_timeout", it) },
                                                            onLanguageChange = ::applyLanguage,
                                                            onMasterSaved = {
                                                                masterConfigured = VaultStore.hasMasterPassword()
                                                                locked = false
                                                                authAttempted = true
                                                                if (!masterConfigured) {
                                                                    biometricEnabled = false
                                                                    VaultStore.setBool("biometric_enabled", false)
                                                                }
                                                            },
                                                            onOpenCategories = { nav.push(Destination.Categories) },
                                                            onOpenTrash = { nav.push(Destination.Trash) },
                                                            onExportEncrypted = { showExportBackupDialog = true },
                                                            onImportEncrypted = { importEncryptedLauncher.launch(arrayOf("*/*")) },
                                                            onImport = {
                                                                importLauncher.launch(
                                                                    arrayOf("text/csv", "text/comma-separated-values", "application/csv", "application/vnd.ms-excel", "application/octet-stream", "text/plain", "*/*"),
                                                                )
                                                            },
                                                            onExport = { exportLauncher.launch("Cipher.csv") },
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        val isEditBarActive = homeEditBarState.active && mainPagerState.selectedPage == 0
                                        val isHomeTab = mainPagerState.selectedPage == 0
                                        val navIconColor = if (COUITheme.colorScheme.isDark) Color.White else Color.Black
                                        val itemColors = FloatingNavigationBarDefaults.itemColors(
                                            selectedColor = navIconColor,
                                            unselectedColor = navIconColor,
                                        )
                                        var fingerPreviewTab by remember { mutableStateOf<Int?>(null) }
                                    var lastHomeTapMs by remember { mutableStateOf(0L) }
                                        val displayedTab = fingerPreviewTab ?: mainPagerState.selectedPage

                                        CompositionLocalProvider(
                                            LocalMaterialBackdrop provides rememberMaterialBackdropProvider(shellBackdrop),
                                        ) {
                                            Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                                                FloatingNavigationBar(
                                                    modifier = Modifier
                                                        .widthIn(max = 316.dp)
                                                        .pointerInput(isEditBarActive, isHomeTab) {
                                                            if (isEditBarActive) return@pointerInput
                                                            awaitPointerEventScope {
                                                                while (true) {
                                                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                                                    val change = event.changes.firstOrNull()
                                                                    if (change != null && change.pressed) {
                                                                        val capsuleWidth = if (isHomeTab) (size.width - 68.dp.toPx()).coerceAtLeast(1f) else size.width.toFloat().coerceAtLeast(1f)
                                                                        val x = change.position.x.coerceIn(0f, capsuleWidth)
                                                                        if (change.position.x <= capsuleWidth) {
                                                                            fingerPreviewTab = ((x / capsuleWidth) * 3).toInt().coerceIn(0, 2)
                                                                        } else {
                                                                            fingerPreviewTab = null
                                                                        }
                                                                    } else {
                                                                        fingerPreviewTab = null
                                                                    }
                                                                }
                                                            }
                                                        },
                                                    visible = !isEditBarActive,
                                                    expansionVisible = isHomeTab && !isEditBarActive,
                                                    defaultWindowInsetsPadding = true,
                                                    horizontalOutSidePadding = 16.dp,
                                                    expansion = {
                                                        FloatingActionButton(
                                                            onClick = { homeEditBarState.onRequestAdd() },
                                                            containerColor = COUITheme.colorScheme.primary,
                                                            contentColor = Color.White,
                                                            minWidth = 56.dp,
                                                            minHeight = 56.dp,
                                                            shadowElevation = 6.dp,
                                                        ) {
                                                            Icon(COUIIcons.Add, s("add", language))
                                                        }
                                                    },
                                                ) {
                                                    FloatingNavigationBarItem(
                                                        selected = displayedTab == 0,
                                                        onClick = {
                                                        fingerPreviewTab = null
                                                        if (mainPagerState.selectedPage == 0) {
                                                            val now = SystemClock.elapsedRealtime()
                                                            if (now - lastHomeTapMs < 400L) {
                                                                homeEditBarState.onScrollToTop()
                                                                lastHomeTapMs = 0L
                                                            } else {
                                                                lastHomeTapMs = now
                                                            }
                                                        } else {
                                                            mainPagerState.animateToPage(0)
                                                        }
                                                    },
                                                        icon = if (displayedTab == 0) NavIcons.HomeFilled else NavIcons.HomeOutlined,
                                                        label = s("home", language),
                                                        colors = itemColors,
                                                    )
                                                    FloatingNavigationBarItem(
                                                        selected = displayedTab == 1,
                                                        onClick = { fingerPreviewTab = null; mainPagerState.animateToPage(1) },
                                                        icon = if (displayedTab == 1) NavIcons.GenerateFilled else NavIcons.GenerateOutlined,
                                                        label = s("generate", language),
                                                        colors = itemColors,
                                                    )
                                                    FloatingNavigationBarItem(
                                                        selected = displayedTab == 2,
                                                        onClick = { fingerPreviewTab = null; mainPagerState.animateToPage(2) },
                                                        icon = if (displayedTab == 2) NavIcons.SettingsFilled else COUIIcons.Settings,
                                                        label = s("settings", language),
                                                        colors = itemColors,
                                                    )
                                                }

                                                FloatingEditToolbar(
                                                    visible = isEditBarActive,
                                                    modifier = Modifier.widthIn(max = 316.dp),
                                                    defaultWindowInsetsPadding = true,
                                                ) {
                                                    if (homeEditBarState.reorderMode) {
                                                        FloatingEditToolbarItem(
                                                            onClick = { homeEditBarState.onFinishReorder() },
                                                            icon = COUIIcons.Ok,
                                                            label = s("done", language),
                                                        )
                                                    } else {
                                                        FloatingEditToolbarItem(
                                                            onClick = { homeEditBarState.onRequestBatchCategory() },
                                                            icon = COUIIcons.Folder,
                                                            label = s("batch_category", language),
                                                            enabled = homeEditBarState.hasSelection,
                                                        )
                                                        FloatingEditToolbarItem(
                                                            onClick = { homeEditBarState.onEnterReorder() },
                                                            icon = COUIIcons.Sort,
                                                            label = s("reorder", language),
                                                        )
                                                        FloatingEditToolbarItem(
                                                            onClick = { homeEditBarState.onRequestDelete() },
                                                            icon = COUIIcons.Delete,
                                                            label = s("delete", language),
                                                            enabled = homeEditBarState.hasSelection,
                                                        )
                                                        FloatingEditToolbarItem(
                                                            onClick = { homeEditBarState.onExitEdit() },
                                                            icon = COUIIcons.Back,
                                                            label = s("done", language),
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                entry<Destination.Trash> {
                                    TrashPage(
                                        language = language,
                                        vault = vault,
                                        onBack = { nav.pop() },
                                        onVaultChange = ::updateVault,
                                    )
                                }
                                entry<Destination.Categories> {
                                    CategoriesPage(
                                        language = language,
                                        vault = vault,
                                        onBack = { nav.pop() },
                                        onAddCategory = ::addCustomCategory,
                                        onDeleteCategory = ::deleteCustomCategory,
                                    )
                                }
                            }
                        }
                    }
                }

                // Privacy shield overlay hides task-switcher snapshots when Privacy Mode is enabled
                if (privacyEnabled && !isAppActive) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = COUITheme.colorScheme.backgroundWithCard,
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(SquircleShape(20.dp, COUIRoundCorner.Large.Weight))
                                        .background(COUITheme.colorScheme.primary.copy(alpha = 0.10f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        COUIIcons.Lock,
                                        contentDescription = null,
                                        modifier = Modifier.size(28.dp),
                                        tint = COUITheme.colorScheme.primary,
                                    )
                                }
                                Text(
                                    s("app", language),
                                    style = COUITheme.textStyles.headlineM,
                                    color = COUITheme.colorScheme.labelPrimary,
                                )
                                Text(
                                    s("privacy_shield_hint", language),
                                    style = COUITheme.textStyles.bodyM,
                                    color = COUITheme.colorScheme.labelSecondary,
                                )
                            }
                        }
                    }
                }
            }

            // Encrypted backup export password dialog
            EncryptedExportDialog(
                show = showExportBackupDialog,
                language = language,
                onDismiss = { showExportBackupDialog = false },
                onConfirm = { password ->
                    showExportBackupDialog = false
                    pendingExportBackupPassword = password.toCharArray()
                    exportEncryptedLauncher.launch("Cipher-Backup.cipher")
                },
            )

            // Encrypted backup import password dialog
            EncryptedImportDialog(
                show = pendingImportBackupUri != null,
                language = language,
                onDismiss = { pendingImportBackupUri = null },
                onConfirm = { password, onError ->
                    val uri = pendingImportBackupUri ?: return@EncryptedImportDialog
                    appScope.launch {
                        val result = withContext(Dispatchers.IO) {
                            runCatching {
                                activity.contentResolver.openInputStream(uri)?.use { input ->
                                    VaultStore.importEncrypted(input, password.toCharArray(), vault)
                                } ?: throw IOException("Unable to read selected file")
                            }
                        }
                        result.onSuccess { (mergedVault, count) ->
                            updateVault(mergedVault)
                            pendingImportBackupUri = null
                            val message = when (language) {
                                "en" -> "Imported $count password(s)"
                                "zh-TW" -> "已匯入 $count 筆密碼"
                                else -> "已导入 $count 条密码"
                            }
                            Toast.makeText(activity, message, Toast.LENGTH_LONG).show()
                        }.onFailure { err ->
                            onError(err.localizedMessage ?: "Import failed")
                        }
                    }
                },
            )
        }
        }
    }
}

@Composable
private fun EncryptedExportDialog(
    show: Boolean,
    language: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var pwd by remember { mutableStateOf(TextFieldValue()) }
    var confirm by remember { mutableStateOf(TextFieldValue()) }
    var error by remember { mutableStateOf("") }

    LaunchedEffect(show) {
        if (show) {
            pwd = TextFieldValue()
            confirm = TextFieldValue()
            error = ""
        }
    }

    CouiBlurredDialog(
        show = show,
        title = s("export_encrypted", language),
        summary = s("backup_export_hint", language),
        onDismissRequest = onDismiss,
        customContent = {
            Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TextField(pwd, { pwd = it; error = "" }, modifier = Modifier.fillMaxWidth(), label = s("backup_password", language), singleLine = true, showPasswordToggle = true, backgroundMode = TextFieldMode.Line)
                TextField(confirm, { confirm = it; error = "" }, modifier = Modifier.fillMaxWidth(), label = s("backup_password_confirm", language), singleLine = true, showPasswordToggle = true, backgroundMode = TextFieldMode.Line)
                if (error.isNotEmpty()) {
                    Text(error, color = COUITheme.colorScheme.error, style = COUITheme.textStyles.bodyS)
                }
            }
        },
    ) {
        DialogButtonBar(
            negative = DialogButtonBarAction(text = s("cancel", language)) { onDismiss() },
            positive = DialogButtonBarAction(text = s("export_confirm", language), recommended = true) {
                when {
                    pwd.text.length < 4 -> error = s("master_min_length", language)
                    pwd.text != confirm.text -> error = s("master_mismatch", language)
                    else -> onConfirm(pwd.text)
                }
            },
        )
    }
}

@Composable
private fun EncryptedImportDialog(
    show: Boolean,
    language: String,
    onDismiss: () -> Unit,
    onConfirm: (String, (String) -> Unit) -> Unit,
) {
    var pwd by remember { mutableStateOf(TextFieldValue()) }
    var error by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    LaunchedEffect(show) {
        if (show) {
            pwd = TextFieldValue()
            error = ""
            busy = false
        }
    }

    CouiBlurredDialog(
        show = show,
        title = s("import_encrypted", language),
        summary = s("backup_import_hint", language),
        onDismissRequest = { if (!busy) onDismiss() },
        customContent = {
            Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TextField(pwd, { pwd = it; error = "" }, modifier = Modifier.fillMaxWidth(), label = s("backup_password", language), singleLine = true, showPasswordToggle = true, backgroundMode = TextFieldMode.Line)
                if (error.isNotEmpty()) {
                    Text(error, color = COUITheme.colorScheme.error, style = COUITheme.textStyles.bodyS)
                }
            }
        },
    ) {
        DialogButtonBar(
            negative = DialogButtonBarAction(text = s("cancel", language), enabled = !busy) { onDismiss() },
            positive = DialogButtonBarAction(text = s("import_encrypted", language), enabled = !busy, recommended = true) {
                if (pwd.text.isEmpty()) {
                    error = s("master_min_length", language)
                    return@DialogButtonBarAction
                }
                busy = true
                onConfirm(pwd.text) { msg ->
                    busy = false
                    error = msg
                }
            },
        )
    }
}

private const val BIOMETRIC_AUTHENTICATORS =
    BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK

private fun biometricCanAuthenticate(activity: FragmentActivity): Boolean =
    BiometricManager.from(activity).canAuthenticate(BIOMETRIC_AUTHENTICATORS) == BiometricManager.BIOMETRIC_SUCCESS

private fun authenticate(
    activity: FragmentActivity,
    language: String,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
) {
    val prompt = BiometricPrompt(
        activity,
        activity.mainExecutor,
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = onSuccess()
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                if (errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                    errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON &&
                    errorCode != BiometricPrompt.ERROR_CANCELED
                ) {
                    onError(errString.toString())
                }
            }
        },
    )
    val info = BiometricPrompt.PromptInfo.Builder()
        .setTitle(s("unlock", language))
        .setSubtitle(
            when (language) {
                "en" -> "Authenticate to access your local vault"
                "zh-TW" -> "請驗證身分以存取本機密碼庫"
                else -> "请验证身份以访问本地密码库"
            },
        )
        .setNegativeButtonText(s("cancel", language))
        .setAllowedAuthenticators(BIOMETRIC_AUTHENTICATORS)
        .build()
    prompt.authenticate(info)
}
