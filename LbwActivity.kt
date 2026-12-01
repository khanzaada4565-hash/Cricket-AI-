package com.arbazkhan.cricketai

import android.animation.ValueAnimator
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.*
import kotlin.math.*

class LbwActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(36), dp(16), dp(24)) }
        page(root)
        val ttl = tv("🦵 LBW DRS", 24f, true).apply { setTextColor(C.cyan); setShadowLayer(18f, 0f, 0f, C.cyan) }
        root.addView(ttl); ttl.enter(0)
        root.addView(btn("🎯 HAWK-EYE TRACKER") { startActivity(Intent(this, HawkEyeActivity::class.java)) }, lp(m = 8))
        root.addView(tv("Ya neeche quick checklist se review karein:"))
        val q = listOf(
            "Ball pehle bat se nahi lagi (pad par pehle)?",
            "Ball pitch outside leg stump NAHI hui?",
            "Impact stumps ki line mein tha?",
            "Ball stumps ko lag rahi thi?"
        )
        val c = card()
        val sw = q.map { Switch(this).apply { text = it; setTextColor(Color.WHITE); textSize = 15f; setPadding(0, dp(12), 0, dp(12)) } }
        sw.forEach { c.addView(it) }
        root.addView(c, lp(m = 6)); c.enter(150)
        val stage = tv("", 18f, true).apply { setTextColor(C.cyan); gravity = Gravity.CENTER }
        val verdict = tv("", 40f, true).apply { gravity = Gravity.CENTER }
        val h = Handler(Looper.getMainLooper())
        root.addView(btn("📡 DRS REVIEW") {
            verdict.text = ""; stage.text = "BALL TRACKING..."
            h.postDelayed({ stage.text = "IMPACT..." }, 900)
            h.postDelayed({ stage.text = "WICKETS..." }, 1800)
            h.postDelayed({
                val out = sw.all { it.isChecked }
                stage.text = "UMPIRE'S CALL"
                verdict.text = if (out) "OUT ☝" else "NOT OUT"
                verdict.setTextColor(if (out) C.mag else C.green)
                verdict.setShadowLayer(26f, 0f, 0f, if (out) C.mag else C.green)
                verdict.scaleX = 0f; verdict.scaleY = 0f
                verdict.animate().scaleX(1f).scaleY(1f).setDuration(500).start()
            }, 2700)
        }, lp(m = 8))
        root.addView(stage); root.addView(verdict)
        root.addView(tv("Developer: ARBAZ KHAN", 12f))
    }
}

