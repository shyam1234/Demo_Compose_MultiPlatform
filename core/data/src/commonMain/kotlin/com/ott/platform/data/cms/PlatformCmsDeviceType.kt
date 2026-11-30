package com.ott.platform.data.cms

/**
 * Platform default for CMS menu / content `devicetype` query & filtering.
 *
 * | Platform | Value |
 * |---|---|
 * | Android phone | `androidmobile` |
 * | Android tablet | `androidtablet` |
 * | Android TV | `androidtv` |
 * | iPhone | `iosmobile` |
 * | iPad | `iostablet` |
 * | Web / Desktop | `web` |
 */
expect fun platformCmsMenuDeviceType(): String

/**
 * Same-form-factor synonym used by legacy callers. Menu fetch uses
 * [CmsDeviceType.menuDeviceTypeCandidates] (aliases only — never cross-device).
 */
expect fun platformCmsMenuFallbackDeviceType(): String
