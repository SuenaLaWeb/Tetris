package com.emergentai.tetris3d.core

import androidx.compose.ui.graphics.Color
import kotlin.random.Random

enum class TetrominoType(val color: Color) {
    I(Color(0xFF26C6DA)),
    O(Color(0xFFFFEE58)),
    T(Color(0xFFAB47BC)),
    S(Color(0xFF66BB6A)),
    Z(Color(0xFFEF5350)),
    J(Color(0xFF42A5F5)),
    L(Color(0xFFFFA726));

    companion object {
        fun random(random: Random): TetrominoType = entries[random.nextInt(entries.size)]
    }
}

data class Piece(val type: TetrominoType, val rotation: Int = 0, val x: Int = 3, val y: Int = 0) {
    fun rotate() = copy(rotation = (rotation + 1) % 4)
    fun move(dx: Int, dy: Int) = copy(x = x + dx, y = y + dy)
}

val tetrominoShapes: Map<TetrominoType, List<List<Pair<Int, Int>>>> = mapOf(
    TetrominoType.I to listOf(
        listOf(0 to 1, 1 to 1, 2 to 1, 3 to 1),
        listOf(2 to 0, 2 to 1, 2 to 2, 2 to 3),
        listOf(0 to 2, 1 to 2, 2 to 2, 3 to 2),
        listOf(1 to 0, 1 to 1, 1 to 2, 1 to 3),
    ),
    TetrominoType.O to List(4) { listOf(1 to 0, 2 to 0, 1 to 1, 2 to 1) },
    TetrominoType.T to listOf(
        listOf(1 to 0, 0 to 1, 1 to 1, 2 to 1),
        listOf(1 to 0, 1 to 1, 2 to 1, 1 to 2),
        listOf(0 to 1, 1 to 1, 2 to 1, 1 to 2),
        listOf(1 to 0, 0 to 1, 1 to 1, 1 to 2),
    ),
    TetrominoType.S to listOf(
        listOf(1 to 0, 2 to 0, 0 to 1, 1 to 1),
        listOf(1 to 0, 1 to 1, 2 to 1, 2 to 2),
        listOf(1 to 1, 2 to 1, 0 to 2, 1 to 2),
        listOf(0 to 0, 0 to 1, 1 to 1, 1 to 2),
    ),
    TetrominoType.Z to listOf(
        listOf(0 to 0, 1 to 0, 1 to 1, 2 to 1),
        listOf(2 to 0, 1 to 1, 2 to 1, 1 to 2),
        listOf(0 to 1, 1 to 1, 1 to 2, 2 to 2),
        listOf(1 to 0, 0 to 1, 1 to 1, 0 to 2),
    ),
    TetrominoType.J to listOf(
        listOf(0 to 0, 0 to 1, 1 to 1, 2 to 1),
        listOf(1 to 0, 2 to 0, 1 to 1, 1 to 2),
        listOf(0 to 1, 1 to 1, 2 to 1, 2 to 2),
        listOf(1 to 0, 1 to 1, 0 to 2, 1 to 2),
    ),
    TetrominoType.L to listOf(
        listOf(2 to 0, 0 to 1, 1 to 1, 2 to 1),
        listOf(1 to 0, 1 to 1, 1 to 2, 2 to 2),
        listOf(0 to 1, 1 to 1, 2 to 1, 0 to 2),
        listOf(0 to 0, 1 to 0, 1 to 1, 1 to 2),
    ),
)

fun Piece.blocks(): List<Pair<Int, Int>> {
    return tetrominoShapes.getValue(type)[rotation].map { (dx, dy) -> (x + dx) to (y + dy) }
}
