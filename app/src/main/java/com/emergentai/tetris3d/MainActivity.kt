package com.emergentai.tetris3d

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.emergentai.tetris3d.ads.SimulatedAdsManager
import com.emergentai.tetris3d.audio.GameFeedbackManager
import com.emergentai.tetris3d.core.EmergentRuntime
import com.emergentai.tetris3d.core.TetrisViewModel
import com.emergentai.tetris3d.data.PreferencesRepository
import com.emergentai.tetris3d.ui.TetrisApp

class MainActivity : ComponentActivity() {

    private val viewModel: TetrisViewModel by viewModels {
        TetrisViewModel.factory(
            preferencesRepository = PreferencesRepository(this),
            adsManager = SimulatedAdsManager(),
            feedback = GameFeedbackManager(this),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        EmergentRuntime.initialize()
        enableEdgeToEdge()
        setContent {
            TetrisApp(viewModel = viewModel)
        }
    }
}
