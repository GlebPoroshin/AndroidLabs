package com.rut.mobile.lordoftherings.onboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.rut.mobile.lordoftherings.ui.theme.LordOfTheRingsTheme

class OnboardFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View =
        ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                LordOfTheRingsTheme {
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
}
