package com.arbazkhan.cricketai

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.*

fun Activity.tv(text: String, size: Float = 16f, bold: Boolean = false) = TextView(this).apply {
    this.text = text; textSize = size; setPadding(0, 12, 0, 12)
    if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
}
fun Activity.btn(text: String, onClick: () -> Unit) = Button(this).apply {
    this.text = text; setOnClickListener { onClick() }
}

class MainActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(48, 96, 48, 48); gravity = Gravity.CENTER_HORIZONTAL
        }
        root.addView(tv("🏏 Cricket AI", 32f, true))
        root.addView(tv("Developed by ARBAZ KHAN", 16f))
        root.addView(btn("⚡ Bowler Speed Check") { startActivity(Intent(this, SpeedActivity::class.java)) })
        root.addView(btn("🏏 Batting Shot Analysis") { startActivity(Intent(this, BatActivity::class.java)) })
        root.addView(btn("🦵 LBW Estimate") { startActivity(Intent(this, LbwActivity::class.java)) })
        root.addView(tv("© ARBAZ KHAN", 12f))
        setContentView(root)
    }
}
