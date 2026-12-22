package com.toanbb.bankqrwidget.ui.settings

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.toanbb.bankqrwidget.BuildConfig
import com.toanbb.bankqrwidget.QrWidgetApp
import com.toanbb.bankqrwidget.R
import com.toanbb.bankqrwidget.data.BackupZipManager
import com.toanbb.bankqrwidget.data.BankCatalog
import com.toanbb.bankqrwidget.data.update.ApkInstaller
import com.toanbb.bankqrwidget.data.update.GitHubReleaseClient
import com.toanbb.bankqrwidget.domain.logic.AccountFilter
import com.toanbb.bankqrwidget.domain.logic.LockScreenResolver
import com.toanbb.bankqrwidget.domain.logic.LockScreenStrategy
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.toanbb.bankqrwidget.domain.logic.BackupInvalidPasswordException
import com.toanbb.bankqrwidget.domain.logic.BackupPasswordRequiredException
import com.toanbb.bankqrwidget.domain.model.AppLanguage
import com.toanbb.bankqrwidget.domain.model.AppThemeMode
import com.toanbb.bankqrwidget.domain.model.BankAccount
import com.toanbb.bankqrwidget.domain.model.QrSource
import com.toanbb.bankqrwidget.domain.model.WidgetConfig
import com.toanbb.bankqrwidget.domain.qr.VietQrEncoder
import com.toanbb.bankqrwidget.domain.update.AvailableUpdate
import com.toanbb.bankqrwidget.domain.update.UpdateCheckResult
import com.toanbb.bankqrwidget.lockscreen.LockScreenCardNotifier
import com.toanbb.bankqrwidget.ui.i18n.LocalAppStrings
import com.toanbb.bankqrwidget.ui.onboarding.FirstLaunchOnboardingOverlay
import com.toanbb.bankqrwidget.ui.scanner.QrScannerActivity
import com.toanbb.bankqrwidget.ui.viewer.QrBitmapHelper
import com.toanbb.bankqrwidget.ui.viewer.QrViewerActivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    currentVersionName: String = "0.1.0",
    releaseClient: GitHubReleaseClient = remember { GitHubReleaseClient() },
    playUpdateReady: StateFlow<Boolean> = remember { MutableStateFlow(false) },
    requestedEditAccountId: String? = null,
    onConsumeRequestedEditAccount: () -> Unit = {},
    onCheckPlayUpdateFirst: (fallbackToGitHub: () -> Unit) -> Unit = { it() },
    onCompletePlayUpdate: () -> Unit = {},
    onInstallApk: (File) -> Boolean = { false }
) {
    val snapshot by viewModel.snapshot.collectAsState()
    val isPlayUpdateReady by playUpdateReady.collectAsState()
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val app = context.applicationContext as? QrWidgetApp
    val logoLoader = remember(app) { app?.bankLogoLoader }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingAccount by remember { mutableStateOf<BankAccount?>(null) }
    var pendingDraft by remember { mutableStateOf<AccountDraft?>(null) }
    var showAccountDialog by remember { mutableStateOf(false) }
    var pendingDeleteAccount by remember { mutableStateOf<BankAccount?>(null) }
    var editingWidget by remember { mutableStateOf<WidgetConfig?>(null) }

    var isCheckingUpdate by remember { mutableStateOf(false) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    var availableUpdate by remember { mutableStateOf<AvailableUpdate?>(null) }
    var replayGuideMode by remember { mutableStateOf(false) }
    var showAppInfoDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    fun runWithOptionalAuth(requireAuth: Boolean, action: () -> Unit) {
        val activity = context as? FragmentActivity
        if (!requireAuth || activity == null || !BiometricAuthHelper.canAuthenticate(context)) {
            action()
            return
        }
        BiometricAuthHelper.authenticate(
            activity = activity,
            title = strings.biometricPromptTitle,
            subtitle = strings.biometricPromptActionSubtitle,
            onSuccess = action
        )
    }

    fun toggleSecurityOption(enable: Boolean, apply: (Boolean) -> Unit) {
        if (!enable) {
            apply(false)
            return
        }
        val activity = context as? FragmentActivity
        if (activity == null || !BiometricAuthHelper.canAuthenticate(context)) {
            scope.launch { snackbarHostState.showSnackbar(strings.securityUnavailableMsg) }
            return
        }
        BiometricAuthHelper.authenticate(
            activity = activity,
            title = strings.biometricPromptTitle,
            subtitle = strings.biometricPromptActionSubtitle,
            onSuccess = { apply(true) },
            onError = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
        )
    }

    var showExportPasswordDialog by remember { mutableStateOf(false) }
    var pendingExportPassword by remember { mutableStateOf<String?>(null) }
    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }
    var importPasswordError by remember { mutableStateOf<String?>(null) }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        val pwd = pendingExportPassword
        pendingExportPassword = null
        if (uri != null) {
            val result = BackupZipManager.exportToUri(context, uri, snapshot, pwd)
            scope.launch {
                result.onSuccess { count ->
                    snackbarHostState.showSnackbar(strings.backupExportSuccessMsg(count))
                }.onFailure {
                    snackbarHostState.showSnackbar(strings.backupErrorMsg)
                }
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val result = BackupZipManager.importFromUri(context, uri)
            scope.launch {
                result.onSuccess { restored ->
                    viewModel.replaceSnapshot(restored)
                    snackbarHostState.showSnackbar(strings.backupImportSuccessMsg(restored.accounts.size))
                }.onFailure { err ->
                    if (err is BackupPasswordRequiredException) {
                        importPasswordError = null
                        pendingImportUri = uri
                    } else {
                        snackbarHostState.showSnackbar(strings.backupErrorMsg)
                    }
                }
            }
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.updateSettings(
                snapshot.settings.copy(lockScreenCardEnabled = true),
                refreshWidgets = true
            )
        } else {
            scope.launch {
                snackbarHostState.showSnackbar(strings.lockScreenNotifPermissionDenied)
            }
        }
    }

    val quickScannerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val payload = result.data?.getStringExtra(QrScannerActivity.EXTRA_SCANNED_PAYLOAD)
            if (!payload.isNullOrBlank()) {
                val source = viewModel.buildSourceFromScannedPayload(payload)
                val suggestedName = viewModel.suggestNameForPayload(payload, strings.suggestScannedName)
                val matchedBank = BankCatalog.resolve(
                    bankBin = source.bankBin,
                    bankCode = source.bankCode,
                    hintText = payload
                )
                val notice = if (matchedBank != null) {
                    strings.detectedBankNotice(matchedBank.shortName, source.accountNumber ?: "")
                } else {
                    strings.scannedDirectNotice
                }
                editingAccount = null
                pendingDraft = AccountDraft(
                    displayName = suggestedName,
                    source = source,
                    notice = notice
                )
                showAccountDialog = true
            }
        }
    }

    val quickPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && app != null) {
            val decodedBitmap = app.imageStore.decodeBitmapFromUri(uri)
            val decodedText = decodedBitmap?.let { QrBitmapHelper.decodeQrFromBitmap(it) }
            decodedBitmap?.recycle()

            if (!decodedText.isNullOrBlank()) {
                val source = viewModel.buildSourceFromScannedPayload(decodedText)
                val suggestedName = viewModel.suggestNameForPayload(decodedText, strings.suggestScannedName)
                val matchedBank = BankCatalog.resolve(
                    bankBin = source.bankBin,
                    bankCode = source.bankCode,
                    hintText = decodedText
                )
                val notice = if (matchedBank != null) {
                    strings.detectedBankNotice(matchedBank.shortName, source.accountNumber ?: "")
                } else {
                    strings.extractedImageNotice
                }
                editingAccount = null
                pendingDraft = AccountDraft(
                    displayName = suggestedName,
                    source = source,
                    notice = notice
                )
                showAccountDialog = true
            } else {
                val tempId = UUID.randomUUID().toString()
                val importedPath = app.imageStore.importFromUri(tempId, uri)
                if (importedPath != null) {
                    editingAccount = null
                    pendingDraft = AccountDraft(
                        displayName = "",
                        source = QrSource.SavedImage(importedPath),
                        notice = strings.savedImageNotice
                    )
                    showAccountDialog = true
                } else {
                    scope.launch { snackbarHostState.showSnackbar(strings.imageReadError) }
                }
            }
        }
    }

    LaunchedEffect(requestedEditAccountId, snapshot.accounts) {
        if (!requestedEditAccountId.isNullOrBlank()) {
            val target = snapshot.accounts.firstOrNull { it.id == requestedEditAccountId }
            if (target != null) {
                selectedTab = 0
                editingAccount = target
                pendingDraft = null
                showAccountDialog = true
            }
            onConsumeRequestedEditAccount()
        }
    }

    fun runGitHubCheck(showUpToDateToast: Boolean) {
        if (isCheckingUpdate) return
        isCheckingUpdate = true
        scope.launch {
            val result = releaseClient.checkLatestUpdate(
                githubRepo = snapshot.settings.githubRepo,
                currentVersionName = currentVersionName
            )
            isCheckingUpdate = false
            when (result) {
                is UpdateCheckResult.UpdateAvailable -> {
                    availableUpdate = result.update
                }
                is UpdateCheckResult.UpToDate -> {
                    if (showUpToDateToast) {
                        snackbarHostState.showSnackbar(strings.upToDateMsg(currentVersionName))
                    }
                }
                is UpdateCheckResult.Error -> {
                    if (showUpToDateToast) {
                        snackbarHostState.showSnackbar(result.message)
                    }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        if (snapshot.settings.autoCheckUpdates) {
            onCheckPlayUpdateFirst {
                if (BuildConfig.ENABLE_GITHUB_APK_UPDATE) {
                    runGitHubCheck(showUpToDateToast = false)
                }
            }
        }
    }

    LaunchedEffect(isPlayUpdateReady) {
        if (isPlayUpdateReady) {
            val result = snackbarHostState.showSnackbar(
                message = strings.playUpdateReadyMsg,
                actionLabel = strings.installAction,
                duration = SnackbarDuration.Indefinite
            )
            if (result == SnackbarResult.ActionPerformed) {
                onCompletePlayUpdate()
            }
        }
    }

    if (editingWidget != null) {
        WidgetEditorScreen(
            initialConfig = editingWidget!!,
            accounts = snapshot.accounts,
            allWidgets = snapshot.widgets,
            onBack = { editingWidget = null },
            onSave = { updated ->
                viewModel.saveWidgetConfig(updated)
                editingWidget = null
                scope.launch { snackbarHostState.showSnackbar(strings.widgetUpdatedMsg(updated.name)) }
            }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.app_logo),
                            contentDescription = "Logo Bank QR Widget",
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Text(
                            when (selectedTab) {
                                0 -> strings.titleAccounts
                                1 -> strings.titleWidgets
                                else -> strings.titleSettings
                            },
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.QrCode2, contentDescription = null) },
                    label = { Text(strings.tabAccounts) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Widgets, contentDescription = null) },
                    label = { Text(strings.tabWidgets) }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text(strings.tabSettings) }
                )
            }
        }
    ) { padding ->
        Crossfade(
            targetState = selectedTab,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            label = "settings_tab_crossfade"
        ) { tab ->
            when (tab) {
                0 -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        AccountQuickActionsBar(
                            scanLabel = strings.actionScanQr,
                            importLabel = strings.actionImportImage,
                            manualLabel = strings.actionManual,
                            onScanQr = {
                                quickScannerLauncher.launch(Intent(context, QrScannerActivity::class.java))
                            },
                            onImportImage = {
                                quickPhotoLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onAddManual = {
                                editingAccount = null
                                pendingDraft = null
                                showAccountDialog = true
                            }
                        )

                        if (snapshot.accounts.isEmpty()) {
                            EmptyStateView(
                                icon = Icons.Default.QrCode2,
                                title = strings.emptyAccountsTitle,
                                description = strings.emptyAccountsDesc
                            )
                        } else {
                            val categories = remember(snapshot.accounts) {
                                AccountFilter.extractCategories(snapshot.accounts)
                            }
                            val filteredAccounts = remember(snapshot.accounts, searchQuery, selectedCategory) {
                                AccountFilter.filter(
                                    accounts = snapshot.accounts,
                                    query = searchQuery,
                                    selectedCategory = selectedCategory,
                                    bankNameLookup = { acc ->
                                        logoLoader?.resolveBank(acc)?.let { "${it.shortName} ${it.fullName}" }
                                    }
                                )
                            }
                            val canReorder = searchQuery.isBlank() && selectedCategory == null

                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text(strings.searchAccountsPlaceholder, maxLines = 1) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                trailingIcon = if (searchQuery.isNotEmpty()) {
                                    {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Default.Close, contentDescription = strings.closeAction)
                                        }
                                    }
                                } else null,
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                            )

                            if (categories.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(horizontal = 16.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = selectedCategory == null,
                                        onClick = { selectedCategory = null },
                                        label = { Text(strings.allCategoriesFilter) }
                                    )
                                    categories.forEach { cat ->
                                        FilterChip(
                                            selected = selectedCategory == cat,
                                            onClick = {
                                                selectedCategory = if (selectedCategory == cat) null else cat
                                            },
                                            label = { Text(cat) }
                                        )
                                    }
                                }
                            }

                            if (filteredAccounts.isEmpty()) {
                                EmptyStateView(
                                    icon = Icons.Default.Search,
                                    title = strings.noMatchingAccountsMsg,
                                    description = ""
                                )
                            } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(filteredAccounts.size, key = { idx -> filteredAccounts[idx].id }) { index ->
                                    val account = filteredAccounts[index]
                                    val subtitle = when (val src = account.source) {
                                        is QrSource.BankAccount -> {
                                            val bank = BankCatalog.findByBin(src.bankBin)?.shortName ?: src.bankBin
                                            "$bank · ${src.accountNumber}"
                                        }
                                        is QrSource.SavedImage -> strings.savedImageSubtitle
                                        is QrSource.RawPayload -> {
                                            val bank = BankCatalog.resolve(
                                                bankBin = src.bankBin,
                                                bankCode = src.bankCode,
                                                hintText = "${account.displayName} ${src.payload}"
                                            )?.shortName
                                            if (bank != null) {
                                                "${strings.scannedQrPrefix} · $bank ${src.accountNumber ?: ""}".trim()
                                            } else {
                                                strings.scannedQrSubtitle
                                            }
                                        }
                                    }
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                val intent = Intent(context, QrViewerActivity::class.java).apply {
                                                    putExtra(QrViewerActivity.EXTRA_ACCOUNT_ID, account.id)
                                                }
                                                context.startActivity(intent)
                                            },
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surface
                                        ),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val bankLogo = remember(account.id, account.source, account.displayName) {
                                                logoLoader?.loadLogoForAccount(account)
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(Color(account.accentColorHex).copy(alpha = 0.14f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (bankLogo != null) {
                                                    Image(
                                                        bitmap = bankLogo.asImageBitmap(),
                                                        contentDescription = null,
                                                        modifier = Modifier
                                                            .size(34.dp)
                                                            .clip(CircleShape),
                                                        contentScale = ContentScale.Crop
                                                    )
                                                } else {
                                                    Icon(
                                                        imageVector = Icons.Default.QrCode2,
                                                        contentDescription = null,
                                                        tint = Color(account.accentColorHex),
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                }
                                            }
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(horizontal = 12.dp)
                                            ) {
                                                Text(
                                                    text = account.displayName,
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                                Text(
                                                    text = if (account.category.isNotBlank()) {
                                                        "$subtitle · ${account.category}"
                                                    } else {
                                                        subtitle
                                                    },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (canReorder && filteredAccounts.size > 1) {
                                                Column {
                                                    IconButton(
                                                        onClick = { viewModel.moveAccount(account.id, -1) },
                                                        enabled = index > 0,
                                                        modifier = Modifier.size(28.dp)
                                                    ) {
                                                        Icon(
                                                            Icons.Default.ArrowUpward,
                                                            contentDescription = strings.moveUpDesc,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                    IconButton(
                                                        onClick = { viewModel.moveAccount(account.id, 1) },
                                                        enabled = index < filteredAccounts.lastIndex,
                                                        modifier = Modifier.size(28.dp)
                                                    ) {
                                                        Icon(
                                                            Icons.Default.ArrowDownward,
                                                            contentDescription = strings.moveDownDesc,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            IconButton(onClick = {
                                                runWithOptionalAuth(snapshot.settings.requireAuthOnEditDelete) {
                                                    editingAccount = account
                                                    pendingDraft = null
                                                    showAccountDialog = true
                                                }
                                            }) {
                                                Icon(
                                                    Icons.Default.Edit,
                                                    contentDescription = strings.editDesc(account.displayName)
                                                )
                                            }
                                            IconButton(onClick = {
                                                runWithOptionalAuth(snapshot.settings.requireAuthOnEditDelete) {
                                                    pendingDeleteAccount = account
                                                }
                                            }) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = strings.deleteDesc(account.displayName),
                                                    tint = MaterialTheme.colorScheme.error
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

                1 -> {
                    if (snapshot.widgets.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Default.Widgets,
                            title = strings.emptyWidgetsTitle,
                            description = strings.emptyWidgetsDesc
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(snapshot.widgets, key = { it.widgetId }) { widget ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { editingWidget = widget },
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Widgets,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(horizontal = 12.dp)
                                        ) {
                                            Text(
                                                text = widget.name,
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Text(
                                                text = strings.widgetSizeAndId(widget.size.label, widget.widgetId),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { editingWidget = widget }) {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription = strings.customizeDesc(widget.name)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    val settings = snapshot.settings
                    val themeOptions = listOf(
                        AppThemeMode.SYSTEM to strings.themeSystem,
                        AppThemeMode.LIGHT to strings.themeLight,
                        AppThemeMode.DARK to strings.themeDark
                    )
                    val languageOptions = listOf(
                        AppLanguage.SYSTEM to strings.langSystem,
                        AppLanguage.VI to strings.langVietnamese,
                        AppLanguage.EN to strings.langEnglish
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Single-line Appearance & Language Dropdowns
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                SettingDropdownRow(
                                    icon = Icons.Default.Palette,
                                    label = strings.appearanceTitle,
                                    selectedValue = settings.themeMode,
                                    options = themeOptions,
                                    onSelect = { mode ->
                                        viewModel.updateSettings(settings.copy(themeMode = mode))
                                    }
                                )
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                                SettingDropdownRow(
                                    icon = Icons.Default.Translate,
                                    label = strings.languageTitle,
                                    selectedValue = settings.language,
                                    options = languageOptions,
                                    onSelect = { language ->
                                        viewModel.updateSettings(
                                            settings.copy(language = language),
                                            refreshWidgets = true
                                        )
                                    }
                                )
                            }
                        }

                        // Compact single-line switches without subtitles
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                SettingSwitchRow(
                                    title = strings.autoMaxBrightnessTitle,
                                    checked = settings.autoMaxBrightness,
                                    onCheckedChange = {
                                        viewModel.updateSettings(settings.copy(autoMaxBrightness = it))
                                    }
                                )
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                                SettingSwitchRow(
                                    title = strings.keepScreenOnTitle,
                                    checked = settings.keepScreenOn,
                                    onCheckedChange = {
                                        viewModel.updateSettings(settings.copy(keepScreenOn = it))
                                    }
                                )
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                                SettingSwitchRow(
                                    title = strings.maskAccountNumberTitle,
                                    checked = settings.maskAccountNumber,
                                    onCheckedChange = {
                                        viewModel.updateSettings(settings.copy(maskAccountNumber = it))
                                    }
                                )
                            }
                        }

                        // Lock Screen Custom Card & OEM-aware advice
                        val lockScreenAdvice = remember {
                            LockScreenResolver.detectOemAdvice(Build.MANUFACTURER, Build.VERSION.SDK_INT)
                        }
                        val lockScreenAdviceText = when (lockScreenAdvice.recommendedStrategy) {
                            LockScreenStrategy.REAL_WIDGET_LOCKSTAR -> strings.lockScreenAdviceSamsung
                            LockScreenStrategy.REAL_WIDGET_HUB -> strings.lockScreenAdvicePixelHub
                            LockScreenStrategy.CUSTOM_LOCK_CARD -> strings.lockScreenAdviceCustomCard
                        }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = strings.lockScreenCardTitle,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = lockScreenAdviceText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (lockScreenAdvice.recommendedStrategy == LockScreenStrategy.REAL_WIDGET_LOCKSTAR) {
                                        OutlinedButton(
                                            onClick = {
                                                val launchIntent = context.packageManager
                                                    .getLaunchIntentForPackage("com.samsung.android.goodlock")
                                                if (launchIntent != null) {
                                                    context.startActivity(launchIntent)
                                                } else {
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar(
                                                            strings.lockScreenGoodLockNotInstalledMsg
                                                        )
                                                    }
                                                }
                                            },
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(strings.lockScreenOpenGoodLockBtn)
                                        }
                                    }
                                }
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                                SettingSwitchRow(
                                    title = strings.lockScreenEnableCard,
                                    checked = settings.lockScreenCardEnabled,
                                    onCheckedChange = { enable ->
                                        if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                            !LockScreenCardNotifier.hasNotificationPermission(context)
                                        ) {
                                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            viewModel.updateSettings(
                                                settings.copy(lockScreenCardEnabled = enable),
                                                refreshWidgets = true
                                            )
                                        }
                                    }
                                )
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                                SettingSwitchRow(
                                    title = strings.lockScreenShowWithoutUnlock,
                                    checked = settings.showQrOnLockScreen,
                                    onCheckedChange = { allow ->
                                        viewModel.updateSettings(settings.copy(showQrOnLockScreen = allow))
                                    }
                                )
                                if (settings.lockScreenCardEnabled) {
                                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (snapshot.accounts.isEmpty()) {
                                            Text(
                                                text = strings.lockScreenNeedAccountHint,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        } else {
                                            Text(
                                                text = strings.lockScreenSelectAccountsLabel,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Row(
                                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                val effectiveSelectedIds = LockScreenResolver
                                                    .resolveCardAccounts(settings.lockScreenAccountIds, snapshot.accounts)
                                                    .map { it.id }
                                                snapshot.accounts.forEach { acc ->
                                                    val isSelected = acc.id in effectiveSelectedIds
                                                    FilterChip(
                                                        selected = isSelected,
                                                        onClick = {
                                                            val nextIds = LockScreenResolver.toggleAccountSelection(
                                                                currentIds = settings.lockScreenAccountIds,
                                                                accountId = acc.id
                                                            )
                                                            viewModel.updateSettings(
                                                                settings.copy(lockScreenAccountIds = nextIds),
                                                                refreshWidgets = true
                                                            )
                                                        },
                                                        label = { Text(acc.displayName, maxLines = 1) }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Offline ZIP Backup & Restore Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = strings.backupCardTitle,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { showExportPasswordDialog = true },
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Backup,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.backupExportBtn, maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            runWithOptionalAuth(settings.requireAuthOnRestore) {
                                                importBackupLauncher.launch(arrayOf("application/zip", "application/octet-stream"))
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Restore,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.backupImportBtn, maxLines = 1)
                                    }
                                }
                            }
                        }

                        // Security Card (3 independent biometric/passcode switches)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = strings.securityCardTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)
                                )
                                SettingSwitchRow(
                                    title = strings.securityAppOpenTitle,
                                    checked = settings.requireAuthOnAppOpen,
                                    onCheckedChange = { enable ->
                                        toggleSecurityOption(enable) {
                                            viewModel.updateSettings(settings.copy(requireAuthOnAppOpen = it))
                                        }
                                    }
                                )
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                                SettingSwitchRow(
                                    title = strings.securityEditDeleteTitle,
                                    checked = settings.requireAuthOnEditDelete,
                                    onCheckedChange = { enable ->
                                        toggleSecurityOption(enable) {
                                            viewModel.updateSettings(settings.copy(requireAuthOnEditDelete = it))
                                        }
                                    }
                                )
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                                SettingSwitchRow(
                                    title = strings.securityRestoreTitle,
                                    checked = settings.requireAuthOnRestore,
                                    onCheckedChange = { enable ->
                                        toggleSecurityOption(enable) {
                                            viewModel.updateSettings(settings.copy(requireAuthOnRestore = it))
                                        }
                                    }
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                selectedTab = 0
                                replayGuideMode = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(strings.replayGuideBtn)
                        }

                        // App Information Card (modeled on vie_lich)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = strings.appInfoCardTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Image(
                                        painter = painterResource(R.drawable.app_logo),
                                        contentDescription = "Bank QR Widget",
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(12.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Bank QR Widget",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = strings.versionShortLabel(currentVersionName),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = { showAppInfoDialog = true },
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = strings.infoBtnLabel,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = { showSupportDialog = true },
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocalCafe,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = strings.supportBtnLabel,
                                            style = MaterialTheme.typography.labelLarge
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

    if (!snapshot.settings.hasCompletedOnboarding || replayGuideMode) {
        FirstLaunchOnboardingOverlay(
            selectedLanguage = snapshot.settings.language,
            startAtGuide = replayGuideMode,
            onSelectLanguage = { lang ->
                viewModel.updateSettings(
                    snapshot.settings.copy(language = lang),
                    refreshWidgets = true
                )
            },
            onSwitchTab = { tabIndex -> selectedTab = tabIndex },
            onFinish = {
                replayGuideMode = false
                if (!snapshot.settings.hasCompletedOnboarding) {
                    viewModel.updateSettings(snapshot.settings.copy(hasCompletedOnboarding = true))
                }
            }
        )
    }

    if (showAccountDialog) {
        AccountEditorDialog(
            initial = editingAccount,
            initialDraft = pendingDraft,
            viewModel = viewModel,
            onDismiss = {
                showAccountDialog = false
                pendingDraft = null
            },
            onSaved = {
                showAccountDialog = false
                pendingDraft = null
                scope.launch { snackbarHostState.showSnackbar(strings.accountSavedMsg) }
            }
        )
    }

    if (showExportPasswordDialog) {
        var exportPassword by remember { mutableStateOf("") }
        var confirmPassword by remember { mutableStateOf("") }
        var showPassword by remember { mutableStateOf(false) }
        var passwordError by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showExportPasswordDialog = false },
            title = { Text(strings.backupEncryptDialogTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = exportPassword,
                        onValueChange = {
                            exportPassword = it
                            passwordError = null
                        },
                        label = { Text(strings.backupEncryptPasswordHint) },
                        singleLine = true,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (exportPassword.isNotEmpty()) {
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                passwordError = null
                            },
                            label = { Text(strings.backupEncryptConfirmHint) },
                            singleLine = true,
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    passwordError?.let { err ->
                        Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (exportPassword.isNotEmpty() && exportPassword != confirmPassword) {
                            passwordError = strings.backupPasswordMismatchMsg
                        } else {
                            pendingExportPassword = exportPassword.ifEmpty { null }
                            showExportPasswordDialog = false
                            exportBackupLauncher.launch("bankqrwidget-backup.zip")
                        }
                    }
                ) {
                    Text(strings.backupEncryptExportAction)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportPasswordDialog = false }) {
                    Text(strings.cancelAction)
                }
            }
        )
    }

    pendingImportUri?.let { targetUri ->
        var decryptPassword by remember { mutableStateOf("") }
        var showDecryptPassword by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = {
                pendingImportUri = null
                importPasswordError = null
            },
            title = { Text(strings.backupDecryptDialogTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.backupDecryptHint, style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = decryptPassword,
                        onValueChange = {
                            decryptPassword = it
                            importPasswordError = null
                        },
                        label = { Text(strings.backupDecryptDialogTitle) },
                        singleLine = true,
                        visualTransformation = if (showDecryptPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { showDecryptPassword = !showDecryptPassword }) {
                                Icon(
                                    imageVector = if (showDecryptPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    importPasswordError?.let { err ->
                        Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = decryptPassword.isNotEmpty(),
                    onClick = {
                        val result = BackupZipManager.importFromUri(context, targetUri, decryptPassword)
                        result.onSuccess { restored ->
                            pendingImportUri = null
                            importPasswordError = null
                            viewModel.replaceSnapshot(restored)
                            scope.launch {
                                snackbarHostState.showSnackbar(strings.backupImportSuccessMsg(restored.accounts.size))
                            }
                        }.onFailure { err ->
                            if (err is BackupInvalidPasswordException || err is BackupPasswordRequiredException) {
                                importPasswordError = strings.backupWrongPasswordMsg
                            } else {
                                pendingImportUri = null
                                importPasswordError = null
                                scope.launch { snackbarHostState.showSnackbar(strings.backupErrorMsg) }
                            }
                        }
                    }
                ) {
                    Text(strings.backupDecryptAction)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pendingImportUri = null
                        importPasswordError = null
                    }
                ) {
                    Text(strings.cancelAction)
                }
            }
        )
    }

    pendingDeleteAccount?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteAccount = null },
            title = { Text(strings.deleteAccountTitle) },
            text = {
                Text(strings.deleteAccountBody(target.displayName))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteAccount(target.id)
                        pendingDeleteAccount = null
                        scope.launch { snackbarHostState.showSnackbar(strings.accountDeletedMsg(target.displayName)) }
                    }
                ) {
                    Text(strings.deleteAction, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteAccount = null }) {
                    Text(strings.cancelAction)
                }
            }
        )
    }

    if (showAppInfoDialog) {
        val settings = snapshot.settings
        AppInfoDialog(
            appName = "Bank QR Widget",
            tagline = strings.appTagline,
            versionText = strings.versionShortLabel(currentVersionName),
            authorLabel = strings.authorLabel,
            emailLabel = strings.emailLabel,
            websiteLabel = strings.websiteLabel,
            privacyPolicyLabel = strings.privacyPolicyLabel,
            closeLabel = strings.closeAction,
            showGithubRepoConfig = BuildConfig.ENABLE_GITHUB_APK_UPDATE,
            githubRepo = settings.githubRepo,
            githubRepoLabel = strings.githubRepoLabel,
            apkFormatHint = strings.apkFormatHint,
            onGithubRepoChange = { repo ->
                viewModel.updateSettings(settings.copy(githubRepo = repo))
            },
            onOpenUrl = { url ->
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                }
            },
            onDismiss = { showAppInfoDialog = false }
        )
    }

    if (showSupportDialog) {
        SupportAuthorDialog(
            title = strings.supportDialogTitle,
            description = strings.supportDialogDesc,
            copyLabel = strings.copyAccountLabel("91196797979"),
            closeLabel = strings.closeAction,
            onCopyAccount = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                clipboard?.setPrimaryClip(ClipData.newPlainText("account_number", "91196797979"))
                showSupportDialog = false
                scope.launch {
                    snackbarHostState.showSnackbar(strings.copiedToast("91196797979"))
                }
            },
            onDismiss = { showSupportDialog = false }
        )
    }

    if (BuildConfig.ENABLE_GITHUB_APK_UPDATE) availableUpdate?.let { update ->
        AlertDialog(
            onDismissRequest = { if (!isDownloadingUpdate) availableUpdate = null },
            title = { Text(strings.newUpdateTitle(update.version.toString())) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.updateFileLabel(update.apkFileName),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (update.releaseNotes.isNotBlank()) {
                        Text(
                            text = update.releaseNotes,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    if (isDownloadingUpdate) {
                        LinearProgressIndicator(
                            progress = { downloadProgress },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = strings.downloadingProgress((downloadProgress * 100).toInt()),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isDownloadingUpdate,
                    onClick = {
                        isDownloadingUpdate = true
                        downloadProgress = 0f
                        scope.launch {
                            val targetFile = File(ApkInstaller.updateCacheDir(context), update.apkFileName)
                            val result = releaseClient.downloadApk(
                                downloadUrl = update.downloadUrl,
                                destinationFile = targetFile,
                                onProgress = { progress -> downloadProgress = progress }
                            )
                            isDownloadingUpdate = false
                            result.onSuccess { file ->
                                availableUpdate = null
                                val launched = onInstallApk(file)
                                if (!launched) {
                                    snackbarHostState.showSnackbar(strings.installPermissionHint)
                                }
                            }.onFailure { err ->
                                snackbarHostState.showSnackbar(strings.downloadFailedMsg(err.message ?: "network"))
                            }
                        }
                    }
                ) {
                    Text(strings.downloadAndInstall)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isDownloadingUpdate,
                    onClick = { availableUpdate = null }
                ) {
                    Text(strings.laterAction)
                }
            }
        )
    }
}

@Composable
private fun AccountQuickActionsBar(
    scanLabel: String,
    importLabel: String,
    manualLabel: String,
    onScanQr: () -> Unit,
    onImportImage: () -> Unit,
    onAddManual: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilledTonalButton(
            onClick = onAddManual,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = manualLabel,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
        FilledTonalButton(
            onClick = onImportImage,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
        ) {
            Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = importLabel,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
        Button(
            onClick = onScanQr,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
        ) {
            Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = scanLabel,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmptyStateView(
    icon: ImageVector,
    title: String,
    description: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun <T> SettingDropdownRow(
    icon: ImageVector,
    label: String,
    selectedValue: T,
    options: List<Pair<T, String>>,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.first == selectedValue }?.second.orEmpty()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable { expanded = true }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium
            )
        }

        Box {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { (value, optionLabel) ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = optionLabel,
                                fontWeight = if (value == selectedValue) {
                                    FontWeight.SemiBold
                                } else {
                                    FontWeight.Normal
                                },
                                color = if (value == selectedValue) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        },
                        onClick = {
                            expanded = false
                            onSelect(value)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun AppInfoDialog(
    appName: String,
    tagline: String,
    versionText: String,
    authorLabel: String,
    emailLabel: String,
    websiteLabel: String,
    privacyPolicyLabel: String,
    closeLabel: String,
    showGithubRepoConfig: Boolean,
    githubRepo: String,
    githubRepoLabel: String,
    apkFormatHint: String,
    onGithubRepoChange: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.app_logo),
                    contentDescription = appName,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(14.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = appName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = versionText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = tagline,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenUrl("https://www.facebook.com/toanbb.pro/") }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = authorLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        textDecoration = TextDecoration.Underline
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                onOpenUrl("mailto:toanbb.dev@gmail.com?subject=Bank%20QR%20Widget")
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = emailLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            textDecoration = TextDecoration.Underline
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenUrl("https://toanbbpro.github.io/BankQRWidget/") }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = websiteLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            textDecoration = TextDecoration.Underline
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            onOpenUrl("https://toanbbpro.github.io/BankQRWidget/privacy.html")
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = privacyPolicyLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        textDecoration = TextDecoration.Underline
                    )
                }

                if (showGithubRepoConfig) {
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = githubRepo,
                        onValueChange = onGithubRepoChange,
                        label = { Text(githubRepoLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = apkFormatHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(closeLabel, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun SupportAuthorDialog(
    title: String,
    description: String,
    copyLabel: String,
    closeLabel: String,
    onCopyAccount: () -> Unit,
    onDismiss: () -> Unit
) {
    val qrBitmap = remember {
        val payload = VietQrEncoder.buildStaticPayload("970423", "91196797979")
        QrBitmapHelper.renderPayloadToBitmap(payload, sizePx = 560, margin = 2)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LocalCafe,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .size(216.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "TPBank 91196797979",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
                Text(
                    text = "TPBank · 91196797979\nLE THANH TOAN",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = onCopyAccount,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(copyLabel)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(closeLabel, fontWeight = FontWeight.Bold)
            }
        }
    )
}
