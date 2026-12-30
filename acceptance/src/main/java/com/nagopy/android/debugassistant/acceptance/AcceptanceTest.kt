package com.nagopy.android.debugassistant.acceptance

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestName
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.junit.runner.RunWith
import java.io.File

/** One test per thing a person can do with the app. Every step leaves a screenshot. */
@RunWith(AndroidJUnit4::class)
class AcceptanceTest {
    @get:Rule
    val testName = TestName()

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val device = UiDevice.getInstance(instrumentation)
    private var shots = 0

    /** On a failure, keep what was on the screen and what the app logged. */
    @get:Rule
    val evidence = object : TestWatcher() {
        override fun failed(e: Throwable, description: Description) {
            screenshot("failed")
            device.dumpWindowHierarchy(output("screen.xml"))
            output("log.txt").writeText(
                device.executeShellCommand("logcat -d -s AgeSignal AdbDebuggingManager AdbService ActivityTaskManager AndroidRuntime"),
            )
        }
    }

    /** A fresh install: no saved input, no permission, no proxy. */
    @Before
    fun startFresh() {
        device.wakeUp()
        device.executeShellCommand("logcat -c")
        device.executeShellCommand("pm clear $APP")
        device.executeShellCommand("pm revoke $APP $PERMISSION")
        device.executeShellCommand("settings delete global http_proxy")
        device.pressHome()
    }

    @After
    fun cleanUp() {
        device.executeShellCommand("cmd statusbar collapse")
        device.executeShellCommand("settings delete global http_proxy")
        device.executeShellCommand("settings put global adb_enabled 1")
        device.setOrientationNatural()
        device.unfreezeRotation()
    }

    @Test
    fun withoutPermissionExplainsHowToGrantIt() {
        openApp()
        find(By.textContains("WRITE_SECURE_SETTINGS is not granted"))
        find(By.textContains("adb shell pm grant $APP"))
        screenshot("no-permission")
        assertFalse("The proxy fields must be disabled", field("Proxy Host").isEnabled)
    }

    @Test
    fun appTurnsProxyOnAndOffAndKeepsTheInput() {
        grantPermission()
        openApp()
        enterProxy()
        find(By.text("Use Proxy")).click()
        assertProxy("10.0.2.2:8080")
        screenshot("proxy-on")
        find(By.text("Use Proxy")).click()
        assertProxy(":0")
        screenshot("proxy-off")

        device.executeShellCommand("am force-stop $APP")
        openApp()
        find(By.text("10.0.2.2"))
        find(By.text("8080"))
        screenshot("restarted")
    }

    @Test
    fun tileTurnsProxyOnAndOff() {
        grantPermission()
        openApp()
        enterProxy()
        val tile = "$APP/$APP.ui.tile.ProxyTileService"
        device.executeShellCommand("cmd statusbar add-tile $tile")
        device.executeShellCommand("cmd statusbar expand-settings")
        val proxyTile = By.descContains("Proxy").clickable(true)
        find(proxyTile)
        screenshot("tiles")
        find(proxyTile).click()
        assertProxy("10.0.2.2:8080")
        screenshot("tile-on")
        find(proxyTile).click()
        assertProxy(":0")
        screenshot("tile-off")
    }

    @Test
    fun appAndTileTurnAdbOffAndOn() {
        keepAdbRunning()
        grantPermission()
        openApp()
        find(By.text("Adb")).click()
        assertGlobal("adb_enabled", "0")
        screenshot("app-off")
        find(By.text("Adb")).click()
        assertGlobal("adb_enabled", "1")
        screenshot("app-on")

        device.executeShellCommand("cmd statusbar add-tile $APP/$APP.ui.tile.AdbTileService")
        device.executeShellCommand("cmd statusbar expand-settings")
        val adbTile = By.descContains("Adb").clickable(true)
        find(adbTile).click()
        assertGlobal("adb_enabled", "0")
        screenshot("tile-off")
        find(adbTile).click()
        assertGlobal("adb_enabled", "1")
        screenshot("tile-on")
    }

