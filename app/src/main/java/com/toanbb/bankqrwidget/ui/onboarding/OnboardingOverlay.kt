package com.toanbb.bankqrwidget.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.toanbb.bankqrwidget.R
import com.toanbb.bankqrwidget.domain.model.AppLanguage
import com.toanbb.bankqrwidget.ui.i18n.LocalAppStrings
import kotlin.math.roundToInt

private data class GuideStepInfo(
    val targetTab: Int,
    val pointUpward: Boolean,
    val icon: ImageVector,
    val title: String,
    val description: String
)

@Composable
fun FirstLaunchOnboardingOverlay(
    selectedLanguage: AppLanguage,
    startAtGuide: Boolean = false,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSwitchTab: (Int) -> Unit,
    onFinish: () -> Unit
) {
    val strings = LocalAppStrings.current
    // Step 0 = Language Picker, Steps 1..4 = Guided Walkthrough ("Guide Dance")
    var step by remember(startAtGuide) { mutableIntStateOf(if (startAtGuide) 1 else 0) }

    val guideSteps = listOf(
        GuideStepInfo(
            targetTab = 0,
            pointUpward = true,
            icon = Icons.Default.QrCodeScanner,
            title = strings.guideStep1Title,
            description = strings.guideStep1Desc
        ),
        GuideStepInfo(
            targetTab = 0,
            pointUpward = false,
            icon = Icons.Default.QrCode2,
            title = strings.guideStep2Title,
            description = strings.guideStep2Desc
        ),
        GuideStepInfo(
            targetTab = 1,
            pointUpward = false,
            icon = Icons.Default.Widgets,
            title = strings.guideStep3Title,
            description = strings.guideStep3Desc
        ),
        GuideStepInfo(
            targetTab = 2,
            pointUpward = true,
            icon = Icons.Default.Palette,
            title = strings.guideStep4Title,
            description = strings.guideStep4Desc
        )
    )

    LaunchedEffect(step) {
        if (step in 1..guideSteps.size) {
            onSwitchTab(guideSteps[step - 1].targetTab)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "guide_bounce")
    val bounceOffset by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "guide_arrow_bounce"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.68f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            ),
        contentAlignment = if (step == 0) Alignment.Center else Alignment.BottomCenter
    ) {
        if (step == 0) {
            LanguageWelcomeCard(
                selectedLanguage = selectedLanguage,
                onSelectLanguage = onSelectLanguage,
                onContinue = { step = 1 },
                onSkip = onFinish
            )
        } else {
            val current = guideSteps[step - 1]
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 92.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (current.pointUpward) {
                    Icon(
                        imageVector = Icons.Default.ArrowUpward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .size(34.dp)
                            .offset { IntOffset(0, bounceOffset.roundToInt()) }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
                ) {
                    AnimatedContent(targetState = step, label = "guide_step_anim") { currentStep ->
                        val info = guideSteps[currentStep - 1]
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = info.icon,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Text(
                                    text = info.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Text(
                                text = info.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    repeat(guideSteps.size) { index ->
                                        val active = index == currentStep - 1
                                        Box(
                                            modifier = Modifier
                                                .size(if (active) 10.dp else 8.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (active) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.outlineVariant
                                                )
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(onClick = onFinish) {
                                        Text(strings.guideSkipBtn)
                                    }
                                    Button(
                                        onClick = {
                                            if (currentStep < guideSteps.size) {
                                                step = currentStep + 1
                                            } else {
                                                onSwitchTab(0)
                                                onFinish()
                                            }
                                        }
                                    ) {
                                        Text(
                                            if (currentStep < guideSteps.size) strings.guideNextBtn
                                            else strings.guideDoneBtn
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (!current.pointUpward) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowDownward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .size(34.dp)
                            .offset { IntOffset(0, bounceOffset.roundToInt()) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LanguageWelcomeCard(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onContinue: () -> Unit,
    onSkip: () -> Unit
) {
    val strings = LocalAppStrings.current
    val effectiveIsVi = when (selectedLanguage) {
        AppLanguage.VI -> true
        AppLanguage.EN -> false
        AppLanguage.SYSTEM -> strings.isVietnamese
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.app_logo),
                contentDescription = "Bank QR Widget",
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )

            Text(
                text = strings.onboardingWelcomeTitle,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )

            Text(
                text = strings.onboardingChooseLangSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            LanguageChoiceRow(
                title = "Tiếng Việt",
                subtitle = "Việt Nam",
                selected = effectiveIsVi,
                onClick = { onSelectLanguage(AppLanguage.VI) }
            )

            LanguageChoiceRow(
                title = "English",
                subtitle = "International",
                selected = !effectiveIsVi,
                onClick = { onSelectLanguage(AppLanguage.EN) }
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(strings.onboardingContinueBtn)
            }

            TextButton(onClick = onSkip) {
                Text(strings.guideSkipBtn)
            }
        }
    }
}

@Composable
private fun LanguageChoiceRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            )
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (selected) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}
