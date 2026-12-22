package com.toanbb.bankqrwidget.ui.settings

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.toanbb.bankqrwidget.QrWidgetApp
import com.toanbb.bankqrwidget.data.BankBrandColors
import com.toanbb.bankqrwidget.data.BankCatalog
import com.toanbb.bankqrwidget.domain.logic.ValidationResult
import com.toanbb.bankqrwidget.domain.model.BankAccount
import com.toanbb.bankqrwidget.domain.model.QrSource
import com.toanbb.bankqrwidget.domain.qr.VietQrEncoder
import com.toanbb.bankqrwidget.domain.qr.VietQrParser
import com.toanbb.bankqrwidget.ui.i18n.LocalAppStrings
import com.toanbb.bankqrwidget.ui.scanner.QrScannerActivity
import com.toanbb.bankqrwidget.ui.theme.BankQrTokens
import com.toanbb.bankqrwidget.ui.theme.NamedColorPresets
import com.toanbb.bankqrwidget.ui.viewer.QrBitmapHelper
import java.util.UUID

private enum class AccountMode {
    BANK_INFO,
    SAVED_IMAGE,
    RAW_QR
}

data class AccountDraft(
    val displayName: String = "",
    val source: QrSource,
    val notice: String? = null
)

@Composable
fun AccountEditorDialog(
    initial: BankAccount?,
    initialDraft: AccountDraft? = null,
    viewModel: SettingsViewModel,
    onDismiss: () -> Unit,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as QrWidgetApp
    val strings = LocalAppStrings.current
    val tempId = remember(initial?.id) { initial?.id ?: UUID.randomUUID().toString() }

    val effectiveSource = initial?.source ?: initialDraft?.source
    var displayName by remember {
        mutableStateOf(initial?.displayName ?: initialDraft?.displayName ?: "")
    }
    var accentColor by remember {
        val defaultOrBrand = initial?.accentColorHex ?: run {
            val draftBank = initialDraft?.source as? QrSource.BankAccount
            val draftRaw = initialDraft?.source as? QrSource.RawPayload
            BankBrandColors.findColorHex(draftRaw?.bankCode, draftBank?.bankBin ?: draftRaw?.bankBin)
                ?: BankAccount.DEFAULT_ACCENT_COLOR
        }
        mutableLongStateOf(defaultOrBrand)
    }
    var category by remember { mutableStateOf(initial?.category ?: "") }
    var customIconPath by remember { mutableStateOf(initial?.customIconPath) }
    var hasCustomAccentOverride by remember { mutableStateOf(initial != null) }

    val initialMode = when (effectiveSource) {
        is QrSource.SavedImage -> AccountMode.SAVED_IMAGE
        is QrSource.RawPayload -> AccountMode.RAW_QR
        else -> AccountMode.BANK_INFO
    }
    var mode by remember { mutableStateOf(initialMode) }

    val initialBank = effectiveSource as? QrSource.BankAccount
    var selectedBankBin by remember { mutableStateOf(initialBank?.bankBin ?: "970436") }
    var accountNumber by remember { mutableStateOf(initialBank?.accountNumber ?: "") }
    var accountHolder by remember { mutableStateOf(initialBank?.accountHolder ?: "") }
    var bankSearch by remember { mutableStateOf("") }
    var bankMenuExpanded by remember { mutableStateOf(false) }

    var savedImagePath by remember {
        mutableStateOf((effectiveSource as? QrSource.SavedImage)?.imagePath ?: "")
    }
    var rawPayload by remember {
        mutableStateOf((effectiveSource as? QrSource.RawPayload)?.payload ?: "")
    }
    var rawBankBin by remember {
        mutableStateOf((effectiveSource as? QrSource.RawPayload)?.bankBin)
    }
    var rawBankCode by remember {
        mutableStateOf((effectiveSource as? QrSource.RawPayload)?.bankCode)
    }
    var rawAccountNumber by remember {
        mutableStateOf((effectiveSource as? QrSource.RawPayload)?.accountNumber)
    }

    var scanNotice by remember { mutableStateOf(initialDraft?.notice) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var duplicateMatch by remember { mutableStateOf<BankAccount?>(null) }
    var pendingSaveSource by remember { mutableStateOf<QrSource?>(null) }

    val scannerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val payload = result.data?.getStringExtra(QrScannerActivity.EXTRA_SCANNED_PAYLOAD)
            if (!payload.isNullOrBlank()) {
                val parsed = VietQrParser.parse(payload)
                val matchedBank = BankCatalog.resolve(
                    bankBin = parsed.bankBin,
                    hintText = payload
                )
                rawPayload = parsed.rawPayload
                rawBankBin = parsed.bankBin ?: matchedBank?.napasBin
                rawBankCode = matchedBank?.code
                rawAccountNumber = parsed.accountNumber
                mode = AccountMode.RAW_QR
                if (displayName.isBlank()) {
                    displayName = viewModel.suggestNameForPayload(payload, strings.suggestScannedName)
                }
                scanNotice = if (matchedBank != null) {
                    strings.detectedBankNotice(matchedBank.shortName, parsed.accountNumber ?: "")
                } else {
                    strings.scannedDirectNotice
                }
                errorMessage = null
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val decodedBitmap = app.imageStore.decodeBitmapFromUri(uri)
            val decodedText = decodedBitmap?.let { QrBitmapHelper.decodeQrFromBitmap(it) }
            decodedBitmap?.recycle()

            if (!decodedText.isNullOrBlank()) {
                val parsed = VietQrParser.parse(decodedText)
                val matchedBank = BankCatalog.resolve(
                    bankBin = parsed.bankBin,
                    hintText = decodedText
                )
                rawPayload = parsed.rawPayload
                rawBankBin = parsed.bankBin ?: matchedBank?.napasBin
                rawBankCode = matchedBank?.code
                rawAccountNumber = parsed.accountNumber
                mode = AccountMode.RAW_QR
                if (displayName.isBlank()) {
                    displayName = viewModel.suggestNameForPayload(decodedText, strings.suggestScannedName)
                }
                scanNotice = if (matchedBank != null) {
                    strings.detectedBankNotice(matchedBank.shortName, parsed.accountNumber ?: "")
                } else {
                    strings.extractedImageNotice
                }
                errorMessage = null
            } else {
                val importedPath = app.imageStore.importFromUri(tempId, uri)
                if (importedPath != null) {
                    savedImagePath = importedPath
                    mode = AccountMode.SAVED_IMAGE
                    scanNotice = strings.savedImageNotice
                    errorMessage = null
                } else {
                    errorMessage = strings.imageReadError
                }
            }
        }
    }

    val customIconLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val importedIcon = app.imageStore.importCustomIcon(tempId, uri)
            if (importedIcon != null) {
                customIconPath = importedIcon
            } else {
                errorMessage = strings.imageReadError
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initial == null) strings.addAccountTitle else strings.editAccountTitle)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            scannerLauncher.launch(Intent(context, QrScannerActivity::class.java))
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.QrCodeScanner, null, Modifier.size(16.dp))
                        Spacer(Modifier.size(4.dp))
                        Text(strings.actionScanQr, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Image, null, Modifier.size(16.dp))
                        Spacer(Modifier.size(4.dp))
                        Text(strings.actionImportImage, maxLines = 1)
                    }
                }

                if (scanNotice != null) {
                    Text(
                        text = scanNotice!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Medium
                    )
                }

                OutlinedTextField(
                    value = displayName,
                    onValueChange = {
                        displayName = it
                        errorMessage = null
                    },
                    label = { Text(strings.displayNameLabel) },
                    isError = errorMessage != null && displayName.isBlank(),
                    supportingText = if (errorMessage != null && displayName.isBlank()) {
                        { Text(strings.displayNameRequired) }
                    } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AccountMode.entries.forEach { item ->
                        if (item == AccountMode.RAW_QR && rawPayload.isBlank()) return@forEach
                        val chipLabel = when (item) {
                            AccountMode.BANK_INFO -> strings.modeBankInfo
                            AccountMode.SAVED_IMAGE -> strings.modeSavedImage
                            AccountMode.RAW_QR -> strings.modeRawQr
                        }
                        FilterChip(
                            selected = mode == item,
                            onClick = { mode = item },
                            label = { Text(chipLabel) }
                        )
                    }
                }

                when (mode) {
                    AccountMode.BANK_INFO -> {
                        val selectedBank = BankCatalog.findByBin(selectedBankBin)
                        val selectedLogo = remember(selectedBank?.code) {
                            app.bankLogoLoader.loadLogo(selectedBank)
                        }
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { bankMenuExpanded = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (selectedLogo != null) {
                                    Image(
                                        bitmap = selectedLogo.asImageBitmap(),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(Modifier.width(8.dp))
                                }
                                Text(
                                    text = selectedBank?.let { "${it.shortName} (${it.napasBin})" }
                                        ?: strings.selectBankFallback(selectedBankBin),
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                            DropdownMenu(
                                expanded = bankMenuExpanded,
                                onDismissRequest = { bankMenuExpanded = false },
                                modifier = Modifier.heightIn(max = 300.dp)
                            ) {
                                OutlinedTextField(
                                    value = bankSearch,
                                    onValueChange = { bankSearch = it },
                                    placeholder = { Text(strings.searchBankPlaceholder) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                                BankCatalog.search(bankSearch).forEach { bank ->
                                    val logo = remember(bank.code) { app.bankLogoLoader.loadLogo(bank) }
                                    DropdownMenuItem(
                                        leadingIcon = {
                                            if (logo != null) {
                                                Image(
                                                    bitmap = logo.asImageBitmap(),
                                                    contentDescription = null,
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .clip(CircleShape),
                                                    contentScale = ContentScale.Crop
                                                )
                                            }
                                        },
                                        text = { Text("${bank.shortName} · ${bank.napasBin}") },
                                        onClick = {
                                            selectedBankBin = bank.napasBin
                                            if (!hasCustomAccentOverride) {
                                                BankBrandColors.findColorHex(bank.code, bank.napasBin)?.let { brandHex ->
                                                    accentColor = brandHex
                                                }
                                            }
                                            bankMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = accountNumber,
                            onValueChange = {
                                accountNumber = it
                                errorMessage = null
                            },
                            label = { Text(strings.accountNumberLabel) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = accountHolder,
                            onValueChange = { accountHolder = it },
                            label = { Text(strings.accountHolderLabel) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        val previewBitmap = remember(selectedBankBin, accountNumber) {
                            runCatching {
                                val payload = VietQrEncoder.buildStaticPayload(selectedBankBin, accountNumber)
                                QrBitmapHelper.renderPayloadToBitmap(payload, 280, 1)
                            }.getOrNull()
                        }
                        if (previewBitmap != null) {
                            Image(
                                bitmap = previewBitmap.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(132.dp)
                                    .align(Alignment.CenterHorizontally)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BankQrTokens.QrPaperBackground)
                                    .padding(4.dp)
                            )
                        }
                    }

                    AccountMode.SAVED_IMAGE -> {
                        val preview = remember(savedImagePath) {
                            if (savedImagePath.isNotBlank()) app.imageStore.loadBitmap(savedImagePath) else null
                        }
                        if (preview != null) {
                            Image(
                                bitmap = preview.asImageBitmap(),
                                contentDescription = strings.modeSavedImage,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(160.dp)
                                    .align(Alignment.CenterHorizontally)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        } else {
                            Text(
                                text = strings.noImagePrompt,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    AccountMode.RAW_QR -> {
                        val matchedBank = remember(rawBankBin, rawBankCode, displayName, rawPayload) {
                            BankCatalog.resolve(
                                bankBin = rawBankBin,
                                bankCode = rawBankCode,
                                hintText = "$displayName $rawPayload"
                            )
                        }
                        val matchedLogo = remember(matchedBank?.code) {
                            app.bankLogoLoader.loadLogo(matchedBank)
                        }
                        val previewBitmap = remember(rawPayload) {
                            runCatching {
                                QrBitmapHelper.renderPayloadToBitmap(rawPayload, 280, 1)
                            }.getOrNull()
                        }
                        if (previewBitmap != null) {
                            Image(
                                bitmap = previewBitmap.asImageBitmap(),
                                contentDescription = strings.modeRawQr,
                                modifier = Modifier
                                    .size(148.dp)
                                    .align(Alignment.CenterHorizontally)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BankQrTokens.QrPaperBackground)
                                    .padding(4.dp)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (matchedLogo != null) {
                                Image(
                                    bitmap = matchedLogo.asImageBitmap(),
                                    contentDescription = matchedBank?.shortName,
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Text(
                                text = if (matchedBank != null) {
                                    strings.scannedBankSummary(matchedBank.shortName, rawAccountNumber ?: "—")
                                } else if (!rawBankBin.isNullOrBlank()) {
                                    strings.scannedBinSummary(rawBankBin!!, rawAccountNumber ?: "—")
                                } else {
                                    strings.scannedCustomSummary
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it.take(24) },
                    label = { Text(strings.accountCategoryLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    strings.categorySuggestions.forEach { suggestion ->
                        FilterChip(
                            selected = category.trim().equals(suggestion, ignoreCase = true),
                            onClick = {
                                category = if (category.trim().equals(suggestion, ignoreCase = true)) "" else suggestion
                            },
                            label = { Text(suggestion) }
                        )
                    }
                }

                Text(strings.customIconLabel, style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val customIconBitmap = remember(customIconPath) {
                        customIconPath?.let { app.imageStore.loadBitmap(it) }
                    }
                    if (customIconBitmap != null) {
                        Image(
                            bitmap = customIconBitmap.asImageBitmap(),
                            contentDescription = null,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            customIconLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        Text(strings.pickCustomIconBtn)
                    }
                    if (!customIconPath.isNullOrBlank()) {
                        TextButton(onClick = { customIconPath = null }) {
                            Text(strings.removeCustomIconBtn)
                        }
                    }
                }

                Text(strings.accentColorLabel, style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    NamedColorPresets.take(7).forEach { preset ->
                        val isSelected = accentColor == preset.hex
                        val colorLabel = preset.localizedName(strings.isVietnamese)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable {
                                    accentColor = preset.hex
                                    hasCustomAccentOverride = true
                                }
                                .semantics {
                                    contentDescription = colorLabel
                                    role = Role.RadioButton
                                    selected = isSelected
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Color(preset.hex))
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                        },
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            fun commitSave(targetId: String, source: QrSource) {
                when (
                    val res = viewModel.saveAccount(
                        existingId = targetId,
                        displayName = displayName,
                        source = source,
                        accentColorHex = accentColor,
                        isVietnamese = strings.isVietnamese,
                        category = category,
                        customIconPath = customIconPath
                    )
                ) {
                    is ValidationResult.Valid -> onSaved()
                    is ValidationResult.Invalid -> errorMessage = res.message
                }
            }

            Button(
                onClick = {
                    val source = when (mode) {
                        AccountMode.BANK_INFO -> QrSource.BankAccount(
                            bankBin = selectedBankBin,
                            accountNumber = accountNumber,
                            accountHolder = accountHolder.trim()
                        )
                        AccountMode.SAVED_IMAGE -> QrSource.SavedImage(savedImagePath)
                        AccountMode.RAW_QR -> QrSource.RawPayload(
                            payload = rawPayload,
                            bankBin = rawBankBin,
                            accountNumber = rawAccountNumber,
                            bankCode = rawBankCode
                        )
                    }
                    val duplicate = viewModel.findDuplicateAccount(source, excludeAccountId = initial?.id)
                    if (duplicate != null) {
                        pendingSaveSource = source
                        duplicateMatch = duplicate
                    } else {
                        commitSave(initial?.id ?: tempId, source)
                    }
                }
            ) {
                Text(strings.saveAction)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancelAction)
            }
        }
    )

    val duplicateTarget = duplicateMatch
    val candidateSource = pendingSaveSource
    if (duplicateTarget != null && candidateSource != null) {
        fun commitDuplicateChoice(targetId: String) {
            duplicateMatch = null
            pendingSaveSource = null
            when (
                val res = viewModel.saveAccount(
                    existingId = targetId,
                    displayName = displayName,
                    source = candidateSource,
                    accentColorHex = accentColor,
                    isVietnamese = strings.isVietnamese,
                    category = category,
                    customIconPath = customIconPath
                )
            ) {
                is ValidationResult.Valid -> onSaved()
                is ValidationResult.Invalid -> errorMessage = res.message
            }
        }

        AlertDialog(
            onDismissRequest = {
                duplicateMatch = null
                pendingSaveSource = null
            },
            title = { Text(strings.duplicateAccountTitle) },
            text = { Text(strings.duplicateAccountMsg(duplicateTarget.displayName)) },
            confirmButton = {
                Button(onClick = { commitDuplicateChoice(duplicateTarget.id) }) {
                    Text(strings.duplicateUpdateExistingBtn)
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            duplicateMatch = null
                            pendingSaveSource = null
                        }
                    ) {
                        Text(strings.cancelAction)
                    }
                    TextButton(onClick = { commitDuplicateChoice(initial?.id ?: tempId) }) {
                        Text(strings.duplicateCreateAnywayBtn)
                    }
                }
            }
        )
    }
}
