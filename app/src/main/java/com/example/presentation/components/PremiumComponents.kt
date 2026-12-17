package com.example.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalAppStrings
import com.example.core.localization.LocalLanguage
import com.example.core.localization.LocalNumeralStyle
import com.example.core.util.CurrencyFormatter
import com.example.core.util.DateUtils
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.LedgerTransactionEntity
import com.example.data.local.entity.ShopEntity
import com.example.domain.accounting.LedgerTransactionType
import com.example.ui.theme.BrandCalligraphyFont
import com.example.ui.theme.CanopyUrgentBadge
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.PlusJakartaSansFont
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmGold

enum class BrandWordmarkSize {
    Compact,
    Header,
    Medium,
    Hero
}

/**
 * Signature Bengali calligraphic brand wordmark ("জমাখরচ") rendered with the
 * bundled Galada display font, luminous emerald/gold gradient brush, subtle depth
 * shadow, and optional golden calligraphy underline flourish.
 */
@Composable
fun JomaKhorochWordmark(
    modifier: Modifier = Modifier,
    size: BrandWordmarkSize = BrandWordmarkSize.Header,
    onDarkSurface: Boolean = true,
    showFlourish: Boolean = false
) {
    val finance = LocalFinanceColors.current
    val fontSize = when (size) {
        BrandWordmarkSize.Compact -> 22.sp
        BrandWordmarkSize.Header -> 25.sp
        BrandWordmarkSize.Medium -> 31.sp
        BrandWordmarkSize.Hero -> 40.sp
    }
    val lineHeight = when (size) {
        BrandWordmarkSize.Compact -> 30.sp
        BrandWordmarkSize.Header -> 33.sp
        BrandWordmarkSize.Medium -> 42.sp
        BrandWordmarkSize.Hero -> 54.sp
    }

    val useGoldInk = onDarkSurface || finance.isDark
    val textBrush = remember(useGoldInk) {
        if (useGoldInk) {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFFF6DC),
                    SoftGold,
                    WarmGold
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    DarkGreen,
                    DeepEmerald,
                    Color(0xFF1F7A53)
                )
            )
        }
    }

    val shadow = remember(useGoldInk) {
        Shadow(
            color = if (useGoldInk) Color.Black.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.10f),
            offset = Offset(0f, 2f),
            blurRadius = if (useGoldInk) 4f else 2f
        )
    }

    val flourishWidth = when (size) {
        BrandWordmarkSize.Compact -> 64.dp
        BrandWordmarkSize.Header -> 76.dp
        BrandWordmarkSize.Medium -> 104.dp
        BrandWordmarkSize.Hero -> 132.dp
    }

    Column(
        modifier = modifier,
        horizontalAlignment = if (showFlourish) Alignment.CenterHorizontally else Alignment.Start
    ) {
        Text(
            text = "জমাখরচ",
            style = TextStyle(
                fontFamily = BrandCalligraphyFont,
                fontWeight = FontWeight.Normal,
                fontSize = fontSize,
                lineHeight = lineHeight,
                letterSpacing = 0.2.sp,
                brush = textBrush,
                shadow = shadow
            ),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip
        )
        if (showFlourish) {
            Canvas(
                modifier = Modifier
                    .width(flourishWidth)
                    .height(8.dp)
            ) {
                val midY = this.size.height * 0.45f
                val flourishBrush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        if (useGoldInk) SoftGold.copy(alpha = 0.90f) else WarmGold.copy(alpha = 0.95f),
                        Color.Transparent
                    )
                )
                val curve = Path().apply {
                    moveTo(0f, midY + 1.5f)
                    quadraticTo(this@Canvas.size.width * 0.5f, -1.5f, this@Canvas.size.width, midY + 1.5f)
                }
                drawPath(
                    path = curve,
                    brush = flourishBrush,
                    style = Stroke(width = 2.2f, cap = StrokeCap.Round)
                )
                // Central tiny gold diamond accent
                val cx = this.size.width * 0.5f
                val cy = midY + 1.5f
                val r = 2.6f
                val diamond = Path().apply {
                    moveTo(cx, cy - r)
                    lineTo(cx + r, cy)
                    lineTo(cx, cy + r)
                    lineTo(cx - r, cy)
                    close()
                }
                drawPath(
                    path = diamond,
                    color = if (useGoldInk) Color(0xFFFFF4D4) else WarmGold
                )
            }
        }
    }
}

/**
 * Branded Deep Emerald curved canopy header with Warm Gold bottom accent line,
 * wallet brand emblem, notification badge, and optional settings / back controls.
 */
