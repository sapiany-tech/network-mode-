package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.components.GlassCard
import com.example.ui.components.UsageProgressBar
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAccent

@Composable
fun GuideScreen(
    completedSteps: Set<Int>,
    onToggleStep: (Int) -> Unit,
    onResetSteps: () -> Unit,
    onOpenNetworkMode: () -> Unit,
    onOpenAirplaneMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    var zoomedDrawable by remember { mutableStateOf<Pair<Int, String>?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.guide_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = stringResource(R.string.guide_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            // Progress Tracker Card
            GlassCard(
                accentBorder = CyanGlow.copy(alpha = 0.45f),
                contentPadding = 14.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.guide_progress_label, completedSteps.size, 5),
                        style = MaterialTheme.typography.titleSmall,
                        color = CyanGlow
                    )
                    if (completedSteps.isNotEmpty()) {
                        TextButton(
                            onClick = onResetSteps,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("guide_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.guide_reset_btn),
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                UsageProgressBar(
                    usedFraction = completedSteps.size / 5f,
                    color = if (completedSteps.size == 5) EmeraldSuccess else CyanGlow
                )
            }

            // Step 1
            GuideStepCard(
                stepNumber = 1,
                title = stringResource(R.string.guide_step1_title),
                description = stringResource(R.string.guide_step1_desc),
                accentColor = ElectricBlue,
                isDone = 1 in completedSteps,
                onToggleDone = { onToggleStep(1) },
                imageRes = R.drawable.img_guide_airplane,
                imageAspectRatio = 3f,
                onZoomImage = {
                    zoomedDrawable = R.drawable.img_guide_airplane to it
                },
                actionContent = {
                    OutlinedButton(
                        onClick = onOpenAirplaneMode,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("guide_step1_airplane_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AirplanemodeActive,
                            contentDescription = null,
                            tint = AmberWarning,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.guide_open_airplane_btn),
                            color = AmberWarning,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            )

            // Step 2
            GuideStepCard(
                stepNumber = 2,
                title = stringResource(R.string.guide_step2_title),
                description = stringResource(R.string.guide_step2_desc),
                accentColor = CyanGlow,
                isDone = 2 in completedSteps,
                onToggleDone = { onToggleStep(2) },
                actionContent = {
                    Button(
                        onClick = onOpenNetworkMode,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("guide_step2_open_mode_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.guide_step2_btn),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            )

            // Step 3 — Highlighted LTE/WCDMA image
            GuideStepCard(
                stepNumber = 3,
                title = stringResource(R.string.guide_step3_title),
                description = stringResource(R.string.guide_step3_desc),
                accentColor = CyanGlow,
                isDone = 3 in completedSteps,
                onToggleDone = { onToggleStep(3) },
                imageRes = R.drawable.img_guide_lte_wcdma,
                imageAspectRatio = 1080f / 680f,
                onZoomImage = {
                    zoomedDrawable = R.drawable.img_guide_lte_wcdma to it
                }
            )

            // Step 4 — Airplane toggle
            GuideStepCard(
                stepNumber = 4,
                title = stringResource(R.string.guide_step4_title),
                description = stringResource(R.string.guide_step4_desc),
                accentColor = AmberWarning,
                isDone = 4 in completedSteps,
                onToggleDone = { onToggleStep(4) },
                actionContent = {
                    OutlinedButton(
                        onClick = onOpenAirplaneMode,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("guide_step4_airplane_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AirplanemodeActive,
                            contentDescription = null,
                            tint = AmberWarning,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.guide_open_airplane_btn),
                            color = AmberWarning,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            )

            // Step 5 — Highlighted GSM/WCDMA/LTE image
            GuideStepCard(
                stepNumber = 5,
                title = stringResource(R.string.guide_step5_title),
                description = stringResource(R.string.guide_step5_desc),
                accentColor = VioletAccent,
                isDone = 5 in completedSteps,
                onToggleDone = { onToggleStep(5) },
                imageRes = R.drawable.img_guide_gsm_wcdma_lte,
                imageAspectRatio = 1080f / 680f,
                onZoomImage = {
                    zoomedDrawable = R.drawable.img_guide_gsm_wcdma_lte to it
                }
            )

            // Important Warning Note Card
            GlassCard(
                accentBorder = AmberWarning.copy(alpha = 0.8f),
                containerColor = AmberContainer.copy(alpha = 0.85f),
                contentPadding = 16.dp
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AmberWarning.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = AmberWarning,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(R.string.guide_note_title),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = AmberWarning
                        )
                        Text(
                            text = stringResource(R.string.guide_note_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    // Full-screen zoom preview dialog for instructional images
    zoomedDrawable?.let { (resId, title) ->
        Dialog(
            onDismissRequest = { zoomedDrawable = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DeepNavy.copy(alpha = 0.96f))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { zoomedDrawable = null },
                            modifier = Modifier.testTag("guide_zoom_close_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.guide_close),
                                tint = TextPrimary
                            )
                        }
                    }
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = title,
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, CyanGlow.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                    )
                    Button(
                        onClick = { zoomedDrawable = null },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(text = stringResource(R.string.guide_close))
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideStepCard(
    stepNumber: Int,
    title: String,
    description: String,
    accentColor: Color,
    isDone: Boolean,
    onToggleDone: () -> Unit,
    @DrawableRes imageRes: Int? = null,
    imageAspectRatio: Float = 1.6f,
    onZoomImage: ((String) -> Unit)? = null,
    actionContent: (@Composable () -> Unit)? = null
) {
    val activeAccent = if (isDone) EmeraldSuccess else accentColor
    GlassCard(
        accentBorder = activeAccent.copy(alpha = if (isDone) 0.75f else 0.45f),
        contentPadding = 16.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Checkable step badge with 48dp touch target
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggleDone)
                    .testTag("guide_step_check_$stepNumber"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (isDone) EmeraldSuccess else activeAccent.copy(alpha = 0.16f)
                        )
                        .border(
                            width = 1.5.dp,
                            color = activeAccent,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isDone) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = DeepNavy,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = stepNumber.toString(),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = activeAccent
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(R.string.guide_step_badge, stepNumber),
                    style = MaterialTheme.typography.labelSmall,
                    color = activeAccent
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        if (imageRes != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, NavyBorder, RoundedCornerShape(14.dp))
                    .clickable { onZoomImage?.invoke(title) }
                    .testTag("guide_step_image_$stepNumber")
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(imageAspectRatio)
                )
                Surface(
                    shape = RoundedCornerShape(topStart = 10.dp),
                    color = DeepNavy.copy(alpha = 0.80f),
                    modifier = Modifier.align(Alignment.BottomEnd)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ZoomIn,
                            contentDescription = null,
                            tint = CyanGlow,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stringResource(R.string.guide_tap_zoom),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        if (actionContent != null) {
            Spacer(modifier = Modifier.height(12.dp))
            actionContent()
        }
    }
}
