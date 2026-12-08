package com.pixelgram.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixelgram.app.account.SavedAccount
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.ui.platform.LocalContext
import com.pixelgram.app.BuildConfig
import com.pixelgram.app.backend.StickerSetItem
import com.pixelgram.app.backend.TdBridgeExtras
import com.pixelgram.app.td.FolderInfo
import com.pixelgram.app.td.TdClient
import com.pixelgram.app.ui.components.SensitiveConfirmDialog
import com.pixelgram.app.ui.data.ChatItem
import com.pixelgram.app.update.AppUpdater
import com.pixelgram.app.update.UpdateCheckResult

import com.pixelgram.app.ui.components.PixelAvatar
import com.pixelgram.app.ui.components.bouncyPress
import com.pixelgram.app.ui.data.NotificationScopesState
import com.pixelgram.app.ui.data.PixelPrefs
import com.pixelgram.app.ui.data.PrivacyRulesState
import com.pixelgram.app.ui.data.SessionItem
import com.pixelgram.app.ui.data.StorageStatsItem
import com.pixelgram.app.ui.theme.PixelAccent
import com.pixelgram.app.ui.theme.PixelRadii
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class SettingsSubRoute(val title: String) {
    ACCOUNT("Account"),
    CHAT_SETTINGS("Chat settings"),
    PRIVACY("Privacy and security"),
    NOTIFICATIONS("Notifications"),
    DATA_STORAGE("Data and storage"),
    CHAT_FOLDERS("Chat folders"),
    POWER_SAVING("Power saving"),
    LANGUAGE("Language")
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return "${kb.roundToInt()} KB"
    val mb = kb / 1024.0
    if (mb < 1024.0) return String.format("%.1f MB", mb)
    val gb = mb / 1024.0
    return String.format("%.2f GB", gb)
}

