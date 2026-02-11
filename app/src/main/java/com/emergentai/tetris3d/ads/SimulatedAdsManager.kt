package com.emergentai.tetris3d.ads

import kotlinx.coroutines.delay

class SimulatedAdsManager {
    suspend fun showRewardedAd(onReward: () -> Unit): Boolean {
        delay(1300)
        onReward()
        return true
    }

    fun bannerPlaceholderText(): String = "Banner placeholder (AdMob-ready)"
}
