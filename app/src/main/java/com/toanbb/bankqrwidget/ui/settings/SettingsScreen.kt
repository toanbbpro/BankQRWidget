package com.toanbb.bankqrwidget.ui.settings

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.unit.dp
import com.toanbb.bankqrwidget.BuildConfig
import com.toanbb.bankqrwidget.QrWidgetApp
import com.toanbb.bankqrwidget.R
import com.toanbb.bankqrwidget.data.BankCatalog
import com.toanbb.bankqrwidget.data.update.ApkInstaller
import com.toanbb.bankqrwidget.data.update.GitHubReleaseClient
import com.toanbb.bankqrwidget.domain.model.AppLanguage
import com.toanbb.bankqrwidget.domain.model.AppThemeMode
import com.toanbb.bankqrwidget.domain.model.BankAccount
import com.toanbb.bankqrwidget.domain.model.QrSource
import com.toanbb.bankqrwidget.domain.model.WidgetConfig
import com.toanbb.bankqrwidget.domain.update.AvailableUpdate
import com.toanbb.bankqrwidget.domain.update.UpdateCheckResult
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
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(snapshot.accounts, key = { it.id }) { account ->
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
                                                    text = subtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            IconButton(onClick = {
                                                editingAccount = account
                                                pendingDraft = null
                                                showAccountDialog = true
                                            }) {
                                                Icon(
                                                    Icons.Default.Edit,
                                                    contentDescription = strings.editDesc(account.displayName)
                                                )
                                            }
                                            IconButton(onClick = { pendingDeleteAccount = account }) {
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
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Theme Mode Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(strings.appearanceTitle, style = MaterialTheme.typography.titleMedium)
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = settings.themeMode == AppThemeMode.SYSTEM,
                                        onClick = { viewModel.updateSettings(settings.copy(themeMode = AppThemeMode.SYSTEM)) },
                                        label = { Text(strings.themeSystem) }
                                    )
                                    FilterChip(
                                        selected = settings.themeMode == AppThemeMode.LIGHT,
                                        onClick = { viewModel.updateSettings(settings.copy(themeMode = AppThemeMode.LIGHT)) },
                                        label = { Text(strings.themeLight) }
                                    )
                                    FilterChip(
                                        selected = settings.themeMode == AppThemeMode.DARK,
                                        onClick = { viewModel.updateSettings(settings.copy(themeMode = AppThemeMode.DARK)) },
                                        label = { Text(strings.themeDark) }
                                    )
                                }
                            }
                        }

                        // Language Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(strings.languageTitle, style = MaterialTheme.typography.titleMedium)
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = settings.language == AppLanguage.SYSTEM,
                                        onClick = {
                                            viewModel.updateSettings(
                                                settings.copy(language = AppLanguage.SYSTEM),
                                                refreshWidgets = true
                                            )
                                        },
                                        label = { Text(strings.langSystem) }
                                    )
                                    FilterChip(
                                        selected = settings.language == AppLanguage.VI,
                                        onClick = {
                                            viewModel.updateSettings(
                                                settings.copy(language = AppLanguage.VI),
                                                refreshWidgets = true
                                            )
                                        },
                                        label = { Text(strings.langVietnamese) }
                                    )
                                    FilterChip(
                                        selected = settings.language == AppLanguage.EN,
                                        onClick = {
                                            viewModel.updateSettings(
                                                settings.copy(language = AppLanguage.EN),
                                                refreshWidgets = true
                                            )
                                        },
                                        label = { Text(strings.langEnglish) }
                                    )
                                }
                            }
                        }

                        SettingSwitchCard(
                            title = strings.autoMaxBrightnessTitle,
                            description = strings.autoMaxBrightnessDesc,
                            checked = settings.autoMaxBrightness,
                            onCheckedChange = {
                                viewModel.updateSettings(settings.copy(autoMaxBrightness = it))
                            }
                        )

                        SettingSwitchCard(
                            title = strings.keepScreenOnTitle,
                            description = strings.keepScreenOnDesc,
                            checked = settings.keepScreenOn,
                            onCheckedChange = {
                                viewModel.updateSettings(settings.copy(keepScreenOn = it))
                            }
                        )

                        SettingSwitchCard(
                            title = strings.autoUpdateTitle,
                            description = if (BuildConfig.ENABLE_GITHUB_APK_UPDATE) {
                                strings.autoUpdateDescAll
                            } else {
                                strings.autoUpdateDescPlay
                            },
                            checked = settings.autoCheckUpdates,
                            onCheckedChange = {
                                viewModel.updateSettings(settings.copy(autoCheckUpdates = it))
                            }
                        )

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
                                Text(strings.appUpdateCardTitle, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = strings.currentVersionLabel(currentVersionName),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (BuildConfig.ENABLE_GITHUB_APK_UPDATE) {
                                    OutlinedTextField(
                                        value = settings.githubRepo,
                                        onValueChange = { repo ->
                                            viewModel.updateSettings(settings.copy(githubRepo = repo))
                                        },
                                        label = { Text(strings.githubRepoLabel) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        text = strings.apkFormatHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        onCheckPlayUpdateFirst {
                                            if (BuildConfig.ENABLE_GITHUB_APK_UPDATE) {
                                                runGitHubCheck(showUpToDateToast = true)
                                            } else {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(strings.upToDateMsg(currentVersionName))
                                                }
                                            }
                                        }
                                    },
                                    enabled = !isCheckingUpdate,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        if (isCheckingUpdate) strings.checkingUpdate else strings.checkUpdateNow
                                    )
                                }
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
            onClick = onScanQr,
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text(scanLabel, maxLines = 1)
        }
        FilledTonalButton(
            onClick = onImportImage,
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text(importLabel, maxLines = 1)
        }
        Button(
            onClick = onAddManual,
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text(manualLabel, maxLines = 1)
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
private fun SettingSwitchCard(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}
