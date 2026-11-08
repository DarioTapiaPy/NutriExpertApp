
package com.nutriexpert.app.ui.views

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nutriexpert.app.R
import kotlinx.coroutines.delay

@Composable
fun SplashAnimadaScreen(onTerminar: () -> Unit) {

    var visible by remember { mutableStateOf(false) }

    val escala by animateFloatAsState(
        targetValue = if (visible) 1f else 0.65f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "ZoomLogo"
    )

    val opacidad by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (visible) 650 else 300
        ),
        label = "AparicionLogo"
    )

    LaunchedEffect(Unit) {
        visible = true
        delay(1700)
        visible = false
        delay(300)
        onTerminar()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF5F9E1),
                        Color.White
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.alpha(opacidad)
        ) {

            Image(
                painter = painterResource(
                    id = R.drawable.nutriexpert_logo
                ),
                contentDescription = "Logo NutriExpert",
                modifier = Modifier
                    .width(265.dp)
                    .height(135.dp)
                    .scale(escala),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF236A48)
            )

            Spacer(modifier = Modifier.height(35.dp))

            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = Color(0xFF236A48),
                strokeWidth = 2.dp
            )
        }
    }
}
