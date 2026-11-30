package com.arbazkhan.cricketai

import android.text.InputType
import android.widget.*

class SpeedActivity : VideoActivity() {
    override val screenTitle = "⚡ Bowler Speed"
    private var t1 = -1; private var t2 = -1
    override fun buildExtra() {
        root.addView(tv("Side se 60/120 fps video lein. Frame-by-frame (-20/+20) se sahi frame dhoondein."))
        root.addView(tv("Ball release se batter tak distance (meter):"))
        val dist = EditText(this).apply { setText("18.0"); inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL }
        root.addView(dist)
        val res = tv("", 20f, true)
        fun calc() {
            if (t1 >= 0 && t2 > t1) {
                val d = dist.text.toString().toDoubleOrNull() ?: 18.0
                val kmh = d / ((t2 - t1) / 1000.0) * 3.6
                res.text = "Speed: %.1f km/h (%.1f mph)\nTime: %d ms".format(kmh, kmh * 0.6214, t2 - t1)
            }
        }
        root.addView(btn("1) Ball release frame mark") { t1 = now(); res.text = "Release: $t1 ms"; calc() })
        root.addView(btn("2) Ball batter/stumps par pohanchi mark") { t2 = now(); calc() })
        root.addView(res)
    }
}
