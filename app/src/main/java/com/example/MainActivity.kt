package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.ReelzyRoot
import com.example.ui.ReelzyViewModel
import com.example.ui.theme.TikTokTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // TikTok theme is dark-only: force light icons over transparent bars edge-to-edge
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        val app = application as ReelzyApp
        val defaultFolder = getString(R.string.reels_all_folder)

        setContent {
            val reelzyViewModel: ReelzyViewModel = viewModel(
                factory = ReelzyViewModel.Factory(
                    repository = app.container.repository,
                    defaultFolderLabel = defaultFolder,
                ),
            )

            TikTokTheme {
                ReelzyRoot(viewModel = reelzyViewModel)
            }
        }
    }
}
