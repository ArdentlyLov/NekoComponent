package com.neko.nekocomponent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.neko.nekocomponent.screens.App
import com.neko.nekocomponent.ui.theme.NekoComponentTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NekoComponentTheme {
                App()
            }
        }
    }
}
