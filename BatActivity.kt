package com.arbazkhan.cricketai

import android.graphics.PointF
import android.media.MediaMetadataRetriever
import android.widget.*
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import kotlin.math.*

class BatActivity : VideoActivity() {
    override val screenTitle = "🏏 Batting Shot Analysis"

    private fun angle(a: PointF, b: PointF, c: PointF): Double {
        var d = Math.toDegrees(abs(atan2((a.y - b.y).toDouble(), (a.x - b.x).toDouble()) - atan2((c.y - b.y).toDouble(), (c.x - b.x).toDouble())))
        if (d > 180) d = 360 - d
        return d
    }

    override fun buildExtra() {
        root.addView(tv("Side-on video, poora batsman nazar aye. Shot ke contact wale frame par ruk kar Analyze dabayen."))
        val res = tv("", 16f)
        root.addView(btn("🔍 Is frame ko analyze karo") {
            val u = uri ?: return@btn
            val t = now()
            res.text = "Analyzing..."
            val mmr = MediaMetadataRetriever()
            mmr.setDataSource(this, u)
            val bmp = mmr.getFrameAtTime(t * 1000L, MediaMetadataRetriever.OPTION_CLOSEST)
            mmr.release()
            if (bmp == null) { res.text = "Frame nahi mila"; return@btn }
            val det = PoseDetection.getClient(PoseDetectorOptions.Builder().setDetectorMode(PoseDetectorOptions.SINGLE_IMAGE_MODE).build())
            det.process(InputImage.fromBitmap(bmp, 0)).addOnSuccessListener { pose ->
                fun p(t: Int) = pose.getPoseLandmark(t)?.position
                val nose = p(PoseLandmark.NOSE)
                val ls = p(PoseLandmark.LEFT_SHOULDER); val rs = p(PoseLandmark.RIGHT_SHOULDER)
                val le = p(PoseLandmark.LEFT_ELBOW); val re = p(PoseLandmark.RIGHT_ELBOW)
                val lw = p(PoseLandmark.LEFT_WRIST); val rw = p(PoseLandmark.RIGHT_WRIST)
                val lh = p(PoseLandmark.LEFT_HIP); val rh = p(PoseLandmark.RIGHT_HIP)
                val lk = p(PoseLandmark.LEFT_KNEE); val rk = p(PoseLandmark.RIGHT_KNEE)
                val la = p(PoseLandmark.LEFT_ANKLE); val ra = p(PoseLandmark.RIGHT_ANKLE)
                if (listOf(nose, ls, rs, le, re, lw, rw, lh, rh, lk, rk, la, ra).any { it == null }) {
                    res.text = "Poora body nazar nahi aya. Dobara frame chunein."; return@addOnSuccessListener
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
                if (headRatio > 0.8) { score -= 25; tips.append("❌ Head front knee se door hai, ball ke upar rakho\n") }
                else if (headRatio > 0.5) { score -= 10; tips.append("⚠️ Head thora aur aage lao\n") }
                else tips.append("✅ Head position acchi\n")
                if (kneeA > 165) { score -= 20; tips.append("❌ Front knee seedha hai, thora bend karo\n") }
                else if (kneeA < 90) { score -= 10; tips.append("⚠️ Knee bohat zyada bend\n") }
                else tips.append("✅ Front knee bend sahi\n")
                if (elbowA < 100) { score -= 15; tips.append("❌ Front elbow bohat mura hua, bat extend karo\n") }
                else if (elbowA > 175) { score -= 5; tips.append("⚠️ Arm bilkul seedha, thora relax\n") }
                else tips.append("✅ Elbow angle sahi\n")
                if (lean > 35) { score -= 15; tips.append("❌ Body bohat jhuki hui, balance kharab\n") }
                else tips.append("✅ Balance theek\n")
                val verdict = if (score >= 80) "SAHI SHOT ✅" else if (score >= 55) "Theek, behtar ho sakta hai ⚠️" else "GALAT SHOT ❌"
                res.text = "$verdict\nScore: $score/100\n\nHead ratio: %.2f | Knee: %.0f° | Elbow: %.0f° | Lean: %.0f°\n\n%s".format(headRatio, kneeA, elbowA, lean, tips)
            }.addOnFailureListener { res.text = "Error: ${it.message}" }
        })
        root.addView(res)
    }
}
