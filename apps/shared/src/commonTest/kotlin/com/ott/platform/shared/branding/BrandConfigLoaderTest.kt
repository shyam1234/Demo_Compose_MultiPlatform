package com.ott.platform.shared.branding

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BrandConfigLoaderTest {

    @Test
    fun `defaultCustomerId selects opted-in customer`() {
        val json = """
            {
              "defaultCustomerId": "acme",
              "customers": [
                {
                  "id": "teplay",
                  "enabled": true,
                  "packageName": "com.cmsdemo.teplay",
                  "branding": {
                    "brandName": "OTT",
                    "splash": { "type": "image", "source": "compose:splash_ott", "title": "OTT" }
                  }
                },
                {
                  "id": "acme",
                  "enabled": true,
                  "packageName": "com.cmsdemo.acme",
                  "branding": {
                    "brandName": "Acme",
                    "splash": {
                      "type": "gif",
                      "source": "https://example.com/splash.gif",
                      "posterSource": "compose:splash_ott",
                      "title": "Acme Stream",
                      "durationMs": 3500
                    }
                  },
                  "cms": { "deviceTypeOptOut": false, "deviceTypeOverride": "web" },
                  "debug": { "enabled": true }
                }
              ]
            }
        """.trimIndent()

        val active = BrandConfigLoader.resolveActiveCustomer(json)
        assertEquals("acme", active.id)
        assertEquals("Acme", active.brandName)
        assertEquals(SplashMediaType.Gif, active.splash.type)
        assertEquals("https://example.com/splash.gif", active.splash.source)
        assertEquals(3500, active.splash.durationMs)
        assertEquals("com.cmsdemo.acme", active.packageName)
        assertTrue(active.debug.enabled)
        assertEquals("web", active.cmsDeviceTypeOverride)
    }

    @Test
    fun `video splash type is preserved with poster fallback`() {
        val json = """
            {
              "defaultCustomerId": "demo_video_splash",
              "customers": [
                {
                  "id": "demo_video_splash",
                  "enabled": true,
                  "packageName": "com.cmsdemo.videodemo",
                  "branding": {
                    "brandName": "VideoDemo",
                    "splash": {
                      "type": "video",
                      "source": "https://example.com/splash.mp4",
                      "posterSource": "compose:splash_ott",
                      "durationMs": 5000,
                      "title": "VideoDemo"
                    }
                  },
                  "cms": { "deviceTypeOptOut": true },
                  "features": { "search": false }
                }
              ]
            }
        """.trimIndent()
        val active = BrandConfigLoader.resolveActiveCustomer(json)
        assertEquals(SplashMediaType.Video, active.splash.type)
        assertEquals("https://example.com/splash.mp4", active.splash.source)
        assertEquals("compose:splash_ott", active.splash.posterSource)
        assertTrue(active.cmsDeviceTypeOptOut)
        assertFalse(active.features.search)
    }

    @Test
    fun `teplay bundled files splash source is preserved`() {
        val json = """
            {
              "defaultCustomerId": "teplay",
              "customers": [
                {
                  "id": "teplay",
                  "enabled": true,
                  "packageName": "com.cmsdemo.teplay",
                  "branding": {
                    "brandName": "OTT",
                    "splash": {
                      "type": "video",
                      "source": "files/tata_elxsi_splash.mp4",
                      "posterSource": "compose:splash_ott",
                      "durationMs": 10000,
                      "title": "OTT Platform"
                    }
                  }
                }
              ]
            }
        """.trimIndent()
        val active = BrandConfigLoader.resolveActiveCustomer(json)
        assertEquals("teplay", active.id)
        assertEquals(SplashMediaType.Video, active.splash.type)
        assertEquals("files/tata_elxsi_splash.mp4", active.splash.source)
        assertEquals(10000, active.splash.durationMs)
    }

    @Test
    fun `appLogo responsive sources are parsed for home brand mark`() {
        val json = """
            {
              "defaultCustomerId": "teplay",
              "customers": [
                {
                  "id": "teplay",
                  "enabled": true,
                  "branding": {
                    "brandName": "Tata Elxsi",
                    "appLogo": {
                      "type": "image",
                      "source": "compose:tata_elxsi_logo_640w",
                      "sources": {
                        "320": "compose:tata_elxsi_logo_320w",
                        "640": "compose:tata_elxsi_logo_640w",
                        "1280": "compose:tata_elxsi_logo_1280w"
                      }
                    }
                  }
                }
              ]
            }
        """.trimIndent()
        val active = BrandConfigLoader.resolveActiveCustomer(json)
        assertEquals("Tata Elxsi", active.brandName)
        assertEquals("compose:tata_elxsi_logo_640w", active.appLogoSource)
        assertEquals(3, active.appLogoSources.size)
        assertEquals("compose:tata_elxsi_logo_320w", active.appLogoSources[320])
        assertEquals(
            "compose:tata_elxsi_logo_640w",
            pickClosestLogoSource(500, active.appLogoSources, active.appLogoSource),
        )
        assertEquals(
            "compose:tata_elxsi_logo_1280w",
            pickClosestLogoSource(2000, active.appLogoSources, active.appLogoSource),
        )
    }

    @Test
    fun `disabled default falls back to first enabled customer`() {
        val json = """
            {
              "defaultCustomerId": "off",
              "customers": [
                { "id": "off", "enabled": false, "branding": { "brandName": "Off" } },
                { "id": "on", "enabled": true, "branding": { "brandName": "On" } }
              ]
            }
        """.trimIndent()
        val active = BrandConfigLoader.resolveActiveCustomer(json)
        assertEquals("on", active.id)
        assertEquals("On", active.brandName)
    }
}
