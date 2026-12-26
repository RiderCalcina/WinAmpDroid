package com.winampdroid.ui.desktop.components

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Color as AndroidColor
import android.view.View
import android.view.WindowManager
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Landscape Milkdrop Experience (Modo Horizontal).
 *
 * Se activa automáticamente al rotar el dispositivo celular a posición horizontal.
 * Ocupa el 100% de la pantalla panorámica con el motor WebGL Milkdrop a 60 FPS,
 * manteniendo la pantalla encendida y ofreciendo controles retro flotantes
 * para la reproducción de música sin salir del modo panorámico.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LandscapeMilkdropLayout(
    trackTitle: String,
    isPlaying: Boolean,
    isPaused: Boolean,
    timeElapsedSeconds: Int,
    totalDurationSeconds: Int,
    milkdropBridge: MilkdropBridge,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onStop: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var isHudVisible by remember { mutableStateOf(true) }
    var hudInteractionTick by remember { mutableIntStateOf(0) }
    var dragX by remember { mutableFloatStateOf(0f) }

    // Auto-ocultar controles después de 3 segundos para disfrutar MilkDrop a pantalla completa
    LaunchedEffect(isHudVisible, hudInteractionTick) {
        if (isHudVisible) {
            kotlinx.coroutines.delay(3000L)
            isHudVisible = false
        }
    }

    // Keep screen on in landscape while playing
    DisposableEffect(isPlaying) {
        val activity = context as? Activity
        if (isPlaying) {
            activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Auto-advance song title toast in Milkdrop on track transition
    LaunchedEffect(trackTitle, isPlaying) {
        if (isPlaying && trackTitle.isNotBlank() && trackTitle != "WINAMP") {
            val safeTitle = trackTitle.replace("\\", "\\\\").replace("'", "\\'").replace("\"", "\\\"").replace("\n", " ")
            webViewRef?.evaluateJavascript("if(window.showSongTitle) window.showSongTitle('$safeTitle');", null)
        }
    }

    // Single-shot state notification (Zero IPC polling loop!)
    LaunchedEffect(isPlaying, isPaused) {
        milkdropBridge.updateState(isPlaying, isPaused)
        val view = webViewRef ?: return@LaunchedEffect
        when {
            !isPlaying && !isPaused -> view.evaluateJavascript("if(window.stopMilkdrop) window.stopMilkdrop();", null)
            isPaused -> view.evaluateJavascript("if(window.pauseMilkdrop) window.pauseMilkdrop();", null)
            isPlaying -> view.evaluateJavascript("if(window.startMilkdrop) window.startMilkdrop();", null)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // 1. Hardware Accelerated WebGL Milkdrop Canvas
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = android.view.ViewGroup.LayoutParams(
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setBackgroundColor(AndroidColor.BLACK)
                    keepScreenOn = isPlaying
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = true
                    settings.allowFileAccessFromFileURLs = true
                    settings.cacheMode = WebSettings.LOAD_NO_CACHE

                    webChromeClient = object : android.webkit.WebChromeClient() {
                        override fun onConsoleMessage(consoleMessage: android.webkit.ConsoleMessage?): Boolean {
                            consoleMessage?.let {
                                android.util.Log.d("MilkdropWebView", "${it.messageLevel()}: ${it.message()} (line ${it.lineNumber()})")
                            }
                            return true
                        }
                    }

                    // Pull-based AndroidBridge: WebGL pulls audio directly on rAF (Zero Looper flood!)
                    addJavascriptInterface(milkdropBridge, "AndroidBridge")

                    webViewClient = object : android.webkit.WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            if (isPlaying && !isPaused) {
                                view?.evaluateJavascript("if(window.startMilkdrop) window.startMilkdrop();", null)
                            }
                            if (isPlaying && trackTitle.isNotBlank() && trackTitle != "WINAMP") {
                                val safeTitle = trackTitle.replace("\\", "\\\\").replace("'", "\\'").replace("\"", "\\\"").replace("\n", " ")
                                view?.evaluateJavascript("if(window.showSongTitle) window.showSongTitle('$safeTitle');", null)
                            }
                        }
                    }

                    loadUrl("file:///android_asset/milkdrop/index.html")
                    webViewRef = this
                }
            },
            onRelease = { view ->
                try {
                    view.stopLoading()
                    view.destroy()
                } catch (_: Exception) {}
            },
            modifier = Modifier.fillMaxSize()
        )

        // 2. Gesture Overlay across entire screen
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (dragX > 50f) {
                                webViewRef?.evaluateJavascript("if(window.prevPreset) window.prevPreset();", null)
                            } else if (dragX < -50f) {
                                webViewRef?.evaluateJavascript("if(window.nextPreset) window.nextPreset();", null)
                            }
                            dragX = 0f
                        },
                        onDragCancel = { dragX = 0f }
                    ) { _, dragAmount ->
                        dragX += dragAmount
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = {
                            isHudVisible = !isHudVisible
                        },
                        onDoubleTap = {
                            if (isPlaying) onPause() else onPlay()
                        }
                    )
                }
        )

        // 3. Floating Retro HUD (Auto-hide on tap)
        AnimatedVisibility(
            visible = isHudVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top Header: Song Title & Preset Selector (solo insets superior y horizontales para maximizar el alto del visualizador)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .background(Color(0xB80D111A))
                        .border(BorderStroke(1.dp, Color(0x4400FF66)))
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                        .padding(horizontal = 16.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⚡ ",
                            color = Color(0xFFFFB000),
                            fontSize = 14.sp
                        )
                        Text(
                            text = trackTitle,
                            color = Color(0xFF00FF66),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Box(
                        modifier = Modifier
                            .clickable {
                                webViewRef?.evaluateJavascript("if(window.nextPreset) window.nextPreset();", null)
                                hudInteractionTick++
                            }
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "↻",
                            color = Color(0xFF00FFCC),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Bottom Floating Control Center (Controles CENTRADOS y con margen seguro contra la barra de navegación de Android)
                val curTimeStr = "%02d:%02d".format(timeElapsedSeconds / 60, timeElapsedSeconds % 60)
                val totTimeStr = "%02d:%02d".format(totalDurationSeconds / 60, totalDurationSeconds % 60)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(Color(0xB80D111A))
                        .border(BorderStroke(1.dp, Color(0x4400FF66)))
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                        .padding(horizontal = 16.dp, vertical = 5.dp)
                ) {
                    // Time elapsed indicator alineado a la izquierda
                    Text(
                        text = "⏱ $curTimeStr / $totTimeStr",
                        color = Color(0xFF00FF66),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.align(Alignment.CenterStart)
                    )

                    // Controles de transporte perfectamente CENTRADOS horizontalmente
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LandscapeRetroBtn(label = "|◀", onClick = { hudInteractionTick++; onPrev() })
                        if (isPlaying && !isPaused) {
                            LandscapeRetroBtn(label = "❚❚ PAUSA", onClick = { hudInteractionTick++; onPause() }, isHighlight = true)
                        } else {
                            LandscapeRetroBtn(label = "▶ PLAY", onClick = { hudInteractionTick++; onPlay() }, isHighlight = true)
                        }
                        LandscapeRetroBtn(label = "■ STOP", onClick = { hudInteractionTick++; onStop() })
                        LandscapeRetroBtn(label = "▶|", onClick = { hudInteractionTick++; onNext() })
                    }
                }
            }
        }
    }
}

@Composable
private fun LandscapeRetroBtn(
    label: String,
    onClick: () -> Unit,
    isHighlight: Boolean = false
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(4.dp),
        color = if (isHighlight) Color(0xFF163820) else Color(0xFF1B2030),
        border = BorderStroke(1.dp, if (isHighlight) Color(0xFF00FF66) else Color(0xFF404868))
    ) {
        Text(
            text = label,
            color = if (isHighlight) Color(0xFF00FF66) else Color(0xFFD0D8F0),
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

