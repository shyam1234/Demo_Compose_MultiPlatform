package com.ott.platform.shared.branding

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ott.platform.shared.generated.resources.Res
import com.ott.platform.shared.generated.resources.splash_ott
import com.ott.platform.shared.generated.resources.tata_elxsi_logo_1280w
import com.ott.platform.shared.generated.resources.tata_elxsi_logo_320w
import com.ott.platform.shared.generated.resources.tata_elxsi_logo_480w
import com.ott.platform.shared.generated.resources.tata_elxsi_logo_640w
import com.ott.platform.shared.generated.resources.tata_elxsi_logo_960w
import com.ott.platform.ui.components.RemoteImage
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * Netflix-style home chrome brand mark driven by [ActiveCustomerConfig.appLogoSource]
 * / [ActiveCustomerConfig.appLogoSources].
 */
@Composable
fun CustomerBrandMark(
    modifier: Modifier = Modifier,
    height: Dp = 28.dp,
    maxWidth: Dp = 168.dp,
) {
    val customer = LocalActiveCustomer.current
    val source = rememberResponsiveLogoSource(customer)
    val contentDescription = "${customer.brandName} logo"

    when {
        source.startsWith("http://", ignoreCase = true) ||
            source.startsWith("https://", ignoreCase = true) -> {
            RemoteImage(
                url = source,
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = modifier
                    .height(height)
                    .widthIn(max = maxWidth)
                    .testTag("ott_brand"),
            )
        }
        source.startsWith("compose:", ignoreCase = true) -> {
            val drawable = remember(source) { drawableForComposeSource(source) }
            if (drawable != null) {
                Image(
                    painter = painterResource(drawable),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Fit,
                    modifier = modifier
                        .height(height)
                        .widthIn(max = maxWidth)
                        .testTag("ott_brand"),
                )
            } else {
                BrandNameFallback(customer.brandName, modifier)
            }
        }
        else -> BrandNameFallback(customer.brandName, modifier)
    }
}

@Composable
private fun BrandNameFallback(
    brandName: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = brandName,
        style = MaterialTheme.typography.titleLarge,
        color = Color.White,
        fontWeight = FontWeight.Bold,
        modifier = modifier.testTag("ott_brand"),
    )
}

@Composable
internal fun rememberResponsiveLogoSource(customer: ActiveCustomerConfig): String {
    val windowInfo = LocalWindowInfo.current
    val density = LocalDensity.current
    return remember(customer.id, customer.appLogoSource, customer.appLogoSources, windowInfo.containerSize, density.density) {
        val widthPx = windowInfo.containerSize.width.coerceAtLeast(1)
        // Match config width keys against viewport dp (same idea as responsive <img srcset>).
        val target = with(density) { widthPx.toDp().value.toInt() }.coerceAtLeast(320)
        pickClosestLogoSource(
            targetWidth = target,
            sources = customer.appLogoSources,
            fallback = customer.appLogoSource,
        )
    }
}

internal fun pickClosestLogoSource(
    targetWidth: Int,
    sources: Map<Int, String>,
    fallback: String,
): String {
    if (sources.isEmpty()) return fallback
    val sorted = sources.keys.sorted()
    // Prefer the smallest asset that is still >= target; else the largest available.
    val chosen = sorted.firstOrNull { it >= targetWidth } ?: sorted.last()
    return sources[chosen]?.takeIf { it.isNotBlank() } ?: fallback
}

internal fun drawableForComposeSource(source: String): DrawableResource? {
    val name = source.trim()
        .removePrefix("compose:")
        .substringAfterLast('/')
        .substringBeforeLast('.')
        .trim()
    if (name.isEmpty()) return null
    return when (name) {
        "splash_ott" -> Res.drawable.splash_ott
        "tata_elxsi_logo_320w" -> Res.drawable.tata_elxsi_logo_320w
        "tata_elxsi_logo_480w" -> Res.drawable.tata_elxsi_logo_480w
        "tata_elxsi_logo_640w" -> Res.drawable.tata_elxsi_logo_640w
        "tata_elxsi_logo_960w" -> Res.drawable.tata_elxsi_logo_960w
        "tata_elxsi_logo_1280w" -> Res.drawable.tata_elxsi_logo_1280w
        else -> null
    }
}
