package com.example.coloria.Screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.coloria.Components.Button
import com.example.coloria.R
import com.example.coloria.ui.theme.ColoriaSpacing
import com.example.coloria.ui.theme.ColoriaTheme
import com.example.coloria.ui.theme.proportionalScreenWidth

@Composable
fun WelcomeScreen(onAcceptClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.app_icon),
            contentDescription = null,
            modifier = Modifier.size(160.dp),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = ColoriaSpacing.xl),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(ColoriaSpacing.sm),
        ) {
            Text(
                text = "Мир ярче,\nчем кажется.",
                style = ColoriaTheme.typography.headlineLarge,
                color = ColoriaTheme.colors.textPrimary,
                textAlign = TextAlign.Start,
            )
            Text(
                text = "Замечай тонкие оттенки, запоминай\nцвета и открывай новое в привычном.",
                style = ColoriaTheme.typography.bodyLarge,
                color = ColoriaTheme.colors.textSecondary,
                textAlign = TextAlign.Start,
            )
        }

        Button(
            text = "Принять",
            onClick = onAcceptClick,
            modifier = Modifier
                .width(proportionalScreenWidth())
                .padding(top = ColoriaSpacing.xxl),
        )
    }
}

@Preview(showBackground = true)
@Composable
fun WelcomeScreenPreview(){
    WelcomeScreen(onAcceptClick = {})
}
