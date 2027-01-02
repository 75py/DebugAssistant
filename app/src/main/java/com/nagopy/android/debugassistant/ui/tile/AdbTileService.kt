package com.nagopy.android.debugassistant.ui.tile

import android.Manifest
import android.app.KeyguardManager
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.nagopy.android.debugassistant.domain.usecase.DisableAdbUseCase
import com.nagopy.android.debugassistant.domain.usecase.EnableAdbUseCase
import com.nagopy.android.debugassistant.domain.usecase.GetAdbStatusUseCase
import com.nagopy.android.debugassistant.domain.usecase.GetPermissionStatusUseCase
import org.koin.android.ext.android.inject

class AdbTileService : TileService() {

    private val getPermissionStatusUseCase: GetPermissionStatusUseCase by inject()
    private val getAdbStatusUseCase: GetAdbStatusUseCase by inject()
    private val enableAdbUseCase: EnableAdbUseCase by inject()
    private val disableAdbUseCase: DisableAdbUseCase by inject()
    private val keyguardManager: KeyguardManager by inject()

    private fun currentState(): Int =
        if (getPermissionStatusUseCase.isPermissionGranted(Manifest.permission.WRITE_SECURE_SETTINGS)) {
            if (getAdbStatusUseCase.isAdbEnabled()) {
                Tile.STATE_ACTIVE
            } else {
                Tile.STATE_INACTIVE
            }
        } else {
            Tile.STATE_UNAVAILABLE
        }

    private fun refresh() {
        // Android can call this service before it hands over the tile, so this can be null.
        val tile: Tile = qsTile ?: return
        tile.state = currentState()
        tile.updateTile()
    }

    override fun onStartListening() {
        super.onStartListening()
        refresh()
        contentResolver.registerContentObserver(
            Settings.Global.getUriFor(Settings.Global.ADB_ENABLED),
            false,
            settingsObserver
        )
    }

    override fun onStopListening() {
        super.onStopListening()
        contentResolver.unregisterContentObserver(settingsObserver)
    }

    override fun onClick() {
        super.onClick()
        // Not the state of the tile, which can be missing even now.
        when (currentState()) {
            Tile.STATE_ACTIVE -> {
                disableAdbUseCase.disableAdb()
            }
            Tile.STATE_INACTIVE -> {
                if (!keyguardManager.isKeyguardLocked) {
                    enableAdbUseCase.enableAdb()
                }
            }
        }
        refresh()
    }

    private val handler: Handler = Handler(Looper.getMainLooper())
    private val settingsObserver: ContentObserver = object : ContentObserver(handler) {
        override fun onChange(selfChange: Boolean, uri: Uri?) {
            refresh()
        }
    }
}
