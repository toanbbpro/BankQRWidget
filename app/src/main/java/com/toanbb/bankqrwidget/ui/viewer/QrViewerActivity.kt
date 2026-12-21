package com.toanbb.bankqrwidget.ui.viewer

import android.app.KeyguardManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.toanbb.bankqrwidget.QrWidgetApp
import com.toanbb.bankqrwidget.data.BankCatalog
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
        val state = viewModel.loadAccount(accountId, overrideLabel)

        val closePopup: () -> Unit = {
            if (fromWidget) finishAndRemoveTask() else finish()
        }

        if (state.autoMaxBrightness) {
            window.attributes = window.attributes.apply {
                screenBrightness = 1.0f
            }
        }
        if (state.keepScreenOn) {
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
                QrViewerPopup(
                    state = state,
                    imageLoader = { path -> app.imageStore.loadBitmap(path) },
                    bankLogoLoader = { assetPath ->
                        val bank = BankCatalog.banks.firstOrNull { it.logoAssetPath == assetPath }
                        app.bankLogoLoader.loadLogo(bank)
                    },
                    onCopyAccount = { number ->
                        copyToClipboard(number, strings.copiedToast(number), strings.accountNumberLabel)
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
    imageLoader: (String) -> android.graphics.Bitmap?,
    bankLogoLoader: (String) -> android.graphics.Bitmap?,
    onCopyAccount: (String) -> Unit,
    onEditAccount: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current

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
                .padding(24.dp)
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
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val bankLogo = remember(state.bankLogoAssetPath) {
                        state.bankLogoAssetPath?.let(bankLogoLoader)
                    }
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
                            if (state.bankName.isNotBlank()) {
                                val displayBank = when (state.bankName) {
                                    "Ảnh QR đã lưu" -> strings.savedImageSubtitle
                                    "Mã QR đã quét" -> strings.scannedQrSubtitle
                                    else -> state.bankName
                                }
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

                Spacer(modifier = Modifier.height(16.dp))

                val content = state.content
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

                    if (state.accountHolder.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = state.accountHolder.uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (!state.accountNumber.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = state.accountNumber,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onCopyAccount(state.accountNumber) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(strings.copyAccountBtn, maxLines = 1)
                            }
                            if (state.isEditableManual && state.accountId != null) {
                                OutlinedButton(
                                    onClick = { onEditAccount(state.accountId) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(strings.editBtn, maxLines = 1)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.closeAction)
                }
            }
        }
    }
}
