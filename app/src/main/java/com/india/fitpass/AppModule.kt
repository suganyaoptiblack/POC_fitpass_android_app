package com.india.fitpass

import android.content.Context
import android.util.Log
import com.appsflyer.AppsFlyerConversionListener
import com.appsflyer.AppsFlyerLib
import com.segment.analytics.Analytics
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun providesContext(@ApplicationContext context: Context) = context

    @Provides
    @Singleton
    fun provideAnalytics(context: Context): Analytics {
        val analytics = Analytics.Builder(context, "R0bZPzXEShxO6DmTkTCc5kB0xFiuYyEL")
            .trackApplicationLifecycleEvents()
            .flushQueueSize(3)
            .recordScreenViews()
            .build()

        Analytics.setSingletonInstance(analytics)
        return analytics
    }

    @Provides
    @Singleton
    fun provideAppsFlyer(context: Context, analytics: Analytics): AppsFlyerLib {
        val conversionListener = object : AppsFlyerConversionListener {
            override fun onConversionDataSuccess(data: MutableMap<String, Any>?) {
                Log.d("AppsFlyer", "Conversion data success: $data")
            }

            override fun onConversionDataFail(error: String?) {
                Log.e("AppsFlyer", "Conversion data fail: $error")
            }

            override fun onAppOpenAttribution(data: MutableMap<String, String>?) {
                Log.d("AppsFlyer", "App open attribution: $data")
            }

            override fun onAttributionFailure(error: String?) {
                Log.e("AppsFlyer", "Attribution failure: $error")
            }
        }

        val segmentAnonymousId = analytics.analyticsContext.traits().anonymousId()
        if (!segmentAnonymousId.isNullOrEmpty()) {

            Log.d("AppsFlyer", "Set CustomerUserId = $segmentAnonymousId from Segment")
        }

        return AppsFlyerLib.getInstance().apply {
            setDebugLog(true)
            setCustomerUserId(segmentAnonymousId)

            init("NskBiwzwvkfFMXjNo5ZJzR", conversionListener, context)
            start(context)

            // ✅ Sync Segment anonymousId to AppsFlyer CustomerUserId

        }
    }
}
