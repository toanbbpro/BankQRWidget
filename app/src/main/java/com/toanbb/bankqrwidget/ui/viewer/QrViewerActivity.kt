package com.toanbb.bankqrwidget.ui.viewer

import android.app.KeyguardManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.toanbb.bankqrwidget.QrWidgetApp
import com.toanbb.bankqrwidget.data.BankCatalog
import com.toanbb.bankqrwidget.domain.logic.AccountFilter
import com.toanbb.bankqrwidget.domain.logic.BillSplitter
import com.toanbb.bankqrwidget.domain.qr.VietQrEncoder
import com.toanbb.bankqrwidget.ui.i18n.AppStringsResolver
import com.toanbb.bankqrwidget.ui.i18n.LocalAppStrings
import com.toanbb.bankqrwidget.ui.settings.MainActivity
import com.toanbb.bankqrwidget.ui.theme.BankQrTokens
import com.toanbb.bankqrwidget.ui.theme.BankQrWidgetTheme

class QrViewerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as QrWidgetApp
        val settings = app.repository.getSettings()
        val strings = AppStringsResolver.resolve(settings.language)
        val viewModel = QrViewerViewModel(app.repository)
        val accountId = intent.getStringExtra(EXTRA_ACCOUNT_ID)
        val overrideLabel = intent.getStringExtra(EXTRA_OVERRIDE_LABEL)
        val fromWidget = intent.getBooleanExtra(EXTRA_FROM_WIDGET, false)
        val initialState = viewModel.loadAccount(accountId, overrideLabel)

        val closePopup: () -> Unit = {
            if (fromWidget) finishAndRemoveTask() else finish()
        }

        if (initialState.autoMaxBrightness) {
            window.attributes = window.attributes.apply {
                screenBrightness = 1.0f
            }
        }
        if (initialState.keepScreenOn) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        if (settings.showQrOnLockScreen) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                setShowWhenLocked(true)
                setTurnScreenOn(true)
            } else {
                @Suppress("DEPRECATION")
                window.addFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                )
            }
        }

        val openEditAccount: (String) -> Unit = { id ->
            val editIntent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(MainActivity.EXTRA_EDIT_ACCOUNT_ID, id)
            }
            startActivity(editIntent)
            closePopup()
        }

        setContent {
            BankQrWidgetTheme(
                themeMode = settings.themeMode,
                language = settings.language,
                syncSystemBars = false
            ) {
                var state by remember { mutableStateOf(initialState) }
                QrViewerPopup(
                    state = state,
                    viewModel = viewModel,
                    imageLoader = { path -> app.imageStore.loadBitmap(path) },
                    bankLogoLoader = { assetPath ->
                        val bank = BankCatalog.banks.firstOrNull { it.logoAssetPath == assetPath }
                        app.bankLogoLoader.loadLogo(bank)
                    },
                    onCopyAccount = { number ->
                        copyToClipboard(number, strings.copiedToast(number), strings.accountNumberLabel)
                    },
                    onPresetsChanged = {
                        state = viewModel.loadAccount(accountId, overrideLabel)
                    },
                    onEditAccount = { id ->
                        val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
                        if (keyguardManager?.isKeyguardLocked == true) {
                            keyguardManager.requestDismissKeyguard(
                                this,
                                object : KeyguardManager.KeyguardDismissCallback() {
                                    override fun onDismissSucceeded() {
                                        openEditAccount(id)
                                    }
                                }
                            )
                        } else {
                            openEditAccount(id)
                        }
                    },
                    onDismiss = closePopup
                )
            }
        }
    }

    private fun copyToClipboard(accountNumber: String, toastMessage: String, label: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, accountNumber))
        Toast.makeText(this, toastMessage, Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val EXTRA_ACCOUNT_ID = "extra_account_id"
        const val EXTRA_OVERRIDE_LABEL = "extra_override_label"
        const val EXTRA_FROM_WIDGET = "extra_from_widget"
        const val EXTRA_FROM_LOCK_SCREEN = "extra_from_lock_screen"
    }
}

