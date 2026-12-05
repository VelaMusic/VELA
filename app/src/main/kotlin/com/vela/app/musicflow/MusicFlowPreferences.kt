package com.vela.app.musicflow

import androidx.datastore.preferences.core.Preferences
import com.vela.app.constants.CanvasThumbnailAnimationKey
import com.vela.app.constants.DataSaverEnabledKey
import com.vela.app.constants.MusicFlowAnimatedBackgroundKey
import com.vela.app.constants.MusicFlowAutoNextKey
import com.vela.app.constants.MusicFlowAutoplayKey
import com.vela.app.constants.MusicFlowCellularPrefetchKey
import com.vela.app.constants.MusicFlowEnabledKey
import com.vela.app.constants.MusicFlowHideRecentKey
import com.vela.app.constants.MusicFlowLyricsKey
import com.vela.app.utils.remoteconfig.RemoteConfigManager

data class MusicFlowPreferences(
  val enabled: Boolean = true,
  val autoplay: Boolean = true,
  val autoNext: Boolean = true,
  val animatedBackground: Boolean = false,
  val lyrics: Boolean = true,
  val cellularPrefetch: Boolean = true,
  val hideRecent: Boolean = true,
  val dataSaver: Boolean = false,
) {
  companion object {
    fun from(preferences: Preferences) =
      MusicFlowPreferences(
        enabled = preferences[MusicFlowEnabledKey] ?: RemoteConfigManager.defaultSwipeFlowEnabled,
        autoplay = preferences[MusicFlowAutoplayKey] ?: RemoteConfigManager.defaultSwipeFlowAutoplay,
        autoNext = preferences[MusicFlowAutoNextKey] ?: RemoteConfigManager.defaultSwipeFlowAutoNext,
        animatedBackground =
          preferences[MusicFlowAnimatedBackgroundKey]
            ?: preferences[CanvasThumbnailAnimationKey]
            ?: RemoteConfigManager.defaultSwipeFlowAnimatedBackground,
        lyrics = preferences[MusicFlowLyricsKey] ?: RemoteConfigManager.defaultSwipeFlowLyrics,
        cellularPrefetch = preferences[MusicFlowCellularPrefetchKey] ?: RemoteConfigManager.defaultSwipeFlowCellularPrefetch,
        hideRecent = preferences[MusicFlowHideRecentKey] ?: RemoteConfigManager.defaultSwipeFlowHideRecent,
        dataSaver = preferences[DataSaverEnabledKey] ?: RemoteConfigManager.defaultDataSaver,
      )
  }
}
