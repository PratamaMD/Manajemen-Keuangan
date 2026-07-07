package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

// ================= LIQUID GLASS BACKGROUND =================

@Composable
fun GlassBackground(
    content: @Composable BoxScope.() -> Unit
) {
    // Elegant pulsing animations for the "liquid" glowing background blobs
    val infiniteTransition = rememberInfiniteTransition(label = "BackgroundGlow")
    
    val pulseX1 by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseX1"
    )
    
    val pulseY1 by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseY1"
    )

    val pulseX2 by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseX2"
    )

    val pulseY2 by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseY2"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GlassBackground)
            .drawBehind {
                // Draw 3 primary glowing liquid blobs to illuminate the glass cards
                
                // Cyan Glow Blob
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(CyanNeon.copy(alpha = 0.25f), Color.Transparent),
                        center = Offset(size.width * pulseX1, size.height * pulseY1),
                        radius = size.width * 0.7f
                    ),
                    radius = size.width * 0.7f,
                    center = Offset(size.width * pulseX1, size.height * pulseY1)
                )

                // Pink Glow Blob
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(PinkNeon.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * pulseX2, size.height * pulseY2),
                        radius = size.width * 0.65f
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * pulseX2, size.height * pulseY2)
                )

                // Purple Accent Blob (Middle Center)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(PurpleNeon.copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.5f),
                        radius = size.width * 0.8f
                    ),
                    radius = size.width * 0.8f,
                    center = Offset(size.width * 0.5f, size.height * 0.5f)
                )
            },
        content = content
    )
}

// ================= GLASS CARD (FROSTED GLASS EFFECT) =================

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    borderWidth: Dp = 1.dp,
    useDarkTranslucency: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val baseBgColor = if (useDarkTranslucency) GlassCardBgDark else GlassCardBg
    
    val cardModifier = if (onClick != null) {
        modifier
            .clip(shape)
            .clickable(onClick = onClick)
    } else {
        modifier.clip(shape)
    }

    Column(
        modifier = cardModifier
            .background(baseBgColor)
            .border(
                width = borderWidth,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.35f),
                        Color.White.copy(alpha = 0.05f),
                        PurpleNeon.copy(alpha = 0.15f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(100f, 400f)
                ),
                shape = shape
            )
            .padding(20.dp),
        content = content
    )
}

// ================= GLASS TEXT FIELD =================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    isError: Boolean = false,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    testTag: String = ""
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = TextGray, style = MaterialTheme.typography.bodyMedium) },
        keyboardOptions = keyboardOptions,
        isError = isError,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextWhite),
        singleLine = true,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White.copy(alpha = 0.08f),
            unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
            focusedIndicatorColor = CyanNeon,
            unfocusedIndicatorColor = Color.White.copy(alpha = 0.2f),
            errorIndicatorColor = PinkNeon,
            focusedLabelColor = CyanNeon,
            unfocusedLabelColor = TextGray,
            cursorColor = CyanNeon
        ),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
            .testTag(testTag)
    )
}

// ================= GLASS BUTTON =================

@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: ButtonColors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
    glowColor: Color = CyanNeon,
    testTag: String = ""
) {
    Button(
        onClick = onClick,
        colors = colors,
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(27.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        glowColor.copy(alpha = 0.35f),
                        PurpleNeon.copy(alpha = 0.25f)
                    )
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.6f),
                        glowColor.copy(alpha = 0.2f)
                    )
                ),
                shape = RoundedCornerShape(27.dp)
            )
            .testTag(testTag)
    ) {
        Text(
            text = text,
            color = TextWhite,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    }
}

// ================= GLASS OUTLINED BUTTON =================

