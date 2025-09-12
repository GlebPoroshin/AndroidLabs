package com.rut.mobile.lordoftherings

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import com.rut.mobile.lordoftherings.onboard.OnboardFragment
import com.rut.mobile.lordoftherings.signin.SignInFragment
import com.rut.mobile.lordoftherings.signup.SignUpFragment
import com.rut.mobile.lordoftherings.home.HomeFragment

class MainActivity : FragmentActivity(R.layout.activity_main) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (savedInstanceState == null) {
            navigateToOnboard()
        }
    }

    private fun replaceFragment(fragment: Fragment, addToBackStack: Boolean = true) {
        val tx = supportFragmentManager
            .beginTransaction()
            .replace(R.id.fragment_container, fragment)
        if (addToBackStack) tx.addToBackStack(fragment::class.java.simpleName)
        tx.commit()
    }

    fun navigateToOnboard() {
        replaceFragment(OnboardFragment(), addToBackStack = false)
    }

    fun navigateToSignIn(name: String? = null, email: String? = null) {
        replaceFragment(SignInFragment.newInstance(name, email))
    }

    fun navigateToSignUp() {
        replaceFragment(SignUpFragment())
    }

    fun navigateToHome() {
        replaceFragment(HomeFragment(), addToBackStack = false)
    }
}
