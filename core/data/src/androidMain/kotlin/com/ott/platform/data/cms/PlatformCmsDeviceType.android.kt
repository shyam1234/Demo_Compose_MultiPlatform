package com.ott.platform.data.cms

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration

/**
 * Resolves CMS `devicetype` for Android:
 * - Leanback / television UI → [CmsDeviceType.ANDROID_TV]
 * - tablets (`smallestScreenWidthDp >= 600`) → [CmsDeviceType.ANDROID_TABLET]
 * - phones → [CmsDeviceType.ANDROID_MOBILE]
 *
 * Call [installAndroidCmsDeviceTypeContext] from `Application.onCreate` before reading CMS config
 * (phone, tablet, **and** TV hosts).
 */
@SuppressLint("StaticFieldLeak") // Application context only.
private var androidCmsAppContext: Context? = null

private const val TABLET_SMALLEST_WIDTH_DP = 600

fun installAndroidCmsDeviceTypeContext(context: Context) {
    androidCmsAppContext = context.applicationContext
}

private fun androidSmallestWidthDp(): Int =
    androidCmsAppContext
        ?.resources
        ?.configuration
        ?.smallestScreenWidthDp
        ?: 0

private fun isAndroidTvFormFactor(): Boolean {
    val ctx = androidCmsAppContext ?: return false
    val uiMode = ctx.resources.configuration.uiMode and Configuration.UI_MODE_TYPE_MASK
    if (uiMode == Configuration.UI_MODE_TYPE_TELEVISION) return true
    val pm = ctx.packageManager
    return pm.hasSystemFeature(PackageManager.FEATURE_LEANBACK) ||
        pm.hasSystemFeature(PackageManager.FEATURE_LEANBACK_ONLY)
}

private fun isAndroidPhoneFormFactor(): Boolean =
    !isAndroidTvFormFactor() && androidSmallestWidthDp() < TABLET_SMALLEST_WIDTH_DP

actual fun platformCmsMenuDeviceType(): String = when {
    isAndroidTvFormFactor() -> CmsDeviceType.ANDROID_TV
    isAndroidPhoneFormFactor() -> CmsDeviceType.ANDROID_MOBILE
    else -> CmsDeviceType.ANDROID_TABLET
}

actual fun platformCmsMenuFallbackDeviceType(): String =
    // Same form-factor only — never cross phone↔TV.
    when {
        isAndroidTvFormFactor() -> CmsDeviceType.ANDROID_TV
        isAndroidPhoneFormFactor() -> CmsDeviceType.ANDROID_MOBILE
        else -> CmsDeviceType.ANDROID_TABLET
    }
