package com.rut.mobile.lordoftherings.signin

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.rut.mobile.lordoftherings.home.HomeActivity
import com.rut.mobile.lordoftherings.signup.SignUpActivity
import com.rut.mobile.lordoftherings.ui.theme.LordOfTheRingsTheme

class SignInActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LordOfTheRingsTheme {
                SignInScreen(
                    onBack = { finish() },
                    onSignUp = { startActivity(Intent(this, SignUpActivity::class.java)) },
                    onSignedIn = {
                        startActivity(Intent(this, HomeActivity::class.java))
                        finish()
                    }
                )
            }
        }
    }
}


