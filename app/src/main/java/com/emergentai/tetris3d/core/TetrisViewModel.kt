package com.emergentai.tetris3d.core

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.emergentai.tetris3d.ads.SimulatedAdsManager
import com.emergentai.tetris3d.audio.GameFeedbackManager
import com.emergentai.tetris3d.data.PreferencesRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class TetrisViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val adsManager: SimulatedAdsManager,
    private val feedback: GameFeedbackManager,
) : ViewModel() {

    private val random = Random(System.currentTimeMillis())
    private var gameLoopJob: Job? = null

    private val _state = MutableStateFlow(
        TetrisGameState(
            currentPiece = randomPiece(),
            nextPiece = randomPiece(),
        )
    )
    val state: StateFlow<TetrisGameState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                preferencesRepository.highScore,
                preferencesRepository.musicEnabled,
                preferencesRepository.musicVolume,
            ) { highScore, musicEnabled, volume ->
                Triple(highScore, musicEnabled, volume)
            }.collect { (highScore, enabled, volume) ->
                _state.update { it.copy(highScore = highScore, isMusicEnabled = enabled, musicVolume = volume) }
            }
        }
    }

    fun startGame() {
        _state.update {
            TetrisGameState(
                currentPiece = randomPiece(),
                nextPiece = randomPiece(),
                appScreen = AppScreen.Game,
                highScore = it.highScore,
                isMusicEnabled = it.isMusicEnabled,
                musicVolume = it.musicVolume,
            )
        }
        startLoop()
    }

    fun showPrivacy() = _state.update { it.copy(appScreen = AppScreen.PrivacyPolicy) }
    fun goToMenu() {
        stopLoop()
        _state.update { it.copy(appScreen = AppScreen.Start, showConfetti = false) }
    }

    fun pauseGame() {
        stopLoop()
        _state.update { it.copy(appScreen = AppScreen.Pause) }
    }

    fun resumeGame() {
        _state.update { it.copy(appScreen = AppScreen.Game) }
        startLoop()
    }

    fun moveLeft() = movePiece(-1)
    fun moveRight() = movePiece(1)

    fun softDrop() {
        val current = _state.value
        val moved = current.currentPiece.move(0, 1)
        if (isValidPosition(current.board, moved)) {
            _state.update { it.copy(currentPiece = moved, score = it.score + 2) }
        } else {
            lockPiece()
        }
    }

    fun rotate() {
        val current = _state.value
        val rotated = current.currentPiece.rotate()
        if (isValidPosition(current.board, rotated)) {
            feedback.playRotate()
            _state.update { it.copy(currentPiece = rotated) }
        }
    }

    fun useHold() {
        val game = _state.value
        if (game.hasSwappedHoldInTurn) return
        if (!game.adRewards.holdBoosterReady) return

        val holdType = game.holdPiece
        val newCurrent = holdType?.let { Piece(it) } ?: game.nextPiece.copy(x = 3, y = 0)
        val newNext = if (holdType == null) randomPiece() else game.nextPiece
        if (!isValidPosition(game.board, newCurrent)) return

        _state.update {
            it.copy(
                currentPiece = newCurrent,
                nextPiece = newNext,
                holdPiece = game.currentPiece.type,
                hasSwappedHoldInTurn = true,
                adRewards = it.adRewards.copy(holdBoosterReady = false),
            )
        }
    }

    fun requestHoldBooster() {
        viewModelScope.launch {
            adsManager.showRewardedAd {
                _state.update { it.copy(adRewards = it.adRewards.copy(holdBoosterReady = true)) }
            }
        }
    }

    fun continueByAd() {
        val snapshot = _state.value
        if (snapshot.adRewards.continueUsesLeft <= 0) return
        viewModelScope.launch {
            adsManager.showRewardedAd {
                _state.update {
                    it.copy(
                        board = List(20) { List(10) { Cell() } },
                        currentPiece = randomPiece(),
                        nextPiece = randomPiece(),
                        appScreen = AppScreen.Game,
                        gameOverReason = "",
                        adRewards = it.adRewards.copy(continueUsesLeft = it.adRewards.continueUsesLeft - 1),
                    )
                }
                startLoop()
            }
        }
    }

    fun doubleScoreByAd() {
        val snapshot = _state.value
        if (!snapshot.adRewards.canDoubleScore) return
        viewModelScope.launch {
            adsManager.showRewardedAd {
                _state.update {
                    val doubled = it.score * 2
                    viewModelScope.launch { preferencesRepository.saveHighScore(doubled) }
                    it.copy(score = doubled, adRewards = it.adRewards.copy(canDoubleScore = false))
                }
            }
        }
    }

    fun updateAudioSettings(enabled: Boolean, volume: Float) {
        viewModelScope.launch { preferencesRepository.saveMusic(enabled, volume) }
    }

    private fun startLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            while (true) {
                delay(dropDelayForLevel(_state.value.level))
                if (_state.value.appScreen == AppScreen.Game) tick()
            }
        }
    }

    private fun stopLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = null
    }

    private fun tick() {
        val state = _state.value
        val moved = state.currentPiece.move(0, 1)
        if (isValidPosition(state.board, moved)) {
            _state.update { it.copy(currentPiece = moved) }
        } else {
            lockPiece()
        }
    }

    private fun lockPiece() {
        val before = _state.value
        val mergedBoard = placePiece(before.board, before.currentPiece)
        val (clearedBoard, linesCleared) = clearLines(mergedBoard)

        var newScore = before.score + scoreByLines(linesCleared, before.level)
        val newLines = before.lines + linesCleared
        val newLevel = (newLines / 30) + 1
        val confetti = newLevel > before.level

        val newPiece = before.nextPiece.copy(x = 3, y = 0)
        val spawnNext = randomPiece()
        val gameOver = !isValidPosition(clearedBoard, newPiece)

        if (linesCleared > 0) feedback.playLineClear() else feedback.playMove()
        if (confetti) feedback.playLevelUp()

        if (gameOver) {
            feedback.playGameOver()
            stopLoop()
            viewModelScope.launch { preferencesRepository.saveHighScore(newScore) }
            _state.update {
                it.copy(
                    board = clearedBoard,
                    score = newScore,
                    lines = newLines,
                    level = newLevel,
                    appScreen = AppScreen.GameOver,
                    gameOverReason = "El tablero se llenó.",
                    showConfetti = false,
                )
            }
        } else {
            _state.update {
                it.copy(
                    board = clearedBoard,
                    currentPiece = newPiece,
                    nextPiece = spawnNext,
                    hasSwappedHoldInTurn = false,
                    score = newScore,
                    lines = newLines,
                    level = newLevel,
                    showConfetti = confetti,
                )
            }
            if (confetti) {
                viewModelScope.launch {
                    delay(1200)
                    _state.update { it.copy(showConfetti = false) }
                }
            }
        }
    }

    private fun movePiece(dx: Int) {
        val game = _state.value
        val moved = game.currentPiece.move(dx, 0)
        if (isValidPosition(game.board, moved)) {
            feedback.playMove()
            _state.update { it.copy(currentPiece = moved) }
        }
    }

    private fun randomPiece(): Piece = Piece(TetrominoType.random(random))

    private fun scoreByLines(lines: Int, level: Int): Int = when (lines) {
        1 -> 100 * level
        2 -> 300 * level
        3 -> 500 * level
        4 -> 800 * level
        else -> 0
    }

    private fun dropDelayForLevel(level: Int): Long = (900L - ((level - 1) * 50L)).coerceAtLeast(120L)

    private fun isValidPosition(board: List<List<Cell>>, piece: Piece): Boolean {
        return piece.blocks().all { (x, y) ->
            x in 0 until 10 && y in 0 until 20 && board[y][x].color == null
        }
    }

    private fun placePiece(board: List<List<Cell>>, piece: Piece): List<List<Cell>> {
        val mutable = board.map { it.toMutableList() }
        piece.blocks().forEach { (x, y) ->
            if (y in 0 until 20 && x in 0 until 10) mutable[y][x] = Cell(piece.type.color)
        }
        return mutable
    }

    private fun clearLines(board: List<List<Cell>>): Pair<List<List<Cell>>, Int> {
        val remaining = board.filter { row -> row.any { it.color == null } }
        val cleared = 20 - remaining.size
        val newRows = List(cleared) { List(10) { Cell() } }
        return (newRows + remaining).takeLast(20) to cleared
    }

    override fun onCleared() {
        stopLoop()
        super.onCleared()
    }

    companion object {
        fun factory(
            preferencesRepository: PreferencesRepository,
            adsManager: SimulatedAdsManager,
            feedback: GameFeedbackManager,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return TetrisViewModel(preferencesRepository, adsManager, feedback) as T
            }
        }
    }
}
