package com.rut.mobile.lordoftherings.home.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ElevatedCard
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PlaceholderCard() {
    ElevatedCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(120.dp),
    ) {}
}
