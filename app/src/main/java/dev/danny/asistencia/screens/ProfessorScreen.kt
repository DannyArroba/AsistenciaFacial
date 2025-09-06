package dev.danny.asistencia.screens



import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.google.firebase.auth.FirebaseAuth
import dev.danny.asistencia.R
import dev.danny.asistencia.navigation.Screen

@Composable
fun ProfessorScreen(navController: NavHostController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F6F6)) // Fondo gris claro
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween, // Distribuye el contenido
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.weight(1f), // ✅ Hace que los botones estén centrados verticalmente
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Título principal
            Text(
                text = "BIENVENIDO DOCENTE!",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6A1B9A),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtítulo
            Text(
                text = "Consulta el registro de asistencia de tus estudiantes.",
                fontSize = 16.sp,
                color = Color.Black,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // ✅ Botón REGISTRO DE ASISTENCIA (mismo tamaño que el de "HORARIO")
            SectionCardWithImage1(
                title = "REGISTRO DE ASISTENCIA",
                backgroundColor = Color(0xFF64B5F6), // Azul
                imageRes = R.drawable.attendance, // Ícono o imagen de asistencia
                onClick = { navController.navigate(Screen.Asistencia.route) },
                height = 180.dp // ✅ Tamaño aumentado para que coincidan ambos botones
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ✅ Botón HORARIO (mismo tamaño que el de "REGISTRO DE ASISTENCIA")
            SectionCardWithImage1(
                title = "HORARIO",
                backgroundColor = Color(0xFFA8E6A3), // Verde
                imageRes = R.drawable.calendar, // Ícono o imagen de calendario
                onClick = { navController.navigate(Screen.Horario.route) },
                height = 180.dp // ✅ Tamaño igual al otro botón
            )
        }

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
fun SectionCardWithImage1(
    title: String,
    backgroundColor: Color,
    imageRes: Int,
    onClick: () -> Unit,
    height: Dp // ✅ Asegura que sea de tipo Dp
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height) // ✅ Tamaño ajustado para que ambos botones sean iguales
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(backgroundColor, backgroundColor.copy(alpha = 0.8f))
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick),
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

            // ✅ Imagen más grande
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                modifier = Modifier
                    .fillMaxWidth(0.95f) // ✅ Imagen más grande dentro del botón
                    .height(150.dp) // ✅ Mayor altura
            )
        }
    }
}
