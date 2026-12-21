package com.toanbb.bankqrwidget.ui.scanner

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.toanbb.bankqrwidget.QrWidgetApp
import com.toanbb.bankqrwidget.domain.model.AppLanguage
import com.toanbb.bankqrwidget.domain.model.AppThemeMode
import com.toanbb.bankqrwidget.domain.qr.MappedQrDetection
import com.toanbb.bankqrwidget.domain.qr.NormalizedPoint
import com.toanbb.bankqrwidget.domain.qr.QrPointMapper
import com.toanbb.bankqrwidget.ui.i18n.LocalAppStrings
import com.toanbb.bankqrwidget.ui.theme.BankQrTokens
import com.toanbb.bankqrwidget.ui.theme.BankQrWidgetTheme
import kotlinx.coroutines.delay
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class DetectedQrFrame(
    val payload: String,
    val rawPoints: List<Pair<Float, Float>>,
    val imageWidth: Int,
    val imageHeight: Int,
    val rotationDegrees: Int
)

private data class QrSparkleDot(
    val offsetXFraction: Float,
    val offsetYFraction: Float,
    val delayFraction: Float,
    val durationFraction: Float,
    val maxRadiusDp: Float,
    val showGlint: Boolean
)

class QrScannerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val settings = (application as? QrWidgetApp)?.repository?.getSettings()

        setContent {
            BankQrWidgetTheme(
                themeMode = settings?.themeMode ?: AppThemeMode.SYSTEM,
                language = settings?.language ?: AppLanguage.SYSTEM,
                syncSystemBars = false
            ) {
                QrScannerScreen(
                    onQrScanned = { payload ->
                        val resultIntent = Intent().apply {
                            putExtra(EXTRA_SCANNED_PAYLOAD, payload)
                        }
                        setResult(RESULT_OK, resultIntent)
                        finish()
                    },
                    onClose = {
                        setResult(RESULT_CANCELED)
                        finish()
                    }
                )
            }
        }
    }

    companion object {
        const val EXTRA_SCANNED_PAYLOAD = "extra_scanned_payload"
    }
}

