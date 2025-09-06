package dev.danny.asistencia.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HorarioScreen(onBackClick: () -> Unit) {
    var selectedDay by remember { mutableStateOf("") }

    val horario = mapOf(
        "Lunes" to listOf(
            Pair("1:00 PM - 2:00 PM", "INTEROPERABILIDAD PARALELO 1"),
            Pair("2:00 PM - 3:00 PM", "METODOLOGÍA DE LA INVESTIGACIÓN"),
            Pair("3:00 PM - 4:00 PM", "COMPUTACIÓN MÓVIL PARALELO 1")
        ),
        "Martes" to listOf(
            Pair("1:00 PM - 2:00 PM", "INTEROPERABILIDAD PARALELO 1"),
            Pair("2:00 PM - 3:00 PM", "METODOLOGÍA DE LA INVESTIGACIÓN"),
            Pair("3:00 PM - 4:00 PM", "MINERÍA DE DATOS PARALELO 1")
        ),
        "Miércoles" to listOf(
            Pair("1:00 PM - 2:00 PM", "MINERÍA DE DATOS PARALELO 1"),
            Pair("2:00 PM - 3:00 PM", "ESCALABILIDAD DE REDES PARALELO 1"),
            Pair("3:00 PM - 4:00 PM", "ESCALABILIDAD DE REDES PARALELO 1")
        ),
        "Jueves" to listOf(
            Pair("1:00 PM - 2:00 PM", "COMPUTACIÓN MÓVIL PARALELO 1"),
            Pair("2:00 PM - 3:00 PM", "COMPUTACIÓN MÓVIL PARALELO 1"),
            Pair("3:00 PM - 4:00 PM", "INTEROPERABILIDAD PARALELO 1")
        ),
        "Viernes" to listOf(
            Pair("1:00 PM - 2:00 PM", "COMPUTACIÓN MÓVIL PARALELO 1"),
            Pair("2:00 PM - 3:00 PM", "ESCALABILIDAD DE REDES PARALELO 1"),
            Pair("3:00 PM - 4:00 PM", "ESCALABILIDAD DE REDES PARALELO 1")
        )
    )

    val colors = listOf(
        Color(0xFFBBDEFB), // Azul
        Color(0xFFC8E6C9), // Verde claro
        Color(0xFFFFF9C4), // Amarillo
        Color(0xFFFFCCBC), // Naranja
        Color(0xFFD1C4E9)  // Morado claro
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F6F6))
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()) // Habilitar scroll
        ) {
            // Encabezado con botón de regreso y título
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color(0xFFE1BEE7), shape = CircleShape)
                        .clickable { onBackClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Regresar",
                        tint = Color.Black
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "HORARIO DE CLASES",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6A1B9A),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Texto explicativo
            Text(
                text = "Selecciona un día para ver tu horario",
                fontSize = 16.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Botones de días
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes").forEachIndexed { index, day ->
                    DayButton(day, isSelected = selectedDay == day, color = colors[index]) {
                        selectedDay = if (selectedDay == day) "" else day // Alterna expandir/contraer
                    }
                }
            }

            // Línea divisoria después de los botones de los días
            Spacer(modifier = Modifier.height(8.dp))
            Divider(
                color = Color.Gray.copy(alpha = 0.7f), // Más visible
                thickness = 5.dp, // Línea más gruesa
                modifier = Modifier.padding(vertical = 12.dp) // Más separación arriba y abajo
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Horario del día seleccionado
            AnimatedVisibility(
                visible = selectedDay.isNotEmpty(),
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column {
                    horario[selectedDay]?.forEach { (hora, materia) ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .background(colors[listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes").indexOf(selectedDay)], RoundedCornerShape(12.dp))
                                .padding(16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Column {
                                Text(
                                    text = hora,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = materia,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = Color.Black
                                )
                            }
                        }
                    }
                }
            }
        }
// Espaciador para que el botón no se vea cortado
        Spacer(modifier = Modifier.height(8.dp))

        // Botón de regresar siempre visible
        Button(
            onClick = { onBackClick() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A))
        ) {
            Text(text = "REGRESAR", color = Color.White, fontSize = 16.sp)
        }
    }
}

@Composable
fun DayButton(day: String, isSelected: Boolean, color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .background(
                color,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) Color.White else Color.Black
        )
    }
}
