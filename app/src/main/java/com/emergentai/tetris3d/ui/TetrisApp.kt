package com.emergentai.tetris3d.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.emergentai.tetris3d.core.AppScreen
import com.emergentai.tetris3d.core.Cell
import com.emergentai.tetris3d.core.TetrisGameState
import com.emergentai.tetris3d.core.TetrisViewModel
import com.emergentai.tetris3d.core.blocks

@Composable
fun TetrisApp(viewModel: TetrisViewModel) {
    EmergentTheme {
        val state by viewModel.state.collectAsState()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF05050B), Color(0xFF10162A))))
                .padding(12.dp)
        ) {
            when (state.appScreen) {
                AppScreen.Start -> StartScreen(state, viewModel)
                AppScreen.Game -> GameScreen(state, viewModel)
                AppScreen.Pause -> PauseScreen(state, viewModel)
                AppScreen.GameOver -> GameOverScreen(state, viewModel)
                AppScreen.PrivacyPolicy -> PrivacyPolicyScreen(viewModel)
            }
        }
    }
}

@Composable
private fun StartScreen(state: TetrisGameState, viewModel: TetrisViewModel) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Emergent AI • Tetris 3D", fontSize = 32.sp, color = Color.White, fontWeight = FontWeight.Bold)
        Text("Clásico 10x20 con controles táctiles", color = Color(0xFFAEC4FF), modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(24.dp))
        Button(onClick = viewModel::startGame) { Text("Iniciar partida") }
        Spacer(Modifier.height(12.dp))
        Button(onClick = viewModel::showPrivacy) { Text("Política de privacidad") }
        Spacer(Modifier.height(20.dp))
        Text("Mejor puntuación: ${state.highScore}", color = Color.White)
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 12.dp)) {
            Text("Música", color = Color.White)
            Switch(
                checked = state.isMusicEnabled,
                onCheckedChange = { viewModel.updateAudioSettings(it, state.musicVolume) },
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
        Slider(
            value = state.musicVolume,
            onValueChange = { viewModel.updateAudioSettings(state.isMusicEnabled, it) },
            valueRange = 0f..1f,
            modifier = Modifier.fillMaxWidth(0.7f)
        )
    }
}

@Composable
private fun GameScreen(state: TetrisGameState, viewModel: TetrisViewModel) {
    Column(Modifier.fillMaxSize()) {
        Scoreboard(state)
        Row(Modifier.weight(1f)) {
            GameBoard(
                state = state,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFF2C3559), RoundedCornerShape(16.dp))
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = {},
                            onDrag = { change, drag ->
                                change.consume()
                                if (kotlin.math.abs(drag.x) > kotlin.math.abs(drag.y)) {
                                    if (drag.x > 0f) viewModel.moveRight() else viewModel.moveLeft()
                                } else if (drag.y > 0f) {
                                    viewModel.softDrop()
                                }
                            }
                        )
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = { viewModel.rotate() })
                    }
            )
            SidePanel(state, viewModel)
        }
        BannerPlaceholder()
    }
}

