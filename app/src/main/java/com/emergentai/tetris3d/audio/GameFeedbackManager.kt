package com.emergentai.tetris3d.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator

class GameFeedbackManager(context: Context) {
    private val vibrator = context.getSystemService(Vibrator::class.java)

    fun playMove() = vibrate(10)
    fun playRotate() = vibrate(12)
    fun playLineClear() = vibrate(25)
    fun playLevelUp() = vibrate(40)
    fun playGameOver() = vibrate(60)

    private fun vibrate(ms: Long) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(ms)
        }
    }
}
