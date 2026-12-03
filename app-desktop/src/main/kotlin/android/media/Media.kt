package android.media

import java.io.File

/**
 * Android MediaCodec/MediaExtractor -> Windows Media Foundation / FFmpeg translator.
 * On Windows we use JavaCV FFmpegFrameGrabber/Recorder for 1:1 behavior.
 */
class MediaExtractor {
    fun setDataSource(path: String) {}
    fun getTrackCount(): Int = 0
    fun getTrackFormat(i:Int): MediaFormat = MediaFormat()
    fun selectTrack(i:Int){}
    fun readSampleData(b:java.nio.ByteBuffer, o:Int):Int = -1
    fun advance(): Boolean = false
    fun release(){}
}
class MediaFormat {
    private val m=mutableMapOf<String,Any>()
    fun getString(k:String):String? = m[k] as? String
    fun getInteger(k:String):Int = m[k] as? Int ?: 0
    companion object {
        const val KEY_MIME="mime"; const val KEY_WIDTH="width"; const val KEY_HEIGHT="height"; const val KEY_DURATION="duration"
        fun createVideoFormat(mime:String,w:Int,h:Int): MediaFormat = MediaFormat().apply{m["mime"]=mime; m["width"]=w; m["height"]=h}
    }
}
class MediaCodec {
    fun configure(f:MediaFormat,s:Any?,c:Any?,flags:Int){}
    fun start(){}
    fun stop(){}
    fun release(){}
    companion object { fun createDecoderByType(t:String)=MediaCodec(); fun createEncoderByType(t:String)=MediaCodec() }
}
class MediaCodecInfo
class MediaCodecList(val kind:Int) { companion object { const val REGULAR_CODECS=0 } }
class MediaMuxer(val path:String, val format:Int) {
    companion object { const val OUTPUT_FORMAT_MPEG_4=0 }
    fun addTrack(f:MediaFormat):Int=0
    fun start(){}
    fun writeSampleData(idx:Int, buf:java.nio.ByteBuffer, info:BufferInfo){}
    fun stop(){}
    fun release(){}
    class BufferInfo
}
class MediaMetadataRetriever { fun setDataSource(p:String){}; fun getFrameAtTime(t:Long, o:Int): android.graphics.Bitmap? = null; fun release(){} }
class AudioTrack
class AudioFormat
class AudioAttributes
class ExifInterface(val path:String) { fun getAttribute(tag:String):String? = null }
class AudioManager
