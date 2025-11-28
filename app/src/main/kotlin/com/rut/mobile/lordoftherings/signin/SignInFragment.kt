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
import com.rut.mobile.lordoftherings.auth.domain.AuthRepository
import com.rut.mobile.lordoftherings.ui.theme.AppTheme
import org.koin.android.ext.android.inject

class SignInFragment : Fragment() {
    private val authRepository: AuthRepository by inject()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val safeArgs = SignInFragmentArgs.fromBundle(requireArguments())
        val argName = safeArgs.argName
        val argEmail = safeArgs.argEmail

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                AppTheme {
                    SignInScreen(
                        onBack = { activity?.onBackPressedDispatcher?.onBackPressed() },
                        onSignUp = {
                            findNavController().navigate(
                                R.id.action_signIn_to_signUp,
                            )
                        },
                        onSignedIn = {
                            findNavController().navigate(
                                R.id.action_signIn_to_home,
                            )
                        },
                        onValidateCredentials = { email, password ->
                            authRepository.authenticate(email, password)
                        },
                        userName = argName,
                        userEmail = argEmail,
                    )
                }
            }
        }
    }
}
