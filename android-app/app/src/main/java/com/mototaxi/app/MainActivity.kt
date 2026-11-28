package com.mototaxi.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.mototaxi.app.ui.MotoTaxiApp
import com.mototaxi.app.ui.theme.MotoTaxiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MotoTaxiTheme {
                MotoTaxiApp()
            }
        }
    }
}
