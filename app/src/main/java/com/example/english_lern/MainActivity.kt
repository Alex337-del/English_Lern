package com.example.english_lern

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.english_lern.ui.navigation.EnglishLernApp
import com.example.english_lern.ui.theme.English_LernTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            English_LernTheme {
                EnglishLernApp()
            }
        }
    }
}


