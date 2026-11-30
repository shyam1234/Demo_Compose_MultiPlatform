package com.ott.platform.data.cms

/**
 * CMS `devicetype` matching helpers.
 *
 * Canonical values:
 * - Android TV: [ANDROID_TV] / [ATV_OTT]
 * - Android phone: [ANDROID_MOBILE]
 * - Android tablet: [ANDROID_TABLET]
 * - iPhone: [IOS_MOBILE]
 * - iPad: [IOS_TABLET]
 * - Web: [WEB]
 *
 * Matching is case-insensitive and treats blank / missing lists as "all devices".
 * Menu/content scoping stays within the same form-factor family (no phone↔TV↔web bleed).
 */
object CmsDeviceType {
    const val ALL = "all"
    const val WEB = "web"
    const val ANDROID_TV = "androidtv"
    const val ATV_OTT = "atv_ott"
    const val ANDROID = "android" // legacy phone alias
    const val ANDROID_MOBILE = "androidmobile"
    const val ANDROID_TABLET = "androidtablet"
    const val IOS = "ios" // legacy phone alias
    const val IOS_MOBILE = "iosmobile"
    const val IOS_TABLET = "iostablet"
    const val DESKTOP = "desktop"

    fun normalize(raw: String?): String =
        raw.orEmpty().trim().lowercase().replace(Regex("[\\s_\\-]+"), "")

    fun sameDevice(a: String, b: String): Boolean =
        normalize(a) == normalize(b)

    fun isPhoneDeviceType(deviceType: String): Boolean {
        val n = normalize(deviceType)
        return n in setOf(
            normalize(ANDROID_MOBILE),
            normalize(ANDROID),
            normalize(IOS_MOBILE),
            normalize(IOS),
        )
    }

    fun isTabletDeviceType(deviceType: String): Boolean {
        val n = normalize(deviceType)
        return n in setOf(normalize(ANDROID_TABLET), normalize(IOS_TABLET))
    }

    fun isTvDeviceType(deviceType: String): Boolean {
        val n = normalize(deviceType)
        return n in setOf(normalize(ANDROID_TV), normalize(ATV_OTT))
    }

    fun isWebDeviceType(deviceType: String): Boolean {
        val n = normalize(deviceType)
        return n in setOf(normalize(WEB), normalize(DESKTOP))
    }

    /**
     * Same-family synonym for menu retries (never crosses phone/tablet/TV/web).
     * Prefer keeping [menuDeviceTypeCandidates] as the source of truth for fetch order.
     */
    fun menuFallbackDeviceType(isPhone: Boolean): String =
        if (isPhone) ANDROID_MOBILE else ANDROID_TV

    /**
     * Ordered menu `devicetype` candidates for the **same form-factor family only**.
     *
     * Examples:
     * - `androidtv` → `androidtv`, `atv_ott`
     * - `iosmobile` → `iosmobile` (legacy `ios` is not requested; API expects `iosmobile`)
     * - `web` → `web`, `desktop`
     * - `androidtablet` / `iostablet` → themselves only
     *
     * Cross-device fallbacks (phone→TV, web→TV, iOS→Android) are intentionally omitted so
     * each platform only renders catalogs tagged for its device type.
     */
    fun menuDeviceTypeCandidates(
        primary: String,
        @Suppress("UNUSED_PARAMETER") isPhone: Boolean = false,
    ): List<String> {
        val trimmed = primary.trim()
        if (trimmed.isEmpty()) return emptyList()
        val ordered = LinkedHashSet<String>()
        ordered += trimmed
        when {
            isTvDeviceType(trimmed) -> {
                ordered += ANDROID_TV
                ordered += ATV_OTT
            }
            isWebDeviceType(trimmed) -> {
                ordered += WEB
                ordered += DESKTOP
            }
            sameDevice(trimmed, ANDROID) || sameDevice(trimmed, ANDROID_MOBILE) -> {
                ordered += ANDROID_MOBILE
            }
            sameDevice(trimmed, IOS) || sameDevice(trimmed, IOS_MOBILE) -> {
                ordered += IOS_MOBILE
            }
            sameDevice(trimmed, ANDROID_TABLET) -> ordered += ANDROID_TABLET
            sameDevice(trimmed, IOS_TABLET) -> ordered += IOS_TABLET
        }
        return ordered.toList()
    }

    /**
     * Returns true when [currentDevice] is allowed by CMS [allowedDevices].
     * Empty allowed list = unrestricted. `All` = unrestricted.
     */
    fun matches(allowedDevices: List<String>, currentDevice: String): Boolean {
        if (allowedDevices.isEmpty()) return true
        val allowed = allowedDevices.map(::normalize).filter { it.isNotEmpty() }.toSet()
        if (allowed.isEmpty() || ALL in allowed) return true
        val current = normalize(currentDevice)
        if (current.isEmpty()) return true
        if (current in allowed) return true
        return aliases(current).any { it in allowed }
    }

    fun aliases(normalizedDevice: String): Set<String> = when (normalizedDevice) {
        normalize(ANDROID_TV), normalize(ATV_OTT) -> setOf(
            normalize(ANDROID_TV),
            normalize(ATV_OTT),
        )
        normalize(WEB), normalize(DESKTOP) -> setOf(
            normalize(WEB),
            normalize(DESKTOP),
        )
        normalize(ANDROID), normalize(ANDROID_MOBILE) -> setOf(
            normalize(ANDROID),
            normalize(ANDROID_MOBILE),
        )
        normalize(IOS), normalize(IOS_MOBILE) -> setOf(
            normalize(IOS),
            normalize(IOS_MOBILE),
        )
        normalize(ANDROID_TABLET) -> setOf(normalize(ANDROID_TABLET))
        normalize(IOS_TABLET) -> setOf(normalize(IOS_TABLET))
        else -> setOf(normalizedDevice)
    }

    /**
     * Keep only images tagged for [currentDevice] (or unrestricted / `All`).
     * Does **not** fall back to foreign-device artwork when nothing matches.
     */
    fun filterImagesForDevice(
        images: List<CmsAssetImageDto>,
        currentDevice: String,
    ): List<CmsAssetImageDto> {
        if (images.isEmpty()) return images
        return images.filter { matches(it.deviceType, currentDevice) }
    }
}
