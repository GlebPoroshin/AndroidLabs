package com.rut.mobile.lordoftherings.onboard

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.rut.mobile.lordoftherings.common.LoggedActivity
import com.rut.mobile.lordoftherings.signin.SignInActivity
import com.rut.mobile.lordoftherings.signup.SignUpActivity
import com.rut.mobile.lordoftherings.signup.SignUpResultKeys
import com.rut.mobile.lordoftherings.ui.theme.LordOfTheRingsTheme

class OnboardActivity : LoggedActivity() {
    private val signInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            val name = data?.getStringExtra(SignUpResultKeys.KEY_NAME)
            val email = data?.getStringExtra(SignUpResultKeys.KEY_EMAIL)
            val intent = Intent(this, SignInActivity::class.java).apply {
                putExtra(SignUpResultKeys.KEY_NAME, name)
                putExtra(SignUpResultKeys.KEY_EMAIL, email)
            }
            startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LordOfTheRingsTheme {
                OnboardScreen(
                    onGetStarted = {
                        signInLauncher.launch(Intent(this, SignUpActivity::class.java))
                    },
                    onSignIn = {
                        startActivity(Intent(this, SignInActivity::class.java))
                    },
                )
            }
        }
    }
}


