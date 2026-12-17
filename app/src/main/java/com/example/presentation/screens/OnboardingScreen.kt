package com.example.presentation.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.R
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalLanguage
import com.example.core.localization.LocalNumeralStyle
import com.example.core.util.CurrencyFormatter
import com.example.presentation.components.BrandWordmarkSize
import com.example.presentation.components.JomaKhorochWordmark
import com.example.ui.theme.CanopyCreamText
import com.example.ui.theme.CanopyMintAccent
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.PlusJakartaSansFont
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmGold
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private data class OnboardingFeaturePill(
    val icon: ImageVector,
    val labelBn: String,
    val labelEn: String
)

private data class FloatingPreviewBadge(
    val icon: ImageVector,
    val accentColor: Color,
    val titleBn: String,
    val titleEn: String,
    val subtitleBn: String,
    val subtitleEn: String
)

private data class OnboardingSlide(
    @DrawableRes val illustrationRes: Int?,
    val isSetupSlide: Boolean = false,
    val heroTopColor: Color,
    val heroBottomColor: Color,
    val eyebrowBn: String,
    val eyebrowEn: String,
    val titleBn: String,
    val titleEn: String,
    val descriptionBn: String,
    val descriptionEn: String,
    val topBadge: FloatingPreviewBadge? = null,
    val bottomBadge: FloatingPreviewBadge? = null,
    val featurePills: List<OnboardingFeaturePill> = emptyList()
)

/**
 * Modern 4-step Emerald Storyboard onboarding experience:
 * - Story-style segmented progress bar & official JomaKhoroch brand header
 * - Full-bleed atmospheric emerald hero stage with floating live Bengali micro-cards
 * - Sculpted bottom editorial deck adapting seamlessly to Light & Dark modes
 * - Dedicated final Quick Start slide for optional starting cash balance
 */
