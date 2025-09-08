package com.rut.mobile.lordoftherings.home

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.rut.mobile.lordoftherings.ui.theme.LordOfTheRingsTheme

class HomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LordOfTheRingsTheme {
                HomeScreen()
            }
        }
    }
}


