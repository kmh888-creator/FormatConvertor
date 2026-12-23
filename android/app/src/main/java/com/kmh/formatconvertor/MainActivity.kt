package com.kmh.formatconvertor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.kmh.formatconvertor.ui.FormatConvertorApp
import com.kmh.formatconvertor.ui.theme.FormatConvertorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            FormatConvertorTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    FormatConvertorApp()
                }
            }
        }
    }
}
