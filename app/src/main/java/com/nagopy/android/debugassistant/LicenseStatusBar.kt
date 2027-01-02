package com.nagopy.android.debugassistant

import android.app.Activity
import android.app.Application
import android.os.Build
import android.os.Bundle
import androidx.core.view.WindowCompat
import com.google.android.gms.oss.licenses.OssLicensesActivity
import com.google.android.gms.oss.licenses.OssLicensesMenuActivity

/**
 * Makes the status bar icons white on the license screens of the library. From Android 15 the color
 * of the app bar continues behind the status bar, but the library asks for dark icons there, and
 * that wins over the theme.
 */
object LicenseStatusBar : Application.ActivityLifecycleCallbacks {

    override fun onActivityPostCreated(activity: Activity, savedInstanceState: Bundle?) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return
        if (activity is OssLicensesMenuActivity || activity is OssLicensesActivity) {
            val window = activity.window
            WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false
        }
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityResumed(activity: Activity) = Unit
    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit
}
