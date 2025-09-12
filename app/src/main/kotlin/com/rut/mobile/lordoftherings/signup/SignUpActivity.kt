package com.rut.mobile.lordoftherings.signup

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.rut.mobile.lordoftherings.common.LoggedActivity
import com.rut.mobile.lordoftherings.home.HomeActivity
import com.rut.mobile.lordoftherings.signin.SignInActivity
import com.rut.mobile.lordoftherings.ui.theme.LordOfTheRingsTheme

class SignUpActivity : LoggedActivity() {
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
                    onRegistered = { name, email ->
                        val data = Intent().apply {
                            putExtra(SignUpResultKeys.KEY_NAME, name)
                            putExtra(SignUpResultKeys.KEY_EMAIL, email)
                        }
                        setResult(RESULT_OK, data)
                        finish()

                        // val user = User(name = name, email = email, password = password)
                        // val altData = Intent().apply { putExtra(SignUpResultKeys.KEY_USER, user) }
                        // setResult(RESULT_OK, altData)
                        // finish()
                    },
                    onNavigateBack = { finish() }
                )
            }
        }
    }
}


