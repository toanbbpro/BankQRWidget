package com.toanbb.bankqrwidget.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.toanbb.bankqrwidget.QrWidgetApp
import com.toanbb.bankqrwidget.data.BankBrandColors
import com.toanbb.bankqrwidget.data.BankCatalog
import com.toanbb.bankqrwidget.domain.logic.WidgetConfigResolver
import com.toanbb.bankqrwidget.domain.logic.WidgetPresetId
import com.toanbb.bankqrwidget.domain.logic.WidgetStylePresets
import com.toanbb.bankqrwidget.domain.model.BankAccount
import com.toanbb.bankqrwidget.domain.model.QrSource
import com.toanbb.bankqrwidget.domain.model.WidgetConfig
import com.toanbb.bankqrwidget.domain.model.WidgetOrientation
import com.toanbb.bankqrwidget.domain.model.WidgetSize
import com.toanbb.bankqrwidget.domain.qr.VietQrEncoder
import com.toanbb.bankqrwidget.ui.i18n.LocalAppStrings
import com.toanbb.bankqrwidget.ui.theme.BankQrTokens
import com.toanbb.bankqrwidget.ui.theme.NamedColorPresets
import com.toanbb.bankqrwidget.ui.viewer.QrBitmapHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetEditorScreen(
    initialConfig: WidgetConfig,
    accounts: List<BankAccount>,
    allWidgets: List<WidgetConfig> = emptyList(),
    title: String? = null,
    onBack: () -> Unit,
    onSave: (WidgetConfig) -> Unit
) {
    val strings = LocalAppStrings.current
    val systemDark = isSystemInDarkTheme()
    var previewDark by remember(systemDark) { mutableStateOf(systemDark) }
    var config by remember(initialConfig.widgetId) {
        mutableStateOf(WidgetConfigResolver.sanitize(initialConfig))
    }
    val otherWidgets = remember(allWidgets, initialConfig.widgetId) {
        allWidgets.filter { it.widgetId != initialConfig.widgetId }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title ?: strings.customizeWidgetTitle(initialConfig.size.label)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backAction)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            WidgetLivePreview(
                config = config,
                accounts = accounts,
                isNightPreview = previewDark
            )

            if (config.autoAdaptTheme) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    FilterChip(
                        selected = previewDark,
                        onClick = { previewDark = !previewDark },
                        label = {
                            Text(
                                if (previewDark) strings.previewDarkModeChip else strings.previewLightModeChip
                            )
                        }
                    )
                }
            }

            // Style Presets & Copy Style
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(strings.widgetPresetsLabel, style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val slot0Account = accounts.firstOrNull { acc ->
                        acc.id == config.slots.firstOrNull()?.accountId
                    }
                    val presets = listOf(
                        WidgetPresetId.MINIMAL_TRANSPARENT to strings.presetMinimalTransparent,
                        WidgetPresetId.FROSTED_DARK to strings.presetFrostedDark,
                        WidgetPresetId.CLEAN_LIGHT to strings.presetCleanLight,
                        WidgetPresetId.BANK_BRAND to strings.presetBankBrand
                    )
                    presets.forEach { (presetId, presetLabel) ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                val resolvedBrand = BankBrandColors.findForAccount(slot0Account)
                                config = WidgetStylePresets.applyPreset(
                                    target = config,
                                    preset = presetId,
                                    brandColorHex = resolvedBrand
                                )
                            },
                            label = { Text(presetLabel) }
                        )
                    }
                }

                if (otherWidgets.isNotEmpty()) {
                    var copyMenuExpanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { copyMenuExpanded = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(strings.copyStyleFromLabel, modifier = Modifier.weight(1f))
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = copyMenuExpanded,
                            onDismissRequest = { copyMenuExpanded = false }
                        ) {
                            otherWidgets.forEach { sourceWidget ->
                                DropdownMenuItem(
                                    text = {
                                        Text("${sourceWidget.name} (${sourceWidget.size.label})")
                                    },
                                    onClick = {
                                        config = WidgetStylePresets.copyStyle(sourceWidget, config)
                                        copyMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = config.name,
                onValueChange = { config = config.copy(name = it) },
                label = { Text(strings.widgetNameLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.showWidgetHeader)
                Switch(
                    checked = config.showHeader,
                    onCheckedChange = { config = config.copy(showHeader = it) }
                )
            }

            if (config.size == WidgetSize.SIZE_1X2 || config.size == WidgetSize.SIZE_1X4) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = config.orientation == WidgetOrientation.HORIZONTAL,
                        onClick = { config = config.copy(orientation = WidgetOrientation.HORIZONTAL) },
                        label = { Text(strings.orientationHorizontal) }
                    )
                    FilterChip(
                        selected = config.orientation == WidgetOrientation.VERTICAL,
                        onClick = { config = config.copy(orientation = WidgetOrientation.VERTICAL) },
                        label = { Text(strings.orientationVertical) }
                    )
                }
            }

            ColorPickerRow(
                label = strings.colorBgLabel,
                selectedColor = config.backgroundColor,
                onSelect = { config = config.copy(backgroundColor = it) }
            )
            ColorPickerRow(
                label = strings.colorSlotLabel,
                selectedColor = config.slotColor,
                onSelect = { config = config.copy(slotColor = it) }
            )
            ColorPickerRow(
                label = strings.colorTextLabel,
                selectedColor = config.textColor,
                onSelect = { config = config.copy(textColor = it) }
            )
            ColorPickerRow(
                label = strings.colorAccentLabel,
                selectedColor = config.accentColor,
                onSelect = { config = config.copy(accentColor = it) }
            )

            Column {
                Text(strings.bgOpacityLabel((config.backgroundAlpha * 100).toInt()))
                Slider(
                    value = config.backgroundAlpha,
                    onValueChange = { config = config.copy(backgroundAlpha = it) },
                    valueRange = 0f..1f
                )
            }

            Column {
                Text(strings.cornerRadiusLabel(config.cornerRadiusDp))
                Slider(
                    value = config.cornerRadiusDp.toFloat(),
                    onValueChange = { config = config.copy(cornerRadiusDp = it.toInt()) },
                    valueRange = 0f..50f
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.showAccountLabelToggle)
                Switch(
                    checked = config.showAccountLabel,
                    onCheckedChange = { config = config.copy(showAccountLabel = it) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.showBankNameLabel)
                Switch(
                    checked = config.showBankName,
                    onCheckedChange = { config = config.copy(showBankName = it) }
                )
            }

            if (config.size == WidgetSize.SIZE_2X2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.showDirectQrLabel)
                    Switch(
                        checked = config.showDirectQr,
                        onCheckedChange = { config = config.copy(showDirectQr = it) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.autoAdaptThemeLabel)
                Switch(
                    checked = config.autoAdaptTheme,
                    onCheckedChange = { config = config.copy(autoAdaptTheme = it) }
                )
            }

            if (config.autoAdaptTheme) {
                ColorPickerRow(
                    label = strings.darkBgColorLabel,
                    selectedColor = config.darkBackgroundColor,
                    onSelect = { config = config.copy(darkBackgroundColor = it) }
                )
                ColorPickerRow(
                    label = strings.darkSlotColorLabel,
                    selectedColor = config.darkSlotColor,
                    onSelect = { config = config.copy(darkSlotColor = it) }
                )
                ColorPickerRow(
                    label = strings.darkTextColorLabel,
                    selectedColor = config.darkTextColor,
                    onSelect = { config = config.copy(darkTextColor = it) }
                )
            }

            if (!(config.size == WidgetSize.SIZE_2X2 && config.showDirectQr)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.showQrBadgeLabel)
                    Switch(
                        checked = config.showQrBadge,
                        onCheckedChange = { config = config.copy(showQrBadge = it) }
                    )
                }

                if (config.showQrBadge) {
                    Column {
                        Text(strings.iconSizeLabel(config.iconSizeDp))
                        Slider(
                            value = config.iconSizeDp.toFloat(),
                            onValueChange = { config = config.copy(iconSizeDp = it.toInt()) },
                            valueRange = WidgetConfigResolver.MIN_ICON_SIZE_DP.toFloat()..WidgetConfigResolver.MAX_ICON_SIZE_DP.toFloat()
                        )
                    }
                }
            }

            val visibleSlots = if (config.size == WidgetSize.SIZE_2X2 && config.showDirectQr) {
                config.slots.take(1)
            } else {
                config.slots
            }

            Text(
                text = strings.widgetAccountsHeader(visibleSlots.size),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            visibleSlots.forEachIndexed { idx, slot ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(strings.slotNumberLabel(idx + 1), fontWeight = FontWeight.SemiBold)
                        var expanded by remember { mutableStateOf(false) }
                        val selectedAccount = accounts.firstOrNull { it.id == slot.accountId }

                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { expanded = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = selectedAccount?.displayName ?: strings.selectAccountPlaceholder,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(strings.leaveSlotEmpty) },
                                    onClick = {
                                        val updated = config.slots.map {
                                            if (it.slotIndex == slot.slotIndex) it.copy(accountId = null, customLabel = null) else it
                                        }
                                        config = config.copy(slots = updated)
                                        expanded = false
                                    }
                                )
                                accounts.forEach { acc ->
                                    DropdownMenuItem(
                                        text = { Text(acc.displayName) },
                                        onClick = {
                                            val updated = config.slots.map {
                                                if (it.slotIndex == slot.slotIndex) it.copy(accountId = acc.id) else it
                                            }
                                            config = config.copy(slots = updated)
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }

                        if (selectedAccount != null) {
                            OutlinedTextField(
                                value = slot.customLabel ?: "",
                                onValueChange = { label ->
                                    val updated = config.slots.map {
                                        if (it.slotIndex == slot.slotIndex) it.copy(customLabel = label) else it
                                    }
                                    config = config.copy(slots = updated)
                                },
                                label = { Text(strings.customSlotLabel) },
                                placeholder = { Text(selectedAccount.displayName) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { onSave(WidgetConfigResolver.sanitize(config)) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(strings.applyWidgetAction)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ColorPickerRow(
    label: String,
    selectedColor: Long,
    onSelect: (Long) -> Unit
) {
    val strings = LocalAppStrings.current
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            NamedColorPresets.forEach { preset ->
                val isSelected = selectedColor == preset.hex
                val colorName = preset.localizedName(strings.isVietnamese)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onSelect(preset.hex) }
                        .semantics {
                            contentDescription = "$label: $colorName"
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
    }
}

@Composable
private fun WidgetLivePreview(
    config: WidgetConfig,
    accounts: List<BankAccount>,
    isNightPreview: Boolean
) {
    val strings = LocalAppStrings.current
    val resolved = WidgetConfigResolver.resolveSlots(
        config = config,
        accounts = accounts,
        unassignedLabel = strings.unassignedLabel,
        unassignedSubtitle = strings.unassignedSubtitle,
        savedImageSubtitle = strings.modeSavedImage,
        scannedQrSubtitle = strings.scannedQrSubtitle,
        bankShortNameLookup = { bin -> BankCatalog.findByBin(bin)?.shortName }
    )
    val colors = WidgetConfigResolver.resolveColors(config, isNightPreview)
    val bgColor = Color(WidgetConfigResolver.applyAlpha(colors.backgroundColor, config.backgroundAlpha))
    val slotBg = Color(WidgetConfigResolver.applyAlpha(colors.slotColor, (config.backgroundAlpha * 0.92f).coerceIn(0f, 1f)))
    val textColor = Color(colors.textColor)
    val previewShape = if (config.size == WidgetSize.SIZE_1X1) {
        RoundedCornerShape(percent = config.cornerRadiusDp.coerceIn(0, 50))
    } else {
        RoundedCornerShape(config.cornerRadiusDp.dp)
    }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .then(
                    when {
                        config.size == WidgetSize.SIZE_1X1 -> Modifier.size(124.dp)
                        config.size == WidgetSize.SIZE_2X2 && config.showDirectQr -> Modifier.size(180.dp)
                        else -> Modifier.fillMaxWidth()
                    }
                )
                .clip(previewShape)
                .background(bgColor)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
        if (config.showHeader && config.size != WidgetSize.SIZE_1X1) {
            Text(
                text = config.name,
                color = textColor,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (config.size == WidgetSize.SIZE_2X2 && config.showDirectQr) {
            val slot0 = resolved[0]
            val context = LocalContext.current
            val qrBitmap = remember(slot0.account?.id, slot0.account?.source) {
                val acc = slot0.account ?: return@remember null
                when (val src = acc.source) {
                    is QrSource.BankAccount -> runCatching {
                        VietQrEncoder.buildStaticPayload(src.bankBin, src.accountNumber)
                    }.getOrNull()?.let { QrBitmapHelper.renderPayloadToBitmap(it, 280, 1) }
                    is QrSource.RawPayload -> QrBitmapHelper.renderPayloadToBitmap(src.payload, 280, 1)
                    is QrSource.SavedImage -> (context.applicationContext as? QrWidgetApp)?.imageStore?.loadBitmap(src.imagePath)
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape((config.cornerRadiusDp * 0.6f).coerceAtLeast(4f).dp))
                    .background(slotBg)
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(BankQrTokens.QrPaperBackground)
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (qrBitmap != null) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = slot0.label,
                            modifier = Modifier.fillMaxWidth(),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.QrCode2,
                            contentDescription = null,
                            tint = Color(config.accentColor),
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }
                if (config.showAccountLabel) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = slot0.label,
                        color = textColor,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (config.showBankName) {
                    Text(
                        text = slot0.subtitle,
                        color = textColor.copy(alpha = 0.72f),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        } else if (config.size == WidgetSize.SIZE_2X2) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PreviewSlot(resolved[0], slotBg, textColor, config, Modifier.weight(1f))
                PreviewSlot(resolved[1], slotBg, textColor, config, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PreviewSlot(resolved[2], slotBg, textColor, config, Modifier.weight(1f))
                PreviewSlot(resolved[3], slotBg, textColor, config, Modifier.weight(1f))
            }
        } else if (config.orientation == WidgetOrientation.VERTICAL && config.size != WidgetSize.SIZE_1X1) {
            resolved.forEach { slot ->
                PreviewSlot(slot, slotBg, textColor, config, Modifier.fillMaxWidth())
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                resolved.forEach { slot ->
                    PreviewSlot(slot, slotBg, textColor, config, Modifier.weight(1f))
                }
            }
        }
        }
    }
}

@Composable
private fun PreviewSlot(
    slot: com.toanbb.bankqrwidget.domain.logic.ResolvedSlot,
    slotBg: Color,
    textColor: Color,
    config: WidgetConfig,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val logoBitmap = remember(slot.account?.id, slot.account?.source) {
        (context.applicationContext as? QrWidgetApp)?.bankLogoLoader?.loadLogoForAccount(slot.account)
    }
    val slotShape = if (config.size == WidgetSize.SIZE_1X1) {
        RoundedCornerShape(percent = config.cornerRadiusDp.coerceIn(0, 50))
    } else {
        RoundedCornerShape((config.cornerRadiusDp * 0.6f).coerceAtLeast(4f).dp)
    }
    Column(
        modifier = modifier
            .clip(slotShape)
            .background(slotBg)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (config.showQrBadge) {
            if (logoBitmap != null) {
                Image(
                    bitmap = logoBitmap.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier
                        .size(config.iconSizeDp.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Default.QrCode2,
                    contentDescription = null,
                    tint = Color(slot.account?.accentColorHex ?: config.accentColor),
                    modifier = Modifier.size(config.iconSizeDp.dp)
                )
            }
        }
        if (config.showAccountLabel) {
            Text(
                text = slot.label,
                color = textColor,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (config.showBankName) {
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = slot.subtitle,
                color = textColor.copy(alpha = 0.72f),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
