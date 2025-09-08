package com.rut.mobile.lordoftherings.onboard

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.rut.mobile.lordoftherings.common.LoggedActivity
import com.rut.mobile.lordoftherings.signin.SignInActivity
import com.rut.mobile.lordoftherings.signup.SignUpActivity
import com.rut.mobile.lordoftherings.ui.theme.LordOfTheRingsTheme

class OnboardActivity : LoggedActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LordOfTheRingsTheme {
                OnboardScreen(
                    onGetStarted = {
                        startActivity(Intent(this, SignUpActivity::class.java))
                    },
                    onSignIn = {
                        startActivity(Intent(this, SignInActivity::class.java))
                    },
                )
            }
        }
    }
}


