package dev.danny.asistencia.screens



//package dev.fernando.assitentregisterchi.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.google.firebase.auth.FirebaseAuth
import dev.danny.asistencia.R
import dev.danny.asistencia.navigation.Screen

@Composable
fun StudentScreen(navController: NavHostController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F6F6)) // Fondo gris claro
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Título principal
        Text(
            text = "BIENVENIDO!",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF6A1B9A),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Subtítulo
        Text(
            text = "Explora tus materias y asistencia desde aquí.",
            fontSize = 16.sp,
            color = Color.Black,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Calendario con Imagen (Botón)
        SectionCardWithImage(
            title = "HORARIO DE CLASES",
            backgroundColor = Color(0xFFA8E6A3), // Verde claro
            imageRes = R.drawable.calendar, // Imagen o ícono de calendario
            onClick = { navController.navigate(Screen.Horario.route) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Asignaturas con Imagen (Botón)
        SectionCardWithImage(
            title = "ASIGNATURAS",
            backgroundColor = Color(0xFF64B5F6),
            imageRes = R.drawable.subjects,
            onClick = { navController.navigate(Screen.Asignaturas.route) }
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Botón de cerrar sesión
        Button(
            onClick = {
                FirebaseAuth.getInstance().signOut() // Cerrar sesión
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Login.route) { inclusive = true } // Elimina las pantallas anteriores de la pila
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A))
        ) {
            Text(text = "CERRAR SESIÓN", color = Color.White, fontSize = 16.sp)
        }
    }
}

@Composable
fun SectionCardWithImage(title: String, backgroundColor: Color, imageRes: Int, onClick: () -> Unit) {
    var pressed by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .graphicsLayer {
                shadowElevation = if (pressed) 2.dp.toPx() else 12.dp.toPx()
                scaleX = if (pressed) 0.97f else 1f
                scaleY = if (pressed) 0.97f else 1f
            }
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(backgroundColor, backgroundColor.copy(alpha = 0.8f))
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(
                onClick = {
                    pressed = true
                    onClick()
                },
                onClickLabel = title
            ),
        contentAlignment = Alignment.TopStart
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Texto en la parte superior izquierda
            Text(
                text = title,
                color = Color.Black,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Start,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Imagen con efecto de brillo y mayor tamaño
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                modifier = Modifier
                    .fillMaxWidth(0.92f) // Imagen más grande
                    .height(125.dp) // Más altura
                    .graphicsLayer {
                        scaleX = if (pressed) 1.08f else 1f
                        scaleY = if (pressed) 1.08f else 1f
                    }
                    .drawWithContent {
                        drawContent()
                        drawCircle(
                            color = Color.White.copy(alpha = 0.5f),
                            radius = if (pressed) 25f else 18f,
                            center = center
                        )
                    }
            )
        }
    }
}

