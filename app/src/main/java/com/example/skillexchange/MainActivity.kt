package com.example.skillexchange

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.skillexchange.ui.SkillExchangeApp
import com.example.skillexchange.ui.theme.SkillexchangeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SkillexchangeTheme {
                SkillExchangeApp()
            }
        }
    }
}
