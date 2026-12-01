package com.arbazkhan.cricketai

import android.graphics.Color
import android.text.InputType
import android.widget.*

class SpeedActivity : VideoActivity() {
    override val screenTitle = "⚡ Bowler Speed"
    private var t1 = -1; private var t2 = -1
    override fun buildExtra() {
        root.addView(tv("Side se 60/120 fps video lein. -20/+20 se sahi frame dhoondein."))
        root.addView(tv("Release se batter tak distance (meter):"))
        val dist = EditText(this).apply {
            setText("18.0"); inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setTextColor(Color.WHITE)
        }
        root.addView(dist)
        val gauge = GaugeView(this).apply { max = 180f; unit = "km/h" }
        val res = tv("", 18f, true).apply { setTextColor(C.cyan) }
        fun calc() {
            if (t1 >= 0 && t2 > t1) {
                val d = dist.text.toString().toDoubleOrNull() ?: 18.0
                val kmh = d / ((t2 - t1) / 1000.0) * 3.6
                val cls = when {
                    kmh < 80 -> "Spin / Slow"
                    kmh < 125 -> "Medium Pace"
                    kmh < 140 -> "Fast-Medium"
                    kmh < 150 -> "Fast"
                    else -> "Express Pace 🔥"
                }
                gauge.animateTo(kmh.toFloat().coerceAtMost(180f))
                res.text = "%s\n%.1f mph  |  %d ms".format(cls, kmh * 0.6214, t2 - t1)
            }
        }
        root.addView(btn("1) Ball release frame mark") { t1 = now(); res.text = "Release: $t1 ms"; calc() }, lp())
        root.addView(btn("2) Ball batter par pohanchi mark") { t2 = now(); calc() }, lp())
        root.addView(gauge, LinearLayoutParamsHelper.p(this))
        root.addView(res)
    }
}

object LinearLayoutParamsHelper {
    fun p(a: android.app.Activity) = LinearLayout.LayoutParams(-1, a.dp(280))
}
