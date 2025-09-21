package com.rut.mobile.lordoftherings.signin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.rut.mobile.lordoftherings.R
import com.rut.mobile.lordoftherings.ui.theme.LordOfTheRingsTheme

class SignInFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val safeArgs = SignInFragmentArgs.fromBundle(requireArguments())
        val argName = safeArgs.argName
        val argEmail = safeArgs.argEmail

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                LordOfTheRingsTheme {
                    SignInScreen(
                        onBack = { activity?.onBackPressedDispatcher?.onBackPressed() },
                        onSignUp = {
                            findNavController().navigate(
                                R.id.action_signIn_to_signUp
                            )
                        },
                        onSignedIn = {
                            findNavController().navigate(
                                R.id.action_signIn_to_home
                            )
                        },
                        userName = argName,
                        userEmail = argEmail
                    )
                }
            }
        }
    }
}