@Composable
private fun QrViewerPopup(
    state: QrViewerUiState,
    viewModel: QrViewerViewModel,
    imageLoader: (String) -> Bitmap?,
    bankLogoLoader: (String) -> Bitmap?,
    onCopyAccount: (String) -> Unit,
    onPresetsChanged: () -> Unit,
    onEditAccount: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current

    var activeAmountText by remember(state.accountId) { mutableStateOf("") }
    var activeNote by remember(state.accountId) { mutableStateOf<String?>(null) }
    var showSplitDialog by remember { mutableStateOf(false) }

    val activeAmount = BillSplitter.parseAmount(activeAmountText)

    val dynamicPayload = remember(state.bankBin, state.accountNumber, activeAmount, activeNote) {
        if (state.canGenerateDynamicQr && (activeAmount != null || !activeNote.isNullOrBlank())) {
            viewModel.buildPayloadWithAmount(state, activeAmount, activeNote)
        } else {
            null
        }
    }

    val effectiveContent = remember(state.content, dynamicPayload) {
        if (dynamicPayload != null) {
            QrDisplayContent.GeneratedQr(dynamicPayload)
        } else {
            state.content
        }
    }

    val displayBank = when (state.bankName) {
        "Ảnh QR đã lưu" -> strings.savedImageSubtitle
        "Mã QR đã quét" -> strings.scannedQrSubtitle
        else -> state.bankName
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.58f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val bankLogo = remember(state.bankLogoAssetPath) {
                    state.bankLogoAssetPath?.let(bankLogoLoader)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (bankLogo != null) {
                            Image(
                                bitmap = bankLogo.asImageBitmap(),
                                contentDescription = state.bankName,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                        }
                        Column {
                            Text(
                                text = state.title.ifBlank { "QR" },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (displayBank.isNotBlank()) {
                                Text(
                                    text = displayBank,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = strings.closeAction,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (state.found && state.canGenerateDynamicQr &&
                    (state.presets.isNotEmpty() || activeAmount != null || !activeNote.isNullOrBlank())
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (activeAmount != null || !activeNote.isNullOrBlank()) {
                            FilterChip(
                                selected = false,
                                onClick = {
                                    activeAmountText = ""
                                    activeNote = null
                                },
                                label = { Text(strings.resetStaticQrChipLabel, maxLines = 1) }
                            )
                        }
                        state.presets.forEach { preset ->
                            val isSelected = activeAmount == preset.amountVnd &&
                                (activeNote ?: "") == preset.note
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    if (isSelected) {
                                        activeAmountText = ""
                                        activeNote = null
                                    } else {
                                        activeAmountText = preset.amountVnd.toString()
                                        activeNote = preset.note.takeIf { it.isNotBlank() }
                                    }
                                },
                                label = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(preset.label, maxLines = 1)
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = strings.deletePresetDesc(preset.label),
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clickable {
                                                    state.accountId?.let { accId ->
                                                        if (viewModel.deletePreset(accId, preset.id)) {
                                                            if (isSelected) {
                                                                activeAmountText = ""
                                                                activeNote = null
                                                            }
                                                            onPresetsChanged()
                                                        }
                                                    }
                                                }
                                        )
                                    }
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                val content = effectiveContent
                if (!state.found || content == null) {
                    Text(
                        text = state.errorMessage ?: strings.qrCannotDisplay,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 32.dp)
                    )
                } else {
                    val bitmap = remember(content) {
                        when (content) {
                            is QrDisplayContent.GeneratedQr -> QrBitmapHelper.renderPayloadToBitmap(content.payload, 720, 2)
                            is QrDisplayContent.SavedQrImage -> imageLoader(content.imagePath)
                        }
                    }

                    if (bitmap != null) {
                        // QR quiet zone always sits on pure white paper for reliable scanner recognition in dark mode
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(BankQrTokens.QrPaperBackground)
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = strings.qrContentDesc(state.title.ifBlank { "QR" }),
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        }
                    } else {
                        Text(
                            text = strings.qrImageLoadError,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(vertical = 32.dp)
                        )
                    }

                    val amountText = activeAmount?.let { BillSplitter.formatVnd(it) }

                    if (state.accountHolder.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = state.accountHolder.uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (!state.accountNumber.isNullOrBlank()) {
                        var revealFullAccount by remember(state.accountId, state.maskAccountNumber) {
                            mutableStateOf(!state.maskAccountNumber)
                        }
                        val shownAccountNumber = if (revealFullAccount) {
                            state.accountNumber
                        } else {
                            AccountFilter.maskAccountNumber(state.accountNumber)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = shownAccountNumber,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            if (state.maskAccountNumber) {
                                IconButton(
                                    onClick = { revealFullAccount = !revealFullAccount },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = if (revealFullAccount) {
                                            Icons.Default.VisibilityOff
                                        } else {
                                            Icons.Default.Visibility
                                        },
                                        contentDescription = if (revealFullAccount) {
                                            strings.hideAccountDesc
                                        } else {
                                            strings.revealAccountDesc
                                        },
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (state.canGenerateDynamicQr) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = activeAmountText,
                                onValueChange = { raw ->
                                    activeAmountText = raw.filter { it.isDigit() }.take(11)
                                },
                                placeholder = {
                                    Text(
                                        text = strings.inlineAmountPlaceholder,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                trailingIcon = if (activeAmountText.isNotEmpty()) {
                                    {
                                        IconButton(onClick = { activeAmountText = "" }) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = strings.resetStaticQrChipLabel,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                } else null,
                                supportingText = if (amountText != null || !activeNote.isNullOrBlank()) {
                                    {
                                        val summary = listOfNotNull(amountText, activeNote).joinToString(" · ")
                                        Text(summary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                } else null,
                                modifier = Modifier.weight(1f)
                            )

                            OutlinedButton(
                                onClick = { showSplitDialog = true },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp)
                            ) {
                                Text(strings.splitMoneyBtnLabel, maxLines = 1)
                            }
                        }
                    }

                    if (!state.accountNumber.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onCopyAccount(state.accountNumber) },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(strings.copyAccountBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            if (state.isEditableManual && state.accountId != null) {
                                OutlinedButton(
                                    onClick = { onEditAccount(state.accountId) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(strings.editBtn, maxLines = 1)
                                }
                            }
                        }
                    }

                    if (bitmap != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val card = QrCardExportHelper.renderCardBitmap(
                                        qrBitmap = bitmap,
                                        bankLogo = bankLogo,
                                        title = state.title,
                                        bankName = displayBank,
                                        accountNumber = state.accountNumber,
                                        accountHolder = state.accountHolder,
                                        amountText = amountText,
                                        noteText = activeNote
                                    )
                                    val ok = QrCardExportHelper.shareCard(
                                        context = context,
                                        bitmap = card,
                                        fileNamePrefix = state.title,
                                        chooserTitle = strings.shareQrBtn
                                    )
                                    card.recycle()
                                    if (!ok) {
                                        Toast.makeText(context, strings.qrExportErrorMsg, Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.shareQrBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = {
                                    val card = QrCardExportHelper.renderCardBitmap(
                                        qrBitmap = bitmap,
                                        bankLogo = bankLogo,
                                        title = state.title,
                                        bankName = displayBank,
                                        accountNumber = state.accountNumber,
                                        accountHolder = state.accountHolder,
                                        amountText = amountText,
                                        noteText = activeNote
                                    )
                                    val ok = QrCardExportHelper.saveToGallery(
                                        context = context,
                                        bitmap = card,
                                        fileNamePrefix = state.title
                                    )
                                    card.recycle()
                                    Toast.makeText(
                                        context,
                                        if (ok) strings.qrImageSavedMsg else strings.qrExportErrorMsg,
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.saveQrImageBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.closeAction)
                }
            }
        }
    }

    if (showSplitDialog) {
        DynamicQrDialog(
            initialAmount = activeAmount,
            initialNote = activeNote.orEmpty(),
            initialSplitEnabled = true,
            onSavePreset = { label, amount, note ->
                val accId = state.accountId ?: return@DynamicQrDialog
                if (viewModel.savePreset(accId, label, amount, note) != null) {
                    Toast.makeText(context, strings.presetSavedMsg, Toast.LENGTH_SHORT).show()
                    onPresetsChanged()
                }
            },
            onApply = { amount, note ->
                activeAmountText = amount?.toString().orEmpty()
                activeNote = note?.takeIf { it.isNotBlank() }
                showSplitDialog = false
            },
            onReset = {
                activeAmountText = ""
                activeNote = null
                showSplitDialog = false
            },
            onDismiss = { showSplitDialog = false }
        )
    }
}

@Composable
private fun DynamicQrDialog(
    initialAmount: Long?,
    initialNote: String,
    initialSplitEnabled: Boolean = true,
    onSavePreset: (label: String, amountVnd: Long, note: String) -> Unit,
    onApply: (amountVnd: Long?, note: String?) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    var amountInput by remember { mutableStateOf(initialAmount?.toString().orEmpty()) }
    var splitEnabled by remember(initialSplitEnabled) { mutableStateOf(initialSplitEnabled) }
    var peopleCount by remember { mutableIntStateOf(2) }
    var roundUpThousand by remember(initialSplitEnabled) { mutableStateOf(initialSplitEnabled) }
    var noteInput by remember { mutableStateOf(initialNote) }
    var presetLabel by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val parsedTotal = BillSplitter.parseAmount(amountInput)
    val computedAmount = parsedTotal?.let {
        if (splitEnabled && peopleCount > 1) BillSplitter.split(it, peopleCount, roundUpThousand) else it
    }
    val normalizedNote = remember(noteInput) { VietQrEncoder.normalizeTransferNote(noteInput) }
    val quickAmounts = listOf(50_000L to "50k", 100_000L to "100k", 200_000L to "200k", 500_000L to "500k")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.splitMoneyDialogTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = {
                        amountInput = it.filter { ch -> ch.isDigit() }.take(11)
                        validationError = null
                    },
                    label = { Text(strings.amountInputLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    isError = validationError != null,
                    supportingText = validationError?.let { msg -> { Text(msg) } },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickAmounts.forEach { (value, label) ->
                        FilterChip(
                            selected = parsedTotal == value,
                            onClick = {
                                amountInput = value.toString()
                                validationError = null
                            },
                            label = { Text(label) }
                        )
                    }
                }

                // Bill split toggle (linked with round-up toggle)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val next = !splitEnabled
                            splitEnabled = next
                            roundUpThousand = next
                            if (next && peopleCount < 2) peopleCount = 2
                        },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.billSplitPeopleLabel, style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = splitEnabled,
                        onCheckedChange = { next ->
                            splitEnabled = next
                            roundUpThousand = next
                            if (next && peopleCount < 2) peopleCount = 2
                        }
                    )
                }

                if (splitEnabled) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (computedAmount != null) {
                            Text(
                                text = strings.perPersonResultLabel(BillSplitter.formatVnd(computedAmount)),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (peopleCount > 2) peopleCount-- },
                                enabled = peopleCount > 2
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "-")
                            }
                            Text(
                                text = peopleCount.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            IconButton(onClick = { if (peopleCount < 50) peopleCount++ }) {
                                Icon(Icons.Default.Add, contentDescription = "+")
                            }
                        }
                    }
                }

                // Round-up switch: dimmed and OFF when splitEnabled is OFF
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = splitEnabled) { roundUpThousand = !roundUpThousand },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.roundUpThousandLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (splitEnabled) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                        }
                    )
                    Switch(
                        checked = roundUpThousand,
                        onCheckedChange = { roundUpThousand = it },
                        enabled = splitEnabled
                    )
                }

                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it.take(80) },
                    label = { Text(strings.transferNoteLabel) },
                    singleLine = true,
                    supportingText = if (normalizedNote.isNotBlank()) {
                        { Text(strings.normalizedNotePreview(normalizedNote)) }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )

                // Optional save preset
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = presetLabel,
                        onValueChange = { presetLabel = it.take(24) },
                        label = { Text(strings.presetNameLabel) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        enabled = computedAmount != null && computedAmount > 0L,
                        onClick = {
                            computedAmount?.let { onSavePreset(presetLabel, it, normalizedNote) }
                            presetLabel = ""
                        }
                    ) {
                        Text(strings.savePresetBtn)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (amountInput.isNotBlank() && computedAmount == null) {
                        validationError = strings.invalidAmountHint
                    } else if (computedAmount == null && normalizedNote.isBlank()) {
                        onReset()
                    } else {
                        onApply(computedAmount, normalizedNote)
                    }
                }
            ) {
                Text(strings.confirmAction)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancelAction)
            }
        }
    )
}
