package com.rut.mobile.lordoftherings.signin

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.rut.mobile.lordoftherings.common.LoggedActivity
import com.rut.mobile.lordoftherings.home.HomeActivity
import com.rut.mobile.lordoftherings.signup.SignUpActivity
import com.rut.mobile.lordoftherings.signup.SignUpResultKeys
import com.rut.mobile.lordoftherings.ui.theme.LordOfTheRingsTheme

class SignInActivity : LoggedActivity() {
    private var returnedName: String? = null
    private var returnedEmail: String? = null

    private val signUpLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            returnedName = data?.getStringExtra(SignUpResultKeys.KEY_NAME)
            returnedEmail = data?.getStringExtra(SignUpResultKeys.KEY_EMAIL)
            // val user = data?.getSerializableExtra(SignUpResultKeys.KEY_USER) as? User
            // returnedName = user?.name
            // returnedEmail = user?.email
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val intentName = intent?.getStringExtra(SignUpResultKeys.KEY_NAME)
        val intentEmail = intent?.getStringExtra(SignUpResultKeys.KEY_EMAIL)

        if (intentName != null || intentEmail != null) {
            returnedName = intentName
            returnedEmail = intentEmail
        }

        // val user = intent?.getSerializableExtra(SignUpResultKeys.KEY_USER) as? User
        // if (user != null) {
        //     returnedName = user.name
        //     returnedEmail = user.email
        // }
        
        setContent {
            LordOfTheRingsTheme {
                SignInScreen(
                    onBack = { finish() },
                    onSignUp = {
                        signUpLauncher.launch(Intent(this, SignUpActivity::class.java))
                    },
                    onSignedIn = {
                        startActivity(Intent(this, HomeActivity::class.java))
                        finish()
                    },
                    userName = returnedName,
                    userEmail = returnedEmail
                )
            }
        }
    }
}