class PitchView(c: Context) : View(c) {
    var mode = 0
    var rel: PointF? = null; var pit: PointF? = null; var imp: PointF? = null; var stump: PointF? = null
    var off = 1f; var prog = 1f
    var onPlace: (() -> Unit)? = null
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val k = 1.2f
    private fun cx() = width / 2f
    private fun bottom() = height - 46f
    private fun top() = 30f
    private fun ppm() = width / 5.2f
    private fun scale(t: Float) = 1f / (1f + k * t)
    private fun sy(y: Float): Float {
        val t = (y / 20.12f).coerceIn(0f, 1.2f); val cc = 1f - 1f / (1f + k)
        return bottom() - (bottom() - top()) * (1f - 1f / (1f + k * t)) / cc
    }
    private fun sx(x: Float, y: Float) = cx() + x * ppm() * scale(y / 20.12f)
    private fun world(px: Float, py: Float): PointF {
        val cc = 1f - 1f / (1f + k)
        val u = ((bottom() - py) / (bottom() - top())).coerceIn(0f, 1f)
        val t = (1f / (1f - u * cc) - 1f) / k
        val x = (px - cx()) / (ppm() * scale(t))
        return PointF(x.coerceIn(-1.6f, 1.6f), t * 20.12f)
    }
    fun play() {
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 2200
            addUpdateListener { prog = it.animatedValue as Float; invalidate() }
        }.start()
    }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.action == MotionEvent.ACTION_DOWN) parent.requestDisallowInterceptTouchEvent(true)
        if (e.action == MotionEvent.ACTION_DOWN || e.action == MotionEvent.ACTION_MOVE) {
            val w = world(e.x, e.y)
            when (mode) { 0 -> rel = w; 1 -> pit = w; else -> imp = w }
            stump = null; prog = 1f; invalidate(); onPlace?.invoke()
        }
        return true
    }
    private fun mark(cv: Canvas, pt: PointF?, col: Int, label: String) {
        if (pt == null) return
        val x = sx(pt.x, pt.y); val y = sy(pt.y)
        p.style = Paint.Style.STROKE; p.strokeWidth = 5f; p.color = col; cv.drawCircle(x, y, 14f, p)
        p.style = Paint.Style.FILL; p.textSize = 24f; p.textAlign = Paint.Align.LEFT; cv.drawText(label, x + 20f, y - 10f, p)
    }
    override fun onDraw(cv: Canvas) {
        val hw = 1.525f
        val path = Path()
        path.moveTo(sx(-hw, 0f), sy(0f)); path.lineTo(sx(hw, 0f), sy(0f))
        path.lineTo(sx(hw, 20.12f), sy(20.12f)); path.lineTo(sx(-hw, 20.12f), sy(20.12f)); path.close()
        p.style = Paint.Style.FILL; p.color = 0x331B2B5E; cv.drawPath(path, p)
        p.style = Paint.Style.STROKE; p.strokeWidth = 3f; p.color = 0x8800E5FF.toInt(); cv.drawPath(path, p)
        p.strokeWidth = 2f; p.color = 0x5500E5FF
        for (yy in floatArrayOf(0f, 1.22f, 18.9f, 20.12f)) cv.drawLine(sx(-1.32f, yy), sy(yy), sx(1.32f, yy), sy(yy), p)
        p.strokeWidth = 9f; p.color = Color.WHITE
        cv.drawLine(sx(-0.1143f, 0f), sy(0f), sx(0.1143f, 0f), sy(0f), p)
        cv.drawLine(sx(-0.1143f, 20.12f), sy(20.12f), sx(0.1143f, 20.12f), sy(20.12f), p)
        p.style = Paint.Style.FILL; p.textSize = 26f; p.textAlign = Paint.Align.CENTER; p.color = C.dim
        cv.drawText("OFF SIDE", cx() + off * width * 0.3f, height - 10f, p)
        cv.drawText("LEG SIDE", cx() - off * width * 0.3f, height - 10f, p)
        cv.drawText("BOWLER", cx(), 24f, p)
        val L = ArrayList<Pair<PointF, Int>>()
        rel?.let { L.add(Pair(it, 0)) }; pit?.let { L.add(Pair(it, 1)) }
        imp?.let { L.add(Pair(it, 2)) }; stump?.let { L.add(Pair(it, 3)) }
        if (L.size >= 2) {
            val S = L.map { PointF(sx(it.first.x, it.first.y), sy(it.first.y)) }
            var total = 0f
            for (i in 1 until S.size) total += hypot(S[i].x - S[i - 1].x, S[i].y - S[i - 1].y)
            var rest = total * prog
            var bx = S[0].x; var by = S[0].y
            for (i in 1 until S.size) {
                val a = S[i - 1]; val b = S[i]; val len = hypot(b.x - a.x, b.y - a.y)
                val f = if (len <= 0f) 1f else min(1f, rest / len)
                val ex = a.x + (b.x - a.x) * f; val ey = a.y + (b.y - a.y) * f
                val type = L[i].second
                val col = when (type) { 1 -> C.cyan; 2 -> C.mag; else -> C.purple }
                p.color = col
                if (type == 3) {
                    val l2 = hypot(ex - a.x, ey - a.y); var d = 0f
                    p.style = Paint.Style.FILL
                    while (l2 > 0f && d < l2) { cv.drawCircle(a.x + (ex - a.x) * d / l2, a.y + (ey - a.y) * d / l2, 5f, p); d += 22f }
                } else {
                    p.style = Paint.Style.STROKE; p.strokeWidth = 8f; cv.drawLine(a.x, a.y, ex, ey, p)
                }
                bx = ex; by = ey; rest -= len
                if (rest <= 0f) break
            }
            p.style = Paint.Style.FILL; p.color = 0x55FF2BD6; cv.drawCircle(bx, by, 22f, p)
            p.color = Color.WHITE; cv.drawCircle(bx, by, 11f, p)
        }
        mark(cv, rel, C.cyan, "RELEASE"); mark(cv, pit, C.green, "PITCH"); mark(cv, imp, C.mag, "IMPACT")
    }
}

