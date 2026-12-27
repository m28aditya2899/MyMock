package com.mymock.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import org.osmdroid.config.Configuration
import java.io.File

@HiltAndroidApp
class MyMockApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Configure OSMDroid with app-private cache (no external storage permission needed)
        val osmConfig = Configuration.getInstance()
        osmConfig.userAgentValue = "${BuildConfig.APPLICATION_ID}/${BuildConfig.VERSION_NAME}"
        val osmBase = File(cacheDir, "osmdroid").apply { mkdirs() }
        osmConfig.osmdroidBasePath = osmBase
        osmConfig.osmdroidTileCache = File(osmBase, "tiles").apply { mkdirs() }
    }
}
