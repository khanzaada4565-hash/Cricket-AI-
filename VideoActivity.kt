package com.arbazkhan.cricketai

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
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
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(36), dp(16), dp(24)) }
        page(root)
        val ttl = tv(screenTitle, 24f, true).apply { setTextColor(C.cyan); setShadowLayer(18f, 0f, 0f, C.cyan) }
        root.addView(ttl); ttl.enter(0)
        val row1 = LinearLayout(this)
        row1.addView(btn("📁 Video") { startActivityForResult(Intent(Intent.ACTION_GET_CONTENT).setType("video/*"), 1) }, lp(0, -2, 1f))
        row1.addView(btn("🎥 Record") { startActivityForResult(Intent(MediaStore.ACTION_VIDEO_CAPTURE), 1) }, lp(0, -2, 1f))
        root.addView(row1)
        video = VideoView(this)
        val vc = card(); vc.addView(video, LinearLayout.LayoutParams(-1, dp(300)))
        root.addView(vc, lp(m = 6)); vc.enter(150)
        timeText = tv("⏱ 0 ms", 16f).apply { setTextColor(C.green); typeface = Typeface.MONOSPACE }
        root.addView(timeText)
        val row2 = LinearLayout(this)
        row2.addView(btn("▶", true) { video.start() }, lp(0, -2, 1f, 2))
        row2.addView(btn("⏸", true) { video.pause(); cur = video.currentPosition; show() }, lp(0, -2, 1f, 2))
        row2.addView(btn("-100", true) { step(-100) }, lp(0, -2, 1f, 2))
        row2.addView(btn("-20", true) { step(-20) }, lp(0, -2, 1f, 2))
        row2.addView(btn("+20", true) { step(20) }, lp(0, -2, 1f, 2))
        row2.addView(btn("+100", true) { step(100) }, lp(0, -2, 1f, 2))
        root.addView(row2)
        buildExtra()
        root.addView(tv("Developer: ARBAZ KHAN", 12f))
    }

    override fun onActivityResult(req: Int, res: Int, data: Intent?) {
        super.onActivityResult(req, res, data)
        if (res == RESULT_OK && data?.data != null) {
            uri = data.data
            video.setVideoURI(uri)
            video.setOnPreparedListener { cur = 0; video.seekTo(1); show() }
        }
    }

    private fun show() { timeText.text = "⏱ $cur ms" }

    protected fun step(d: Int) {
        if (uri == null) return
        if (video.isPlaying) { video.pause(); cur = video.currentPosition }
        cur = (cur + d).coerceIn(0, maxOf(video.duration, 0))
        video.seekTo(cur); show()
    }
    protected fun now(): Int { if (video.isPlaying) { video.pause(); cur = video.currentPosition }; return cur }
}