@Composable
fun OnboardingScreen(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onComplete: (openingBalancePoisha: Long?) -> Unit,
    modifier: Modifier = Modifier
) {
    val language = LocalLanguage.current
    val numerals = LocalNumeralStyle.current
    val finance = LocalFinanceColors.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val isBn = language == AppLanguage.BANGLA

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = !finance.isDark
        }
    }

    val slides = remember {
        listOf(
            OnboardingSlide(
                illustrationRes = R.drawable.img_onboard_ledger,
                heroTopColor = Color(0xFF062C1D),
                heroBottomColor = Color(0xFF14593B),
                eyebrowBn = "স্মার্ট দৈনিক হিসাব",
                eyebrowEn = "Smart Daily Ledger",
                titleBn = "প্রতিদিনের আয়-খরচ এক নজরে",
                titleEn = "Every Taka tracked with clarity",
                descriptionBn = "ব্যক্তিগত, পরিবার ও ব্যবসার জন্য আলাদা খাতা, মাসিক বাজেট সতর্কতা এবং মুহূর্তেই PDF রিপোর্ট।",
                descriptionEn = "Organize separate books with live cash balance, category budgets, and instant PDF statements.",
                topBadge = FloatingPreviewBadge(
                    icon = Icons.Filled.AccountBalanceWallet,
                    accentColor = Color(0xFF4BE09A),
                    titleBn = "+৳ ১৫,০০০",
                    titleEn = "+৳ 15,000",
                    subtitleBn = "আয় যুক্ত হয়েছে",
                    subtitleEn = "Income logged"
                ),
                bottomBadge = FloatingPreviewBadge(
                    icon = Icons.Filled.BarChart,
                    accentColor = SoftGold,
                    titleBn = "বাজেট • ৭২%",
                    titleEn = "Budget • 72%",
                    subtitleBn = "নিরাপদ সীমায় আছে",
                    subtitleEn = "On track this month"
                ),
                featurePills = listOf(
                    OnboardingFeaturePill(Icons.Filled.MenuBook, "একাধিক খাতা", "Multi-Book"),
                    OnboardingFeaturePill(Icons.Filled.BarChart, "বাজেট অ্যালার্ট", "Budgets"),
                    OnboardingFeaturePill(Icons.Filled.PictureAsPdf, "PDF রিপোর্ট", "PDF Report")
                )
            ),
            OnboardingSlide(
                illustrationRes = R.drawable.img_onboard_shop_loan,
                heroTopColor = Color(0xFF073124),
                heroBottomColor = Color(0xFF125B4A),
                eyebrowBn = "বাকি ও পাওনা-দেনা",
                eyebrowEn = "Shop Dues & Loans",
                titleBn = "দোকানের বাকি ও ধার কখনো ভুলবেন না",
                titleEn = "Zero confusion on dues & loans",
                descriptionBn = "পণ্যভিত্তিক বাজারের তালিকা, আংশিক পরিশোধ এবং বন্ধুবান্ধবের পাওনা-দেনা রাখুন একদম স্বচ্ছভাবে।",
                descriptionEn = "Record itemized shop bills, partial settlements, and personal lending or borrowing accurately.",
                topBadge = FloatingPreviewBadge(
                    icon = Icons.Filled.Storefront,
                    accentColor = Color(0xFFFFB55A),
                    titleBn = "বাকি ৳ ১,২৫০",
                    titleEn = "Due ৳ 1,250",
                    subtitleBn = "মুদি দোকান",
                    subtitleEn = "Grocery shop"
                ),
                bottomBadge = FloatingPreviewBadge(
                    icon = Icons.Filled.Handshake,
                    accentColor = Color(0xFF56E3A0),
                    titleBn = "পাওনা ৳ ৫,০০০",
                    titleEn = "Owed ৳ 5,000",
                    subtitleBn = "তারিখ মনে করিয়ে দেবে",
                    subtitleEn = "Due-date alerts"
                ),
                featurePills = listOf(
                    OnboardingFeaturePill(Icons.Filled.Storefront, "দোকানের বাকি", "Shop Dues"),
                    OnboardingFeaturePill(Icons.Filled.ReceiptLong, "পণ্যের বিল", "Itemized"),
                    OnboardingFeaturePill(Icons.Filled.Handshake, "পাওনা-দেনা", "Loans")
                )
            ),
            OnboardingSlide(
                illustrationRes = R.drawable.img_onboard_diary_vault,
                heroTopColor = Color(0xFF06291F),
                heroBottomColor = Color(0xFF186043),
                eyebrowBn = "সুরক্ষা ও স্মরণিকা",
                eyebrowEn = "Private & Always Synced",
                titleBn = "অফলাইনে দ্রুত, ক্লাউডে নিরাপদ",
                titleEn = "Fast offline, safe in the cloud",
                descriptionBn = "ইন্টারনেট ছাড়াই হিসাব লিখুন, সকাল-রাতের রিমাইন্ডার পান এবং পিন লক ও Google ব্যাকআপে নিশ্চিন্ত থাকুন।",
                descriptionEn = "Log entries offline anytime, get morning & evening reminders, and keep everything backed up securely.",
                topBadge = FloatingPreviewBadge(
                    icon = Icons.Filled.NotificationsActive,
                    accentColor = SoftGold,
                    titleBn = "সকাল ৯টা • রাত ৯টা",
                    titleEn = "9 AM • 9 PM",
                    subtitleBn = "দৈনিক স্মরণিকা",
                    subtitleEn = "Daily check-in"
                ),
                bottomBadge = FloatingPreviewBadge(
                    icon = Icons.Filled.CloudDone,
                    accentColor = Color(0xFF64E5AA),
                    titleBn = "ক্লাউড সিঙ্ক সচল",
                    titleEn = "Cloud Sync On",
                    subtitleBn = "পিন লক ও সুরক্ষিত",
                    subtitleEn = "PIN & encrypted"
                ),
                featurePills = listOf(
                    OnboardingFeaturePill(Icons.Filled.CloudDone, "ক্লাউড সিঙ্ক", "Cloud Sync"),
                    OnboardingFeaturePill(Icons.Filled.Lock, "পিন লক", "PIN Lock"),
                    OnboardingFeaturePill(Icons.Filled.NotificationsActive, "স্মরণিকা", "Reminders")
                )
            ),
            OnboardingSlide(
                illustrationRes = null,
                isSetupSlide = true,
                heroTopColor = Color(0xFF052417),
                heroBottomColor = Color(0xFF1B6242),
                eyebrowBn = "প্রায় প্রস্তুত!",
                eyebrowEn = "Almost Ready!",
                titleBn = "হাতে থাকা নগদ দিয়ে শুরু করুন",
                titleEn = "Start with your current cash",
                descriptionBn = "এখন আপনার হাতে যত টাকা আছে তা লিখতে পারেন (ঐচ্ছিক)—পরে যেকোনো সময় সেটিংস থেকে পরিবর্তন করা যাবে।",
                descriptionEn = "Enter your starting cash in hand (optional). You can update or adjust this anytime in Settings."
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { slides.size })
    val activeSlide = slides[pagerState.currentPage]
    val isLastPage = pagerState.currentPage == slides.lastIndex

    var openingBalanceInput by rememberSaveable { mutableStateOf("") }
    var openingBalanceError by remember { mutableStateOf<String?>(null) }

    val animatedHeroTop by animateColorAsState(
        targetValue = activeSlide.heroTopColor,
        animationSpec = tween(durationMillis = 360),
        label = "onboard_hero_top"
    )
    val animatedHeroBottom by animateColorAsState(
        targetValue = activeSlide.heroBottomColor,
        animationSpec = tween(durationMillis = 360),
        label = "onboard_hero_bottom"
    )

    BackHandler(enabled = pagerState.currentPage > 0) {
        scope.launch {
            pagerState.animateScrollToPage(pagerState.currentPage - 1)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(animatedHeroTop, animatedHeroBottom, animatedHeroBottom)
                )
            )
            .testTag("onboarding_screen")
    ) {
        // Subtle ambient emerald & warm gold canopy rings
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(WarmGold.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(w * 0.88f, h * 0.12f),
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = Offset(w * 0.88f, h * 0.12f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CanopyMintAccent.copy(alpha = 0.10f), Color.Transparent),
                    center = Offset(w * 0.10f, h * 0.42f),
                    radius = w * 0.54f
                ),
                radius = w * 0.54f,
                center = Offset(w * 0.10f, h * 0.42f)
            )
            drawCircle(
                color = SoftGold.copy(alpha = 0.08f),
                radius = w * 0.44f,
                center = Offset(w * 0.90f, h * 0.12f),
                style = Stroke(width = 1.dp.toPx())
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            val isCompactHeight = maxHeight < 680.dp
            val heroStageHeight: Dp = (maxHeight * if (isLastPage) 0.27f else 0.38f)
                .coerceIn(if (isLastPage) 156.dp else 210.dp, if (isLastPage) 220.dp else 320.dp)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 580.dp)
            ) {
                // 1. Clean Brand Top Bar (Official Emblem + Language Capsule + Skip)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF1B6242),
                            border = BorderStroke(1.2.dp, SoftGold.copy(alpha = 0.55f)),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.jomakhoroch_ic),
                                contentDescription = "জমাখরচ",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("onboarding_brand_logo")
                            )
                        }
                        Column {
                            JomaKhorochWordmark(
                                size = BrandWordmarkSize.Compact,
                                onDarkSurface = true
                            )
                            Text(
                                text = if (isBn) {
                                    "ধাপ ${CurrencyFormatter.toLocalizedDigits("${pagerState.currentPage + 1}/${slides.size}", numerals)}"
                                } else {
                                    "Step ${pagerState.currentPage + 1} of ${slides.size}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftGold.copy(alpha = 0.88f)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.12f),
                            border = BorderStroke(0.9.dp, SoftGold.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(3.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                OnboardingLangPill(
                                    label = "বাংলা",
                                    selected = currentLanguage == AppLanguage.BANGLA,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectLanguage(AppLanguage.BANGLA)
                                    },
                                    tag = "onboard_lang_bn"
                                )
                                OnboardingLangPill(
                                    label = "EN",
                                    selected = currentLanguage == AppLanguage.ENGLISH,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectLanguage(AppLanguage.ENGLISH)
                                    },
                                    tag = "onboard_lang_en"
                                )
                            }
                        }

                        if (!isLastPage) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.10f),
                                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable(role = Role.Button) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onComplete(null)
                                    }
                                    .testTag("onboarding_skip_button")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isBn) "এড়িয়ে যান" else "Skip",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CanopyCreamText
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Story-Style Segmented Progress Track
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    repeat(slides.size) { index ->
                        val targetFill = when {
                            index < pagerState.currentPage -> 1f
                            index == pagerState.currentPage -> 1f
                            else -> 0f
                        }
                        val fillFraction by animateFloatAsState(
                            targetValue = targetFill,
                            animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                            label = "onboard_step_fill_$index"
                        )
                        val stepLabel = if (isBn) "ধাপ ${index + 1}" else "Step ${index + 1}"
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .semantics {
                                    contentDescription = stepLabel
                                    role = Role.Tab
                                }
                                .clickable { scope.launch { pagerState.animateScrollToPage(index) } },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.18f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(fillFraction)
                                        .clip(CircleShape)
                                        .background(
                                            if (index == pagerState.currentPage) {
                                                Brush.horizontalGradient(listOf(WarmGold, SoftGold))
                                            } else {
                                                Brush.horizontalGradient(
                                                    listOf(
                                                        SoftGold.copy(alpha = 0.72f),
                                                        SoftGold.copy(alpha = 0.72f)
                                                    )
                                                )
                                            }
                                        )
                                )
                            }
                        }
                    }
                }

                // 3. Swipeable Hero Visual Stage
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 22.dp),
                    pageSpacing = 18.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(heroStageHeight)
                ) { pageIndex ->
                    val slide = slides[pageIndex]
                    val pageOffset = ((pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction)
                        .absoluteValue
                        .coerceIn(0f, 1f)

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 10.dp)
                            .graphicsLayer {
                                val scale = 1f - (0.06f * pageOffset)
                                scaleX = scale
                                scaleY = scale
                                alpha = 1f - (0.35f * pageOffset)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (slide.isSetupSlide) {
                            QuickStartHeroMedallion(isBn = isBn)
                        } else {
                            FeatureIllustrationStage(
                                slide = slide,
                                isBn = isBn,
                                pageOffset = pageOffset
                            )
                        }
                    }
                }

                // 4. Sculpted Bottom Editorial Deck + Pinned CTA Dock
                Surface(
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 12.dp,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (finance.isDark) {
                            SoftGold.copy(alpha = 0.16f)
                        } else {
                            Color.White.copy(alpha = 0.65f)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding()
                            .padding(horizontal = 22.dp)
                    ) {
                        // Subtle top drag-style gold accent bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp, bottom = if (isCompactHeight) 8.dp else 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(42.dp)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f))
                            )
                        }

                        // Animated Editorial Copy Body
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AnimatedContent(
                                targetState = pagerState.currentPage,
                                transitionSpec = {
                                    val dir = if (targetState >= initialState) 1 else -1
                                    (fadeIn(tween(240)) + slideInHorizontally(tween(260)) { it / 6 * dir }) togetherWith
                                        (fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { -it / 6 * dir })
                                },
                                label = "onboard_copy_transition"
                            ) { targetPage ->
                                val slide = slides[targetPage]
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 10.dp else 13.dp)
                                ) {
                                    // Eyebrow category pill
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (finance.isDark) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            Color(0xFFE6F4ED)
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(WarmGold)
                                            )
                                            Text(
                                                text = if (isBn) slide.eyebrowBn else slide.eyebrowEn,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }

                                    // Bold Editorial Headline
                                    Text(
                                        text = if (isBn) slide.titleBn else slide.titleEn,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            lineHeight = 31.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )

                                    // Crisp Supporting Copy
                                    Text(
                                        text = if (isBn) slide.descriptionBn else slide.descriptionEn,
                                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    )

                                    if (!slide.isSetupSlide && slide.featurePills.isNotEmpty()) {
                                        Spacer(Modifier.height(2.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            slide.featurePills.forEach { pill ->
                                                Surface(
                                                    shape = RoundedCornerShape(16.dp),
                                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                                    border = BorderStroke(
                                                        1.dp,
                                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                                                    ),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(horizontal = 6.dp, vertical = 11.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(30.dp)
                                                                .clip(CircleShape)
                                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Icon(
                                                                imageVector = pill.icon,
                                                                contentDescription = null,
                                                                tint = MaterialTheme.colorScheme.primary,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        }
                                                        Text(
                                                            text = if (isBn) pill.labelBn else pill.labelEn,
                                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            textAlign = TextAlign.Center,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (slide.isSetupSlide) {
                                        StartingCashSetupCard(
                                            value = openingBalanceInput,
                                            errorMessage = openingBalanceError,
                                            isBn = isBn,
                                            onValueChange = {
                                                openingBalanceInput = it
                                                openingBalanceError = null
                                            },
                                            onSelectPreset = { preset ->
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                openingBalanceInput = preset
                                                openingBalanceError = null
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Pinned Thumb-Friendly Bottom Action Dock
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp, bottom = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AnimatedVisibility(visible = pagerState.currentPage > 0) {
                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        scope.launch {
                                            pagerState.animateScrollToPage((pagerState.currentPage - 1).coerceAtLeast(0))
                                        }
                                    },
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .size(54.dp)
                                        .testTag("onboarding_back_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = if (isBn) "পেছনে যান" else "Back",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (!isLastPage) {
                                        scope.launch {
                                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                        }
                                    } else {
                                        if (openingBalanceInput.isBlank()) {
                                            onComplete(null)
                                        } else {
                                            val parsedPoisha = CurrencyFormatter.parseTakaToPoisha(openingBalanceInput)
                                            if (parsedPoisha == null || parsedPoisha < 0L) {
                                                openingBalanceError = if (isBn) {
                                                    "সঠিক টাকার পরিমাণ লিখুন"
                                                } else {
                                                    "Enter a valid amount"
                                                }
                                            } else {
                                                onComplete(parsedPoisha)
                                            }
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(18.dp),
                                contentPadding = PaddingValues(0.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Transparent,
                                    contentColor = Color.White
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .testTag(if (isLastPage) "onboarding_start_button" else "onboarding_next_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(DeepEmerald, ForestGreen)
                                            ),
                                            shape = RoundedCornerShape(18.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (isLastPage) {
                                            Icon(
                                                imageVector = Icons.Filled.AutoAwesome,
                                                contentDescription = null,
                                                tint = SoftGold,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Text(
                                            text = if (isLastPage) {
                                                if (isBn) "হিসাব শুরু করুন" else "Start Tracking"
                                            } else {
                                                if (isBn) "পরবর্তী" else "Continue"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            tint = SoftGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureIllustrationStage(
    slide: OnboardingSlide,
    isBn: Boolean,
    pageOffset: Float
) {
    val illustrationRes = slide.illustrationRes ?: return
    val parallaxShift = (pageOffset * 18f).dp

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Framed Editorial Illustration Card
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFFF6F2E7),
            border = BorderStroke(
                width = 1.6.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        SoftGold.copy(alpha = 0.85f),
                        WarmGold.copy(alpha = 0.35f),
                        SoftGold.copy(alpha = 0.75f)
                    )
                )
            ),
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.88f)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = illustrationRes),
                    contentDescription = if (isBn) slide.titleBn else slide.titleEn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Soft emerald bottom sheen to integrate into dark emerald stage
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, DarkGreen.copy(alpha = 0.22f))
                            )
                        )
                )
            }
        }

        // Top-right floating live micro-card
        slide.topBadge?.let { badge ->
            FloatingMicroPreviewChip(
                badge = badge,
                isBn = isBn,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = parallaxShift, y = (-2).dp)
            )
        }

        // Bottom-left floating live micro-card
        slide.bottomBadge?.let { badge ->
            FloatingMicroPreviewChip(
                badge = badge,
                isBn = isBn,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = -parallaxShift, y = 2.dp)
            )
        }
    }
}

@Composable
private fun FloatingMicroPreviewChip(
    badge: FloatingPreviewBadge,
    isBn: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0A3222).copy(alpha = 0.92f),
        border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.55f)),
        shadowElevation = 6.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(badge.accentColor.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = badge.icon,
                    contentDescription = null,
                    tint = badge.accentColor,
                    modifier = Modifier.size(15.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = if (isBn) badge.titleBn else badge.titleEn,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1
                )
                Text(
                    text = if (isBn) badge.subtitleBn else badge.subtitleEn,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = CanopyCreamText.copy(alpha = 0.80f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun QuickStartHeroMedallion(isBn: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "quickstart_aura")
    val haloScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "quickstart_halo"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier.size(124.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val baseR = size.minDimension * 0.48f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(WarmGold.copy(alpha = 0.34f), Color.Transparent)
                    ),
                    radius = baseR * haloScale
                )
                drawCircle(
                    color = SoftGold.copy(alpha = 0.45f),
                    radius = size.minDimension * 0.44f,
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }

            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color(0xFF1B6242),
                border = BorderStroke(1.8.dp, SoftGold.copy(alpha = 0.72f)),
                shadowElevation = 10.dp,
                modifier = Modifier.size(90.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.jomakhoroch_logo),
                    contentDescription = "জমাখরচ",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = Color.White.copy(alpha = 0.13f),
            border = BorderStroke(0.9.dp, SoftGold.copy(alpha = 0.45f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = SoftGold,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (isBn) "অফলাইন সচল • ফ্রি ক্লাউড ব্যাকআপ" else "Offline Ready • Cloud Backup",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = CanopyCreamText
                )
            }
        }
    }
}

@Composable
private fun StartingCashSetupCard(
    value: String,
    errorMessage: String?,
    isBn: Boolean,
    onValueChange: (String) -> Unit,
    onSelectPreset: (String) -> Unit
) {
    val numerals = LocalNumeralStyle.current
    val finance = LocalFinanceColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Tactile Hero Amount Box
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(
                width = 1.4.dp,
                color = when {
                    errorMessage != null -> MaterialTheme.colorScheme.error
                    value.isNotBlank() -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalanceWallet,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isBn) "প্রারম্ভিক নগদ ব্যালেন্স (ঐচ্ছিক)" else "Starting Cash Balance (Optional)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "৳",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                        )
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(
                                text = if (isBn) "০.০০" else "0.00",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = PlusJakartaSansFont,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f)
                            )
                        }
                        BasicTextField(
                            value = value,
                            onValueChange = onValueChange,
                            singleLine = true,
                            textStyle = TextStyle(
                                fontFamily = PlusJakartaSansFont,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_opening_balance_input")
                        )
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        // 1-Tap Quick Amount Preset Chips
        val presets = remember { listOf("0", "5000", "10000", "25000") }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(presets) { amountStr ->
                val selected = value.trim() == amountStr
                val displayLabel = "৳ " + CurrencyFormatter.toLocalizedDigits(
                    when (amountStr) {
                        "5000" -> "5,000"
                        "10000" -> "10,000"
                        "25000" -> "25,000"
                        else -> "0"
                    },
                    numerals
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        1.dp,
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 38.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable { onSelectPreset(amountStr) }
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = displayLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Friendly Reassurance Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = finance.income,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (isBn) "খালি রাখলেও সমস্যা নেই — ৳ ০ দিয়ে খাতা শুরু হবে"
                else "Leave blank to start cleanly at ৳ 0",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun OnboardingLangPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) SoftGold else Color.Transparent,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(role = Role.RadioButton, onClick = onClick)
            .testTag(tag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = if (selected) DarkGreen else Color.White.copy(alpha = 0.88f),
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
        )
    }
}
