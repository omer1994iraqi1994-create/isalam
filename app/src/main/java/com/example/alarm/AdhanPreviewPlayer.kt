package com.example.alarm

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import com.example.R
import com.example.domain.model.MuezzinVoice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AdhanPreviewPlayer(private val context: Context) {

    private var player: MediaPlayer? = null
    private val _playingVoice = MutableStateFlow<MuezzinVoice?>(null)
    val playingVoice: StateFlow<MuezzinVoice?> = _playingVoice.asStateFlow()

    fun togglePreview(voice: MuezzinVoice, customUri: String?, volumePercent: Int) {
        if (_playingVoice.value == voice) {
            stop()
            return
        }
        stop()
        val vol = (volumePercent.coerceIn(10, 100) / 100f)
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        val mp = MediaPlayer().apply {
            setAudioAttributes(attrs)
            setVolume(vol, vol)
            setOnCompletionListener {
                _playingVoice.value = null
                release()
                if (player === this) player = null
            }
        }

        val prepared = runCatching {
            if (voice == MuezzinVoice.CUSTOM && !customUri.isNullOrBlank()) {
                mp.setDataSource(context, Uri.parse(customUri))
            } else {
                val resId = voice.rawResId ?: R.raw.adhan_mosul
                val afd = context.resources.openRawResourceFd(resId)
                mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
            }
            mp.prepare()
            mp.start()
            true
        }.getOrElse { false }

        if (prepared) {
            player = mp
            _playingVoice.value = voice
        } else {
            runCatching { mp.release() }
            _playingVoice.value = null
        }
    }

    fun updateVolume(volumePercent: Int) {
        val vol = (volumePercent.coerceIn(10, 100) / 100f)
        runCatching { player?.setVolume(vol, vol) }
    }

    fun stop() {
        runCatching {
            player?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        }
        player = null
        _playingVoice.value = null
    }
}
