package com.arbazkhan.cricketai

import android.app.Activity
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*

abstract class VideoActivity : Activity() {
    protected lateinit var root: LinearLayout
    protected lateinit var video: VideoView
    private lateinit var timeText: TextView
    protected var uri: Uri? = null
    protected var cur = 0
    abstract val screenTitle: String
    abstract fun buildExtra()

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val sv = ScrollView(this)
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(32, 48, 32, 48) }
        sv.addView(root); setContentView(sv)
        root.addView(tv(screenTitle, 24f, true))
        val row1 = LinearLayout(this)
        row1.addView(btn("📁 Video Choose") {
            startActivityForResult(Intent(Intent.ACTION_GET_CONTENT).setType("video/*"), 1)
        })
        row1.addView(btn("🎥 Record") {
            startActivityForResult(Intent(MediaStore.ACTION_VIDEO_CAPTURE), 1)
        })
        root.addView(row1)
        video = VideoView(this)
        root.addView(video, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 700))
        timeText = tv("Time: 0 ms")
        root.addView(timeText)
        val row2 = LinearLayout(this)
        row2.addView(btn("▶") { video.start() })
        row2.addView(btn("⏸") { video.pause(); cur = video.currentPosition; show() })
        row2.addView(btn("-100") { step(-100) })
        row2.addView(btn("-20") { step(-20) })
        row2.addView(btn("+20") { step(20) })
        row2.addView(btn("+100") { step(100) })
        root.addView(row2)
        buildExtra()
        root.addView(tv("Developer: ARBAZ KHAN", 12f))
    }

    override fun onActivityResult(req: Int, res: Int, data: Intent?) {
        super.onActivityResult(req, res, data)
        if (res == RESULT_OK && data?.data != null) {
            uri = data.data
            video.setVideoURI(uri)
            video.setOnPreparedListener { cur = 0; video.seekTo(0L, MediaPlayer.SEEK_CLOSEST); show() }
        }
    }

    private fun show() { timeText.text = "Time: $cur ms" }

    protected fun step(d: Int) {
        if (uri == null) return
        if (video.isPlaying) { video.pause(); cur = video.currentPosition }
        cur = (cur + d).coerceIn(0, maxOf(video.duration, 0))
        video.seekTo(cur.toLong(), MediaPlayer.SEEK_CLOSEST); show()
    }
    protected fun now(): Int { if (video.isPlaying) { video.pause(); cur = video.currentPosition }; return cur }
}
