package com.nagopy.android.debugassistant.acceptance

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.StaleObjectException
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
            // Without a screenshot, the rest still says what went wrong.
            runCatching { screenshot("failed") }
            device.dumpWindowHierarchy(output("screen.xml"))
            output("log.txt").writeText(
                device.executeShellCommand("logcat -d -s AgeSignal ActivityTaskManager AndroidRuntime"),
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
        goHome()
        // One second after clearing, Android kills what is left of the app, even if it was opened again.
        Thread.sleep(2_000)
    }

    @After
    fun cleanUp() {
        device.executeShellCommand("cmd statusbar collapse")
        device.executeShellCommand("settings delete global http_proxy")
        device.executeShellCommand("cmd locale set-app-locales $APP --user 0")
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
        tap(By.textContains("adb shell pm grant $APP"))
        // Which part of Android shows the list differs between versions, so look for what it says.
        find(By.text("Share"))
        find(By.text("Bluetooth"))
        screenshot("command-shared")
        device.pressBack()

        // The app notices the permission when the person comes back.
        goHome()
        grantPermission()
        openApp(fresh = false)
        assertTrue("The explanation is still there", device.wait(Until.gone(By.textContains("is not granted")), TIMEOUT))
        assertTrue("The proxy fields must be enabled", field("Proxy Host").isEnabled)
        screenshot("permission-granted")
    }

    @Test
    fun tileDoesNothingBeforeTheSetup() {
        showProxyTile()
        tap(PROXY_TILE)
        screenshot("no-permission")
        device.executeShellCommand("cmd statusbar collapse")
        grantPermission()
        device.executeShellCommand("cmd statusbar expand-settings")
        tap(PROXY_TILE)
        screenshot("no-proxy-entered")
        assertProxy("null")
    }

    @Test
    fun japaneseIsShown() {
        device.executeShellCommand("cmd locale set-app-locales $APP --user 0 --locales ja-JP")
        openApp()
        find(By.textContains("パーミッションが許可されていません"))
        screenshot("no-permission")
        grantPermission()
        openApp()
        scrollTo("オープンソースライセンス")
        screenshot("japanese")
    }

    @Test
    fun appTurnsProxyOnAndOffAndKeepsTheInput() {
        grantPermission()
        openApp()
        enterProxy()
        tap(By.text("Use Proxy"))
        assertProxy("10.0.2.2:8080")
        screenshot("proxy-on")
        tap(By.text("Use Proxy"))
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
        showProxyTile()
        screenshot("tiles")
        tap(PROXY_TILE)
        assertProxy("10.0.2.2:8080")
        screenshot("tile-on")
        // The app shows what the tile did.
        device.executeShellCommand("cmd statusbar collapse")
        goHome()
        openApp(fresh = false)
        find(By.pkg(APP).checkable(true).checked(true).hasDescendant(By.text("Use Proxy")))
        screenshot("app-after-the-tile")
        device.executeShellCommand("cmd statusbar expand-settings")
        tap(PROXY_TILE)
        assertProxy(":0")
        screenshot("tile-off")
    }

    /** The home key works a little later and could then close the app that a test has just opened. */
    private fun goHome() {
        device.executeShellCommand("cmd statusbar collapse")
        device.executeShellCommand("am start -W -a android.intent.action.MAIN -c android.intent.category.HOME")
    }

    private fun showProxyTile() {
        device.executeShellCommand("cmd statusbar add-tile $APP/$APP.ui.tile.ProxyTileService")
        device.executeShellCommand("cmd statusbar expand-settings")
        find(PROXY_TILE)
    }

    @Test
    fun linksAndLicensesOpen() {
        openApp()
        scrollTo("Open source licenses")
        tap(By.text("Open source licenses"))
        find(By.textContains("Activity"))
        screenshot("licenses")
        device.pressBack()
        catchLinks()
        for ((link, address) in listOf("How to use" to HOW_TO_USE, "Privacy policy" to PRIVACY_POLICY)) {
            scrollTo(link)
            tap(By.text(link))
            assertOpensAddress(address)
            screenshot(link.replace(' ', '-'))
            device.pressBack()
        }
    }

    @Test
    fun landscapeReachesTheLastButton() {
        openApp()
        device.setOrientationLandscape()
        waitForLandscape()
        find(By.pkg(APP).textContains("HTTP_PROXY"))
        screenshot("landscape")
        scrollTo("Open source licenses")
        screenshot("landscape-scrolled")
        tap(By.text("Open source licenses"))
        find(By.textContains("Activity"))
    }

    private fun waitForLandscape() {
        val end = System.currentTimeMillis() + TIMEOUT
        while (System.currentTimeMillis() < end) {
            try {
                if (find(By.pkg(APP).depth(0)).visibleBounds.run { width() > height() }) return
            } catch (_: StaleObjectException) {
                // The app is being drawn again for the new orientation.
            }
            Thread.sleep(POLL)
        }
        throw AssertionError("The app did not turn to landscape")
    }

    private fun openApp(fresh: Boolean = true) {
        val intent = instrumentation.context.packageManager.getLaunchIntentForPackage(APP)
        assertNotNull("$APP has no launcher icon", intent)
        instrumentation.context.startActivity(if (fresh) intent!!.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK) else intent!!)
        find(By.pkg(APP).text("Debug Assistant"))
    }

    private fun grantPermission() = device.executeShellCommand("pm grant $APP $PERMISSION")

    private fun enterProxy() {
        field("Proxy Host").text = "10.0.2.2"
        field("Proxy Port").text = "8080"
        device.waitForIdle()
    }

    private fun field(label: String) = find(By.clazz("android.widget.EditText").hasDescendant(By.text(label)))

    private fun assertProxy(expected: String) {
        val end = System.currentTimeMillis() + TIMEOUT
        var actual: String
        do {
            actual = device.executeShellCommand("settings get global http_proxy").trim()
            if (actual == expected) return
            Thread.sleep(POLL)
        } while (System.currentTimeMillis() < end)
        assertEquals("Settings.Global.HTTP_PROXY", expected, actual)
    }

    private fun scrollTo(text: String): UiObject2 {
        if (!device.hasObject(By.text(text))) {
            // Nothing scrolls when everything fits on the screen.
            device.wait(Until.findObject(By.pkg(APP).scrollable(true)), SHORT)
                ?.scrollUntil(Direction.DOWN, Until.hasObject(By.text(text)))
        }
        return find(By.text(text))
    }

    /** Makes [LinkActivity] the browser. Call it before tapping a link. */
    private fun catchLinks() = device.executeShellCommand(
        "cmd role add-role-holder android.app.role.BROWSER ${instrumentation.context.packageName}",
    )

    private fun assertOpensAddress(address: String) {
        find(By.pkg(instrumentation.context.packageName).text(address))
    }

    /** Finds it again when the screen was redrawn between finding and tapping. */
    private fun tap(selector: BySelector) {
        repeat(3) {
            try {
                return find(selector).click()
            } catch (_: StaleObjectException) {
                device.waitForIdle()
            }
        }
        find(selector).click()
    }

    private fun find(selector: BySelector): UiObject2 {
        val found = device.wait(Until.findObject(selector), TIMEOUT)
        assertNotNull("Not on the screen: $selector", found)
        return found
    }

    private fun screenshot(step: String) {
        device.waitForIdle()
        Thread.sleep(SETTLE) // Rotation, switches and tiles are drawn a little later.
        val file = output("%02d-%s.png".format(++shots, step))
        assertTrue("No screenshot: $step", device.takeScreenshot(file, 0.5f, 90) && file.length() > 0)
    }

    /** Gradle copies this directory to acceptance/build/outputs. */
    private fun output(name: String): File {
        @Suppress("DEPRECATION")
        val dir = File(instrumentation.context.externalMediaDirs.first(), "additional_test_output")
        dir.mkdirs()
        return File(dir, "${testName.methodName}-$name")
    }

    private companion object {
        const val HOW_TO_USE = "https://github.com/75py/DebugAssistant#install"
        const val PRIVACY_POLICY = "https://www.nagopy.com/privacy-policy/"
        const val APP = "com.nagopy.android.debugassistant"
        const val PERMISSION = "android.permission.WRITE_SECURE_SETTINGS"
        val PROXY_TILE: BySelector = By.pkg("com.android.systemui").descContains("Proxy")
        const val SETTLE = 1_500L
        const val SHORT = 3_000L
        const val TIMEOUT = 20_000L
        const val POLL = 500L
    }
}
