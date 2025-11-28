package com.rut.mobile.lordoftherings.onboard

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

class OnboardFragment : Fragment() {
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
                    OnboardScreen(
                        onGetStarted = {
                            val action =
                                OnboardFragmentDirections
                                    .actionOnboardToSignUp()
                            findNavController().navigate(action)
                        },
                        onSignIn = {
                            val action =
                                OnboardFragmentDirections
                                    .actionOnboardToSignIn(null, null)
                            findNavController().navigate(action)
                        },
                    )
                }
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (authRepository.isAuthorized()) {
            val action = OnboardFragmentDirections.actionOnboardToHome()
            findNavController().navigate(action)
        }
    }
}
