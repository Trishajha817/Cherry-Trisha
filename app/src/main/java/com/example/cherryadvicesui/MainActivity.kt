package com.example.cherryadvicesui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.cherryadvicesui.ui.theme.CherryAdvicesUITheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Applying the theme with darkTheme forced to true
            CherryAdvicesUITheme(darkTheme = true, dynamicColor = false) {
                AdviceScreen()
            }
        }
    }
}