class StumpView(c: Context) : View(c) {
    var has = false; var bx = 0f; var bh = 0f; var status = 0
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    override fun onDraw(cv: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        val s = w; val sh = h - 40f; val gy = h - 24f; val cx = w / 2f
        p.style = Paint.Style.FILL; p.color = 0x2200E5FF
        cv.drawRect(cx - 0.1143f * s, gy - 0.711f * sh, cx + 0.1143f * s, gy, p)
        p.color = Color.WHITE
        for (dx in floatArrayOf(-0.095f, 0f, 0.095f))
            cv.drawRect(cx + dx * s - 0.016f * s, gy - 0.711f * sh, cx + dx * s + 0.016f * s, gy, p)
        p.color = C.cyan; cv.drawRect(cx - 0.12f * s, gy - 0.711f * sh - 8f, cx + 0.12f * s, gy - 0.711f * sh, p)
        p.style = Paint.Style.STROKE; p.strokeWidth = 3f; p.color = 0x6600E5FF; cv.drawLine(0f, gy, w, gy, p)
        if (has) {
            val col = when (status) { 1 -> C.mag; 2 -> 0xFFFFB300.toInt(); else -> C.green }
            val x = cx + bx.coerceIn(-0.5f, 0.5f) * s; val y = gy - bh.coerceIn(0f, 1.1f) * sh
            p.style = Paint.Style.FILL; p.color = (col and 0x00FFFFFF) or 0x44000000; cv.drawCircle(x, y, 0.0359f * s * 1.8f, p)
            p.color = col; cv.drawCircle(x, y, 0.0359f * s, p)
        }
    }
}

class HawkEyeActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(36), dp(16), dp(24)) }
        page(root)
        val ttl = tv("🎯 HAWK-EYE TRACKER", 24f, true).apply { setTextColor(C.cyan); setShadowLayer(18f, 0f, 0f, C.cyan) }
        root.addView(ttl); ttl.enter(0)
        root.addView(tv("Replay dekh kar pitch par tap karein: pehle RELEASE, phir PITCH, phir IMPACT. Marker drag bhi ho sakta hai."))
        val hint = tv("Mode: RELEASE point tap karein", 14f).apply { setTextColor(C.green) }
        val pv = PitchView(this); val sv = StumpView(this)
        val pc = card(); pc.addView(pv, LinearLayout.LayoutParams(-1, dp(380)))
        root.addView(pc, lp(m = 6)); pc.enter(120)
        val row = LinearLayout(this)
        val names = listOf("1 RELEASE", "2 PITCH", "3 IMPACT")
        val msgs = listOf("RELEASE point tap karein (bowler end)", "PITCH point tap karein (jahan ball bounce hui)", "IMPACT point tap karein (jahan pad par lagi)")
        names.forEachIndexed { i, n -> row.addView(btn(n, true) { pv.mode = i; hint.text = "Mode: " + msgs[i] }, lp(0, -2, 1f, 2)) }
        root.addView(row); root.addView(hint)
        val hl = tv("Impact height: 0.50 m", 14f)
        val hs = SeekBar(this).apply { max = 90; progress = 40 }
        hs.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, v: Int, u: Boolean) { hl.text = "Impact height: %.2f m".format(0.1f + v / 100f) }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        root.addView(hl); root.addView(hs)
        fun sw(t: String) = Switch(this).apply { text = t; setTextColor(Color.WHITE); textSize = 14f; setPadding(0, dp(8), 0, dp(8)) }
        val left = sw("Left-handed batter"); val shot = sw("Batsman ne shot khela"); val bat = sw("Ball pehle bat se lagi")
        root.addView(left); root.addView(shot); root.addView(bat)
        val sc = card(); sc.addView(sv, LinearLayout.LayoutParams(-1, dp(200)))
        val info = tv("", 16f, true); val verdict = tv("", 34f, true).apply { gravity = Gravity.CENTER }
        val h = Handler(Looper.getMainLooper())
        root.addView(btn("🎯 HAWK-EYE ANALYZE") {
            val pit = pv.pit; val imp = pv.imp
            if (pit == null || imp == null) { info.text = "Pehle PITCH aur IMPACT point tap karein"; return@btn }
            val off = if (left.isChecked) -1f else 1f; pv.off = off
            val dPI = pit.y - imp.y
            if (dPI < 0.2f) { info.text = "PITCH point IMPACT se door (upar, bowler ki taraf) hona chahiye"; return@btn }
            val hi = 0.1f + hs.progress / 100f
            val xs = pit.x + (imp.x - pit.x) * pit.y / dPI
            val hst = hi + 0.6f * (hi / dPI) * imp.y
            val half = 0.1143f; val r = 0.0359f
            val ax = abs(xs)
            val lat = if (ax <= half) 1 else if (ax <= half + r) 2 else 3
            val hh = if (hst <= 0.711f) 1 else if (hst <= 0.711f + r) 2 else 3
            val st = max(lat, hh)
            val pl = pit.x * off; val il = imp.x * off
            val pitchTxt = if (pl < -half) "OUTSIDE LEG" else if (pl > half) "OUTSIDE OFF" else "IN LINE"
            val impTxt = if (il < -half - r) "OUTSIDE LEG" else if (il > half + r) "OUTSIDE OFF" else "IN LINE"
            val impOk = impTxt == "IN LINE" || (impTxt == "OUTSIDE OFF" && !shot.isChecked)
            val stTxt = if (st == 1) "HITTING" else if (st == 2) "UMPIRE'S CALL" else "MISSING"
            val why = if (bat.isChecked) "Bat se pehle touch" else if (pitchTxt == "OUTSIDE LEG") "Pitching outside leg"
                else if (!impOk) "Impact outside line" else if (st == 3) "Ball stumps miss kar rahi hai" else ""
            pv.stump = PointF(xs, 0f); pv.play()
            sv.has = true; sv.bx = xs; sv.bh = hst; sv.status = st; sv.invalidate()
            info.text = "PITCHING: $pitchTxt\nIMPACT: $impTxt\nWICKETS: $stTxt (%.2f m ooncha)".format(hst)
            verdict.text = ""
            h.postDelayed({
                val out = why == "" && st == 1; val uc = why == "" && st == 2
                verdict.text = if (out) "OUT ☝" else if (uc) "UMPIRE'S CALL" else "NOT OUT"
                val col = if (out) C.mag else if (uc) 0xFFFFB300.toInt() else C.green
                verdict.setTextColor(col); verdict.setShadowLayer(26f, 0f, 0f, col)
                if (why != "") info.text = info.text.toString() + "\nWajah: $why"
                verdict.scaleX = 0f; verdict.scaleY = 0f; verdict.animate().scaleX(1f).scaleY(1f).setDuration(500).start()
            }, 2300)
        }, lp(m = 8))
        root.addView(btn("↺ Reset") {
            pv.rel = null; pv.pit = null; pv.imp = null; pv.stump = null; pv.prog = 1f; pv.invalidate()
            sv.has = false; sv.invalidate(); info.text = ""; verdict.text = ""
        }, lp(m = 4))
        root.addView(sc, lp(m = 6))
        root.addView(info); root.addView(verdict)
        root.addView(tv("Note: ye 2D Hawk-Eye style estimate hai, asli multi-camera Hawk-Eye nahi.\nDeveloper: ARBAZ KHAN", 12f))
    }
}
