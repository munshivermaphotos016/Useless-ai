package com.sherpa.tts

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log

/**
 * Senior Android Systems Architect Implementation: VoiceSynthesizer
 * Low-latency streaming playback using Android AudioTrack API.
 */
class VoiceSynthesizer(private val sampleRate: Int = 22050) {
    private var audioTrack: AudioTrack? = null
    private val TAG = "VoiceSynthesizer"

    init {
        val minBufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_FLOAT
        )

        audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBufferSize)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
    }

    fun play(samples: FloatArray) {
        audioTrack?.apply {
            if (playState != AudioTrack.PLAYSTATE_PLAYING) {
                play()
            }
            // Writing float samples directly (PCM_FLOAT)
            val result = write(samples, 0, samples.size, AudioTrack.WRITE_BLOCKING)
            if (result < 0) {
                Log.e(TAG, "Error writing to AudioTrack: $result")
            }
        }
    }

    fun stop() {
        audioTrack?.apply {
            pause()
            flush()
        }
    }

    fun release() {
        audioTrack?.apply {
            stop()
            release()
        }
        audioTrack = null
    }
}