@Composable
private fun QrScannerScreen(
    onQrScanned: (String) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    var viewSize by remember { mutableStateOf(IntSize.Zero) }
    var detectedFrame by remember { mutableStateOf<DetectedQrFrame?>(null) }

    val mappedDetection: MappedQrDetection? = remember(detectedFrame, viewSize) {
        val frame = detectedFrame ?: return@remember null
        QrPointMapper.mapPoints(
            rawPoints = frame.rawPoints,
            imageWidth = frame.imageWidth,
            imageHeight = frame.imageHeight,
            rotationDegrees = frame.rotationDegrees,
            viewWidth = viewSize.width.toFloat(),
            viewHeight = viewSize.height.toFloat()
        ) ?: MappedQrDetection(
            center = NormalizedPoint(0.5f, 0.5f),
            cornerDots = emptyList()
        )
    }

    val sparkleProgress = remember { Animatable(0f) }
    val sparkles = remember(detectedFrame) {
        if (detectedFrame == null) {
            emptyList()
        } else {
            val random = Random(detectedFrame.hashCode())
            List(26) { index ->
                QrSparkleDot(
                    offsetXFraction = (random.nextFloat() * 2f - 1f) * 1.05f,
                    offsetYFraction = (random.nextFloat() * 2f - 1f) * 1.05f,
                    delayFraction = random.nextFloat() * 0.45f,
                    durationFraction = 0.35f + random.nextFloat() * 0.25f,
                    maxRadiusDp = 1.6f + random.nextFloat() * 2.4f,
                    showGlint = index % 3 == 0
                )
            }
        }
    }

    LaunchedEffect(detectedFrame) {
        val frame = detectedFrame ?: return@LaunchedEffect
        sparkleProgress.snapTo(0f)
        sparkleProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 680, easing = LinearEasing)
        )
        onQrScanned(frame.payload)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "scan_line")
    val scanLineProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_line_y"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onSizeChanged { viewSize = it }
    ) {
        if (hasPermission) {
            CameraQrPreview(
                onQrDetected = { frame ->
                    if (detectedFrame == null) {
                        detectedFrame = frame
                    }
                }
            )

            // Dimmed outer scrim + clear scan cutout + animated brackets + floating QR lock dot
            val frameColor = if (detectedFrame != null) Color(0xFF22C55E) else BankQrTokens.ScannerFrame
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            ) {
                val boxSize = 260.dp.toPx().coerceAtMost(size.minDimension * 0.76f)
                val left = (size.width - boxSize) / 2f
                val top = (size.height - boxSize) / 2f
                val cornerRadius = 24.dp.toPx()

                // 1. Dark dimmed mask outside the scan frame
                drawRect(color = Color.Black.copy(alpha = 0.68f))

                // 2. Transparent cutout window for the scan area
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(left, top),
                    size = Size(boxSize, boxSize),
                    cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                    blendMode = BlendMode.Clear
                )

                // 3. Crisp corner brackets around cutout
                val strokeW = 4.dp.toPx()
                val bracketLen = 30.dp.toPx()
                val right = left + boxSize
                val bottom = top + boxSize

                // Top-left
                drawLine(frameColor, Offset(left, top + cornerRadius), Offset(left, top + cornerRadius + bracketLen), strokeW, StrokeCap.Round)
                drawLine(frameColor, Offset(left + cornerRadius, top), Offset(left + cornerRadius + bracketLen, top), strokeW, StrokeCap.Round)
                drawArc(frameColor, 180f, 90f, false, Offset(left, top), Size(cornerRadius * 2, cornerRadius * 2), style = Stroke(strokeW, cap = StrokeCap.Round))

                // Top-right
                drawLine(frameColor, Offset(right - cornerRadius - bracketLen, top), Offset(right - cornerRadius, top), strokeW, StrokeCap.Round)
                drawLine(frameColor, Offset(right, top + cornerRadius), Offset(right, top + cornerRadius + bracketLen), strokeW, StrokeCap.Round)
                drawArc(frameColor, 270f, 90f, false, Offset(right - cornerRadius * 2, top), Size(cornerRadius * 2, cornerRadius * 2), style = Stroke(strokeW, cap = StrokeCap.Round))

                // Bottom-left
                drawLine(frameColor, Offset(left, bottom - cornerRadius - bracketLen), Offset(left, bottom - cornerRadius), strokeW, StrokeCap.Round)
                drawLine(frameColor, Offset(left + cornerRadius, bottom), Offset(left + cornerRadius + bracketLen, bottom), strokeW, StrokeCap.Round)
                drawArc(frameColor, 90f, 90f, false, Offset(left, bottom - cornerRadius * 2), Size(cornerRadius * 2, cornerRadius * 2), style = Stroke(strokeW, cap = StrokeCap.Round))

                // Bottom-right
                drawLine(frameColor, Offset(right - cornerRadius - bracketLen, bottom), Offset(right - cornerRadius, bottom), strokeW, StrokeCap.Round)
                drawLine(frameColor, Offset(right, bottom - cornerRadius - bracketLen), Offset(right, bottom - cornerRadius), strokeW, StrokeCap.Round)
                drawArc(frameColor, 0f, 90f, false, Offset(right - cornerRadius * 2, bottom - cornerRadius * 2), Size(cornerRadius * 2, cornerRadius * 2), style = Stroke(strokeW, cap = StrokeCap.Round))

                // 4. Gentle scan line while searching
                if (detectedFrame == null) {
                    val linePad = 18.dp.toPx()
                    val lineY = top + linePad + (boxSize - linePad * 2) * scanLineProgress
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, frameColor.copy(alpha = 0.9f), Color.Transparent),
                            startX = left + linePad,
                            endX = right - linePad
                        ),
                        start = Offset(left + linePad, lineY),
                        end = Offset(right - linePad, lineY),
                        strokeWidth = 2.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // 5. Tiny bright-white random sparkling dots clinging to the detected QR area
                mappedDetection?.let { detection ->
                    val centerOffset = Offset(
                        x = detection.center.x * size.width,
                        y = detection.center.y * size.height
                    )
                    val maxCornerDist = detection.cornerDots.maxOfOrNull { pt ->
                        hypot(
                            (pt.x * size.width - centerOffset.x).toDouble(),
                            (pt.y * size.height - centerOffset.y).toDouble()
                        ).toFloat()
                    } ?: 88.dp.toPx()
                    val qrExtentPx = maxCornerDist.coerceIn(58.dp.toPx(), 132.dp.toPx())
                    val timeline = sparkleProgress.value

                    // Subtle small white finder-corner dots
                    val cornerAlpha = sin((timeline.coerceIn(0f, 1f)) * PI).toFloat().coerceIn(0f, 1f)
                    detection.cornerDots.forEach { pt ->
                        val pOffset = Offset(pt.x * size.width, pt.y * size.height)
                        drawCircle(
                            color = Color.White.copy(alpha = cornerAlpha * 0.35f),
                            radius = 6.dp.toPx(),
                            center = pOffset
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = cornerAlpha * 0.95f),
                            radius = 2.6.dp.toPx(),
                            center = pOffset
                        )
                    }

                    // Many small bright-white sparkles popping at random timings & offsets over QR
                    sparkles.forEach { dot ->
                        val localT = ((timeline - dot.delayFraction) / dot.durationFraction)
                            .coerceIn(0f, 1f)
                        if (localT > 0f && localT < 1f) {
                            val intensity = sin(localT * PI).toFloat().coerceIn(0f, 1f)
                            val dotCenter = Offset(
                                x = centerOffset.x + dot.offsetXFraction * qrExtentPx,
                                y = centerOffset.y + dot.offsetYFraction * qrExtentPx
                            )
                            val coreRadius = dot.maxRadiusDp.dp.toPx() * (0.45f + 0.55f * intensity)
                            drawCircle(
                                color = Color.White.copy(alpha = intensity * 0.26f),
                                radius = coreRadius * 2.5f,
                                center = dotCenter
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = intensity),
                                radius = coreRadius,
                                center = dotCenter
                            )
                            if (dot.showGlint) {
                                val arm = coreRadius * 2.3f
                                val stroke = 1.dp.toPx()
                                drawLine(
                                    color = Color.White.copy(alpha = intensity * 0.85f),
                                    start = Offset(dotCenter.x - arm, dotCenter.y),
                                    end = Offset(dotCenter.x + arm, dotCenter.y),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = Color.White.copy(alpha = intensity * 0.85f),
                                    start = Offset(dotCenter.x, dotCenter.y - arm),
                                    end = Offset(dotCenter.x, dotCenter.y + arm),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = strings.scannerHint,
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp, start = 24.dp, end = 24.dp)
                    .background(BankQrTokens.OverlayScrim, RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                textAlign = TextAlign.Center
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = strings.cameraPermissionNeeded,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text(strings.grantCameraPermission)
                }
            }
        }

        IconButton(
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 12.dp, end = 16.dp)
                .size(48.dp)
                .background(BankQrTokens.OverlayScrim, RoundedCornerShape(24.dp))
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = strings.closeAction,
                tint = Color.White
            )
        }
    }
}

