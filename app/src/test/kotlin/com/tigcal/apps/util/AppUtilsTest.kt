package com.tigcal.apps.util

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppUtilsTest {

    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    @Test
    fun getAndroidApps_returnsList() {
        val apps = AppUtils.getAndroidApps(context)
        assertNotNull(apps)
    }

    @Test
    fun getOtherApps_returnsList() {
        val apps = AppUtils.getOtherApps(context)
        assertNotNull(apps)
    }

    @Test
    fun getWebApps_returnsList() {
        val apps = AppUtils.getWebApps(context)
        assertNotNull(apps)
    }
}
