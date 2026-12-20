package com.toanbb.bankqrwidget.ui.settings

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
import com.toanbb.bankqrwidget.data.BankCatalog
import com.toanbb.bankqrwidget.domain.logic.WidgetConfigResolver
import com.toanbb.bankqrwidget.domain.model.BankAccount
import com.toanbb.bankqrwidget.domain.model.WidgetConfig
import com.toanbb.bankqrwidget.domain.model.WidgetOrientation
import com.toanbb.bankqrwidget.domain.model.WidgetSize
import com.toanbb.bankqrwidget.ui.theme.NamedColorPresets

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetEditorScreen(
    initialConfig: WidgetConfig,
    accounts: List<BankAccount>,
    title: String = "Tùy chỉnh widget ${initialConfig.size.label}",
    onBack: () -> Unit,
    onSave: (WidgetConfig) -> Unit
) {
    var config by remember(initialConfig.widgetId) {
        mutableStateOf(WidgetConfigResolver.sanitize(initialConfig))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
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
            WidgetLivePreview(config = config, accounts = accounts)

            OutlinedTextField(
                value = config.name,
                onValueChange = { config = config.copy(name = it) },
                label = { Text("Tên widget") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Hiển thị tiêu đề widget")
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
                        label = { Text("Xếp ngang") }
                    )
                    FilterChip(
                        selected = config.orientation == WidgetOrientation.VERTICAL,
                        onClick = { config = config.copy(orientation = WidgetOrientation.VERTICAL) },
                        label = { Text("Xếp dọc") }
                    )
                }
            }

            ColorPickerRow(
                label = "Màu nền widget",
                selectedColor = config.backgroundColor,
                onSelect = { config = config.copy(backgroundColor = it) }
            )
            ColorPickerRow(
                label = "Màu ô tài khoản",
                selectedColor = config.slotColor,
                onSelect = { config = config.copy(slotColor = it) }
            )
            ColorPickerRow(
                label = "Màu chữ",
                selectedColor = config.textColor,
                onSelect = { config = config.copy(textColor = it) }
            )
            ColorPickerRow(
                label = "Màu nhấn",
                selectedColor = config.accentColor,
                onSelect = { config = config.copy(accentColor = it) }
            )

            Column {
                Text("Độ đậm nền: ${(config.backgroundAlpha * 100).toInt()}%")
                Slider(
                    value = config.backgroundAlpha,
                    onValueChange = { config = config.copy(backgroundAlpha = it) },
                    valueRange = 0.2f..1f
                )
            }

            Column {
                Text("Bo góc: ${config.cornerRadiusDp} dp")
                Slider(
                    value = config.cornerRadiusDp.toFloat(),
                    onValueChange = { config = config.copy(cornerRadiusDp = it.toInt()) },
                    valueRange = 0f..32f
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Hiện tên ngân hàng dưới tên TK")
                Switch(
                    checked = config.showBankName,
                    onCheckedChange = { config = config.copy(showBankName = it) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Hiện icon QR nhỏ trên từng ô")
                Switch(
                    checked = config.showQrBadge,
                    onCheckedChange = { config = config.copy(showQrBadge = it) }
                )
            }

            Text(
                text = "Tài khoản trong widget (${config.size.slotCount} ô)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            config.slots.forEachIndexed { idx, slot ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Ô ${idx + 1}", fontWeight = FontWeight.SemiBold)
                        var expanded by remember { mutableStateOf(false) }
                        val selectedAccount = accounts.firstOrNull { it.id == slot.accountId }

                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { expanded = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = selectedAccount?.displayName ?: "Chọn tài khoản...",
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Để trống (chưa gán)") },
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
                                label = { Text("Tên hiển thị riêng (tùy chọn)") },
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
                Text("Áp dụng & cập nhật widget")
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
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            NamedColorPresets.forEach { preset ->
                val isSelected = selectedColor == preset.hex
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onSelect(preset.hex) }
                        .semantics {
                            contentDescription = "$label: ${preset.name}"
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
    accounts: List<BankAccount>
) {
    val resolved = WidgetConfigResolver.resolveSlots(
        config = config,
        accounts = accounts,
        bankShortNameLookup = { bin -> BankCatalog.findByBin(bin)?.shortName }
    )
    val bgColor = Color(WidgetConfigResolver.applyAlpha(config.backgroundColor, config.backgroundAlpha))
    val slotBg = Color(config.slotColor)
    val textColor = Color(config.textColor)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(config.cornerRadiusDp.dp))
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

        if (config.size == WidgetSize.SIZE_2X2) {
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
    Column(
        modifier = modifier
            .clip(RoundedCornerShape((config.cornerRadiusDp * 0.6f).coerceAtLeast(6f).dp))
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
                        .size(20.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Default.QrCode2,
                    contentDescription = null,
                    tint = Color(slot.account?.accentColorHex ?: config.accentColor),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Text(
            text = slot.label,
            color = textColor,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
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
