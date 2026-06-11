package com.example.preppilot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.preppilot.presentation.PrepPilotApp
import com.example.preppilot.presentation.theme.PrepPilotTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PrepPilotTheme(
                dynamicColor = false
            ){
                PrepPilotApp()
            }
        }
    }
}

