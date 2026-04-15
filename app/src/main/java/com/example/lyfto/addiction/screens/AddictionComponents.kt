// File: app/src/main/java/com/example/lyfto/addiction/screens/AddictionComponents.kt

package com.example.lyfto.addiction.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lyfto.addiction.models.InsightType
import com.example.lyfto.addiction.models.RecoveryInsight
import com.example.lyfto.addiction.models.StreakDisplay
import com.example.lyfto.ui.theme.ThemeManager

// ── Design Tokens ─────────────────────────────────────────────────────────────
object AddictionColors {
    // Backgrounds
    val BgLight      get() = Color(0xFFFFFFFF)
    val BgDark       get() = Color(0xFF0D0F1A)
    val Bg           get() = if (ThemeManager.isDarkMode) BgDark else BgLight

    // Surfaces
    val Surface1Light get() = Color(0xFFF4F6FB)
    val Surface1Dark  get() = Color(0xFF161829)
    val Surface1      get() = if (ThemeManager.isDarkMode) Surface1Dark else Surface1Light

    val Surface2Light get() = Color(0xFFE9EEF6)
    val Surface2Dark  get() = Color(0xFF1E2035)
    val Surface2      get() = if (ThemeManager.isDarkMode) Surface2Dark else Surface2Light

    // Primary accent — #48B8F9 in light, violet in dark
    val AccentPrimary  get() = if (ThemeManager.isDarkMode) Color(0xFF7C3AED) else Color(0xFF48B8F9)
    val AccentViolet        = Color(0xFF7C3AED)
    val AccentCyan          = Color(0xFF06B6D4)
    val AccentRose          = Color(0xFFE11D48)
    val AccentAmber         = Color(0xFFF59E0B)
    val AccentGreen         = Color(0xFF10B981)

    // Text
    val TextPrimary  get() = if (ThemeManager.isDarkMode) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val TextSecond   get() = if (ThemeManager.isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569)
    val TextMuted    get() = if (ThemeManager.isDarkMode) Color(0xFF475569) else Color(0xFF94A3B8)

    val DividerColor get() = if (ThemeManager.isDarkMode) Color(0xFF1E2942) else Color(0xFFE2E8F0)

    // Gradients
    val PrimaryGradient get() = if (ThemeManager.isDarkMode)
        Brush.linearGradient(colors = listOf(Color(0xFF7C3AED), Color(0xFF4F46E5)))
    else
        Brush.linearGradient(colors = listOf(Color(0xFF48B8F9), Color(0xFF0EA5E9)))

    val CyanGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF06B6D4), Color(0xFF3B82F6))
    )
    val RoseGradient = Brush.linearGradient(
        colors = listOf(Color(0xFFE11D48), Color(0xFFDC2626))
    )
    val GreenGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF10B981), Color(0xFF059669))
    )
    val AmberGradient = Brush.linearGradient(
        colors = listOf(Color(0xFFF59E0B), Color(0xFFD97706))
    )
    // Keep PurpleGradient as alias for dark streak card
    val PurpleGradient get() = PrimaryGradient
}

// ── Top App Bar ───────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddictionTopBar(title: String, onBack: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text       = title,
                color      = AddictionColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize   = 18.sp
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector        = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint               = AddictionColors.TextPrimary
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = AddictionColors.Bg
        )
    )
}

// ── Streak Counter Card ───────────────────────────────────────────────────────
@Composable
fun StreakCounterCard(streak: StreakDisplay, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(AddictionColors.PrimaryGradient)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text       = "🔥 Current Streak",
                fontSize   = 14.sp,
                color      = Color.White.copy(alpha = 0.8f),
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                StreakUnit(value = streak.days,    label = "Days")
                StreakSeparator()
                StreakUnit(value = streak.hours,   label = "Hrs")
                StreakSeparator()
                StreakUnit(value = streak.minutes, label = "Min")
                StreakSeparator()
                StreakUnit(value = streak.seconds, label = "Sec")
            }
        }
    }
}

@Composable
private fun StreakUnit(value: Long, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text       = value.toString().padStart(2, '0'),
            fontSize   = 36.sp,
            fontWeight = FontWeight.ExtraBold,
            color      = Color.White
        )
        Text(
            text     = label,
            fontSize = 11.sp,
            color    = Color.White.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun StreakSeparator() {
    Text(
        text       = ":",
        fontSize   = 30.sp,
        fontWeight = FontWeight.Bold,
        color      = Color.White.copy(alpha = 0.5f),
        modifier   = Modifier.padding(horizontal = 6.dp)
    )
}

// ── Stat Card ─────────────────────────────────────────────────────────────────
@Composable
fun StatCard(
    label    : String,
    value    : String,
    emoji    : String,
    gradient : Brush,
    modifier : Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(gradient)
            .padding(16.dp)
    ) {
        Column {
            Text(emoji, fontSize = 22.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text       = value,
                fontSize   = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color      = Color.White
            )
            Text(
                text     = label,
                fontSize = 12.sp,
                color    = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

// ── Surface Card wrapper ──────────────────────────────────────────────────────
@Composable
fun AddictionCard(
    modifier : Modifier = Modifier,
    content  : @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation    = if (ThemeManager.isDarkMode) 4.dp else 2.dp,
                shape        = RoundedCornerShape(20.dp),
                spotColor    = Color.Black.copy(if (ThemeManager.isDarkMode) 0.3f else 0.08f)
            )
            .clip(RoundedCornerShape(20.dp))
            .background(AddictionColors.Surface1)
            .padding(20.dp),
        content = content
    )
}

// ── Section Header ────────────────────────────────────────────────────────────
@Composable
fun SectionHeader(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Text(
            text       = title,
            fontSize   = 15.sp,
            fontWeight = FontWeight.Bold,
            color      = AddictionColors.TextPrimary
        )
        if (action != null && onAction != null) {
            Text(
                text     = action,
                fontSize = 12.sp,
                color    = AddictionColors.AccentPrimary,
                modifier = Modifier.clickable { onAction() }
            )
        }
    }
}

// ── Insight Card ──────────────────────────────────────────────────────────────
@Composable
fun InsightCard(insight: RecoveryInsight) {
    val (bgColor, borderColor) = when (insight.type) {
        InsightType.WARNING  -> Pair(AddictionColors.AccentRose.copy(0.08f),  AddictionColors.AccentRose.copy(0.3f))
        InsightType.POSITIVE -> Pair(AddictionColors.AccentGreen.copy(0.08f), AddictionColors.AccentGreen.copy(0.3f))
        InsightType.INFO     -> Pair(AddictionColors.AccentPrimary.copy(0.08f), AddictionColors.AccentPrimary.copy(0.3f))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(insight.emoji, fontSize = 20.sp)
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text       = insight.title,
                fontSize   = 13.sp,
                fontWeight = FontWeight.Bold,
                color      = AddictionColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text     = insight.message,
                fontSize = 12.sp,
                color    = AddictionColors.TextSecond
            )
        }
    }
}

