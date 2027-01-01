package com.nagopy.android.debugassistant.ui.tile

import android.content.ContentResolver
import android.service.quicksettings.TileService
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

    @Before
    fun setUp() {
        startKoin {
            modules(
                module {
                    single { enableAdb }
                    single { disableAdb }
                    single { enableProxy }
                    single { disableProxy }
                    single<GetAdbStatusUseCase> { mockk(relaxed = true) }
                    single<GetProxyStatusUseCase> { mockk(relaxed = true) }
                    single<GetPermissionStatusUseCase> { mockk(relaxed = true) }
                    single<GetUserProxyInfoUseCase> { mockk(relaxed = true) }
                }
            )
        }
    }

    @After
    fun tearDown() = stopKoin()

    @Test
    fun adbTileStartsListening() = withoutTile(AdbTileService()).onStartListening()

    @Test
    fun adbTileIgnoresAClick() {
        withoutTile(AdbTileService()).onClick()
        verify(exactly = 0) { enableAdb.enableAdb() }
        verify(exactly = 0) { disableAdb.disableAdb() }
    }

    @Test
    fun proxyTileStartsListening() = withoutTile(ProxyTileService()).onStartListening()

    @Test
    fun proxyTileIgnoresAClick() {
        withoutTile(ProxyTileService()).onClick()
        verify(exactly = 0) { enableProxy.enableProxy(any(), any()) }
        verify(exactly = 0) { disableProxy.disableProxy() }
    }

    private fun withoutTile(service: TileService): TileService {
        val spy = spyk(service)
        every { spy.contentResolver } returns mockk<ContentResolver>(relaxed = true)
        assertNull(spy.qsTile)
        return spy
    }
}
