package com.rut.mobile.lordoftherings.signup

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.rut.mobile.lordoftherings.home.HomeActivity
import com.rut.mobile.lordoftherings.signin.SignInActivity
import com.rut.mobile.lordoftherings.ui.theme.LordOfTheRingsTheme

class SignUpActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LordOfTheRingsTheme {
                SignUpScreen(
                    onBackToSignIn = {
                        startActivity(Intent(this, SignInActivity::class.java))
                        finish()
                    },
                    onRegistered = {
                        startActivity(Intent(this, HomeActivity::class.java))
                        finish()
                    },
                    onNavigateBack = { finish() }
                )
            }
        }
    }
}


