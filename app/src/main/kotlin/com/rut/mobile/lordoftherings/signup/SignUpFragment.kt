package com.rut.mobile.lordoftherings.signup

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import com.rut.mobile.lordoftherings.MainActivity
import com.rut.mobile.lordoftherings.ui.theme.LordOfTheRingsTheme

class SignUpFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                LordOfTheRingsTheme {
                    SignUpScreen(
                        onBackToSignIn = { (activity as? MainActivity)?.navigateToSignIn() },
                        onRegistered = { name, email ->
                            (activity as? MainActivity)?.navigateToSignIn(name, email)
                        },
                        onNavigateBack = { activity?.onBackPressedDispatcher?.onBackPressed() }
                    )
                }
            }
        }
    }
}


