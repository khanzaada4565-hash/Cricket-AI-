package com.arbazkhan.cricketai

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.*
import kotlin.math.*

object C {
    val bg = 0xFF070B1A.toInt(); val cyan = 0xFF00E5FF.toInt(); val mag = 0xFFFF2BD6.toInt()
    val purple = 0xFF7C4DFF.toInt(); val green = 0xFF00FF9D.toInt(); val dim = 0xFF8FA3C7.toInt()
}

fun Context.dp(v: Int) = (v * resources.displayMetrics.density).toInt()
fun Activity.lp(w: Int = -1, h: Int = -2, wt: Float = 0f, m: Int = 4) =
    LinearLayout.LayoutParams(w, h, wt).apply { setMargins(dp(m), dp(m), dp(m), dp(m)) }

fun Activity.tv(text: String, size: Float = 16f, bold: Boolean = false) = TextView(this).apply {
    this.text = text; textSize = size; setPadding(0, dp(6), 0, dp(6))
    setTextColor(if (bold) Color.WHITE else C.dim)
    if (bold) setTypeface(Typeface.DEFAULT_BOLD)
}

fun Activity.btn(text: String, small: Boolean = false, onClick: () -> Unit) = Button(this).apply {
    this.text = text; isAllCaps = false; setTextColor(Color.WHITE)
    textSize = if (small) 13f else 15f
    background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(C.purple, 0xFF00B8FF.toInt())).apply { cornerRadius = dp(14).toFloat() }
    val ph = if (small) dp(2) else dp(14); setPadding(ph, dp(10), ph, dp(10))
    setOnClickListener { v ->
        v.animate().scaleX(.92f).scaleY(.92f).setDuration(80).withEndAction {
            v.animate().scaleX(1f).scaleY(1f).setDuration(120).start(); onClick()
        }.start()
    }
}

fun Activity.card(): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    setPadding(dp(16), dp(14), dp(16), dp(14))
    background = GradientDrawable().apply { cornerRadius = dp(20).toFloat(); setColor(0x331B2B5E); setStroke(dp(2), 0x8800E5FF.toInt()) }
}

fun Activity.page(content: View) {
    window.statusBarColor = C.bg; window.navigationBarColor = C.bg
    val f = FrameLayout(this)
    f.addView(BgView(this))
    val sv = ScrollView(this); sv.addView(content); f.addView(sv)
    setContentView(f)
}

fun View.enter(delay: Long) {
    alpha = 0f; translationY = 70f
    animate().alpha(1f).translationY(0f).setStartDelay(delay).setDuration(550).setInterpolator(DecelerateInterpolator()).start()
}

class BgView(c: Context) : View(c) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pts = List(40) { floatArrayOf(Math.random().toFloat(), Math.random().toFloat(), 0.0004f + Math.random().toFloat() * 0.0012f, 1f + Math.random().toFloat() * 3f) }
    private var t = 0f
    private var grad: LinearGradient? = null
    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        grad = LinearGradient(0f, 0f, 0f, h.toFloat(), intArrayOf(0xFF070B1A.toInt(), 0xFF101B3D.toInt(), 0xFF1A0B33.toInt()), null, Shader.TileMode.CLAMP)
    }
    override fun onDraw(cv: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        p.style = Paint.Style.FILL; p.shader = grad; cv.drawRect(0f, 0f, w, h, p); p.shader = null
        t += 1f
        p.strokeWidth = 2f; p.color = 0x2200E5FF
        val g = 90f; var y = (t * 0.5f) % g
        while (y < h) { cv.drawLine(0f, y, w, y, p); y += g }
        var x = 0f
        while (x < w) { cv.drawLine(x, 0f, x, h, p); x += g }
        for (q in pts) {
            q[1] -= q[2]; if (q[1] < 0f) q[1] = 1f
            p.color = 0x6600E5FF; cv.drawCircle(q[0] * w, q[1] * h, q[3] * 3f, p)
        }
        postInvalidateOnAnimation()
    }
}

class LogoView(c: Context) : View(c) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    override fun onDraw(cv: Canvas) {
        val w = width / 2f; val h = height / 2f; val r = min(w, h) - 14f
        val t = (System.currentTimeMillis() % 6000) / 6000f
        p.style = Paint.Style.STROKE; p.strokeCap = Paint.Cap.ROUND
        p.strokeWidth = 8f; p.color = C.cyan
        val a = RectF(w - r, h - r, w + r, h + r)
        cv.drawArc(a, t * 360f, 100f, false, p); cv.drawArc(a, t * 360f + 180f, 100f, false, p)
        val r2 = r * 0.78f; val b = RectF(w - r2, h - r2, w + r2, h + r2)
        p.strokeWidth = 6f; p.color = C.purple
        cv.drawArc(b, -t * 540f, 120f, false, p); cv.drawArc(b, -t * 540f + 180f, 120f, false, p)
        val pulse = 1f + 0.08f * sin(t * PI.toFloat() * 12f)
        p.style = Paint.Style.FILL; p.color = C.mag; cv.drawCircle(w, h, r * 0.42f * pulse, p)
        p.color = Color.WHITE; p.textSize = r * 0.5f; p.textAlign = Paint.Align.CENTER; p.typeface = Typeface.DEFAULT_BOLD
        cv.drawText("AI", w, h + r * 0.17f, p)
        postInvalidateOnAnimation()
    }
}