@Composable
private fun CameraQrPreview(onQrDetected: (DetectedQrFrame) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val delivered = remember { AtomicBoolean(false) }
    val executor = remember { Executors.newSingleThreadExecutor() }

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(Unit) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        val mainExecutor = ContextCompat.getMainExecutor(context)

        providerFuture.addListener({
            val cameraProvider = providerFuture.get()
            val preview = Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
            }

            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also { imageAnalysis ->
                    imageAnalysis.setAnalyzer(executor, QrImageAnalyzer { frame ->
                        if (delivered.compareAndSet(false, true)) {
                            mainExecutor.execute { onQrDetected(frame) }
                        }
                    })
                }

            runCatching {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analysis
                )
            }
        }, mainExecutor)

        onDispose {
            runCatching {
                ProcessCameraProvider.getInstance(context).get().unbindAll()
            }
            executor.shutdown()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = Modifier.fillMaxSize()
    )
}

private class QrImageAnalyzer(
    private val onResult: (DetectedQrFrame) -> Unit
) : ImageAnalysis.Analyzer {
    private val reader = MultiFormatReader().apply {
        setHints(
            mapOf(
                DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
                DecodeHintType.CHARACTER_SET to "UTF-8"
            )
        )
    }

    override fun analyze(image: ImageProxy) {
        try {
            val plane = image.planes.firstOrNull() ?: return
            val buffer = plane.buffer
            val data = ByteArray(buffer.remaining())
            buffer.get(data)

            val source = PlanarYUVLuminanceSource(
                data,
                plane.rowStride,
                image.height,
                0,
                0,
                image.width,
                image.height,
                false
            )
            val bitmap = BinaryBitmap(HybridBinarizer(source))
            val result = reader.decodeWithState(bitmap)
            val text = result.text
            if (!text.isNullOrBlank()) {
                val points = result.resultPoints
                    ?.filterNotNull()
                    ?.map { it.x to it.y }
                    ?: emptyList()
                onResult(
                    DetectedQrFrame(
                        payload = text,
                        rawPoints = points,
                        imageWidth = image.width,
                        imageHeight = image.height,
                        rotationDegrees = image.imageInfo.rotationDegrees
                    )
                )
            }
        } catch (_: Exception) {
            // Frame did not contain a readable QR code
        } finally {
            reader.reset()
            image.close()
        }
    }
}
