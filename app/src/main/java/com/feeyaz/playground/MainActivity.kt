package com.feeyaz.playground

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.feeyaz.playground.ui.PlaygroundApp
import com.feeyaz.playground.ui.theme.FeeyazPlaygroundTheme
import com.feeyaz.playground.util.rememberSystemReducedMotion

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            FeeyazPlaygroundTheme(reducedMotion = rememberSystemReducedMotion()) {
                PlaygroundApp()
            }
        }
    }
}
