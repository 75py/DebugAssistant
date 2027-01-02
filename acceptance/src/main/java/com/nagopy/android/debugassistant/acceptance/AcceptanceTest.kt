package com.nagopy.android.debugassistant.acceptance

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Build
import android.os.LocaleList
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.StaleObjectException
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import java.io.File
import java.net.Socket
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
        fold()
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
        setLanguage("en-US")
        fold()
        device.executeShellCommand("cmd statusbar collapse")
        device.executeShellCommand("settings delete global http_proxy")
        device.executeShellCommand("cmd locale set-app-locales $APP --user 0")
        device.setOrientationNatural()
        device.unfreezeRotation()
    }

    @OldestAndroid
    @Test
    fun withoutPermissionExplainsHowToGrantIt() {
        openApp()
        find(By.textContains("WRITE_SECURE_SETTINGS is not granted"))
        find(By.textContains("adb shell pm grant $APP"))
        screenshot("no-permission")
        assertFalse("The proxy fields must be disabled", field("Proxy Host").isEnabled)
        tap(By.textContains("adb shell pm grant $APP"))
        // Which part of Android shows the list differs between versions, so look for what it says.
        find(By.textStartsWith("Share"))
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
        val withoutPermission = tileBrightness()
        tap(PROXY_TILE)
        screenshot("no-permission")
        device.executeShellCommand("cmd statusbar collapse")
        grantPermission()
        openTiles()
        val withoutProxy = tileBrightness()
        tap(PROXY_TILE)
        screenshot("no-proxy-entered")
        assertProxy("null")
        device.executeShellCommand("cmd statusbar collapse")

        // Android shows a tile that cannot be used in a darker color.
        openApp()
        enterProxy()
        openTiles()
        val usable = tileBrightness()
        screenshot("ready")
        for (unusable in listOf(withoutPermission, withoutProxy)) {
            assertTrue(
                "The tile looks usable: $withoutPermission without permission, $withoutProxy without proxy, $usable with both",
                usable - unusable > 30,
            )
        }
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

    @OldestAndroid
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

    @OldestAndroid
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
        // The app shows what the tile did, already while it stays open behind the tiles.
        device.executeShellCommand("cmd statusbar collapse")
        find(By.pkg(APP).checkable(true).checked(true).hasDescendant(By.text("Use Proxy")))
        goHome()
        openApp(fresh = false)
        find(By.pkg(APP).checkable(true).checked(true).hasDescendant(By.text("Use Proxy")))
        screenshot("app-after-the-tile")
        openTiles()
        tap(PROXY_TILE)
        assertProxy(":0")
        screenshot("tile-off")
    }

    /** Each of these changes makes Android draw the app again. */
    @Test
    fun inputStaysWhenTheDeviceChanges() {
        grantPermission()
        openApp()
        enterProxy()
        tap(By.text("Use Proxy"))
        assertProxy("10.0.2.2:8080")
        val changes = listOf<Pair<String, () -> Unit>>(
            "unfolded" to { unfold() },
            "folded" to { fold() },
            "landscape" to {
                device.setOrientationLandscape()
                waitForLandscape()
            },
            "portrait" to { device.setOrientationNatural() },
            "japanese" to { setLanguage("ja-JP") },
        )
        for ((name, change) in changes) {
            change()
            if (name == "japanese") find(By.textContains("組織の管理者"))
            scrollTo("10.0.2.2")
            scrollTo("8080")
            scrollTo("Use Proxy")
            find(By.pkg(APP).checkable(true).checked(true).hasDescendant(By.text("Use Proxy")))
            screenshot(name)
        }
        assertProxy("10.0.2.2:8080")
    }

    /** The home key works a little later and could then close the app that a test has just opened. */
    private fun goHome() {
        device.executeShellCommand("cmd statusbar collapse")
        device.executeShellCommand("am start -W -a android.intent.action.MAIN -c android.intent.category.HOME")
    }

    private fun showProxyTile() {
        device.executeShellCommand("cmd statusbar add-tile $APP/$APP.ui.tile.ProxyTileService")
        openTiles()
        find(PROXY_TILE)
    }

    /** How bright the tile is drawn on average, from 0 to 255. */
    private fun tileBrightness(): Int {
        val tile = find(PROXY_TILE).visibleBounds
        val screen = instrumentation.uiAutomation.takeScreenshot()!!.copy(Bitmap.Config.ARGB_8888, false)
        val pixels = IntArray(tile.width() * tile.height())
        screen.getPixels(pixels, 0, tile.width(), tile.left, tile.top, tile.width(), tile.height())
        return pixels.map { (Color.red(it) + Color.green(it) + Color.blue(it)) / 3 }.average().toInt()
    }

    @Test
    fun linksAndLicensesOpen() {
        openApp()
        scrollTo("Open source licenses")
        tap(By.text("Open source licenses"))
        find(By.textContains("Activity"))
        assertStatusBarIsWhite(screenshot("licenses"))
        device.pressBack()
        catchLinks()
        for ((link, address) in listOf("How to use" to HOW_TO_USE, "Privacy policy" to PRIVACY_POLICY)) {
            scrollTo(link)
            tap(By.text(link))
            assertOpensAddress(address)
            screenshot(link.replace(' ', '-'))
            device.pressBack()
        }
        scrollTo("Open source licenses")
        tap(By.text("Open source licenses"))
        tap(By.text("Activity"))
        find(By.textContains("www.apache.org"))
        assertStatusBarIsWhite(screenshot("license-text"))
    }

    /** Dark icons are hard to read on the purple that continues behind the status bar. */
    private fun assertStatusBarIsWhite(screenshot: File) {
        val picture = BitmapFactory.decodeFile(screenshot.path)
        // The clock is in the left quarter. The purple itself is much darker than this limit.
        val brightest = (0 until picture.width / 4).maxOf { x ->
            (0 until STATUS_BAR_HEIGHT).maxOf { y -> Color.luminance(picture.getPixel(x, y)) }
        }
        assertTrue("The clock in the status bar is not white: $brightest", brightest > 0.8f)
    }

    @OldestAndroid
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

    /** Android ignores the command while the panel is still closing. */
    private fun openTiles(tile: BySelector = PROXY_TILE) {
        repeat(3) {
            device.executeShellCommand("cmd statusbar expand-settings")
            if (device.wait(Until.hasObject(tile), 2 * SHORT)) {
                // The first command sometimes opens the notifications only, with a few tiles above them.
                device.executeShellCommand("cmd statusbar expand-settings")
                return Thread.sleep(SETTLE) // Tiles take no taps while the panel opens.
            }
        }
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

    /** Closes the device with its hinge, so Android switches to the cover display. */
    private fun fold() = moveHinge("fold") { it < INNER_WIDTH_DP }

    private fun unfold() = moveHinge("unfold") { it >= INNER_WIDTH_DP }

    private fun moveHinge(command: String, expected: (Int) -> Boolean) {
        if (Build.VERSION.SDK_INT < 36) return // The emulator with the oldest Android is no foldable.
        val answer = Socket("10.0.2.2", CONSOLE_PORT).use { console ->
            console.soTimeout = TIMEOUT.toInt()
            val token = device.executeShellCommand("cat /data/local/tmp/console-token").trim()
            console.outputStream.write("auth $token\n$command\nquit\n".toByteArray())
            console.inputStream.bufferedReader().readText()
        }
        assertFalse("The emulator did not $command: $answer", "KO" in answer)
        val end = System.currentTimeMillis() + TIMEOUT
        while (!expected(device.displaySizeDp.run { minOf(x, y) })) {
            assertTrue(
                "The display did not change after $command: ${device.displaySizeDp}, " +
                    device.executeShellCommand("cmd device_state state"),
                System.currentTimeMillis() < end,
            )
            Thread.sleep(POLL)
        }
        // Closing can turn the screen off, and sometimes only after the display has changed.
        repeat(4) {
            Thread.sleep(POLL)
            device.wakeUp()
        }
        device.executeShellCommand("wm dismiss-keyguard")
        device.waitForIdle()
    }

    /** Changes the language of the whole device, like a person does in the settings. */
    private fun setLanguage(tag: String) {
        if (instrumentation.context.resources.configuration.locales.toLanguageTags() == tag) return
        val automation = instrumentation.uiAutomation
        device.executeShellCommand("appops set ${instrumentation.context.packageName} WRITE_SETTINGS allow")
        automation.adoptShellPermissionIdentity("android.permission.CHANGE_CONFIGURATION", "android.permission.WRITE_SETTINGS")
        try {
            Class.forName("com.android.internal.app.LocalePicker")
                .getMethod("updateLocales", LocaleList::class.java)
                .invoke(null, LocaleList.forLanguageTags(tag))
        } finally {
            automation.dropShellPermissionIdentity()
        }
        device.waitForIdle()
    }

    /**
     * On a busy machine, Android can ask whether to close the home app, and this covers every other screen.
     * Only for the home app: when the tested app does not respond, the test must fail.
     */
    private fun letTheHomeAppContinue() {
        if (!device.hasObject(By.text("Pixel Launcher isn't responding"))) return
        device.findObject(By.text("Wait"))?.click()
        device.waitForIdle()
    }

    private fun find(selector: BySelector): UiObject2 {
        val end = System.currentTimeMillis() + TIMEOUT
        var found: UiObject2?
        do {
            letTheHomeAppContinue() // Android can ask at any moment.
            found = device.wait(Until.findObject(selector), SHORT)
        } while (found == null && System.currentTimeMillis() < end)
        assertNotNull("Not on the screen: $selector", found)
        return found!!
    }

    private fun screenshot(step: String): File {
        // The same status bar each time, so that the screenshots of two runs can be compared.
        for (demo in STATUS_BAR) device.executeShellCommand("am broadcast -a com.android.systemui.demo -e command $demo")
        device.waitForIdle()
        Thread.sleep(SETTLE) // Rotation, switches and tiles are drawn a little later.
        val file = output("%02d-%s.png".format(++shots, step))
        assertTrue("No screenshot: $step", device.takeScreenshot(file, 0.5f, 90) && file.length() > 0)
        return file
    }

    /** Gradle copies this directory to acceptance/build/outputs. */
    private fun output(name: String): File {
        val dir = File(InstrumentationRegistry.getArguments().getString("additionalTestOutputDir")!!)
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
        const val INNER_WIDTH_DP = 600
        const val CONSOLE_PORT = 5554
        val STATUS_BAR = listOf(
            "enter",
            "clock -e hhmm 1200",
            "network -e wifi show -e level 4 -e fully true -e mobile hide",
            "battery -e level 100 -e plugged false",
            "notifications -e visible false",
        )
        const val POLL = 500L

        /** In the screenshots, which have half the size. */
        const val STATUS_BAR_HEIGHT = 76
    }
}

/** The test also runs on the oldest Android that the emulator can start. The others run on Android 17 only. */
annotation class OldestAndroid
