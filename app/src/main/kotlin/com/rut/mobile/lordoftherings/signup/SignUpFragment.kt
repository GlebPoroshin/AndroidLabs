package com.rut.mobile.lordoftherings.signup

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.rut.mobile.lordoftherings.ui.theme.LordOfTheRingsTheme

class SignUpFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View =
        ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                LordOfTheRingsTheme {
                    SignUpScreen(
                        onBackToSignIn = {
                            val action =
                                SignUpFragmentDirections
                                    .actionSignUpToSignIn(null, null)
                            findNavController().navigate(action)
                        },
                        onRegistered = { name, email ->
                            val action =
                                SignUpFragmentDirections
                                    .actionSignUpToSignIn(name, email)
                            findNavController().navigate(action)
                        },
                        onNavigateBack = { activity?.onBackPressedDispatcher?.onBackPressed() },
                    )
                }
            }
        }
}
