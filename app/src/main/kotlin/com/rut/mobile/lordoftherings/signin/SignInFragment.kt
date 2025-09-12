package com.rut.mobile.lordoftherings.signin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import com.rut.mobile.lordoftherings.MainActivity
import com.rut.mobile.lordoftherings.ui.theme.LordOfTheRingsTheme

class SignInFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val args = requireArguments()
        val argName = args.getString(ARG_NAME)
        val argEmail = args.getString(ARG_EMAIL)

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                LordOfTheRingsTheme {
                    SignInScreen(
                        onBack = { activity?.onBackPressedDispatcher?.onBackPressed() },
                        onSignUp = { (activity as? MainActivity)?.navigateToSignUp() },
                        onSignedIn = { (activity as? MainActivity)?.navigateToHome() },
                        userName = argName,
                        userEmail = argEmail
                    )
                }
            }
        }
    }

    companion object {
        private const val ARG_NAME = "arg_name"
        private const val ARG_EMAIL = "arg_email"

        fun newInstance(name: String? = null, email: String? = null): SignInFragment {
            return SignInFragment().apply {
                arguments = Bundle().apply {
                    if (name != null) putString(ARG_NAME, name)
                    if (email != null) putString(ARG_EMAIL, email)
                }
            }
        }
    }
}


