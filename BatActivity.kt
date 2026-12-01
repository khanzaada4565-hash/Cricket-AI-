package com.arbazkhan.cricketai

import android.graphics.Color
import android.graphics.PointF
import android.media.MediaMetadataRetriever
import android.widget.*
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import kotlin.math.*

class BatActivity : VideoActivity() {
    override val screenTitle = "🏏 Batting Analysis"

    private fun angle(a: PointF, b: PointF, c: PointF): Double {
        var d = Math.toDegrees(abs(atan2((a.y - b.y).toDouble(), (a.x - b.x).toDouble()) - atan2((c.y - b.y).toDouble(), (c.x - b.x).toDouble())))
        if (d > 180) d = 360 - d
        return d
    }

    override fun buildExtra() {
        root.addView(tv("Side-on video, poora batsman nazar aye. Shot ke contact frame par ruk kar Analyze dabayen."))
        val gauge = GaugeView(this).apply { max = 100f; unit = "SHOT SCORE"; hiGood = true }
        val verdict = tv("", 24f, true)
        val res = tv("", 15f)
        root.addView(btn("🔍 SCAN THIS FRAME") {
            val u = uri ?: return@btn
            val t = now()
            verdict.text = "SCANNING..."; verdict.setTextColor(C.cyan)
            verdict.animate().alpha(0.3f).setDuration(350).withEndAction { verdict.animate().alpha(1f).setDuration(350).start() }.start()
            val mmr = MediaMetadataRetriever()
            mmr.setDataSource(this, u)
            val bmp = mmr.getFrameAtTime(t * 1000L, MediaMetadataRetriever.OPTION_CLOSEST)
            mmr.release()
            if (bmp == null) { verdict.text = "Frame nahi mila"; return@btn }
            val det = PoseDetection.getClient(PoseDetectorOptions.Builder().setDetectorMode(PoseDetectorOptions.SINGLE_IMAGE_MODE).build())
            det.process(InputImage.fromBitmap(bmp, 0)).addOnSuccessListener { pose ->
                fun p(k: Int) = pose.getPoseLandmark(k)?.position
                val nose = p(PoseLandmark.NOSE)
                val ls = p(PoseLandmark.LEFT_SHOULDER); val rs = p(PoseLandmark.RIGHT_SHOULDER)
                val le = p(PoseLandmark.LEFT_ELBOW); val re = p(PoseLandmark.RIGHT_ELBOW)
                val lw = p(PoseLandmark.LEFT_WRIST); val rw = p(PoseLandmark.RIGHT_WRIST)
                val lh = p(PoseLandmark.LEFT_HIP); val rh = p(PoseLandmark.RIGHT_HIP)
                val lk = p(PoseLandmark.LEFT_KNEE); val rk = p(PoseLandmark.RIGHT_KNEE)
                val la = p(PoseLandmark.LEFT_ANKLE); val ra = p(PoseLandmark.RIGHT_ANKLE)
                if (listOf(nose, ls, rs, le, re, lw, rw, lh, rh, lk, rk, la, ra).any { it == null }) {
                    verdict.text = "Poora body nazar nahi aya"; verdict.setTextColor(C.mag); return@addOnSuccessListener
                }
                val kneeL = angle(lh!!, lk!!, la!!); val kneeR = angle(rh!!, rk!!, ra!!)
                val leftFront = kneeL < kneeR
                val frontKnee = if (leftFront) lk else rk
                val kneeA = min(kneeL, kneeR)
                val elbowA = if (leftFront) angle(ls!!, le!!, lw!!) else angle(rs!!, re!!, rw!!)
                val sw = hypot((ls!!.x - rs!!.x).toDouble(), (ls.y - rs.y).toDouble()).coerceAtLeast(1.0)
                val headRatio = abs(nose!!.x - frontKnee.x) / sw
                val mx = (ls.x + rs.x) / 2 - (lh!!.x + rh!!.x) / 2
                val my = (ls.y + rs.y) / 2 - (lh.y + rh.y) / 2
                val lean = Math.toDegrees(atan2(abs(mx).toDouble(), abs(my).toDouble()))

                var score = 100; val tips = StringBuilder()
                if (headRatio > 0.8) { score -= 25; tips.append("❌ Head front knee se door, ball ke upar rakho\n") }
                else if (headRatio > 0.5) { score -= 10; tips.append("⚠️ Head thora aur aage lao\n") }
                else tips.append("✅ Head position acchi\n")
                if (kneeA > 165) { score -= 20; tips.append("❌ Front knee seedha, thora bend karo\n") }
                else if (kneeA < 90) { score -= 10; tips.append("⚠️ Knee bohat zyada bend\n") }
                else tips.append("✅ Front knee bend sahi\n")
                if (elbowA < 100) { score -= 15; tips.append("❌ Front elbow bohat mura hua, bat extend karo\n") }
                else if (elbowA > 175) { score -= 5; tips.append("⚠️ Arm bilkul seedha, thora relax\n") }
                else tips.append("✅ Elbow angle sahi\n")
                if (lean > 35) { score -= 15; tips.append("❌ Body bohat jhuki hui, balance kharab\n") }
                else tips.append("✅ Balance theek\n")
                gauge.animateTo(score.toFloat())
                verdict.text = if (score >= 80) "SAHI SHOT ✅" else if (score >= 55) "THEEK, BEHTAR HO SAKTA ⚠️" else "GALAT SHOT ❌"
                verdict.setTextColor(if (score >= 80) C.green else if (score >= 55) C.cyan else C.mag)
                verdict.scaleX = 0f; verdict.scaleY = 0f; verdict.animate().scaleX(1f).scaleY(1f).setDuration(500).start()
                res.text = "Head %.2f | Knee %.0f° | Elbow %.0f° | Lean %.0f°\n\n%s".format(headRatio, kneeA, elbowA, lean, tips)
            }.addOnFailureListener { verdict.text = "Error: ${it.message}" }
        }, lp())
        root.addView(gauge, LinearLayoutParamsHelper.p(this))
        root.addView(verdict)
        root.addView(res)
    }
}
