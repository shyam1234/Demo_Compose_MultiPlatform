package com.ott.platform.androidtv

import android.app.Application
import com.ott.platform.data.cms.CmsDeviceType
import com.ott.platform.data.cms.installAndroidCmsDeviceTypeContext
import com.ott.platform.data.cms.platformCmsMenuDeviceType
import com.ott.platform.di.coreModules
import com.ott.platform.platform.android.androidPlayerModule
import com.ott.platform.shared.branding.BrandConfigLoader
import com.ott.platform.shared.customerModule
import com.ott.platform.shared.featureModules
import kotlinx.coroutines.runBlocking
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import org.koin.dsl.module

class OttTvApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Required so platformCmsMenuDeviceType() resolves Leanback as androidtv (not phone).
        installAndroidCmsDeviceTypeContext(this)
        val customer = runBlocking { BrandConfigLoader.loadActiveCustomer() }
        val brandCms = BrandConfigLoader.toCmsConfig(customer)
        val platformDefault = platformCmsMenuDeviceType().ifBlank { CmsDeviceType.ANDROID_TV }
        val customerChoseDevice = !customer.cmsDeviceTypeOverride.isNullOrBlank() ||
            !customer.cmsMenuDeviceType.isNullOrBlank()
        val raw = if (customerChoseDevice) {
            brandCms.menuDeviceType.ifBlank { platformDefault }
        } else {
            platformDefault
        }
        // TV host only ever loads androidtv / atv_ott catalogs.
        val device = when {
            CmsDeviceType.sameDevice(raw, CmsDeviceType.ATV_OTT) -> CmsDeviceType.ATV_OTT
            CmsDeviceType.sameDevice(raw, CmsDeviceType.ANDROID_TV) -> CmsDeviceType.ANDROID_TV
            else -> CmsDeviceType.ANDROID_TV
        }
        startKoin {
            allowOverride(true)
            androidLogger(Level.ERROR)
            androidContext(this@OttTvApp)
            modules(
                coreModules() + featureModules() + customerModule(customer) + listOf(
                    androidPlayerModule,
                    module {
                        single {
                            brandCms.copy(
                                menuDeviceType = device,
                                contentDeviceType = device,
                            )
                        }
                    },
                ),
            )
        }
    }
}
