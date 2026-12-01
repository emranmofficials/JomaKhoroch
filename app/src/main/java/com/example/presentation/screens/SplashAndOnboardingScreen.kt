package com.example.presentation.screens

import android.app.Activity
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import com.example.BuildConfig
import com.example.R
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalAppStrings
import com.example.core.localization.LocalLanguage
import com.example.presentation.components.BrandWordmarkSize
import com.example.presentation.components.JomaKhorochWordmark
import com.example.ui.theme.PlusJakartaSansFont
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Full-bleed video splash screen playing the official JomaKhoroch brand animation
 * (`R.raw.jomakhoroch_splash_animation`) with center-crop scaling, zero black flash,
 * an unobtrusive Skip pill, and a graceful fallback if playback is unavailable.
 */
@Composable
fun JomaKhorochSplashScreen(
    isDataReady: Boolean,
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val language = LocalLanguage.current
    val isBn = language == AppLanguage.BANGLA

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
        }
    }

    val latestOnFinished by rememberUpdatedState(onSplashFinished)
    var videoRenderingStarted by remember { mutableStateOf(false) }
    var videoFinished by remember { mutableStateOf(false) }
    var videoFailed by remember { mutableStateOf(false) }
    var showSkipButton by remember { mutableStateOf(false) }
    var skipRequested by remember { mutableStateOf(false) }
    var hasNotifiedFinish by remember { mutableStateOf(false) }

    val videoAlpha by animateFloatAsState(
        targetValue = if (videoRenderingStarted && !videoFailed) 1f else 0f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "splash_video_alpha"
    )

    // Show subtle skip pill after 1.6s and enforce a safety timeout so the splash never stalls
    LaunchedEffect(Unit) {
        launch {
            delay(1600L)
            showSkipButton = true
        }
        launch {
            delay(9000L)
            videoFinished = true
        }
    }

    // If video playback fails on a device without codec support, keep fallback visible briefly
    LaunchedEffect(videoFailed) {
        if (videoFailed) {
            delay(1400L)
            videoFinished = true
        }
    }

    LaunchedEffect(isDataReady, videoFinished, skipRequested) {
        if (!hasNotifiedFinish && isDataReady && (videoFinished || skipRequested)) {
            hasNotifiedFinish = true
            latestOnFinished()
        }
    }

    val mediaPlayerRef = remember { arrayOfNulls<MediaPlayer>(1) }
    val surfaceRef = remember { arrayOfNulls<Surface>(1) }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                mediaPlayerRef[0]?.let { mp ->
                    if (mp.isPlaying) mp.stop()
                    mp.reset()
                    mp.release()
                }
            }
            mediaPlayerRef[0] = null
            runCatching { surfaceRef[0]?.release() }
            surfaceRef[0] = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF062C1D),
                        Color(0xFF0C462E),
                        Color(0xFF0A3A26),
                        Color(0xFF052417)
                    )
                )
            )
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        // Fallback / first-frame backing so there is zero black flash before frame 1 renders
        if (!videoRenderingStarted || videoFailed) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(horizontal = 32.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(34.dp),
                    color = Color(0xFF1B6242),
                    border = BorderStroke(1.8.dp, WarmGold.copy(alpha = 0.55f)),
                    shadowElevation = 10.dp,
                    modifier = Modifier.size(132.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.jomakhoroch_logo),
                        contentDescription = strings.appName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("splash_brand_logo")
                    )
                }
                JomaKhorochWordmark(
                    size = BrandWordmarkSize.Hero,
                    onDarkSurface = true,
                    showFlourish = true
                )
            }
        }

        // Full-bleed center-cropped TextureView playing the official splash MP4
        if (!videoFailed) {
            AndroidView(
                factory = { ctx ->
                    TextureView(ctx).apply {
                        isOpaque = false
                        var videoW = 0
                        var videoH = 0

                        fun updateTransform(viewW: Int, viewH: Int) {
                            if (videoW > 0 && videoH > 0 && viewW > 0 && viewH > 0) {
                                applyCenterCropMatrix(this, videoW, videoH, viewW, viewH)
                            }
                        }

                        surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                            override fun onSurfaceTextureAvailable(
                                surfaceTexture: SurfaceTexture,
                                width: Int,
                                height: Int
                            ) {
                                val surface = Surface(surfaceTexture)
                                surfaceRef[0] = surface
                                val mp = MediaPlayer()
                                mediaPlayerRef[0] = mp
                                try {
                                    val videoUri = Uri.parse(
                                        "android.resource://${ctx.packageName}/${R.raw.jomakhoroch_splash_animation}"
                                    )
                                    mp.setAudioAttributes(
                                        AudioAttributes.Builder()
                                            .setUsage(AudioAttributes.USAGE_MEDIA)
                                            .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                                            .build()
                                    )
                                    mp.setDataSource(ctx, videoUri)
                                    mp.setSurface(surface)
                                    mp.isLooping = false
                                    mp.setOnVideoSizeChangedListener { _, w, h ->
                                        videoW = w
                                        videoH = h
                                        updateTransform(this@apply.width, this@apply.height)
                                    }
                                    mp.setOnInfoListener { _, what, _ ->
                                        if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                                            videoRenderingStarted = true
                                        }
                                        false
                                    }
                                    mp.setOnPreparedListener { player ->
                                        videoW = player.videoWidth
                                        videoH = player.videoHeight
                                        updateTransform(this@apply.width, this@apply.height)
                                        player.start()
                                    }
                                    mp.setOnCompletionListener {
                                        videoFinished = true
                                    }
                                    mp.setOnErrorListener { _, _, _ ->
                                        videoFailed = true
                                        true
                                    }
                                    mp.prepareAsync()
                                } catch (_: Exception) {
                                    videoFailed = true
                                }
                            }

                            override fun onSurfaceTextureSizeChanged(
                                surfaceTexture: SurfaceTexture,
                                width: Int,
                                height: Int
                            ) {
                                updateTransform(width, height)
                            }

                            override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                                runCatching {
                                    mediaPlayerRef[0]?.let { mp ->
                                        if (mp.isPlaying) mp.stop()
                                        mp.reset()
                                        mp.release()
                                    }
                                }
                                mediaPlayerRef[0] = null
                                runCatching { surfaceRef[0]?.release() }
                                surfaceRef[0] = null
                                return true
                            }

                            override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) {
                                if (!videoRenderingStarted) {
                                    videoRenderingStarted = true
                                }
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(videoAlpha)
                    .testTag("splash_video_view")
            )
        }

        // Unobtrusive bottom overlay: version label & Skip pill
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Text(
                text = "v${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = PlusJakartaSansFont,
                    letterSpacing = 0.6.sp
                ),
                color = Color.White.copy(alpha = 0.60f),
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            AnimatedVisibility(
                visible = showSkipButton && isDataReady && !videoFinished,
                enter = fadeIn(animationSpec = tween(260)),
                exit = fadeOut(animationSpec = tween(180)),
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.34f),
                    border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable(role = Role.Button) {
                            runCatching {
                                mediaPlayerRef[0]?.let { mp ->
                                    if (mp.isPlaying) mp.stop()
                                }
                            }
                            skipRequested = true
                        }
                        .testTag("splash_skip_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = if (isBn) "এড়িয়ে যান" else "Skip",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = SoftGold,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun applyCenterCropMatrix(
    textureView: TextureView,
    videoWidth: Int,
    videoHeight: Int,
    viewWidth: Int,
    viewHeight: Int
) {
    val videoRatio = videoWidth.toFloat() / videoHeight.toFloat()
    val viewRatio = viewWidth.toFloat() / viewHeight.toFloat()
    var scaleX = 1f
    var scaleY = 1f
    if (videoRatio > viewRatio) {
        scaleX = videoRatio / viewRatio
    } else {
        scaleY = viewRatio / videoRatio
    }
    val matrix = Matrix()
    matrix.setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
    textureView.setTransform(matrix)
}
