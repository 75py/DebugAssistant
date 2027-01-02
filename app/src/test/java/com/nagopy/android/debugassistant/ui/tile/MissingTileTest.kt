package com.nagopy.android.debugassistant.ui.tile

import android.app.KeyguardManager
import android.content.ContentResolver
import android.service.quicksettings.TileService
import com.nagopy.android.debugassistant.domain.model.ProxyInfo
import com.nagopy.android.debugassistant.domain.usecase.DisableAdbUseCase
import com.nagopy.android.debugassistant.domain.usecase.DisableProxyUseCase
import com.nagopy.android.debugassistant.domain.usecase.EnableAdbUseCase
import com.nagopy.android.debugassistant.domain.usecase.EnableProxyUseCase
import com.nagopy.android.debugassistant.domain.usecase.GetAdbStatusUseCase
import com.nagopy.android.debugassistant.domain.usecase.GetPermissionStatusUseCase
import com.nagopy.android.debugassistant.domain.usecase.GetProxyStatusUseCase
import com.nagopy.android.debugassistant.domain.usecase.GetUserProxyInfoUseCase
import io.mockk.every
import io.mockk.mockk
import io.mockk.spyk
import io.mockk.verify
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import kotlin.test.assertNull

/** Android can call a tile service before it hands over the tile. */
class MissingTileTest {

    private val enableAdb: EnableAdbUseCase = mockk(relaxed = true)
    private val disableAdb: DisableAdbUseCase = mockk(relaxed = true)
    private val enableProxy: EnableProxyUseCase = mockk(relaxed = true)
    private val disableProxy: DisableProxyUseCase = mockk(relaxed = true)

    private val adbStatus: GetAdbStatusUseCase = mockk()
    private val proxyStatus: GetProxyStatusUseCase = mockk()

    @Before
    fun setUp() {
        startKoin {
            modules(
                module {
                    single { enableAdb }
                    single { disableAdb }
                    single { enableProxy }
                    single { disableProxy }
                    single { adbStatus }
                    single { proxyStatus }
                    single<GetPermissionStatusUseCase> { mockk { every { isPermissionGranted(any()) } returns true } }
                    single<GetUserProxyInfoUseCase> {
                        mockk { every { getUserProxyInfo() } returns ProxyInfo("10.0.2.2", "8080") }
                    }
                    single<KeyguardManager> { mockk { every { isKeyguardLocked } returns false } }
                }
            )
        }
    }

    @After
    fun tearDown() = stopKoin()

    @Test
    fun adbTileStartsListening() = withoutTile(AdbTileService()).onStartListening()

    @Test
    fun adbTileTurnsAdbOnAndOff() {
        every { adbStatus.isAdbEnabled() } returns false
        withoutTile(AdbTileService()).onClick()
        verify(exactly = 1) { enableAdb.enableAdb() }

        every { adbStatus.isAdbEnabled() } returns true
        withoutTile(AdbTileService()).onClick()
        verify(exactly = 1) { disableAdb.disableAdb() }
    }

    @Test
    fun proxyTileStartsListening() = withoutTile(ProxyTileService()).onStartListening()

    @Test
    fun proxyTileTurnsTheProxyOnAndOff() {
        every { proxyStatus.isProxyEnabled() } returns false
        withoutTile(ProxyTileService()).onClick()
        verify(exactly = 1) { enableProxy.enableProxy("10.0.2.2", "8080") }

        every { proxyStatus.isProxyEnabled() } returns true
        withoutTile(ProxyTileService()).onClick()
        verify(exactly = 1) { disableProxy.disableProxy() }
    }

    private fun withoutTile(service: TileService): TileService {
        val spy = spyk(service)
        every { spy.contentResolver } returns mockk<ContentResolver>(relaxed = true)
        assertNull(spy.qsTile)
        return spy
    }
}
