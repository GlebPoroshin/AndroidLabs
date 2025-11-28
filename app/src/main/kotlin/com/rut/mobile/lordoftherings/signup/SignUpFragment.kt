package com.rut.mobile.lordoftherings.signup

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.rut.mobile.lordoftherings.auth.domain.AuthRepository
import com.rut.mobile.lordoftherings.ui.theme.AppTheme
import org.koin.android.ext.android.inject

class SignUpFragment : Fragment() {
    private val authRepository: AuthRepository by inject()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View =
        ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                AppTheme {
                    SignUpScreen(
                        onBackToSignIn = {
                            val action =
                                SignUpFragmentDirections
                                    .actionSignUpToSignIn(null, null)
                            findNavController().navigate(action)
                        },
                        onRegistered = { name, email, password ->
                            authRepository.register(name, email, password)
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
