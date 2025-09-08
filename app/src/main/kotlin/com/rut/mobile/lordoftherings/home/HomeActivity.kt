package com.rut.mobile.lordoftherings.home

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.rut.mobile.lordoftherings.common.LoggedActivity
import com.rut.mobile.lordoftherings.ui.theme.LordOfTheRingsTheme

class HomeActivity : LoggedActivity() {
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


