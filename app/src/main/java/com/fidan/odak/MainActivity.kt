package com.fidan.odak

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var tree: TreeView
    private lateinit var info: TextView
    private lateinit var timerText: TextView
    private lateinit var homeBox: LinearLayout
    private lateinit var sessionBox: LinearLayout
    private lateinit var startBtn: Button
    private val durBtns = mutableMapOf<Int, Button>()
    private var selected = 40

    private val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
    private val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

    private val ticker = object : Runnable {
        override fun run() {
            refresh()
            handler.postDelayed(this, 500)
        }
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radiusDp: Int = 16) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radiusDp).toFloat()
    }

    private fun makeButton(label: String): Button {
        val b = Button(this)
        b.text = label
        b.isAllCaps = false
        b.textSize = 16f
        b.setTextColor(Color.WHITE)
        val lp = LinearLayout.LayoutParams(0, dp(52), 1f)
        lp.setMargins(dp(4), dp(4), dp(4), dp(4))
        b.layoutParams = lp
        return b
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(Color.parseColor("#F1F8E9"))
        root.setPadding(dp(20), dp(40), dp(20), dp(24))

        val title = TextView(this)
        title.text = "Fidan Odak 🌱"
        title.textSize = 26f
        title.gravity = Gravity.CENTER
        title.setTextColor(Color.parseColor("#2E7D32"))
        title.setTypeface(title.typeface, Typeface.BOLD)
        root.addView(title, LinearLayout.LayoutParams(MATCH, WRAP))

        tree = TreeView(this)
        root.addView(tree, LinearLayout.LayoutParams(MATCH, 0, 1f))

        info = TextView(this)
        info.textSize = 16f
        info.gravity = Gravity.CENTER
        info.setTextColor(Color.parseColor("#33691E"))
        val infoLp = LinearLayout.LayoutParams(MATCH, WRAP)
        infoLp.bottomMargin = dp(16)
        root.addView(info, infoLp)

        // --- Ana ekran kutusu ---
        homeBox = LinearLayout(this)
        homeBox.orientation = LinearLayout.VERTICAL

        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        for ((m, label) in listOf(40 to "40 dk", 60 to "1 saat", 90 to "1,5 saat")) {
            val b = makeButton(label)
            b.setOnClickListener {
                selected = m
                updateSelection()
            }
            durBtns[m] = b
            row.addView(b)
        }
        homeBox.addView(row, LinearLayout.LayoutParams(MATCH, WRAP))

        startBtn = makeButton("Başlat 🌱")
        startBtn.background = rounded(Color.parseColor("#2E7D32"), 28)
        val startLp = LinearLayout.LayoutParams(MATCH, dp(60))
        startLp.topMargin = dp(12)
        startBtn.layoutParams = startLp
        startBtn.setOnClickListener { startSession() }
        homeBox.addView(startBtn)
        root.addView(homeBox, LinearLayout.LayoutParams(MATCH, WRAP))

        // --- Seans kutusu ---
        sessionBox = LinearLayout(this)
        sessionBox.orientation = LinearLayout.VERTICAL

        timerText = TextView(this)
        timerText.textSize = 56f
        timerText.gravity = Gravity.CENTER
        timerText.setTextColor(Color.parseColor("#1B5E20"))
        sessionBox.addView(timerText, LinearLayout.LayoutParams(MATCH, WRAP))

        val giveUp = makeButton("Vazgeç")
        giveUp.background = rounded(Color.parseColor("#8D6E63"), 28)
        val giveLp = LinearLayout.LayoutParams(MATCH, dp(52))
        giveLp.topMargin = dp(12)
        giveUp.layoutParams = giveLp
        giveUp.setOnClickListener { confirmGiveUp() }
        sessionBox.addView(giveUp)
        root.addView(sessionBox, LinearLayout.LayoutParams(MATCH, WRAP))

        setContentView(root)
        updateSelection()
    }

    override fun onResume() {
        super.onResume()
        handler.post(ticker)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(ticker)
    }

    private fun updateSelection() {
        for ((m, b) in durBtns) {
            val on = m == selected
            b.background = rounded(Color.parseColor(if (on) "#2E7D32" else "#A5D6A7"))
            b.setTextColor(if (on) Color.WHITE else Color.parseColor("#1B5E20"))
        }
    }

    private fun startSession() {
        if (!BlockerService.isEnabled(this)) {
            AlertDialog.Builder(this)
                .setTitle("Kilitleme izni gerekli")
                .setMessage(
                    "TikTok ve Instagram'ı odak sırasında kilitleyebilmek için 'Fidan Odak' " +
                        "erişilebilirlik servisini açman lazım.\n\n" +
                        "Ayarlar → Erişilebilirlik → Yüklü uygulamalar → Fidan Odak → Aç.\n\n" +
                        "Eğer seçenek gri / kapalıysa önce 'Uygulama bilgisi' ekranına git, " +
                        "sağ üstteki ⋮ menüsünden 'Kısıtlanmış ayarlara izin ver' seçeneğini aç, " +
                        "sonra tekrar dene."
                )
                .setPositiveButton("Erişilebilirlik ayarları") { _, _ ->
                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }
                .setNeutralButton("Uygulama bilgisi") { _, _ ->
                    startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse("package:$packageName")
                        )
                    )
                }
                .setNegativeButton("Kapat", null)
                .show()
            return
        }
        Store.start(this, selected)
        refresh()
    }

    private fun confirmGiveUp() {
        AlertDialog.Builder(this)
            .setTitle("Vazgeçmek istiyor musun?")
            .setMessage("Seansı yarıda bırakırsan fidan solar 🥀")
            .setPositiveButton("Vazgeç") { _, _ ->
                Store.fail(this)
                refresh()
            }
            .setNegativeButton("Devam et", null)
            .show()
    }

    private fun refresh() {
        if (Store.finalizeIfDone(this)) {
            Toast.makeText(this, "Tebrikler! Seans tamam, fidanın büyüdü 🌳", Toast.LENGTH_LONG).show()
        }
        if (Store.running(this) && !BlockerService.isEnabled(this)) {
            Store.fail(this)
            Toast.makeText(this, "Kilitleme kapatıldı, fidan soldu 🥀", Toast.LENGTH_LONG).show()
        }

        val running = Store.running(this)
        val count = Store.completed(this)
        homeBox.visibility = if (running) View.GONE else View.VISIBLE
        sessionBox.visibility = if (running) View.VISIBLE else View.GONE

        if (running) {
            val total = (Store.endTime(this) - Store.startTime(this)).coerceAtLeast(1L)
            val left = (Store.endTime(this) - System.currentTimeMillis()).coerceIn(0L, total)
            val progress = 1f - left.toFloat() / total.toFloat()
            val s = left / 1000
            timerText.text = String.format("%02d:%02d", s / 60, s % 60)
            tree.update(Store.stageFor(count + 1), false, 0.3f + 0.7f * progress)
            info.text = "Fidanın büyüyor… telefonu bırak, odaklan 🌱\nTikTok ve Instagram kilitli"
        } else {
            val stage = Store.stageFor(count)
            val failed = Store.failedLast(this)
            tree.update(stage, failed, 1f)
            var t = "${Store.stageNames[stage]} • $count seans • ${Store.totalMinutes(this)} dk odak"
            if (failed) t += "\nSon seans yarım kaldı, fidan soldu 🥀 Yeni bir seansı bitir, canlansın!"
            info.text = t
        }
    }
}
