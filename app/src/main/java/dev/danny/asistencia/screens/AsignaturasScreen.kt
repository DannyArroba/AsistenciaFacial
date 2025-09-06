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
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import dev.danny.asistencia.navigation.Screen
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun AsignaturasScreen(navController: NavHostController) {
    val auth = FirebaseAuth.getInstance()
    val userId = auth.currentUser?.uid ?: ""
    var materias by remember { mutableStateOf(mapOf<String, List<Pair<String, String>>>()) }
    val db = FirebaseDatabase.getInstance()
    val userRef = db.getReference("users/$userId")
    val asistenciaRef = db.getReference("asistencias")

    LaunchedEffect(Unit) {
        userRef.child("cedula").get().addOnSuccessListener { userSnapshot ->
            val cedula = userSnapshot.value.toString()
            userRef.child("materias").get().addOnSuccessListener { materiasSnapshot ->
                val materiasMap = mutableMapOf<String, MutableList<Pair<String, String>>>()
                val materiasUsuario = materiasSnapshot.children.mapNotNull { it.key } // 🔹 Materias en las que está el usuario

                asistenciaRef.addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        snapshot.children.forEach { fechaSnapshot -> // 🔹 Recorrer cada fecha
                            val fecha = fechaSnapshot.key.toString()

                            fechaSnapshot.children.forEach { materiaSnapshot -> // 🔹 Recorrer cada materia
                                val materia = materiaSnapshot.key.toString()

                                // 🔹 Verificar si el usuario está en la materia
                                if (materiasUsuario.contains(materia)) {
                                    val asistenciaData = materiaSnapshot.child(cedula)
                                    if (asistenciaData.exists()) {
                                        val timestamp = asistenciaData.child("timestamp").value?.toString()
                                        val asistencia = asistenciaData.child("asistencia").value?.toString()

                                        if (timestamp != null && asistencia != null) {
                                            val dateTime = LocalDateTime.parse(timestamp, DateTimeFormatter.ISO_DATE_TIME)
                                            val formattedDate = dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                                            val formattedTime = dateTime.format(DateTimeFormatter.ofPattern("hh:mm a"))

                                            val registro = "$formattedDate $formattedTime" to "Asistencia registrada ✅"

                                            if (!materiasMap.containsKey(materia)) {
                                                materiasMap[materia] = mutableListOf()
                                            }
                                            materiasMap[materia]?.add(registro)
                                        }
                                    }
                                }
                            }
                        }

                        // 🔹 Tomar las 3 últimas asistencias por materia
                        materiasMap.forEach { (materia, asistencias) ->
                            materiasMap[materia] = asistencias.sortedByDescending { it.first }.take(3).toMutableList()
                        }

                        // 🔹 Si la materia del usuario no tiene asistencias, indicar que no ha registrado
                        materiasUsuario.forEach { materia ->
                            if (!materiasMap.containsKey(materia)) {
                                materiasMap[materia] = mutableListOf("No tiene asistencias registradas" to "")
                            }
                        }

                        materias = materiasMap
                    }

                    override fun onCancelled(error: DatabaseError) {}
                })
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F6F6))
            .padding(16.dp)
    ) {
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
                    .clickable { navController.popBackStack() },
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
                text = "ASIGNATURAS",
                fontSize = MaterialTheme.typography.headlineMedium.fontSize,
                color = Color(0xFF6A1B9A),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Button(
            onClick = { navController.navigate(Screen.QRScreen.route) },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF009688))
        ) {
            Icon(imageVector = Icons.Default.QrCode, contentDescription = "QR")
            Spacer(modifier = Modifier.width(8.dp))
            Text("ABRIR QR", color = Color.White, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            listOf(
                "Computación Móvil" to Color(0xFF5C6BC0),
                "Interoperabilidad" to Color(0xFF009688),
                "Escalabilidad de Redes" to Color(0xFFE57373),
                "Minería de Datos" to Color(0xFF66BB6A),
                "Metodología de la Investigación" to Color(0xFFFFA726)
            ).forEach { (materia, color) ->
                MateriaConAsistencias(
                    nombreMateria = materia,
                    asistencias = materias[materia] ?: listOf("No está en esta materia" to ""),
                    color = color
                )
            }
        }
    }
}

@Composable
fun MateriaConAsistencias(nombreMateria: String, asistencias: List<Pair<String, String>>, color: Color) {
    var expandido by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .background(color, shape = RoundedCornerShape(16.dp))
                .clickable { expandido = !expandido },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = nombreMateria,
                fontSize = 15.sp,
                color = Color.White,
                modifier = Modifier.padding(8.dp)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        AnimatedVisibility(
            visible = expandido,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                asistencias.forEach { (fecha, estado) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = fecha,
                            fontSize = 14.sp,
                            color = Color.Black,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = estado,
                            fontSize = 14.sp,
                            color = if (estado.contains("✅")) Color.Green else Color.Red
                        )
                    }
                }
            }
        }
    }
}