@Composable
fun GlassOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.06f)),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
            .testTag(testTag)
    ) {
        Text(
            text = text,
            color = TextWhite,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

// ================= GLASS SEGMENTED CONTROL =================

@Composable
fun GlassSegmentedControl(
    items: List<String>,
    selectedIndex: Int,
    onSegmentSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(24.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items.forEachIndexed { index, text ->
            val isSelected = index == selectedIndex
            
            val backgroundBrush = if (isSelected) {
                Brush.horizontalGradient(
                    colors = listOf(
                        CyanNeon.copy(alpha = 0.4f),
                        PurpleNeon.copy(alpha = 0.3f)
                    )
                )
            } else {
                Brush.linearGradient(colors = listOf(Color.Transparent, Color.Transparent))
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(20.dp))
                    .background(backgroundBrush)
                    .border(
                        width = if (isSelected) 1.dp else 0.dp,
                        color = if (isSelected) Color.White.copy(alpha = 0.3f) else Color.Transparent,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable { onSegmentSelected(index) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = text,
                    color = if (isSelected) TextWhite else TextGray,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

// ================= DYNAMIC GLASS RING CHART (PIE CHART) =================

@Composable
fun GlassRingChart(
    data: List<Pair<String, Double>>,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    centerLabel: String = "",
    centerValue: String = ""
) {
    val total = data.sumOf { it.second }
    
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            val strokeWidth = 32.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val arcSize = Size(diameter, diameter)
            val topLeft = Offset(
                (size.width - diameter) / 2,
                (size.height - diameter) / 2
            )
            
            if (total == 0.0) {
                // Draw default gray ring
                drawArc(
                    color = Color.White.copy(alpha = 0.15f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            } else {
                var currentAngle = -90f
                data.forEachIndexed { index, pair ->
                    val sweepAngle = ((pair.second / total) * 360f).toFloat()
                    val color = colors.getOrElse(index) { Color.Gray }
                    
                    drawArc(
                        color = color,
                        startAngle = currentAngle,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    currentAngle += sweepAngle
                }
            }
        }
        
        // Center text label
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerLabel,
                color = TextGray,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = centerValue,
                color = TextWhite,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ================= DYNAMIC GLASS BAR CHART =================

@Composable
fun GlassBarChart(
    labels: List<String>,
    values: List<Float>,
    modifier: Modifier = Modifier,
    barColor: Color = CyanNeon
) {
    val maxValue = (values.maxOrNull() ?: 10f).coerceAtLeast(1f)
    
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        labels.forEachIndexed { index, label ->
            val valPercent = (values.getOrElse(index) { 0f } / maxValue).coerceIn(0f, 1f)
            
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier.weight(1f)
            ) {
                // Glassy Vertical Bar
                Box(
                    modifier = Modifier
                        .width(20.dp)
                        .height(140.dp * valPercent + 8.dp) // responsive bar height
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    barColor,
                                    PurpleNeon.copy(alpha = 0.4f),
                                    Color.White.copy(alpha = 0.1f)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(10.dp)
                        )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = label,
                    color = TextGray,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// ================= UTILITY ICON PICKER =================

// Standard vector icons translated from names
@Composable
fun getCategoryIcon(name: String, modifier: Modifier = Modifier, color: Color = Color.White) {
    val icon = when (name) {
        "shopping_bag" -> androidx.compose.material.icons.Icons.Filled.Favorite
        "restaurant" -> androidx.compose.material.icons.Icons.Filled.Favorite
        "directions_car" -> androidx.compose.material.icons.Icons.Filled.Home
        "home" -> androidx.compose.material.icons.Icons.Filled.Home
        "school" -> androidx.compose.material.icons.Icons.Filled.Home
        "medical_services" -> androidx.compose.material.icons.Icons.Filled.Favorite
        "sports_esports" -> androidx.compose.material.icons.Icons.Filled.Favorite
        "work" -> androidx.compose.material.icons.Icons.Filled.Home
        "trending_up" -> androidx.compose.material.icons.Icons.Filled.ArrowForward
        "card_giftcard" -> androidx.compose.material.icons.Icons.Filled.Favorite
        "account_balance" -> androidx.compose.material.icons.Icons.Filled.Home
        "wallet" -> androidx.compose.material.icons.Icons.Filled.Favorite
        "payment" -> androidx.compose.material.icons.Icons.Filled.Check
        "credit_card" -> androidx.compose.material.icons.Icons.Filled.Lock
        "attach_money" -> androidx.compose.material.icons.Icons.Filled.Check
        else -> androidx.compose.material.icons.Icons.Filled.Home
    }
    Icon(
        imageVector = icon,
        contentDescription = name,
        tint = color,
        modifier = modifier
    )
}