    /** With wireless debugging on, turning ADB off does not cut the connection that runs this test. */
    private fun keepAdbRunning() {
        device.executeShellCommand("settings put global adb_wifi_enabled 1")
        device.wait(Until.findObject(By.text("Allow")), SHORT)?.click()
        Thread.sleep(SHORT)
        assertGlobal("adb_wifi_enabled", "1")
    }

    @Test
    fun linksAndLicensesOpen() {
        openApp()
        scrollTo("Open source licenses").click()
        find(By.textContains("Activity"))
        screenshot("licenses")
        device.pressBack()
        for (link in listOf("How to use", "Privacy policy")) {
            scrollTo(link).click()
            assertTrue("$link did not leave the app", device.wait(Until.gone(By.pkg(APP).depth(0)), TIMEOUT))
            screenshot(link.replace(' ', '-'))
            device.executeShellCommand("am force-stop $APP")
            openApp()
        }
    }

    @Test
    fun landscapeReachesTheLastButton() {
        openApp()
        device.setOrientationLandscape()
        find(By.pkg(APP).textContains("HTTP_PROXY"))
        screenshot("landscape")
        scrollTo("Open source licenses")
        screenshot("landscape-scrolled")
    }

    private fun openApp() {
        val intent = instrumentation.context.packageManager.getLaunchIntentForPackage(APP)
        assertNotNull("$APP has no launcher icon", intent)
        instrumentation.context.startActivity(intent!!.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK))
        find(By.pkg(APP).text("Debug Assistant"))
    }

    private fun grantPermission() = device.executeShellCommand("pm grant $APP $PERMISSION")

    private fun enterProxy() {
        field("Proxy Host").text = "10.0.2.2"
        field("Proxy Port").text = "8080"
        device.waitForIdle()
    }

    private fun field(label: String) = find(By.clazz("android.widget.EditText").hasDescendant(By.text(label)))

    private fun assertProxy(expected: String) = assertGlobal("http_proxy", expected)

    private fun assertGlobal(setting: String, expected: String) {
        val end = System.currentTimeMillis() + TIMEOUT
        var actual: String
        do {
            actual = device.executeShellCommand("settings get global $setting").trim()
            if (actual == expected) return
            Thread.sleep(POLL)
        } while (System.currentTimeMillis() < end)
        assertEquals("Settings.Global $setting", expected, actual)
    }

    private fun scrollTo(text: String): UiObject2 {
        if (!device.hasObject(By.text(text))) {
            // Nothing scrolls when everything fits on the screen.
            device.wait(Until.findObject(By.pkg(APP).scrollable(true)), SHORT)
                ?.scrollUntil(Direction.DOWN, Until.hasObject(By.text(text)))
        }
        return find(By.text(text))
    }

    private fun find(selector: BySelector): UiObject2 {
        val found = device.wait(Until.findObject(selector), TIMEOUT)
        assertNotNull("Not on the screen: $selector", found)
        return found
    }

    private fun screenshot(step: String) {
        device.waitForIdle()
        Thread.sleep(SETTLE) // Rotation, switches and tiles are drawn a little later.
        device.takeScreenshot(output("%02d-%s.png".format(++shots, step)), 0.5f, 90)
    }

    /** Gradle copies this directory to acceptance/build/outputs. */
    private fun output(name: String): File {
        @Suppress("DEPRECATION")
        val dir = File(instrumentation.context.externalMediaDirs.first(), "additional_test_output")
        dir.mkdirs()
        return File(dir, "${testName.methodName}-$name")
    }

    private companion object {
        const val APP = "com.nagopy.android.debugassistant"
        const val PERMISSION = "android.permission.WRITE_SECURE_SETTINGS"
        const val SETTLE = 1_500L
        const val SHORT = 3_000L
        const val TIMEOUT = 20_000L
        const val POLL = 500L
    }
}
