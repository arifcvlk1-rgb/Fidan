package com.fidan.odak

import android.content.Context

/** Seans ve fidan bilgilerini telefonda saklar. */
object Store {
    private fun p(c: Context) = c.getSharedPreferences("fidan", Context.MODE_PRIVATE)

    fun completed(c: Context): Int = p(c).getInt("completed", 0)
    fun totalMinutes(c: Context): Int = p(c).getInt("totalMinutes", 0)
    fun failedLast(c: Context): Boolean = p(c).getBoolean("failedLast", false)
    fun startTime(c: Context): Long = p(c).getLong("start", 0L)
    fun endTime(c: Context): Long = p(c).getLong("end", 0L)
    fun running(c: Context): Boolean = p(c).getBoolean("running", false)

    /** Kilitleme için: seans şu an gerçekten sürüyor mu? */
    fun isBlocking(c: Context): Boolean =
        running(c) && System.currentTimeMillis() < endTime(c)

    fun start(c: Context, minutes: Int) {
        val now = System.currentTimeMillis()
        p(c).edit()
            .putBoolean("running", true)
            .putLong("start", now)
            .putLong("end", now + minutes * 60_000L)
            .putInt("minutes", minutes)
            .apply()
    }

    /** Süre dolduysa seansı tamamlanmış sayar. Yeni tamamlandıysa true döner. */
    fun finalizeIfDone(c: Context): Boolean {
        if (!running(c) || System.currentTimeMillis() < endTime(c)) return false
        val sp = p(c)
        sp.edit()
            .putBoolean("running", false)
            .putInt("completed", completed(c) + 1)
            .putInt("totalMinutes", totalMinutes(c) + sp.getInt("minutes", 0))
            .putBoolean("failedLast", false)
            .apply()
        return true
    }

    /** Seans yarıda bırakıldı: fidan solar. */
    fun fail(c: Context) {
        if (!running(c)) return
        p(c).edit()
            .putBoolean("running", false)
            .putBoolean("failedLast", true)
            .apply()
    }

    /** Tamamlanan seans sayısına göre fidan aşaması (0..4). */
    fun stageFor(count: Int): Int = when {
        count >= 10 -> 4
        count >= 6 -> 3
        count >= 3 -> 2
        count >= 1 -> 1
        else -> 0
    }

    val stageNames = listOf("Tohum", "Filiz", "Fidan", "Genç ağaç", "Koca ağaç")
}