@Composable
fun PremiumHeader(
    modifier: Modifier = Modifier,
    notificationCount: Int = 0,
    hasUrgentNotification: Boolean = false,
    onNotificationClick: (() -> Unit)? = null,
    onSettingsClick: (() -> Unit)? = null,
    onBackClick: (() -> Unit)? = null,
    subtitleOverride: String? = null,
    expandedContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    val strings = LocalAppStrings.current
    val numerals = LocalNumeralStyle.current
    val finance = LocalFinanceColors.current
    val bgColor = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(finance.canopyTop, finance.canopyMid, finance.canopyBottom)
                )
            )
    ) {
        // Subtle tonal arcs and crisp Warm Gold bottom curve sweep
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.045f),
                radius = size.width * 0.44f,
                center = Offset(size.width * 0.88f, size.height * 0.14f)
            )
            drawCircle(
                color = WarmGold.copy(alpha = 0.06f),
                radius = size.width * 0.28f,
                center = Offset(size.width * 0.12f, size.height * 0.82f)
            )

            // Bottom curved cutout into Warm Ivory / Dark background + gold rim
            val curveHeight = 20.dp.toPx()
            val goldBand = Path().apply {
                moveTo(0f, size.height - curveHeight - 3.dp.toPx())
                quadraticTo(
                    size.width * 0.5f,
                    size.height + curveHeight * 0.35f,
                    size.width,
                    size.height - curveHeight - 3.dp.toPx()
                )
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(
                path = goldBand,
                brush = Brush.horizontalGradient(
                    colors = listOf(WarmGold, SoftGold, WarmGold)
                )
            )

            val bgCutout = Path().apply {
                moveTo(0f, size.height - curveHeight + 1.5.dp.toPx())
                quadraticTo(
                    size.width * 0.5f,
                    size.height + curveHeight * 0.55f,
                    size.width,
                    size.height - curveHeight + 1.5.dp.toPx()
                )
                lineTo(size.width, size.height + 2f)
                lineTo(0f, size.height + 2f)
                close()
            }
            drawPath(path = bgCutout, color = bgColor)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 26.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (onBackClick != null) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(role = Role.Button, onClick = onBackClick)
                                .testTag("header_back_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                color = Color.White.copy(alpha = 0.14f),
                                shape = CircleShape,
                                border = BorderStroke(0.8.dp, WarmGold.copy(alpha = 0.45f)),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = strings.back,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.jomakhoroch_ic),
                            contentDescription = strings.appName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .testTag("header_brand_logo")
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        JomaKhorochWordmark(
                            size = BrandWordmarkSize.Header,
                            onDarkSurface = true
                        )
                        Text(
                            text = subtitleOverride ?: strings.tagline,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (onNotificationClick != null) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(role = Role.Button, onClick = onNotificationClick)
                                .testTag("dashboard_notifications_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (notificationCount > 0) Icons.Filled.NotificationsActive else Icons.Filled.Notifications,
                                contentDescription = if (LocalLanguage.current == AppLanguage.BANGLA) "নোটিফিকেশন" else "Notifications",
                                tint = Color.White,
                                modifier = Modifier.size(23.dp)
                            )
                            if (notificationCount > 0) {
                                Surface(
                                    color = if (hasUrgentNotification) CanopyUrgentBadge else WarmGold,
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 6.dp, end = 6.dp)
                                        .size(18.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = CurrencyFormatter.toLocalizedDigits(
                                                notificationCount.coerceAtMost(9).let {
                                                    if (notificationCount > 9) "9+" else it.toString()
                                                },
                                                numerals
                                            ),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (onSettingsClick != null) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(role = Role.Button, onClick = onSettingsClick)
                                .testTag("header_settings_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = strings.settings,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            if (expandedContent != null) {
                Spacer(Modifier.height(14.dp))
                expandedContent()
            }
        }
    }
}

/**
 * Standard screen title row placed immediately below [PremiumHeader] on sub-screens.
 */
@Composable
fun PremiumPageTitleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

/**
 * Deep Emerald section header banner with icon, title, and optional outlined action pill
 * (matches the reference Accounts, Diary, and Settings sections).
 */
@Composable
fun PremiumSectionBanner(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    actionTag: String? = null
) {
    val finance = LocalFinanceColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 4.dp),
        color = finance.sectionBannerBg
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = SoftGold,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = finance.sectionBannerContent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (actionLabel != null && onActionClick != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onActionClick)
                        .let { m -> if (actionTag != null) m.testTag(actionTag) else m }
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

/**
 * Tinted Income or Expense metric card with circular directional icon badge and optional comparison line.
 */
@Composable
fun IncomeExpenseCard(
    title: String,
    amountPoisha: Long,
    isIncome: Boolean,
    modifier: Modifier = Modifier,
    hidden: Boolean = false,
    deltaNote: String? = null,
    onClick: (() -> Unit)? = null
) {
    val numerals = LocalNumeralStyle.current
    val finance = LocalFinanceColors.current
    val accent = if (isIncome) finance.income else finance.expense
    val container = if (isIncome) finance.incomeContainer else finance.expenseContainer
    val borderColor = if (isIncome) finance.incomeBorder else finance.expenseBorder

    Card(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .let { if (onClick != null) it.clickable(onClick = onClick) else it },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = container),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isIncome) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (hidden) "৳ ••••" else CurrencyFormatter.formatPoisha(amountPoisha, numerals),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlusJakartaSansFont,
                            fontWeight = FontWeight.Bold
                        ),
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (!deltaNote.isNullOrBlank()) {
                Surface(
                    color = accent.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = deltaNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

/**
 * Pill-shaped Search Bar matching Transactions and Pocket Diary mockups.
 */
@Composable
fun PremiumSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    inputTag: String = "premium_search_input"
) {
    val focusManager = LocalFocusManager.current
    var isFocused by remember { mutableStateOf(false) }
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = tween(180),
        label = "search_border"
    )

    Surface(
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (isFocused) 1.4.dp else 1.dp, borderColor),
        shadowElevation = if (isFocused) 2.dp else 0.5.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 14.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused }
                        .testTag(inputTag)
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = LocalAppStrings.current.close,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * Pill-shaped Filter Chip with optional leading icon and smooth selected state.
 */
