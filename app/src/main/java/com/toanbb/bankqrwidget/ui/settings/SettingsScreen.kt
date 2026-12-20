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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.toanbb.bankqrwidget.domain.model.BankAccount
import com.toanbb.bankqrwidget.domain.model.QrSource
import com.toanbb.bankqrwidget.domain.model.WidgetConfig
import com.toanbb.bankqrwidget.domain.update.AvailableUpdate
import com.toanbb.bankqrwidget.domain.update.UpdateCheckResult
import com.toanbb.bankqrwidget.domain.qr.VietQrParser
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

    val quickScannerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val payload = result.data?.getStringExtra(QrScannerActivity.EXTRA_SCANNED_PAYLOAD)
            if (!payload.isNullOrBlank()) {
                val source = viewModel.buildSourceFromScannedPayload(payload)
                val suggestedName = viewModel.suggestNameForPayload(payload)
                val matchedBank = BankCatalog.resolve(
                    bankBin = source.bankBin,
                    bankCode = source.bankCode,
                    hintText = payload
                )
                val notice = if (matchedBank != null) {
                    "Đã quét QR ${matchedBank.shortName} ${source.accountNumber ?: ""}".trim()
                } else {
                    "Đã quét mã QR trực tiếp"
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
                val suggestedName = viewModel.suggestNameForPayload(decodedText)
                val matchedBank = BankCatalog.resolve(
                    bankBin = source.bankBin,
                    bankCode = source.bankCode,
                    hintText = decodedText
                )
                val notice = if (matchedBank != null) {
                    "Đã trích QR từ ảnh: ${matchedBank.shortName} ${source.accountNumber ?: ""}".trim()
                } else {
                    "Đã trích xuất mã QR từ ảnh"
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
                        notice = "Đã nhập ảnh QR vào bộ nhớ ứng dụng"
                    )
                    showAccountDialog = true
                } else {
                    scope.launch { snackbarHostState.showSnackbar("Không thể đọc ảnh đã chọn") }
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

    var isCheckingUpdate by remember { mutableStateOf(false) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    var availableUpdate by remember { mutableStateOf<AvailableUpdate?>(null) }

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
                        snackbarHostState.showSnackbar("Bạn đang dùng bản mới nhất (v$currentVersionName)")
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
                message = "Bản cập nhật từ Google Play đã sẵn sàng",
                actionLabel = "Cài đặt",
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
                scope.launch { snackbarHostState.showSnackbar("Đã cập nhật widget ${updated.name}") }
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
                                0 -> "Tài khoản QR"
                                1 -> "Widget đã đặt"
                                else -> "Cài đặt chung"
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
                    label = { Text("Tài khoản") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Widgets, contentDescription = null) },
                    label = { Text("Widget") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text("Cài đặt") }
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
                                title = "Chưa có tài khoản QR nào",
                                description = "Chọn Quét QR, Nhập ảnh có QR hoặc Nhập tay ở trên để tạo tài khoản."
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
                                        is QrSource.SavedImage -> "Ảnh QR đã lưu"
                                        is QrSource.RawPayload -> {
                                            val bank = BankCatalog.resolve(
                                                bankBin = src.bankBin,
                                                bankCode = src.bankCode,
                                                hintText = "${account.displayName} ${src.payload}"
                                            )?.shortName
                                            if (bank != null) "QR quét · $bank ${src.accountNumber ?: ""}".trim() else "Mã QR đã quét"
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
                                                Icon(Icons.Default.Edit, contentDescription = "Sửa ${account.displayName}")
                                            }
                                            IconButton(onClick = { pendingDeleteAccount = account }) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = "Xóa ${account.displayName}",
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
                            title = "Chưa có widget nào trên màn hình chính",
                            description = "Nhấn giữ màn hình chính → Widget → Bank QR Widget để thêm cỡ 1×1, 1×2, 1×4 hoặc 2×2."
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
                                                text = "Cỡ ${widget.size.label} · ID #${widget.widgetId}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { editingWidget = widget }) {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription = "Tùy chỉnh ${widget.name}"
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
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SettingSwitchCard(
                            title = "Tự động tăng sáng tối đa",
                            description = "Giúp máy quét QR đọc nhanh hơn khi mở popup",
                            checked = settings.autoMaxBrightness,
                            onCheckedChange = {
                                viewModel.updateSettings(settings.copy(autoMaxBrightness = it))
                            }
                        )

                        SettingSwitchCard(
                            title = "Giữ màn hình luôn sáng",
                            description = "Không tắt màn hình khi đang hiển thị mã QR",
                            checked = settings.keepScreenOn,
                            onCheckedChange = {
                                viewModel.updateSettings(settings.copy(keepScreenOn = it))
                            }
                        )

                        SettingSwitchCard(
                            title = "Tự động kiểm tra cập nhật",
                            description = if (BuildConfig.ENABLE_GITHUB_APK_UPDATE) {
                                "Kiểm tra Google Play & GitHub Release khi mở app"
                            } else {
                                "Kiểm tra bản cập nhật mới từ Google Play khi mở app"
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
                                Text("Cập nhật ứng dụng", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Phiên bản hiện tại: v$currentVersionName",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (BuildConfig.ENABLE_GITHUB_APK_UPDATE) {
                                    OutlinedTextField(
                                        value = settings.githubRepo,
                                        onValueChange = { repo ->
                                            viewModel.updateSettings(settings.copy(githubRepo = repo))
                                        },
                                        label = { Text("GitHub Repo (owner/repo)") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        text = "Định dạng file APK release: bankqrwidget-vX.Y.Z.apk",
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
                                                    snackbarHostState.showSnackbar("Bạn đang dùng bản mới nhất (v$currentVersionName)")
                                                }
                                            }
                                        }
                                    },
                                    enabled = !isCheckingUpdate,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        if (isCheckingUpdate) "Đang kiểm tra..." else "Kiểm tra cập nhật ngay"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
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
                scope.launch { snackbarHostState.showSnackbar("Đã lưu tài khoản QR") }
            }
        )
    }

    pendingDeleteAccount?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteAccount = null },
            title = { Text("Xóa tài khoản QR?") },
            text = {
                Text("Tài khoản \"${target.displayName}\" sẽ bị xóa khỏi danh sách và gỡ khỏi các widget đang dùng nó.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteAccount(target.id)
                        pendingDeleteAccount = null
                        scope.launch { snackbarHostState.showSnackbar("Đã xóa ${target.displayName}") }
                    }
                ) {
                    Text("Xóa", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteAccount = null }) {
                    Text("Hủy")
                }
            }
        )
    }

    if (BuildConfig.ENABLE_GITHUB_APK_UPDATE) availableUpdate?.let { update ->
        AlertDialog(
            onDismissRequest = { if (!isDownloadingUpdate) availableUpdate = null },
            title = { Text("Có bản cập nhật mới ${update.version}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Tệp: ${update.apkFileName}",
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
                            text = "Đang tải: ${(downloadProgress * 100).toInt()}%",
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
                                    snackbarHostState.showSnackbar(
                                        "Vui lòng cấp quyền cài ứng dụng không rõ nguồn gốc rồi bấm lại"
                                    )
                                }
                            }.onFailure { err ->
                                snackbarHostState.showSnackbar("Tải APK thất bại: ${err.message ?: "lỗi mạng"}")
                            }
                        }
                    }
                ) {
                    Text("Tải & cài đặt")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isDownloadingUpdate,
                    onClick = { availableUpdate = null }
                ) {
                    Text("Để sau")
                }
            }
        )
    }
}

@Composable
private fun AccountQuickActionsBar(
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
            Text("Quét QR", maxLines = 1)
        }
        FilledTonalButton(
            onClick = onImportImage,
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text("Nhập ảnh", maxLines = 1)
        }
        Button(
            onClick = onAddManual,
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text("Nhập tay", maxLines = 1)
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
