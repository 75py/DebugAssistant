package com.nagopy.android.debugassistant.update

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.Until
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The test uses the version that is on Google Play now and then installs the new one over it, like Google Play does.
 * What a person has set up must still be there.
 */
@RunWith(AndroidJUnit4::class)
class UpdateTest : UpdateDevice() {
    @Before
    fun installThePublishedVersion() {
        shell("settings delete global http_proxy")
        installPublished()
        shell("pm grant $APP android.permission.WRITE_SECURE_SETTINGS")
        for (tile in TILES) shell("cmd statusbar add-tile $tile")
    }

    @After
    fun cleanUp() {
        shell("cmd statusbar collapse")
        for (tile in TILES) shell("cmd statusbar remove-tile $tile")
        shell("settings delete global http_proxy")
    }

    /** The app stores the proxy encrypted, with a key that Android keeps for it. */
    @Test
    fun proxyPermissionAndTilesStay() {
        openApp()
        field("Proxy Host").text = "10.0.2.2"
        field("Proxy Port").text = "8080"
        device.waitForIdle()
        tap(By.text("Use Proxy"))
        assertProxy("10.0.2.2:8080")
        screenshot("before")

        goHome()
        update()
        // The proxy of the device stays as it was.
        assertProxy("10.0.2.2:8080")
        openApp()
        find(By.text("10.0.2.2"))
        find(By.text("8080"))
        find(By.pkg(APP).checkable(true).checked(true).hasDescendant(By.text("Use Proxy")))
        assertFalse("The app asks for the permission again", device.hasObject(By.textContains("is not granted")))
        screenshot("after")

        goHome()
        openTiles()
        assertTrue("The Adb tile is gone", device.hasObject(ADB_TILE))
        screenshot("tiles")
        tap(PROXY_TILE)
        assertProxy(":0")
        tap(PROXY_TILE)
        assertProxy("10.0.2.2:8080")
    }

    private fun field(label: String) = find(By.clazz("android.widget.EditText").hasDescendant(By.text(label)))

    private fun assertProxy(expected: String) {
        val end = System.currentTimeMillis() + TIMEOUT
        var actual: String
        do {
            actual = shell("settings get global http_proxy").trim()
            if (actual == expected) return
            Thread.sleep(POLL)
        } while (System.currentTimeMillis() < end)
        assertEquals("Settings.Global.HTTP_PROXY", expected, actual)
    }

    /** Android ignores the command while the panel is still closing. */
    private fun openTiles() {
        repeat(3) {
            shell("cmd statusbar expand-settings")
            if (device.wait(Until.hasObject(PROXY_TILE), 2 * SHORT)) {
                // The first command sometimes opens the notifications only, with a few tiles above them.
                shell("cmd statusbar expand-settings")
                return Thread.sleep(SETTLE) // Tiles take no taps while the panel opens.
            }
        }
    }

    private companion object {
        val TILES = listOf("$APP/$APP.ui.tile.ProxyTileService", "$APP/$APP.ui.tile.AdbTileService")
        val PROXY_TILE: BySelector = By.pkg("com.android.systemui").descContains("Proxy")
        val ADB_TILE: BySelector = By.pkg("com.android.systemui").descContains("Adb")
    }
}
