package com.emergentai.tetris3d.core

import androidx.compose.ui.graphics.Color

data class Cell(val color: Color? = null)

enum class AppScreen {
    Start,
    Game,
    Pause,
    GameOver,
    PrivacyPolicy,
}

data class AdRewardsState(
    val continueUsesLeft: Int = 3,
    val holdBoosterReady: Boolean = false,
    val canDoubleScore: Boolean = true,
)

data class TetrisGameState(
    val board: List<List<Cell>> = List(20) { List(10) { Cell() } },
    val currentPiece: Piece = Piece(TetrominoType.I),
    val nextPiece: Piece = Piece(TetrominoType.O),
    val holdPiece: TetrominoType? = null,
    val hasSwappedHoldInTurn: Boolean = false,
    val score: Int = 0,
    val highScore: Int = 0,
    val lines: Int = 0,
    val level: Int = 1,
    val appScreen: AppScreen = AppScreen.Start,
    val isMusicEnabled: Boolean = true,
    val musicVolume: Float = 0.45f,
    val gameOverReason: String = "",
    val adRewards: AdRewardsState = AdRewardsState(),
    val showConfetti: Boolean = false,
)