@Composable
fun PremiumFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    selectedBgColor: Color = MaterialTheme.colorScheme.primary,
    unselectedBgColor: Color = MaterialTheme.colorScheme.surface,
    selectedContentColor: Color = MaterialTheme.colorScheme.onPrimary,
    unselectedContentColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val haptic = LocalHapticFeedback.current
    val finance = LocalFinanceColors.current
    val resolvedUnselectedBg = if (finance.isDark && unselectedBgColor == MaterialTheme.colorScheme.surface) {
        MaterialTheme.colorScheme.surfaceContainer
    } else unselectedBgColor
    val bg by animateColorAsState(
        targetValue = if (selected) selectedBgColor else resolvedUnselectedBg,
        animationSpec = tween(180),
        label = "chip_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) selectedContentColor else unselectedContentColor,
        animationSpec = tween(180),
        label = "chip_fg"
    )

    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .clickable(role = Role.Tab) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) selectedBgColor else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

data class PremiumNavItem(
    val id: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

/**
 * Floating Deep Emerald pill-shaped bottom navigation bar with vertical hairline dividers
 * and Warm Gold selected accent — respects system navigation bar insets safely.
 */
@Composable
fun PremiumBottomNavigation(
    items: List<PremiumNavItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val finance = LocalFinanceColors.current
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp),
            shape = RoundedCornerShape(22.dp),
            color = finance.navBarContainer,
            border = BorderStroke(
                width = if (finance.isDark) 1.15.dp else 1.dp,
                color = if (finance.isDark) finance.goldAccent.copy(alpha = 0.45f) else WarmGold.copy(alpha = 0.35f)
            ),
            shadowElevation = if (finance.isDark) 10.dp else 6.dp
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { idx, item ->
                    val isSelected = item.id == selectedId
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) finance.navBarSelected else finance.navBarUnselected,
                        animationSpec = tween(200),
                        label = "nav_fg_${item.id}"
                    )
                    val indicatorWidth by animateDpAsState(
                        targetValue = if (isSelected) 44.dp else 0.dp,
                        animationSpec = tween(220),
                        label = "nav_ind_${item.id}"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.08f else 1f,
                        animationSpec = tween(180),
                        label = "nav_scale_${item.id}"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .semantics { selected = isSelected }
                            .clickable(role = Role.Tab) {
                                if (!isSelected) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(item.id)
                                }
                            }
                            .testTag("nav_${item.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (indicatorWidth > 0.dp) {
                            // Animated Warm Gold top & bottom indicator bars
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .width(indicatorWidth)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
                                    .background(WarmGold)
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .width(indicatorWidth)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                    .background(WarmGold)
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier
                                    .size(23.dp)
                                    .scale(iconScale)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (idx < items.lastIndex) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(30.dp)
                                .background(Color.White.copy(alpha = 0.18f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier.height(50.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) = EmptyStateCard(
    icon = icon,
    title = title,
    subtitle = subtitle,
    modifier = modifier,
    actionLabel = actionLabel,
    onAction = onAction
)

