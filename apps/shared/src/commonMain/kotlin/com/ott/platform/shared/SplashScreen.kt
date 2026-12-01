package com.ott.platform.shared

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ott.platform.designsystem.OttColors
import com.ott.platform.domain.playback.MediaItem
import com.ott.platform.domain.playback.PlayerController
import com.ott.platform.domain.playback.PlayerStatus
import com.ott.platform.feature.player.impl.PlatformPlayerSurface
import com.ott.platform.shared.branding.LocalActiveCustomer
import com.ott.platform.shared.branding.SplashMediaType
import com.ott.platform.shared.branding.parseColorHex
import com.ott.platform.shared.generated.resources.Res
import com.ott.platform.shared.generated.resources.splash_ott
import com.ott.platform.ui.components.RemoteImage
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject

@Composable
fun SplashRoute(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    /** Called when brand splash chrome is drawn — used to dismiss the OS splash. */
    onVisible: () -> Unit = {},
) {
    val customer = LocalActiveCustomer.current
    val splash = customer.splash
    val controller = koinInject<PlayerController>()
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        onVisible()
    }

    fun finish() {
        if (finished) return
        finished = true
        runCatching { controller.pause() }
        onFinished()
    }

    when (splash.type) {
        SplashMediaType.Video -> {
            var usePosterFallback by remember(customer.id, splash.source) { mutableStateOf(false) }

            LaunchedEffect(customer.id, splash.source, splash.durationMs) {
                val streamUrl = runCatching { resolveSplashStreamUrl(splash.source) }.getOrNull()
                if (streamUrl.isNullOrBlank()) {
                    usePosterFallback = true
                    delay(splash.durationMs.milliseconds)
                    finish()
                    return@LaunchedEffect
                }

                controller.prepare(
                    MediaItem(
                        id = "splash-${customer.id}",
                        title = splash.title,
                        streamUrl = streamUrl,
                        posterUrl = splash.posterSource.takeIf { it.isNotBlank() },
                    ),
                )
                controller.play()

                // Wait until playback ends (no loop). durationMs is a safety timeout only.
                val safetyTimeoutMs = splash.durationMs.coerceAtLeast(2_500L)
                val terminal = withTimeoutOrNull(safetyTimeoutMs) {
                    controller.state.first {
                        it.status == PlayerStatus.Ended || it.status == PlayerStatus.Error
                    }
                }

                if (terminal?.status == PlayerStatus.Error) {
                    usePosterFallback = true
                    delay(splash.durationMs.coerceAtMost(2_000L).milliseconds)
                }
                finish()
            }

            DisposableEffect(Unit) {
                onDispose {
                    runCatching { controller.pause() }
                }
            }

            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(parseColorHex(splash.backgroundColor, Color.Black))
                    .testTag("splash_screen"),
            ) {
                if (usePosterFallback) {
                    SplashScreen(modifier = Modifier.fillMaxSize())
                } else {
                    PlatformPlayerSurface(Modifier.fillMaxSize().testTag("splash_video"))
                }
            }
        }

        SplashMediaType.Image, SplashMediaType.Gif -> {
            LaunchedEffect(customer.id, splash.durationMs) {
                delay(splash.durationMs.milliseconds)
                finish()
            }
            SplashScreen(modifier = modifier)
        }
    }
}

@Composable
fun SplashScreen(
    modifier: Modifier = Modifier,
) {
    val customer = LocalActiveCustomer.current
    val splash = customer.splash
    val background = parseColorHex(splash.backgroundColor, OttColors.Background)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(background)
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp),
        ) {
            SplashMedia(
                type = splash.type,
                source = splash.source,
                posterSource = splash.posterSource,
                contentDescription = "${customer.brandName} splash",
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth(0.7f)
                    .testTag("splash_image"),
            )
            Spacer(Modifier.height(28.dp))
            Text(
                text = splash.title,
                style = MaterialTheme.typography.headlineLarge,
                color = OttColors.OnSurface,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = splash.subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = parseColorHex(customer.theme.accentSoft, OttColors.AccentSoft),
            )
        }
    }
}

/**
 * Renders splash media for image / gif / poster fallback.
 * - `image` / `gif`: remote URL via [RemoteImage], or bundled Compose drawable (`compose:name`)
 * - `video`: shows [posterSource] when used as fallback
 */
@Composable
private fun SplashMedia(
    type: SplashMediaType,
    source: String,
    posterSource: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val effectiveSource = when (type) {
        SplashMediaType.Video -> posterSource.ifBlank { source }
        SplashMediaType.Image, SplashMediaType.Gif -> source
    }
    when {
        effectiveSource.startsWith("compose:", ignoreCase = true) -> {
            Image(
                painter = painterResource(Res.drawable.splash_ott),
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = modifier,
            )
        }
        effectiveSource.startsWith("http://", ignoreCase = true) ||
            effectiveSource.startsWith("https://", ignoreCase = true) -> {
            Box(modifier = modifier.background(Color.Transparent)) {
                RemoteImage(
                    url = effectiveSource,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        else -> {
            Image(
                painter = painterResource(Res.drawable.splash_ott),
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = modifier,
            )
        }
    }
}

/**
 * Resolves a config splash [source] into a playable stream URL.
 * Supports `http(s)://`, `files/...` Compose resource files, and bare filenames under `files/`.
 */
@OptIn(ExperimentalResourceApi::class)
internal suspend fun resolveSplashStreamUrl(source: String): String {
    val trimmed = source.trim()
    return when {
        trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true) -> trimmed
        trimmed.startsWith("files/") -> Res.getUri(trimmed)
        trimmed.startsWith("compose-file:") -> {
            val name = trimmed.removePrefix("compose-file:").trimStart('/')
            Res.getUri(if (name.startsWith("files/")) name else "files/$name")
        }
        trimmed.endsWith(".mp4", ignoreCase = true) ||
            trimmed.endsWith(".webm", ignoreCase = true) ||
            trimmed.endsWith(".m3u8", ignoreCase = true) -> {
            Res.getUri(if (trimmed.startsWith("files/")) trimmed else "files/$trimmed")
        }
        else -> trimmed
    }
}