// ── Chip Selector ─────────────────────────────────────────────────────────────
@Composable
fun ChipSelector(
    options  : List<String>,
    selected : Set<String>,
    onToggle : (String) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(options) { option ->
            val isSelected = option in selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(
                        if (isSelected) AddictionColors.AccentPrimary
                        else AddictionColors.Surface2
                    )
                    .border(
                        1.dp,
                        if (isSelected) AddictionColors.AccentPrimary
                        else AddictionColors.DividerColor,
                        RoundedCornerShape(50.dp)
                    )
                    .clickable { onToggle(option) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text       = option,
                    fontSize   = 12.sp,
                    color      = if (isSelected) Color.White else AddictionColors.TextSecond,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}

// ── Urge Slider ───────────────────────────────────────────────────────────────
@Composable
fun UrgeSlider(value: Int, onValueChange: (Int) -> Unit) {
    val color = when {
        value <= 3 -> AddictionColors.AccentGreen
        value <= 6 -> AddictionColors.AccentAmber
        else       -> AddictionColors.AccentRose
    }
    Column {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Text("Urge Level", fontSize = 13.sp, color = AddictionColors.TextSecond)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(color.copy(0.15f))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text       = "$value / 10",
                    fontSize   = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color      = color
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Slider(
            value         = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange    = 0f..10f,
            steps         = 9,
            colors        = SliderDefaults.colors(
                thumbColor         = color,
                activeTrackColor   = color,
                inactiveTrackColor = AddictionColors.Surface2
            )
        )
    }
}

// ── Dark Text Field ───────────────────────────────────────────────────────────
@Composable
fun DarkTextField(
    value         : String,
    onValueChange : (String) -> Unit,
    label         : String,
    placeholder   : String = "",
    minLines      : Int = 1,
    maxLines      : Int = 4
) {
    OutlinedTextField(
        value         = value,
        onValueChange = onValueChange,
        label         = { Text(label, color = AddictionColors.TextSecond) },
        placeholder   = { Text(placeholder, color = AddictionColors.TextMuted, fontSize = 13.sp) },
        minLines      = minLines,
        maxLines      = maxLines,
        modifier      = Modifier.fillMaxWidth(),
        colors        = OutlinedTextFieldDefaults.colors(
            focusedBorderColor   = AddictionColors.AccentPrimary,
            unfocusedBorderColor = AddictionColors.DividerColor,
            focusedTextColor     = AddictionColors.TextPrimary,
            unfocusedTextColor   = AddictionColors.TextPrimary,
            cursorColor          = AddictionColors.AccentPrimary,
            focusedLabelColor    = AddictionColors.AccentPrimary
        )
    )
}

// ── Primary CTA Button ────────────────────────────────────────────────────────
@Composable
fun AddictionPrimaryButton(
    text     : String,
    onClick  : () -> Unit,
    gradient : Brush = AddictionColors.PrimaryGradient,
    modifier : Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(gradient)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text       = text,
            fontSize   = 16.sp,
            fontWeight = FontWeight.Bold,
            color      = Color.White,
            textAlign  = TextAlign.Center
        )
    }
}

// ── Dark Mode Toggle Button ───────────────────────────────────────────────────
@Composable
fun DarkModeToggleButton() {
    val isDark = ThemeManager.isDarkMode
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AddictionColors.Surface1)
            .border(1.dp, AddictionColors.DividerColor, RoundedCornerShape(16.dp))
            .clickable { ThemeManager.isDarkMode = !isDark }
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector        = if (isDark) Icons.Default.DarkMode else Icons.Default.LightMode,
                    contentDescription = null,
                    tint               = AddictionColors.AccentPrimary,
                    modifier           = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text       = if (isDark) "Dark Mode" else "Light Mode",
                        fontSize   = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color      = AddictionColors.TextPrimary
                    )
                    Text(
                        text     = "Tap to switch theme",
                        fontSize = 12.sp,
                        color    = AddictionColors.TextSecond
                    )
                }
            }
            Switch(
                checked         = isDark,
                onCheckedChange = { ThemeManager.isDarkMode = it },
                colors          = SwitchDefaults.colors(
                    checkedThumbColor   = Color.White,
                    checkedTrackColor   = AddictionColors.AccentPrimary,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = AddictionColors.DividerColor
                )
            )
        }
    }
}