class GaugeView(c: Context) : View(c) {
    var value = 0f; var max = 180f; var unit = "km/h"; var hiGood = false
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    fun animateTo(v: Float) {
        ValueAnimator.ofFloat(0f, v).apply {
            duration = 1600; interpolator = DecelerateInterpolator()
            addUpdateListener { value = it.animatedValue as Float; invalidate() }
        }.start()
    }
    override fun onDraw(cv: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        val r = min(w / 2f, h * 0.7f) - 40f; val cx = w / 2f; val cy = h * 0.62f
        val rect = RectF(cx - r, cy - r, cx + r, cy + r)
        val f = (value / max).coerceIn(0f, 1f)
        val col = if (hiGood) { if (f < .5f) C.mag else if (f < .75f) C.purple else C.green }
                  else { if (f < .5f) C.cyan else if (f < .8f) C.purple else C.mag }
        p.style = Paint.Style.STROKE; p.strokeCap = Paint.Cap.ROUND
        p.strokeWidth = 28f; p.color = 0x2200E5FF; cv.drawArc(rect, 150f, 240f, false, p)
        p.strokeWidth = 44f; p.color = (col and 0x00FFFFFF) or 0x33000000; cv.drawArc(rect, 150f, 240f * f, false, p)
        p.strokeWidth = 28f; p.color = col; cv.drawArc(rect, 150f, 240f * f, false, p)
        val a = Math.toRadians((150f + 240f * f).toDouble())
        p.strokeWidth = 8f; p.color = Color.WHITE
        cv.drawLine(cx, cy, cx + (r - 50f) * cos(a).toFloat(), cy + (r - 50f) * sin(a).toFloat(), p)
        p.style = Paint.Style.FILL; cv.drawCircle(cx, cy, 16f, p)
        p.textAlign = Paint.Align.CENTER; p.typeface = Typeface.DEFAULT_BOLD
        p.textSize = 96f; p.color = Color.WHITE; cv.drawText("%.1f".format(value), cx, cy + r * .55f + 30f, p)
        p.textSize = 36f; p.color = C.dim; cv.drawText(unit, cx, cy + r * .55f + 80f, p)
    }
}

fun Activity.menuCard(e: String, t: String, d: String, cls: Class<*>): View {
    val c = card(); c.orientation = LinearLayout.HORIZONTAL; c.gravity = Gravity.CENTER_VERTICAL
    c.addView(TextView(this).apply { text = e; textSize = 36f; setPadding(0, 0, dp(16), 0) })
    val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    col.addView(TextView(this).apply { text = t; textSize = 20f; setTextColor(Color.WHITE); setTypeface(Typeface.DEFAULT_BOLD) })
    col.addView(TextView(this).apply { text = d; textSize = 13f; setTextColor(C.dim) })
    c.addView(col)
    c.setOnClickListener { v ->
        v.animate().scaleX(.95f).scaleY(.95f).setDuration(90).withEndAction {
            v.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
            startActivity(Intent(this, cls))
        }.start()
    }
    return c
}

class SplashActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER }
        root.addView(LogoView(this), LinearLayout.LayoutParams(dp(180), dp(180)))
        val title = TextView(this).apply {
            textSize = 34f; setTextColor(Color.WHITE); letterSpacing = 0.25f; setTypeface(Typeface.DEFAULT_BOLD)
            setShadowLayer(24f, 0f, 0f, C.cyan); setPadding(0, dp(24), 0, dp(8))
        }
        val sub = tv("by ARBAZ KHAN", 16f).apply { setTextColor(C.cyan); alpha = 0f }
        root.addView(title); root.addView(sub)
        page(root)
        val full = "CRICKET AI"; var i = 0
        val h = Handler(Looper.getMainLooper())
        h.post(object : Runnable {
            override fun run() {
                if (i <= full.length) { title.text = full.substring(0, i); i++; h.postDelayed(this, 130) }
                else sub.animate().alpha(1f).setDuration(600).start()
            }
        })
        h.postDelayed({ startActivity(Intent(this, MainActivity::class.java)); finish() }, 3200)
    }
}

class MainActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(40), dp(20), dp(24)); gravity = Gravity.CENTER_HORIZONTAL }
        root.addView(LogoView(this), LinearLayout.LayoutParams(dp(120), dp(120)))
        val title = TextView(this).apply {
            text = "CRICKET AI"; textSize = 30f; setTextColor(Color.WHITE); letterSpacing = 0.25f
            setTypeface(Typeface.DEFAULT_BOLD); setShadowLayer(24f, 0f, 0f, C.cyan); setPadding(0, dp(12), 0, dp(4))
        }
        root.addView(title)
        root.addView(tv("Next-Gen Cricket Analyzer", 14f).apply { setTextColor(C.cyan) })
        ObjectAnimator.ofFloat(title, "alpha", 1f, 0.6f).apply { duration = 1200; repeatCount = ValueAnimator.INFINITE; repeatMode = ValueAnimator.REVERSE; start() }
        val cards = listOf(
            menuCard("⚡", "Bowler Speed", "Radar-style speed gauge", SpeedActivity::class.java),
            menuCard("🏏", "Batting Analysis", "AI pose scan and score", BatActivity::class.java),
            menuCard("🦵", "LBW DRS", "Ball-tracking style review", LbwActivity::class.java)
        )
        cards.forEachIndexed { i, c -> root.addView(c, lp(m = 10)); c.enter(300L + i * 180L) }
        root.addView(tv("Developed by ARBAZ KHAN", 13f).apply { gravity = Gravity.CENTER; setPadding(0, dp(24), 0, 0) })
        page(root)
    }
}
