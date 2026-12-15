package com.lafzai.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lafzai.app.ui.home.HomeScreen
import com.lafzai.app.ui.home.HomeViewModel
import com.lafzai.app.ui.theme.LafzTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LafzTheme {
                val vm: HomeViewModel = viewModel()
                HomeScreen(viewModel = vm)
            }
        }
    }
}
