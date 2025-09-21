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
import com.rut.mobile.lordoftherings.R

class OnboardFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                LordOfTheRingsTheme {
                    OnboardScreen(
                        onGetStarted = {
                            findNavController().navigate(
                                R.id.action_onboard_to_signUp
                            )
                        },
                        onSignIn = {
                            findNavController().navigate(
                                R.id.action_onboard_to_signIn
                            )
                        }
                    )
                }
            }
        }
    }
}



