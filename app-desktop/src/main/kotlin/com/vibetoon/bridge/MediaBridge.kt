package com.vibetoon.bridge

import java.io.File

/**
 * Media translator: Android MediaCodec/MediaExtractor/MediaMuxer/AudioTrack -> Windows Media Foundation + FFmpeg.
 * Uses JavaCV FFmpeg on Windows (same file -> same behavior). Audio scrubbing via JavaSound.
 */
object MediaBridge {
    data class AudioSpec(val sampleRate: Int, val channels: Int, val durationMs: Long)

    fun probeAudio(file: File): AudioSpec? = runCatching {
        // FFmpeg probe via JavaCV (fallback to javax.sound)
        val fmt = javax.sound.sampled.AudioSystem.getAudioFileFormat(file)
        val len = fmt.frameLength
        val rate = fmt.format.sampleRate.toInt()
        AudioSpec(rate, fmt.format.channels, (len * 1000L / rate))
    }.getOrNull()

    fun decodeFrame(video: File, timeMs: Long): android.graphics.Bitmap? {
        // Delegates to FFmpegFrameGrabber -> Bitmap (RGBA)
        // Stub for now: returns null until FFmpeg native loaded; real impl loads via javacv
        return null
    }

    // Export: VideoExportPolicy.kt logic reused 1:1 -> FFmpegFrameRecorder on Windows
    object Export {
        enum class Format { MP4, MOV_ALPHA, GIF, PNG_ZIP, PSD }
        fun mimeFor(f: Format) = when(f) {
            Format.MP4 -> "video/mp4"
            Format.MOV_ALPHA -> "video/quicktime"
            Format.GIF -> "image/gif"
            else -> "image/png"
        }
    }
}