@Composable
private fun Scoreboard(state: TetrisGameState) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        StatCard("Score", state.score.toString())
        StatCard("Líneas", state.lines.toString())
        StatCard("Nivel", state.level.toString())
        StatCard("Continue Ads", state.adRewards.continueUsesLeft.toString())
    }
    if (state.showConfetti) {
        Text(
            "🎉 ¡Nivel ${state.level}! +dificultad",
            color = Color(0xFFFFF176),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun StatCard(title: String, value: String) {
    Card {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, fontSize = 11.sp)
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SidePanel(state: TetrisGameState, viewModel: TetrisViewModel) {
    Column(
        modifier = Modifier.padding(start = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Button(onClick = viewModel::pauseGame) { Text("Pausa") }
        Text("Hold", color = Color.White, modifier = Modifier.padding(top = 8.dp))
        HoldPreview(state)
        Button(onClick = viewModel::useHold, enabled = state.adRewards.holdBoosterReady) {
            Text("Usar Hold")
        }
        Button(onClick = viewModel::requestHoldBooster) {
            Text("Ver Ad: Activar Hold")
        }
    }
}

@Composable
private fun HoldPreview(state: TetrisGameState) {
    Box(
        Modifier
            .size(90.dp)
            .background(Color(0x331A1A2D), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFF3A4768), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(state.holdPiece?.name ?: "Vacío", color = Color.White)
    }
}

@Composable
private fun GameBoard(state: TetrisGameState, modifier: Modifier = Modifier) {
    val composed = state.board.map { it.toMutableList() }
    state.currentPiece.blocks().forEach { (x, y) ->
        if (y in 0 until 20 && x in 0 until 10) composed[y][x] = Cell(state.currentPiece.type.color)
    }

    Canvas(modifier = modifier.fillMaxSize().background(Color(0xAA050812))) {
        val cellW = size.width / 10f
        val cellH = size.height / 20f

        for (y in 0 until 20) {
            for (x in 0 until 10) {
                val cell = composed[y][x]
                val left = x * cellW
                val top = y * cellH
                drawRect(
                    color = Color(0x1E6F87C7),
                    topLeft = Offset(left, top),
                    size = Size(cellW - 1f, cellH - 1f)
                )
                cell.color?.let { blockColor ->
                    drawRect(
                        color = blockColor,
                        topLeft = Offset(left + 1f, top + 1f),
                        size = Size(cellW - 3f, cellH - 3f)
                    )
                    val gloss = Path().apply {
                        moveTo(left + 2f, top + 2f)
                        lineTo(left + cellW - 4f, top + 2f)
                        lineTo(left + 2f, top + cellH - 4f)
                        close()
                    }
                    drawPath(gloss, color = Color.White.copy(alpha = 0.14f), style = Fill)
                    drawRect(
                        color = Color.Black.copy(alpha = 0.22f),
                        topLeft = Offset(left + 4f, top + cellH - 8f),
                        size = Size(cellW - 9f, 4f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PauseScreen(state: TetrisGameState, viewModel: TetrisViewModel) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Pausa", color = Color.White, fontSize = 30.sp)
        Button(onClick = viewModel::resumeGame, modifier = Modifier.padding(top = 12.dp)) { Text("Reanudar") }
        Button(onClick = viewModel::goToMenu, modifier = Modifier.padding(top = 8.dp)) { Text("Salir al menú") }
        Text("Score actual: ${state.score}", color = Color.White, modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
private fun GameOverScreen(state: TetrisGameState, viewModel: TetrisViewModel) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Game Over", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Text(state.gameOverReason, color = Color(0xFFFF8A80), modifier = Modifier.padding(8.dp))
        Text("Score: ${state.score}", color = Color.White)
        Text("High Score: ${state.highScore}", color = Color.White)
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = viewModel::continueByAd,
            enabled = state.adRewards.continueUsesLeft > 0,
        ) { Text("Ver ad: limpiar tablero y continuar (${state.adRewards.continueUsesLeft})") }
        Button(
            onClick = viewModel::doubleScoreByAd,
            enabled = state.adRewards.canDoubleScore,
            modifier = Modifier.padding(top = 8.dp),
        ) { Text("Ver ad: duplicar score final") }
        Button(onClick = viewModel::startGame, modifier = Modifier.padding(top = 8.dp)) { Text("Nueva partida") }
        Button(onClick = viewModel::goToMenu, modifier = Modifier.padding(top = 8.dp)) { Text("Menú") }
    }
}

@Composable
private fun PrivacyPolicyScreen(viewModel: TetrisViewModel) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text("Política de Privacidad", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(
                text = """
                Esta aplicación no recopila datos personales.
                Usa anuncios simulados (reward y banner) para recompensas dentro del juego.
                El contenido publicitario real será integrado con SDK compatible con Google Play.
                Diseñada para audiencia general, sin contenido sensible.
                Texto editable para despliegue final en Play Store.
                """.trimIndent(),
                color = Color(0xFFD8E0FF),
                modifier = Modifier.padding(top = 12.dp)
            )
        }
        Button(onClick = viewModel::goToMenu, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Volver")
        }
    }
}

@Composable
private fun BannerPlaceholder() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .height(54.dp)
            .background(Color(0xFF182440), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFF3D5A9B), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text("Banner publicitario simulado (no invasivo)", color = Color(0xFFB7C9FF), fontSize = 13.sp)
    }
}
