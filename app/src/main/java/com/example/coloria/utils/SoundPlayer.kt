
package com.example.coloria.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.coloria.R
import java.util.Collections

interface SoundPlayer {
    fun playTap()
    fun playStreak()
    fun playError()
    fun playToggle(checked: Boolean, isSoundSetting: Boolean = false)
}

object SilentSoundPlayer : SoundPlayer {
    override fun playTap() = Unit
    override fun playStreak() = Unit
    override fun playError() = Unit
    override fun playToggle(checked: Boolean, isSoundSetting: Boolean) = Unit
}

val LocalSoundPlayer = compositionLocalOf<SoundPlayer> { SilentSoundPlayer }

class SoundPoolSoundPlayer(context: Context) : SoundPlayer {

    private val soundPool = SoundPool.Builder()
        .setMaxStreams(MAX_STREAMS)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()

    private val loadedSoundIds = Collections.synchronizedSet(mutableSetOf<Int>())

    private var tapSoundId = NOT_LOADED
    private var streakSoundId = NOT_LOADED
    private var errorSoundId = NOT_LOADED
    private var toggleOnSoundId = NOT_LOADED
    private var toggleOffSoundId = NOT_LOADED

    private val recentGameStreams = ArrayDeque<Int>()
    private var toggleStreamId = 0

    var enabled: Boolean = true
        set(value) {
            if (field && !value) {
                recentGameStreams.forEach { soundPool.stop(it) }
                recentGameStreams.clear()
            }
            field = value
        }

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == LOAD_SUCCESS) {
                loadedSoundIds += sampleId
            }
        }

        tapSoundId = soundPool.load(context, R.raw.tap, LOAD_PRIORITY)
        streakSoundId = soundPool.load(context, R.raw.streak, LOAD_PRIORITY)
        errorSoundId = soundPool.load(context, R.raw.error, LOAD_PRIORITY)
        toggleOnSoundId = soundPool.load(context, R.raw.toogle_on, LOAD_PRIORITY)
        toggleOffSoundId = soundPool.load(context, R.raw.toogle_off, LOAD_PRIORITY)
    }

    override fun playTap() = playGameSound(tapSoundId)

    override fun playStreak() = playGameSound(streakSoundId)

    override fun playError() = playGameSound(errorSoundId)

    override fun playToggle(checked: Boolean, isSoundSetting: Boolean) {
        if (!enabled && !isSoundSetting) return

        if (toggleStreamId != 0) {
            soundPool.stop(toggleStreamId)
        }

        toggleStreamId = play(if (checked) toggleOnSoundId else toggleOffSoundId)
    }

    private fun playGameSound(soundId: Int) {
        if (!enabled) return

        val streamId = play(soundId)
        if (streamId == 0) return

        if (recentGameStreams.size == MAX_STREAMS) {
            recentGameStreams.removeFirst()
        }

        recentGameStreams.addLast(streamId)
    }

    fun release() {
        soundPool.release()
    }

    private fun play(soundId: Int): Int {
        if (!loadedSoundIds.contains(soundId)) return 0

        return soundPool.play(
            soundId,
            VOLUME,
            VOLUME,
            PLAY_PRIORITY,
            NO_LOOP,
            NORMAL_RATE,
        )
    }

    private companion object {
        const val NOT_LOADED = 0
        const val MAX_STREAMS = 4
        const val LOAD_PRIORITY = 1
        const val LOAD_SUCCESS = 0
        const val VOLUME = 1f
        const val PLAY_PRIORITY = 1
        const val NO_LOOP = 0
        const val NORMAL_RATE = 1f
    }
}

@Composable
fun SoundsProvider(
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current.applicationContext
    val player = remember(context) { SoundPoolSoundPlayer(context) }

    SideEffect {
        player.enabled = enabled
    }

    DisposableEffect(player) {
        onDispose {
            player.release()
        }
    }

    CompositionLocalProvider(
        LocalSoundPlayer provides player,
        content = content,
    )
}
