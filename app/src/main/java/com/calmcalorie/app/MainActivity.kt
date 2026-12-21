package com.calmcalorie.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.calmcalorie.app.ui.screens.CalmCalorieRoot
import com.calmcalorie.app.ui.state.CalmCalorieUiState
import com.calmcalorie.app.ui.theme.CalmCalorieTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var uiState by remember { mutableStateOf(CalmCalorieUiState()) }
            CalmCalorieTheme {
                CalmCalorieRoot(
                    uiState = uiState,
                    onUpdateState = { transform -> uiState = transform(uiState) }
                )
            }
        }
    }
}