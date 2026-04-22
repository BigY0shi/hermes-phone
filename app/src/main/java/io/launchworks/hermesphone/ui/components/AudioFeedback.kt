package io.launchworks.hermesphone.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sign

@Composable
fun rememberAudioFeedback(context: Context): AudioFeedback {
    val audioFeedback = remember { AudioFeedback(context.applicationContext) }
    DisposableEffect(audioFeedback) {
        onDispose {
            audioFeedback.release()
        }
    }
    return audioFeedback
}

class AudioFeedback(context: Context) {
    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val clickFile = File(context.cacheDir, "brutal_click.wav")
    private var loaded = false
    private var clickSoundId: Int = 0

    init {
        generateClickWav(clickFile)
        clickSoundId = soundPool.load(clickFile.absolutePath, 1)
        loaded = true
    }

    fun playClick() {
        if (loaded && clickSoundId != 0) {
            soundPool.play(clickSoundId, 1.0f, 1.0f, 1, 0, 1.0f)
        }
    }

    fun release() {
        soundPool.release()
    }
}

private fun generateClickWav(file: File) {
    val sampleRate = 44100
    val durationMs = 50
    val numSamples = sampleRate * durationMs / 1000
    val bytesPerSample = 2
    val byteRate = sampleRate * bytesPerSample
    val dataSize = numSamples * bytesPerSample
    val fileSize = 36 + dataSize

    val buffer = ByteBuffer.allocate(44 + dataSize).order(ByteOrder.LITTLE_ENDIAN)

    // RIFF header
    buffer.put("RIFF".toByteArray())
    buffer.putInt(fileSize)
    buffer.put("WAVE".toByteArray())

    // fmt chunk
    buffer.put("fmt ".toByteArray())
    buffer.putInt(16) // Subchunk1Size
    buffer.putShort(1) // AudioFormat PCM
    buffer.putShort(1) // NumChannels mono
    buffer.putInt(sampleRate)
    buffer.putInt(byteRate)
    buffer.putShort(bytesPerSample.toShort()) // BlockAlign
    buffer.putShort(16) // BitsPerSample

    // data chunk
    buffer.put("data".toByteArray())
    buffer.putInt(dataSize)

    var phase = 0.0
    for (i in 0 until numSamples) {
        val t = i.toDouble() / sampleRate
        val durationSec = durationMs / 1000.0
        val freq = 800.0 - (800.0 - 200.0) * (t / durationSec)
        phase += 2.0 * PI * freq / sampleRate
        val sample = sign(sin(phase))
        val shortVal = (sample * 32767).toInt().toShort()
        buffer.putShort(shortVal)
    }

    FileOutputStream(file).use { it.write(buffer.array()) }
}