private fun nextPrivacyLevel(current: String): String = when (current) {
    "Everybody" -> "My Contacts"
    "My Contacts" -> "Nobody"
    else -> "Everybody"
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsHubScreen(
    meName: String,
    meInitials: String,
    meSubtitle: String,
    mePhotoPath: String?,
    archivedCount: Int,
    unreadCount: Int,
    selectedLanguage: String,
    passcodeEnabled: Boolean,
    savedAccounts: List<SavedAccount>,
    activeAccountId: Int,
    onSwitchAccount: (Int) -> Unit,
    onAddAccount: () -> Unit,
    onOpenArchived: () -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenSub: (SettingsSubRoute) -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenSavedMessages: () -> Unit = {},
    onOpenContacts: () -> Unit = {},
    starBalance: Long = 0L,
    isPremium: Boolean = false,
    hiddenChatsCount: Int = 0,
    connectionStateLabel: String = "Connected",
    onForceSync: () -> Unit = {},
    onToast: (String) -> Unit = {}
) {
    val hubScope = rememberCoroutineScope()
    val hubContext = LocalContext.current
    var checkingUpdate by remember { mutableStateOf(false) }
    var updateResult by remember { mutableStateOf<UpdateCheckResult?>(null) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .heightIn(min = 60.dp)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.bouncyPress(0.90f)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "Settings",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp),
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(topStart = PixelRadii.SheetTop, topEnd = PixelRadii.SheetTop),
            color = MaterialTheme.colorScheme.surface
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 16.dp, bottom = 48.dp, start = 14.dp, end = 14.dp)
            ) {
                item(key = "profile_hero") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .bouncyPress(0.985f)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { onOpenSub(SettingsSubRoute.ACCOUNT) },
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            PixelAvatar(
                                key = meName,
                                initials = meInitials,
                                photoPath = mePhotoPath,
                                size = 60.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = meName,
                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = meSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                }

                // Multi-Account Switcher
                item(key = "accounts_switcher") {
                    SettingsSectionHeader("Accounts")
                    val totalRows = savedAccounts.size + 1
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        savedAccounts.forEachIndexed { idx, acc ->
                            val isActive = acc.id == activeAccountId
                            val label = acc.name.ifBlank { if (isActive) meName else "Account ${acc.id + 1}" }
                            val sub = acc.phone.takeIf { it.isNotBlank() }?.let { "+$it" }
                                ?: if (isActive) "Active session" else "Tap to switch"
                            ExpressiveSettingRow(
                                title = label,
                                subtitle = sub,
                                icon = Icons.Rounded.Person,
                                shape = PixelRadii.groupedRowShape(idx, totalRows),
                                trailing = if (isActive) {
                                    {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = "Active",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                } else null,
                                onClick = { if (!isActive) onSwitchAccount(acc.id) }
                            )
                        }
                        ExpressiveSettingRow(
                            title = "Add Telegram account",
                            subtitle = "Sign in to another account",
                            icon = Icons.Rounded.PersonAdd,
                            shape = PixelRadii.groupedRowShape(savedAccounts.size, totalRows),
                            onClick = onAddAccount
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                }

                // Quick Actions
                item(key = "quick_actions") {
                    SettingsSectionHeader("Quick Actions")
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ExpressiveSettingRow(
                            title = "Contacts",
                            subtitle = "View & message your Telegram contacts",
                            icon = Icons.Rounded.People,
                            shape = PixelRadii.groupedRowShape(0, 4),
                            trailing = {
                                Icon(
                                    Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            onClick = onOpenContacts
                        )
                        ExpressiveSettingRow(
                            title = "Archived chats",
                            subtitle = if (archivedCount == 0) "No archived chats" else "$archivedCount archived conversations",
                            icon = Icons.Rounded.Archive,
                            shape = PixelRadii.groupedRowShape(1, 4),
                            trailing = {
                                Icon(
                                    Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            onClick = onOpenArchived
                        )
                        ExpressiveSettingRow(
                            title = "Passcode & Security",
                            subtitle = if (passcodeEnabled) "Passcode lock active" else "Set passcode lock",
                            icon = Icons.Rounded.Lock,
                            shape = PixelRadii.groupedRowShape(2, 4),
                            trailing = {
                                Icon(
                                    Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            onClick = { onOpenSub(SettingsSubRoute.PRIVACY) }
                        )
                        ExpressiveSettingRow(
                            title = "Mark all as read",
                            subtitle = if (unreadCount == 0) "All caught up" else "Clear $unreadCount unread badges",
                            icon = Icons.Rounded.DoneAll,
                            shape = PixelRadii.groupedRowShape(3, 4),
                            onClick = onMarkAllRead
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                }

                // All 8 pixelGram Settings categories
                item(key = "pixelgram_settings") {
                    SettingsSectionHeader("pixelGram Settings")
                    val items = listOf(
                        Triple(SettingsSubRoute.ACCOUNT, "Number, username, accounts", Icons.Rounded.Person),
                        Triple(SettingsSubRoute.CHAT_SETTINGS, "Theme, accent, text size, dock", Icons.Rounded.Chat),
                        Triple(SettingsSubRoute.PRIVACY, "Live privacy rules, devices, passcode", Icons.Rounded.Security),
                        Triple(SettingsSubRoute.NOTIFICATIONS, "Live TDLib scopes & badges", Icons.Rounded.Notifications),
                        Triple(SettingsSubRoute.DATA_STORAGE, "Live cache & auto-download", Icons.Rounded.Storage),
                        Triple(SettingsSubRoute.CHAT_FOLDERS, "Sort chats into folders", Icons.Rounded.Folder),
                        Triple(SettingsSubRoute.POWER_SAVING, "Battery threshold, animations", Icons.Rounded.Bolt),
                        Triple(SettingsSubRoute.LANGUAGE, selectedLanguage, Icons.Rounded.Language)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        items.forEachIndexed { idx, (route, subtitle, icon) ->
                            ExpressiveSettingRow(
                                title = route.title,
                                subtitle = subtitle,
                                icon = icon,
                                shape = PixelRadii.groupedRowShape(idx, items.size),
                                trailing = {
                                    Icon(
                                        Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                onClick = { onOpenSub(route) }
                            )
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }

                item(key = "pixie_extras_section") {
                    SettingsSectionHeader("Telegram & Tools")
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ExpressiveSettingRow(
                            title = "Saved Messages",
                            subtitle = "Personal cloud notes & bookmarks",
                            icon = Icons.Rounded.Bookmark,
                            shape = PixelRadii.groupedRowShape(0, 4),
                            onClick = onOpenSavedMessages
                        )
                        ExpressiveSettingRow(
                            title = if (isPremium) "Telegram Premium · Active" else "Telegram Stars & Premium",
                            subtitle = "Stars balance: $starBalance ★",
                            icon = Icons.Rounded.Star,
                            shape = PixelRadii.groupedRowShape(1, 4),
                            onClick = { onOpenSub(SettingsSubRoute.ACCOUNT) }
                        )
                        ExpressiveSettingRow(
                            title = if (checkingUpdate) "Checking for updates…" else "Check for Updates",
                            subtitle = updateResult?.let {
                                if (it.hasUpdate) "Build #${it.latestRunNumber} available · tap to open"
                                else "Up to date (v${BuildConfig.VERSION_NAME} · #${BuildConfig.VERSION_CODE})"
                            } ?: "v${BuildConfig.VERSION_NAME} (build #${BuildConfig.VERSION_CODE})",
                            icon = Icons.Rounded.SystemUpdate,
                            shape = PixelRadii.groupedRowShape(2, 4),
                            onClick = {
                                if (updateResult?.hasUpdate == true) {
                                    runCatching {
                                        hubContext.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(updateResult!!.runUrl))
                                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    }
                                } else if (!checkingUpdate) {
                                    checkingUpdate = true
                                    hubScope.launch {
                                        val res = AppUpdater.checkForUpdate()
                                        updateResult = res
                                        checkingUpdate = false
                                        onToast(
                                            when {
                                                res.error != null -> "Update check failed: ${res.error}"
                                                res.hasUpdate -> "New build #${res.latestRunNumber} available!"
                                                else -> "You're on the latest build (#${BuildConfig.VERSION_CODE})"
                                            }
                                        )
                                    }
                                }
                            }
                        )
                        ExpressiveSettingRow(
                            title = "Debug & TDLib Sync",
                            subtitle = "$connectionStateLabel · Account #$activeAccountId",
                            icon = Icons.Rounded.BugReport,
                            shape = PixelRadii.groupedRowShape(3, 4),
                            trailing = {
                                IconButton(onClick = {
                                    onForceSync()
                                    onToast("Forcing TDLib chat sync…")
                                }) {
                                    Icon(Icons.Rounded.Sync, "Force sync")
                                }
                            },
                            onClick = {
                                onForceSync()
                                onToast("TDLib: $connectionStateLabel · v${BuildConfig.VERSION_NAME} (#${BuildConfig.VERSION_CODE})")
                            }
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                }

                item(key = "logout_section") {
                    ExpressiveSettingRow(
                        title = "Log out",
                        subtitle = "Disconnect this TDLib session",
                        icon = Icons.AutoMirrored.Rounded.Logout,
                        shape = PixelRadii.groupedRowShape(0, 1),
                        titleColor = MaterialTheme.colorScheme.error,
                        iconTint = MaterialTheme.colorScheme.error,
                        onClick = { showLogoutConfirm = true }
                    )
                }
            }
        }
        if (showLogoutConfirm) {
            SensitiveConfirmDialog(
                title = "Log out of Telegram?",
                message = "This disconnects your current TDLib session on this device.",
                confirmLabel = "Log out",
                onConfirm = onLogout,
                onDismiss = { showLogoutConfirm = false }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsSubScreen(
    sub: SettingsSubRoute,
    prefs: PixelPrefs,
    meName: String,
    meUsername: String,
    mePhone: String,
    savedAccounts: List<SavedAccount>,
    activeAccountId: Int,
    onSwitchAccount: (Int) -> Unit,
    onAddAccount: () -> Unit,
    isDark: Boolean,
    onToggleDark: () -> Unit,
    accent: PixelAccent,
    onSelectAccent: (PixelAccent) -> Unit,
    compactDockEnabled: Boolean,
    onToggleCompactDock: () -> Unit,
    reducedMotion: Boolean,
    onToggleReducedMotion: () -> Unit,
    messageFontSizeSp: Float,
    onMessageFontSizeChange: (Float) -> Unit,
    selectedLanguage: String,
    onSelectLanguage: (String) -> Unit,
    folderNames: List<String>,
    onLoadSessions: suspend () -> List<SessionItem>,
    onTerminateSession: suspend (Long) -> Boolean,
    onLoadStorageStats: suspend () -> StorageStatsItem?,
    onOptimizeStorage: suspend () -> Boolean,
    onLoadPrivacyRules: suspend () -> PrivacyRulesState,
    onSetPrivacyRule: suspend (String, String) -> Boolean,
    onLoadNotificationScopes: suspend () -> NotificationScopesState,
    onSetNotificationScope: suspend (String, Boolean) -> Boolean,
    onLogout: () -> Unit,
    onToast: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    td: TdClient? = null,
    liveFolders: List<FolderInfo> = emptyList(),
    hiddenChats: List<ChatItem> = emptyList(),
    onOpenHiddenChat: (ChatItem) -> Unit = {},
    onUnhideChat: (Long) -> Unit = {},
    starBalance: Long = 0L,
    isPremium: Boolean = false,
    allChats: List<ChatItem> = emptyList(),
    onSetPrivacyRuleWithExceptions: (suspend (String, String, Set<Long>, Set<Long>) -> Boolean)? = null
) {
    val scope = rememberCoroutineScope()
    val subContext = LocalContext.current
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var installedStickers by remember { mutableStateOf<List<StickerSetItem>>(emptyList()) }
    var hidePhone by remember { mutableStateOf(prefs.hidePhoneNumber) }
    var osNotifs by remember { mutableStateOf(prefs.osNotificationsEnabled) }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            val ok = runCatching {
                subContext.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(prefs.exportToJson().toByteArray(Charsets.UTF_8))
                }
                true
            }.getOrDefault(false)
            onToast(if (ok) "Settings backup exported" else "Export failed")
        }
    }
    val importBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val raw = runCatching {
                subContext.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()
            val ok = raw != null && prefs.importFromJson(raw)
            onToast(if (ok) "Settings restored! Reopen app to apply theme." else "Invalid backup file")
        }
    }

    LaunchedEffect(sub, td) {
        if (sub == SettingsSubRoute.CHAT_SETTINGS && td != null) {
            installedStickers = TdBridgeExtras.loadInstalledStickerSets(td)
        }
    }

    var sessions by remember { mutableStateOf<List<SessionItem>>(emptyList()) }
    var loadingSessions by remember { mutableStateOf(false) }

    var privacyRules by remember { mutableStateOf(PrivacyRulesState()) }
    var loadingPrivacy by remember { mutableStateOf(false) }

    var notifScopes by remember { mutableStateOf(NotificationScopesState()) }
    var loadingNotifs by remember { mutableStateOf(false) }

    var storageStats by remember { mutableStateOf<StorageStatsItem?>(null) }
    var loadingStorage by remember { mutableStateOf(false) }
    var optimizingStorage by remember { mutableStateOf(false) }

    var showPasscodeDialog by remember { mutableStateOf(false) }
    var passcodePin by remember { mutableStateOf(prefs.passcodePin) }
    var vaultPin by remember { mutableStateOf(prefs.vaultPin) }
    var showVaultPinSetupDialog by remember { mutableStateOf(false) }
    var editingExceptionKey by remember { mutableStateOf<Pair<String, String>?>(null) }

    LaunchedEffect(sub) {
        when (sub) {
            SettingsSubRoute.PRIVACY -> {
                loadingSessions = true
                loadingPrivacy = true
                sessions = onLoadSessions()
                loadingSessions = false
                privacyRules = onLoadPrivacyRules()
                loadingPrivacy = false
            }
            SettingsSubRoute.NOTIFICATIONS -> {
                loadingNotifs = true
                notifScopes = onLoadNotificationScopes()
                loadingNotifs = false
            }
            SettingsSubRoute.DATA_STORAGE -> {
                loadingStorage = true
                storageStats = onLoadStorageStats()
                loadingStorage = false
            }
            else -> Unit
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .heightIn(min = 60.dp)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.bouncyPress(0.90f)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = sub.title,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp),
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp)
            )
            if (sub == SettingsSubRoute.PRIVACY || sub == SettingsSubRoute.DATA_STORAGE || sub == SettingsSubRoute.NOTIFICATIONS) {
                IconButton(
                    onClick = {
                        scope.launch {
                            when (sub) {
                                SettingsSubRoute.PRIVACY -> {
                                    loadingSessions = true
                                    loadingPrivacy = true
                                    sessions = onLoadSessions()
                                    privacyRules = onLoadPrivacyRules()
                                    loadingSessions = false
                                    loadingPrivacy = false
                                }
                                SettingsSubRoute.NOTIFICATIONS -> {
                                    loadingNotifs = true
                                    notifScopes = onLoadNotificationScopes()
                                    loadingNotifs = false
                                }
                                SettingsSubRoute.DATA_STORAGE -> {
                                    loadingStorage = true
                                    storageStats = onLoadStorageStats()
                                    loadingStorage = false
                                }
                                else -> Unit
                            }
                        }
                    },
                    modifier = Modifier.bouncyPress(0.90f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(topStart = PixelRadii.SheetTop, topEnd = PixelRadii.SheetTop),
            color = MaterialTheme.colorScheme.surface
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 16.dp, bottom = 48.dp, start = 14.dp, end = 14.dp)
            ) {
                item(key = "sub_${sub.name}") {
                    when (sub) {
                        SettingsSubRoute.ACCOUNT -> {
                            SettingsSectionHeader("Profile Info")
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                ExpressiveSettingRow(
                                    title = meName,
                                    subtitle = "Display name",
                                    shape = PixelRadii.groupedRowShape(0, 5)
                                )
                                ExpressiveSettingRow(
                                    title = if (meUsername.isNotBlank()) "@$meUsername" else "Not set",
                                    subtitle = "Username",
                                    shape = PixelRadii.groupedRowShape(1, 5)
                                )
                                ExpressiveSettingRow(
                                    title = when {
                                        mePhone.isBlank() -> "Hidden"
                                        hidePhone -> "+••• •••• ${mePhone.takeLast(3)}"
                                        else -> "+$mePhone"
                                    },
                                    subtitle = if (hidePhone) "Phone number (masked in UI)" else "Phone number",
                                    shape = PixelRadii.groupedRowShape(2, 5)
                                )
                                ExpressiveSettingRow(
                                    title = "Edit Name, @Username & Bio",
                                    subtitle = "Update live Telegram profile via TDLib",
                                    icon = Icons.Rounded.Edit,
                                    shape = PixelRadii.groupedRowShape(3, 5),
                                    onClick = { showEditProfileDialog = true }
                                )
                                ExpressiveSettingRow(
                                    title = "Hide phone number in UI",
                                    subtitle = "Mask your phone number in Settings",
                                    icon = Icons.Rounded.VisibilityOff,
                                    shape = PixelRadii.groupedRowShape(4, 5),
                                    trailing = {
                                        Switch(
                                            checked = hidePhone,
                                            onCheckedChange = {
                                                hidePhone = it
                                                prefs.hidePhoneNumber = it
                                            }
                                        )
                                    },
                                    onClick = {
                                        hidePhone = !hidePhone
                                        prefs.hidePhoneNumber = hidePhone
                                    }
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            SettingsSectionHeader("Telegram Stars & Premium")
                            ExpressiveSettingRow(
                                title = if (isPremium) "Telegram Premium Active" else "Telegram Stars Balance",
                                subtitle = "$starBalance ★ available",
                                icon = Icons.Rounded.Star,
                                shape = PixelRadii.groupedRowShape(0, 1)
                            )
                            Spacer(Modifier.height(18.dp))
                            SettingsSectionHeader("Switch Account")
                            val totalRows = savedAccounts.size + 1
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                savedAccounts.forEachIndexed { idx, acc ->
                                    val active = acc.id == activeAccountId
                                    ExpressiveSettingRow(
                                        title = acc.name.ifBlank { if (active) meName else "Account ${acc.id + 1}" },
                                        subtitle = acc.phone.takeIf { it.isNotBlank() }?.let { "+$it" }
                                            ?: if (active) "Active" else "Tap to switch",
                                        icon = Icons.Rounded.Person,
                                        shape = PixelRadii.groupedRowShape(idx, totalRows),
                                        trailing = if (active) {
                                            { Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                                        } else null,
                                        onClick = { if (!active) onSwitchAccount(acc.id) }
                                    )
                                }
                                ExpressiveSettingRow(
                                    title = "Add account",
                                    subtitle = "Create a separate TDLib profile",
                                    icon = Icons.Rounded.PersonAdd,
                                    shape = PixelRadii.groupedRowShape(savedAccounts.size, totalRows),
                                    onClick = onAddAccount
                                )
                            }
                            Spacer(Modifier.height(20.dp))
                            ExpressiveSettingRow(
                                title = "Log out",
                                subtitle = "Sign out of this TDLib session",
                                icon = Icons.AutoMirrored.Rounded.Logout,
                                shape = PixelRadii.groupedRowShape(0, 1),
                                titleColor = MaterialTheme.colorScheme.error,
                                iconTint = MaterialTheme.colorScheme.error,
                                onClick = onLogout
                            )
                        }

                        SettingsSubRoute.CHAT_SETTINGS -> {
                            SettingsSectionHeader("Appearance & Dock")
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                ExpressiveSettingRow(
                                    title = "Dark OLED Mode",
                                    subtitle = "True OLED pixelGram surface",
                                    shape = PixelRadii.groupedRowShape(0, 3),
                                    trailing = { Switch(checked = isDark, onCheckedChange = { onToggleDark() }) },
                                    onClick = onToggleDark
                                )
                                ExpressiveSettingRow(
                                    title = "Safari-Style Scroll Compact Dock",
                                    subtitle = "0.86× shrink while scrolling chats",
                                    shape = PixelRadii.groupedRowShape(1, 3),
                                    trailing = { Switch(checked = compactDockEnabled, onCheckedChange = { onToggleCompactDock() }) },
                                    onClick = onToggleCompactDock
                                )
                                ExpressiveSettingRow(
                                    title = "Reduced Motion",
                                    subtitle = "Minimize expressive spring animations",
                                    shape = PixelRadii.groupedRowShape(2, 3),
                                    trailing = { Switch(checked = reducedMotion, onCheckedChange = { onToggleReducedMotion() }) },
                                    onClick = onToggleReducedMotion
                                )
                            }

                            Spacer(Modifier.height(18.dp))
                            SettingsSectionHeader("Dynamic Accent")
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    PixelAccent.entries.forEach { opt ->
                                        val selected = opt == accent
                                        Column(
                                            modifier = Modifier
                                                .bouncyPress(0.92f)
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable { onSelectAccent(opt) }
                                                .padding(horizontal = 6.dp, vertical = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(opt.swatch)
                                                    .then(
                                                        if (selected) {
                                                            Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                                        } else {
                                                            Modifier
                                                        }
                                                    )
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = opt.label.split(" ").last(),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(18.dp))
                            SettingsSectionHeader("Message Text Size · ${messageFontSizeSp.roundToInt()}sp")
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                                    Slider(
                                        value = messageFontSizeSp,
                                        onValueChange = onMessageFontSizeChange,
                                        valueRange = 12f..17f,
                                        steps = 4
                                    )
                                }
                            }
                            if (installedStickers.isNotEmpty()) {
                                Spacer(Modifier.height(18.dp))
                                SettingsSectionHeader("Installed Sticker Packs (${installedStickers.size})")
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    installedStickers.take(15).forEachIndexed { idx, set ->
                                        ExpressiveSettingRow(
                                            title = set.title,
                                            subtitle = "${set.size} stickers · @${set.name}",
                                            icon = Icons.Rounded.SentimentSatisfiedAlt,
                                            shape = PixelRadii.groupedRowShape(idx, installedStickers.take(15).size),
                                            trailing = {
                                                IconButton(onClick = {
                                                    if (td != null) {
                                                        scope.launch {
                                                            val ok = TdBridgeExtras.toggleStickerSet(td, set.id, false)
                                                            if (ok) {
                                                                installedStickers = installedStickers.filterNot { it.id == set.id }
                                                                onToast("Removed ${set.title}")
                                                            }
                                                        }
                                                    }
                                                }) {
                                                    Icon(Icons.Rounded.DeleteOutline, "Remove", tint = MaterialTheme.colorScheme.error)
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        SettingsSubRoute.PRIVACY -> {
                            var confirmSensitive by remember { mutableStateOf(prefs.confirmSensitive) }
                            SettingsSectionHeader("Security")
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                ExpressiveSettingRow(
                                    title = "Passcode lock",
                                    subtitle = if (passcodePin.isNotEmpty()) "PIN enabled · tap to change or remove" else "Protect pixelGram on launch",
                                    shape = PixelRadii.groupedRowShape(0, 2),
                                    trailing = {
                                        Text(
                                            if (passcodePin.isNotEmpty()) "On" else "Off",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (passcodePin.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    },
                                    onClick = { showPasscodeDialog = true }
                                )
                                ExpressiveSettingRow(
                                    title = "Confirm sensitive actions",
                                    subtitle = "Ask before security changes",
                                    shape = PixelRadii.groupedRowShape(1, 2),
                                    trailing = {
                                        Switch(
                                            checked = confirmSensitive,
                                            onCheckedChange = {
                                                confirmSensitive = it
                                                prefs.confirmSensitive = it
                                            }
                                        )
                                    },
                                    onClick = {
                                        confirmSensitive = !confirmSensitive
                                        prefs.confirmSensitive = confirmSensitive
                                    }
                                )
                            }

                            Spacer(Modifier.height(18.dp))
                            SettingsSectionHeader("Privacy Rules (Live TDLib · Tap to cycle)")
                            if (loadingPrivacy) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                                }
                            } else {
                                val pRows = listOf(
                                    Triple("phone", "Phone number", privacyRules.phoneNumber),
                                    Triple("status", "Last seen & online", privacyRules.lastSeen),
                                    Triple("photo", "Profile photos", privacyRules.profilePhotos),
                                    Triple("calls", "Calls", privacyRules.calls)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    pRows.forEachIndexed { idx, (key, label, value) ->
                                        val allowSet = privacyRules.allowUsers[key].orEmpty()
                                        val restrictSet = privacyRules.restrictUsers[key].orEmpty()
                                        val excSummary = buildString {
                                            if (allowSet.isNotEmpty()) append("Allow: ${allowSet.size}")
                                            if (restrictSet.isNotEmpty()) {
                                                if (isNotEmpty()) append(" · ")
                                                append("Never: ${restrictSet.size}")
                                            }
                                            if (isEmpty()) append("Tap row to cycle · Exceptions from chats")
                                        }
                                        ExpressiveSettingRow(
                                            title = label,
                                            subtitle = excSummary,
                                            shape = PixelRadii.groupedRowShape(idx, pRows.size),
                                            trailing = {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        text = value,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontWeight = FontWeight.Medium,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    TextButton(onClick = { editingExceptionKey = key to label }) {
                                                        Text("Exceptions", style = MaterialTheme.typography.labelSmall)
                                                    }
                                                }
                                            },
                                            onClick = {
                                                val next = nextPrivacyLevel(value)
                                                scope.launch {
                                                    val ok = if (onSetPrivacyRuleWithExceptions != null) {
                                                        onSetPrivacyRuleWithExceptions(key, next, allowSet, restrictSet)
                                                    } else {
                                                        onSetPrivacyRule(key, next)
                                                    }
                                                    if (ok) {
                                                        privacyRules = when (key) {
                                                            "phone" -> privacyRules.copy(phoneNumber = next)
                                                            "status" -> privacyRules.copy(lastSeen = next)
                                                            "photo" -> privacyRules.copy(profilePhotos = next)
                                                            else -> privacyRules.copy(calls = next)
                                                        }
                                                        onToast("$label set to $next")
                                                    } else {
                                                        onToast("Could not update $label")
                                                    }
                                                }
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(18.dp))
                            SettingsSectionHeader("Active Devices (Live TDLib)")
                            if (loadingSessions) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 18.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 2.5.dp)
                                }
                            } else if (sessions.isEmpty()) {
                                ExpressiveSettingRow(
                                    title = "No active sessions returned",
                                    subtitle = "Tap refresh above to query TDLib",
                                    icon = Icons.Rounded.Devices,
                                    shape = PixelRadii.groupedRowShape(0, 1)
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    sessions.forEachIndexed { idx, s ->
                                        ExpressiveSettingRow(
                                            title = buildString {
                                                append(s.deviceModel)
                                                if (s.isCurrent) append(" · This device")
                                            },
                                            subtitle = "${s.appName} · ${s.location.ifBlank { s.platform }}",
                                            icon = Icons.Rounded.Devices,
                                            shape = PixelRadii.groupedRowShape(idx, sessions.size),
                                            trailing = if (!s.isCurrent) {
                                                {
                                                    TextButton(
                                                        onClick = {
                                                            scope.launch {
                                                                val ok = onTerminateSession(s.id)
                                                                if (ok) {
                                                                    sessions = sessions.filterNot { it.id == s.id }
                                                                    onToast("Terminated ${s.deviceModel}")
                                                                } else {
                                                                    onToast("Could not terminate session")
                                                                }
                                                            }
                                                        }
                                                    ) {
                                                        Text("End", color = MaterialTheme.colorScheme.error)
                                                    }
                                                }
                                            } else null
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(18.dp))
                            SettingsSectionHeader("Secret Vault")
                            ExpressiveSettingRow(
                                title = "Secret Vault PIN",
                                subtitle = if (vaultPin.isNotEmpty()) {
                                    "Active · Long-press the pixelGram title or enter PIN in Search"
                                } else {
                                    "Set a separate PIN for your private chat vault"
                                },
                                icon = Icons.Rounded.Lock,
                                shape = PixelRadii.groupedRowShape(0, 1),
                                trailing = {
                                    Text(
                                        if (vaultPin.isNotEmpty()) "Set" else "Off",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (vaultPin.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                onClick = { showVaultPinSetupDialog = true }
                            )
                        }

                        SettingsSubRoute.NOTIFICATIONS -> {
                            SettingsSectionHeader("Device Notifications")
                            ExpressiveSettingRow(
                                title = "Android OS Notifications",
                                subtitle = "Show MessagingStyle alerts with direct reply",
                                icon = Icons.Rounded.Notifications,
                                shape = PixelRadii.groupedRowShape(0, 1),
                                trailing = {
                                    Switch(
                                        checked = osNotifs,
                                        onCheckedChange = {
                                            osNotifs = it
                                            prefs.osNotificationsEnabled = it
                                        }
                                    )
                                },
                                onClick = {
                                    osNotifs = !osNotifs
                                    prefs.osNotificationsEnabled = osNotifs
                                }
                            )
                            Spacer(Modifier.height(14.dp))
                            var showBadge by remember { mutableStateOf(prefs.showBadgeIcon) }
                            var includeMuted by remember { mutableStateOf(prefs.includeMutedChats) }
                            SettingsSectionHeader("Telegram Scopes (Live TDLib)")
                            if (loadingNotifs) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    ExpressiveSettingRow(
                                        title = "Private Chats",
                                        shape = PixelRadii.groupedRowShape(0, 3),
                                        trailing = {
                                            Switch(
                                                checked = notifScopes.privateChats,
                                                onCheckedChange = { enabled ->
                                                    notifScopes = notifScopes.copy(privateChats = enabled)
                                                    scope.launch { onSetNotificationScope("private", enabled) }
                                                }
                                            )
                                        },
                                        onClick = {
                                            val next = !notifScopes.privateChats
                                            notifScopes = notifScopes.copy(privateChats = next)
                                            scope.launch { onSetNotificationScope("private", next) }
                                        }
                                    )
                                    ExpressiveSettingRow(
                                        title = "Groups",
                                        shape = PixelRadii.groupedRowShape(1, 3),
                                        trailing = {
                                            Switch(
                                                checked = notifScopes.groups,
                                                onCheckedChange = { enabled ->
                                                    notifScopes = notifScopes.copy(groups = enabled)
                                                    scope.launch { onSetNotificationScope("group", enabled) }
                                                }
                                            )
                                        },
                                        onClick = {
                                            val next = !notifScopes.groups
                                            notifScopes = notifScopes.copy(groups = next)
                                            scope.launch { onSetNotificationScope("group", next) }
                                        }
                                    )
                                    ExpressiveSettingRow(
                                        title = "Channels",
                                        shape = PixelRadii.groupedRowShape(2, 3),
                                        trailing = {
                                            Switch(
                                                checked = notifScopes.channels,
                                                onCheckedChange = { enabled ->
                                                    notifScopes = notifScopes.copy(channels = enabled)
                                                    scope.launch { onSetNotificationScope("channel", enabled) }
                                                }
                                            )
                                        },
                                        onClick = {
                                            val next = !notifScopes.channels
                                            notifScopes = notifScopes.copy(channels = next)
                                            scope.launch { onSetNotificationScope("channel", next) }
                                        }
                                    )
                                }
                            }
                            Spacer(Modifier.height(18.dp))
                            SettingsSectionHeader("Badges & Counter")
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                ExpressiveSettingRow(
                                    title = "Show Badge Icon",
                                    shape = PixelRadii.groupedRowShape(0, 2),
                                    trailing = {
                                        Switch(
                                            checked = showBadge,
                                            onCheckedChange = {
                                                showBadge = it
                                                prefs.showBadgeIcon = it
                                            }
                                        )
                                    },
                                    onClick = {
                                        showBadge = !showBadge
                                        prefs.showBadgeIcon = showBadge
                                    }
                                )
                                ExpressiveSettingRow(
                                    title = "Include Muted Chats",
                                    shape = PixelRadii.groupedRowShape(1, 2),
                                    trailing = {
                                        Switch(
                                            checked = includeMuted,
                                            onCheckedChange = {
                                                includeMuted = it
                                                prefs.includeMutedChats = it
                                            }
                                        )
                                    },
                                    onClick = {
                                        includeMuted = !includeMuted
                                        prefs.includeMutedChats = includeMuted
                                    }
                                )
                            }
                        }

                        SettingsSubRoute.DATA_STORAGE -> {
                            var wifi by remember { mutableStateOf(prefs.autoDownloadWifi) }
                            var mobile by remember { mutableStateOf(prefs.autoDownloadMobile) }
                            SettingsSectionHeader("Live TDLib Storage")
                            if (loadingStorage) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 18.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 2.5.dp)
                                }
                            } else {
                                val stats = storageStats
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    ExpressiveSettingRow(
                                        title = "Cached Media Files",
                                        subtitle = stats?.let { "${formatBytes(it.filesSizeBytes)} across ${it.fileCount} files" } ?: "Tap refresh to inspect",
                                        icon = Icons.Rounded.Storage,
                                        shape = PixelRadii.groupedRowShape(0, 3)
                                    )
                                    ExpressiveSettingRow(
                                        title = "TDLib Database",
                                        subtitle = stats?.let { formatBytes(it.databaseSizeBytes) } ?: "—",
                                        icon = Icons.Rounded.Storage,
                                        shape = PixelRadii.groupedRowShape(1, 3)
                                    )
                                    ExpressiveSettingRow(
                                        title = if (optimizingStorage) "Clearing local cache…" else "Clear local cache",
                                        subtitle = "Runs TDLib OptimizeStorage",
                                        icon = Icons.Rounded.DeleteSweep,
                                        shape = PixelRadii.groupedRowShape(2, 3),
                                        onClick = {
                                            if (!optimizingStorage) {
                                                scope.launch {
                                                    optimizingStorage = true
                                                    val ok = onOptimizeStorage()
                                                    storageStats = onLoadStorageStats()
                                                    optimizingStorage = false
                                                    onToast(if (ok) "TDLib cache optimized" else "Cache optimization failed")
                                                }
                                            }
                                        }
                                    )
                                }
                            }

                            Spacer(Modifier.height(18.dp))
                            SettingsSectionHeader("Auto-Download")
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                ExpressiveSettingRow(
                                    title = "Mobile data",
                                    shape = PixelRadii.groupedRowShape(0, 2),
                                    trailing = {
                                        Switch(
                                            checked = mobile,
                                            onCheckedChange = {
                                                mobile = it
                                                prefs.autoDownloadMobile = it
                                            }
                                        )
                                    },
                                    onClick = {
                                        mobile = !mobile
                                        prefs.autoDownloadMobile = mobile
                                    }
                                )
                                ExpressiveSettingRow(
                                    title = "Wi-Fi",
                                    shape = PixelRadii.groupedRowShape(1, 2),
                                    trailing = {
                                        Switch(
                                            checked = wifi,
                                            onCheckedChange = {
                                                wifi = it
                                                prefs.autoDownloadWifi = it
                                            }
                                        )
                                    },
                                    onClick = {
                                        wifi = !wifi
                                        prefs.autoDownloadWifi = wifi
                                    }
                                )
                            }
                            Spacer(Modifier.height(18.dp))
                            SettingsSectionHeader("Settings Backup & Restore")
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                ExpressiveSettingRow(
                                    title = "Export settings backup (JSON)",
                                    subtitle = "Save theme, preferences & hidden chats list",
                                    icon = Icons.Rounded.Backup,
                                    shape = PixelRadii.groupedRowShape(0, 2),
                                    onClick = { exportBackupLauncher.launch("pixelgram-backup.json") }
                                )
                                ExpressiveSettingRow(
                                    title = "Restore settings from backup",
                                    subtitle = "Import a previously saved JSON backup",
                                    icon = Icons.Rounded.Restore,
                                    shape = PixelRadii.groupedRowShape(1, 2),
                                    onClick = { importBackupLauncher.launch(arrayOf("application/json", "*/*")) }
                                )
                            }
                        }

                        SettingsSubRoute.CHAT_FOLDERS -> {
                            SettingsSectionHeader("Cloud Telegram Folders")
                            if (liveFolders.isEmpty()) {
                                val displayFolders = if (folderNames.isEmpty()) listOf("All", "Unread") else folderNames
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    displayFolders.forEachIndexed { idx, fname ->
                                        ExpressiveSettingRow(
                                            title = fname,
                                            subtitle = "Built-in filter",
                                            icon = Icons.Rounded.Folder,
                                            shape = PixelRadii.groupedRowShape(idx, displayFolders.size)
                                        )
                                    }
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    liveFolders.forEachIndexed { idx, f ->
                                        ExpressiveSettingRow(
                                            title = f.title,
                                            subtitle = "Cloud folder #${f.id}",
                                            icon = Icons.Rounded.Folder,
                                            shape = PixelRadii.groupedRowShape(idx, liveFolders.size),
                                            trailing = {
                                                IconButton(onClick = {
                                                    if (td != null) {
                                                        scope.launch {
                                                            val ok = TdBridgeExtras.deleteFolder(td, f.id)
                                                            onToast(if (ok) "Deleted folder ${f.title}" else "Could not delete folder")
                                                        }
                                                    }
                                                }) {
                                                    Icon(Icons.Rounded.DeleteOutline, "Delete folder", tint = MaterialTheme.colorScheme.error)
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            ExpressiveSettingRow(
                                title = "Create new folder",
                                subtitle = "Add a synced cloud Telegram folder",
                                icon = Icons.Rounded.Add,
                                shape = PixelRadii.groupedRowShape(0, 1),
                                onClick = { showCreateFolderDialog = true }
                            )
                        }

                        SettingsSubRoute.POWER_SAVING -> {
                            var threshold by remember { mutableFloatStateOf(prefs.powerThreshold) }
                            var stickers by remember { mutableStateOf(prefs.animatedStickers) }
                            var autoplay by remember { mutableStateOf(prefs.autoplayVideos) }
                            SettingsSectionHeader(
                                "Battery threshold · ${if (threshold.roundToInt() == 0) "Off" else "Below ${threshold.roundToInt()}%"}"
                            )
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                                    Slider(
                                        value = threshold,
                                        onValueChange = {
                                            threshold = it
                                            prefs.powerThreshold = it
                                        },
                                        valueRange = 0f..50f,
                                        steps = 9
                                    )
                                }
                            }
                            Spacer(Modifier.height(18.dp))
                            SettingsSectionHeader("Options")
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                ExpressiveSettingRow(
                                    title = "Animated Stickers",
                                    shape = PixelRadii.groupedRowShape(0, 2),
                                    trailing = {
                                        Switch(
                                            checked = stickers,
                                            onCheckedChange = {
                                                stickers = it
                                                prefs.animatedStickers = it
                                            }
                                        )
                                    },
                                    onClick = {
                                        stickers = !stickers
                                        prefs.animatedStickers = stickers
                                    }
                                )
                                ExpressiveSettingRow(
                                    title = "Autoplay Videos",
                                    shape = PixelRadii.groupedRowShape(1, 2),
                                    trailing = {
                                        Switch(
                                            checked = autoplay,
                                            onCheckedChange = {
                                                autoplay = it
                                                prefs.autoplayVideos = it
                                            }
                                        )
                                    },
                                    onClick = {
                                        autoplay = !autoplay
                                        prefs.autoplayVideos = autoplay
                                    }
                                )
                            }
                        }

                        SettingsSubRoute.LANGUAGE -> {
                            val langs = listOf("System", "English", "Русский", "हिन्दी")
                            SettingsSectionHeader("App Language")
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                langs.forEachIndexed { idx, lang ->
                                    ExpressiveSettingRow(
                                        title = lang,
                                        shape = PixelRadii.groupedRowShape(idx, langs.size),
                                        trailing = {
                                            RadioButton(
                                                selected = selectedLanguage == lang,
                                                onClick = { onSelectLanguage(lang) }
                                            )
                                        },
                                        onClick = { onSelectLanguage(lang) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditProfileDialog) {
        val parts = meName.split(" ", limit = 2)
        var first by remember { mutableStateOf(parts.firstOrNull().orEmpty()) }
        var last by remember { mutableStateOf(parts.getOrNull(1).orEmpty()) }
        var uname by remember { mutableStateOf(meUsername) }
        var bio by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = { Text("Edit Telegram Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = first, onValueChange = { first = it }, label = { Text("First name") }, singleLine = true)
                    OutlinedTextField(value = last, onValueChange = { last = it }, label = { Text("Last name") }, singleLine = true)
                    OutlinedTextField(value = uname, onValueChange = { uname = it }, label = { Text("@username") }, singleLine = true)
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio (optional)") }, maxLines = 3)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (td != null) {
                        scope.launch {
                            if (first.isNotBlank()) TdBridgeExtras.updateProfileName(td, first, last)
                            if (uname != meUsername) TdBridgeExtras.updateUsername(td, uname)
                            if (bio.isNotBlank()) TdBridgeExtras.updateBio(td, bio)
                            onToast("Profile updated via TDLib")
                        }
                    }
                    showEditProfileDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showCreateFolderDialog) {
        var title by remember { mutableStateOf("") }
        var incContacts by remember { mutableStateOf(true) }
        var incGroups by remember { mutableStateOf(true) }
        var incChannels by remember { mutableStateOf(false) }
        var incBots by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showCreateFolderDialog = false },
            title = { Text("Create Cloud Folder") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Folder name") }, singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Include Contacts")
                        Switch(checked = incContacts, onCheckedChange = { incContacts = it })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Include Groups")
                        Switch(checked = incGroups, onCheckedChange = { incGroups = it })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Include Channels")
                        Switch(checked = incChannels, onCheckedChange = { incChannels = it })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Include Bots")
                        Switch(checked = incBots, onCheckedChange = { incBots = it })
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank() && td != null) {
                        scope.launch {
                            val ok = TdBridgeExtras.createFolder(td, title.trim(), incContacts, incGroups, incChannels, incBots)
                            onToast(if (ok) "Folder created" else "Could not create folder")
                        }
                    }
                    showCreateFolderDialog = false
                }) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateFolderDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showPasscodeDialog) {
        var pinInput by remember { mutableStateOf(passcodePin) }
        AlertDialog(
            onDismissRequest = { showPasscodeDialog = false },
            title = { Text("Passcode Lock") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Enter a 4-digit PIN to lock pixelGram on startup, or leave empty to disable.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it.filter(Char::isDigit).take(6) },
                        label = { Text("PIN (4–6 digits)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (pinInput.isEmpty() || pinInput.length >= 4) {
                            passcodePin = pinInput
                            prefs.passcodePin = pinInput
                            showPasscodeDialog = false
                            onToast(if (pinInput.isEmpty()) "Passcode lock disabled" else "Passcode lock enabled")
                        } else {
                            onToast("Enter at least 4 digits")
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasscodeDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showVaultPinSetupDialog) {
        var pinInput by remember { mutableStateOf(vaultPin) }
        AlertDialog(
            onDismissRequest = { showVaultPinSetupDialog = false },
            title = { Text("Secret Vault PIN") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Enter a 4–6 digit PIN for your Secret Vault. Long-press the pixelGram title or type this PIN in Search to unlock.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it.filter(Char::isDigit).take(6) },
                        label = { Text("Vault PIN (4–6 digits)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (pinInput.isEmpty() || pinInput.length >= 4) {
                            vaultPin = pinInput
                            prefs.vaultPin = pinInput
                            showVaultPinSetupDialog = false
                            onToast(if (pinInput.isEmpty()) "Vault PIN cleared" else "Secret Vault PIN saved")
                        } else {
                            onToast("Enter at least 4 digits")
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showVaultPinSetupDialog = false }) { Text("Cancel") }
            }
        )
    }

    editingExceptionKey?.let { (ruleKey, ruleLabel) ->
        var mode by remember(ruleKey) { mutableStateOf("allow") } // "allow" or "restrict"
        var searchTxt by remember(ruleKey) { mutableStateOf("") }
        var localAllow by remember(ruleKey) { mutableStateOf(privacyRules.allowUsers[ruleKey].orEmpty()) }
        var localRestrict by remember(ruleKey) { mutableStateOf(privacyRules.restrictUsers[ruleKey].orEmpty()) }
        val userChats = remember(allChats, searchTxt) {
            val q = searchTxt.trim()
            allChats.filter { it.userIdLong != 0L }
                .distinctBy { it.userIdLong }
                .filter { q.isEmpty() || it.name.contains(q, ignoreCase = true) }
        }
        val currentLevel = when (ruleKey) {
            "phone" -> privacyRules.phoneNumber
            "status" -> privacyRules.lastSeen
            "photo" -> privacyRules.profilePhotos
            else -> privacyRules.calls
        }

        AlertDialog(
            onDismissRequest = { editingExceptionKey = null },
            title = { Text("$ruleLabel Exceptions") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = mode == "allow",
                            onClick = { mode = "allow" },
                            label = { Text("Always Allow (${localAllow.size})") }
                        )
                        FilterChip(
                            selected = mode == "restrict",
                            onClick = { mode = "restrict" },
                            label = { Text("Never Allow (${localRestrict.size})") }
                        )
                    }
                    OutlinedTextField(
                        value = searchTxt,
                        onValueChange = { searchTxt = it },
                        placeholder = { Text("Filter chats…") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (userChats.isEmpty()) {
                        Text(
                            "No private chats found in your chat list.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyColumn(modifier = Modifier.height(260.dp)) {
                            items(userChats, key = { it.userIdLong }) { ch ->
                                val uid = ch.userIdLong
                                val checked = if (mode == "allow") uid in localAllow else uid in localRestrict
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            if (mode == "allow") {
                                                localAllow = if (checked) localAllow - uid else localAllow + uid
                                                if (!checked) localRestrict = localRestrict - uid
                                            } else {
                                                localRestrict = if (checked) localRestrict - uid else localRestrict + uid
                                                if (!checked) localAllow = localAllow - uid
                                            }
                                        }
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = { isChecked ->
                                            if (mode == "allow") {
                                                localAllow = if (isChecked) localAllow + uid else localAllow - uid
                                                if (isChecked) localRestrict = localRestrict - uid
                                            } else {
                                                localRestrict = if (isChecked) localRestrict + uid else localRestrict - uid
                                                if (isChecked) localAllow = localAllow - uid
                                            }
                                        }
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = ch.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            val ok = if (onSetPrivacyRuleWithExceptions != null) {
                                onSetPrivacyRuleWithExceptions(ruleKey, currentLevel, localAllow, localRestrict)
                            } else {
                                onSetPrivacyRule(ruleKey, currentLevel)
                            }
                            if (ok) {
                                privacyRules = privacyRules.copy(
                                    allowUsers = privacyRules.allowUsers + (ruleKey to localAllow),
                                    restrictUsers = privacyRules.restrictUsers + (ruleKey to localRestrict)
                                )
                                onToast("Saved $ruleLabel exceptions")
                                editingExceptionKey = null
                            } else {
                                onToast("Could not save exceptions")
                            }
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingExceptionKey = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 10.dp, bottom = 8.dp)
    )
}

@Composable
private fun ExpressiveSettingRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    shape: Shape = RoundedCornerShape(16.dp),
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    iconTint: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .bouncyPress(0.985f)
                        .clip(shape)
                        .clickable(onClick = onClick)
                } else {
                    Modifier.clip(shape)
                }
            ),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .padding(horizontal = 15.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                        fontWeight = FontWeight.Medium,
                        color = titleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            if (trailing != null) {
                Spacer(Modifier.width(8.dp))
                trailing()
            }
        }
    }
}
