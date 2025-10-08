package com.test.muzz.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice

object NetworkTestHelper {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val uiDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    private val context: Context = instrumentation.targetContext

    fun disableWifi() {
        uiDevice.executeShellCommand("svc wifi disable")
        Thread.sleep(1000) // Wait for change to take effect
    }

    fun enableWifi() {
        uiDevice.executeShellCommand("svc wifi enable")
        Thread.sleep(2000) // Wait for reconnection
    }

    fun disableMobileData() {
        uiDevice.executeShellCommand("svc data disable")
        Thread.sleep(1000)
    }

    fun enableMobileData() {
        uiDevice.executeShellCommand("svc data enable")
        Thread.sleep(2000)
    }

    fun disableAllNetworks() {
        disableWifi()
        disableMobileData()
    }

    fun enableAllNetworks() {
        enableWifi()
        enableMobileData()
    }

    /**
     * Check if device has internet connectivity
     */
    fun isNetworkAvailable(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork ?: return false
            val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } else {
            @Suppress("DEPRECATION")
            val networkInfo = connectivityManager.activeNetworkInfo
            @Suppress("DEPRECATION")
            networkInfo?.isConnected == true
        }
    }

    /**
     * Wait until network is available
     */
    fun waitForNetwork(timeoutMs: Long = 10000): Boolean {
        val startTime = System.currentTimeMillis()
        while (System.currentTimeMillis() - startTime < timeoutMs) {
            if (isNetworkAvailable()) {
                return true
            }
            Thread.sleep(500)
        }
        return false
    }

    /**
     * Wait until network is unavailable
     */
    fun waitForNetworkDisconnection(timeoutMs: Long = 10000): Boolean {
        val startTime = System.currentTimeMillis()
        while (System.currentTimeMillis() - startTime < timeoutMs) {
            if (!isNetworkAvailable()) {
                return true
            }
            Thread.sleep(500)
        }
        return false
    }
}
