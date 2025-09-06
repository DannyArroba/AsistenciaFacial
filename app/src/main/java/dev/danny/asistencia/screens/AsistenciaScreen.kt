package dev.danny.asistencia.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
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
import java.time.LocalDate

@Composable
fun AsistenciaScreen(navController: NavHostController) {
    val auth = FirebaseAuth.getInstance()
    val userId = auth.currentUser?.uid ?: ""

    var materia by remember { mutableStateOf("") }
    var estudiantes by remember { mutableStateOf(mapOf<String, Triple<String, String, String>>()) }
    var asistenciaLista by remember { mutableStateOf(mapOf<String, Pair<String, Boolean>>()) }
    val fechaHoy = LocalDate.now().toString()

    val db = FirebaseDatabase.getInstance()
    val userRef = db.getReference("users/$userId")
    val asistenciaRef = db.getReference("asistencias/$fechaHoy")
    val estudiantesRef = db.getReference("users")

    LaunchedEffect(Unit) {
        // Obtener la materia del profesor
        userRef.child("materia").get().addOnSuccessListener {
            materia = it.value.toString()
            if (materia.isNotEmpty()) {
                val materiaRef = db.getReference("materias/$materia/$userId/estudiantes")

                // Obtener estudiantes inscritos en la materia
                materiaRef.addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val listaEstudiantes = snapshot.children.mapNotNull { it.key }

                        // Obtener nombres y cédulas de estudiantes desde Firebase
                        estudiantesRef.addListenerForSingleValueEvent(object : ValueEventListener {
                            override fun onDataChange(dataSnapshot: DataSnapshot) {
                                val mapaEstudiantes = listaEstudiantes.associateWith { id ->
                                    val nombre = dataSnapshot.child(id).child("nombre").value?.toString() ?: "Desconocido"
                                    val apellido = dataSnapshot.child(id).child("apellido").value?.toString() ?: ""
                                    val cedula = dataSnapshot.child(id).child("cedula").value?.toString() ?: "0000000000"
                                    Triple(nombre, apellido, cedula) // Guardamos (nombre, apellido, cedula)
                                }
                                estudiantes = mapaEstudiantes

                                // 🔹 Obtener asistencia con la cédula
                                asistenciaRef.child(materia).addListenerForSingleValueEvent(object : ValueEventListener {
                                    override fun onDataChange(dataSnapshot: DataSnapshot) {
                                        val asistenciaMap = mutableMapOf<String, Pair<String, Boolean>>()
                                        estudiantes.forEach { (_, triple) ->
                                            val cedula = triple.third
                                            val asistenciaSnapshot = dataSnapshot.child(cedula)
                                            if (asistenciaSnapshot.exists()) {
                                                val timestamp = asistenciaSnapshot.child("timestamp").value.toString()
                                                val asistio = asistenciaSnapshot.child("asistencia").value == "puntual"
                                                asistenciaMap[cedula] = Pair(timestamp, asistio)
                                            } else {
                                                asistenciaMap[cedula] = Pair("", false) // No asistió
                                            }
                                        }
                                        asistenciaLista = asistenciaMap
                                    }

                                    override fun onCancelled(error: DatabaseError) {}
                                })
                            }

                            override fun onCancelled(error: DatabaseError) {}
                        })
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
        // 🔹 Encabezado con botón de regreso y título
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
                text = "Registro de Asistencia - $materia",
                fontSize = MaterialTheme.typography.headlineMedium.fontSize,
                fontWeight = MaterialTheme.typography.titleLarge.fontWeight,
                color = Color(0xFF6A1B9A),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 🔹 Botón para inscribir estudiantes en la materia
        Button(
            onClick = { navController.navigate(Screen.AgregarEstudiantes.route) },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF64B5F6))
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Agregar")
            Spacer(modifier = Modifier.width(8.dp))
            Text("INSCRIBIR ESTUDIANTE", color = Color.White, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 🔹 Nombre de la materia
        Text(
            text = materia,
            fontSize = 18.sp,
            fontWeight = MaterialTheme.typography.headlineMedium.fontWeight,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // 🔹 Lista de asistencia con scroll
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()) // Habilitar scroll
        ) {
            estudiantes.forEach { (_, triple) ->
                val (nombre, apellido, cedula) = triple
                val asistencia = asistenciaLista[cedula] ?: Pair("", false)
                AsistenciaItem("$nombre $apellido", asistencia.first, asistencia.second)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 🔹 Botón VOLVER
        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A))
        ) {
            Text(text = "VOLVER", color = Color.White, fontSize = 16.sp)
        }
    }
}
@Composable
fun AsistenciaItem(nombreEstudiante: String, fechaCompleta: String, asistio: Boolean) {
    // 📌 Formatear la fecha correctamente
    val dateTime = try {
        LocalDateTime.parse(fechaCompleta, DateTimeFormatter.ISO_DATE_TIME)
    } catch (e: Exception) {
        null
    }

    val fecha = dateTime?.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) ?: "Fecha desconocida"
    val hora = dateTime?.format(DateTimeFormatter.ofPattern("hh:mm:ss a")) ?: "Hora desconocida"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .background(Color.White, shape = RoundedCornerShape(8.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 📌 Fecha (arriba) y Hora (abajo)
        Column(modifier = Modifier.weight(0.8f)) {
            Text(text = fecha, fontSize = 14.sp, color = Color.Gray)
            Text(text = hora, fontSize = 12.sp, color = Color.Gray)
        }

        // 📌 Nombre del estudiante
        Text(
            text = nombreEstudiante,
            fontSize = 16.sp,
            color = if (asistio) Color.Black else Color.Red,
            modifier = Modifier.weight(1.5f)
        )

        // 📌 Icono de asistencia o inasistencia
        Icon(
            imageVector = if (asistio) Icons.Default.CheckCircle else Icons.Default.Close,
            contentDescription = if (asistio) "Asistió" else "No Asistió",
            tint = if (asistio) Color.Green else Color.Red,
            modifier = Modifier.size(24.dp)
        )
    }
}
