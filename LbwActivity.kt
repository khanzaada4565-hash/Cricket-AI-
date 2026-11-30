package com.arbazkhan.cricketai

import android.app.Activity
import android.os.Bundle
import android.widget.*

class LbwActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val sv = ScrollView(this)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(32, 48, 32, 48) }
        sv.addView(root); setContentView(sv)
        root.addView(tv("🦵 LBW Estimate", 24f, true))
        root.addView(tv("Slow-motion dekh kar sawalon ke jawab dein:"))
        val q = listOf(
            "Ball pehle bat se nahi lagi (pad par pehle lagi)?",
            "Ball pitch outside leg stump NAHI hui?",
            "Impact stumps ki line mein tha (ya off ke bahar shot na khelte hue)?",
            "Ball stumps ko lag rahi thi?"
        )
        val sw = q.map { Switch(this).apply { text = it; setPadding(0, 16, 0, 16) } }
        sw.forEach { root.addView(it) }
        val res = tv("", 20f, true)
        root.addView(btn("Faisla") {
            val all = sw.all { it.isChecked }
            res.text = if (all) "OUT ☝️ (estimate)" else "NOT OUT 🙅 (estimate)"
        })
        root.addView(res)
        root.addView(tv("Note: Ye sirf andaza hai, Hawk-Eye jaisa nahi.\nDeveloper: ARBAZ KHAN", 12f))
    }
}
