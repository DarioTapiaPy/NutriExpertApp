
package com.nutriexpert.app.ui.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutriexpert.app.R

private val AzulNutri = Color(0xFF08546A)
private val VerdeNutri = Color(0xFF63AA43)
private val FondoNutri = Color(0xFFF3F7F7)

@Composable
fun ModuloDetalleScreen(
    titulo: String,
    descripcion: String,
    onVolver: () -> Unit,
    contenido: @Composable () -> Unit
) {
    Scaffold(
        containerColor = FondoNutri,
        topBar = {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Volver al menú",
                            tint = AzulNutri
                        )
                    }

                    Image(
                        painter = painterResource(
                            R.drawable.nutriexpert_logo
                        ),
                        contentDescription = "NutriExpert",
                        modifier = Modifier
                            .width(100.dp)
                            .height(62.dp),
                        contentScale = ContentScale.Fit
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = "MÓDULO NUTRIEXPERT",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = AzulNutri
                    )
                }

                HorizontalDivider()
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = titulo,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AzulNutri
            )

            Text(
                text = descripcion,
                fontSize = 13.sp,
                color = VerdeNutri
            )

            contenido()
        }
    }
}
