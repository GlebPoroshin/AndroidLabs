package com.rut.mobile.lordoftherings.onboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun OnboardScreen(
    modifier: Modifier = Modifier,
    onGetStarted: () -> Unit = {},
    onSignIn: () -> Unit = {},
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        HeaderCard()
        IntroText()
        BulletsSection()
        Spacer(Modifier.weight(1f))
        CtaButtons(onGetStarted = onGetStarted, onSignIn = onSignIn)
    }
}
