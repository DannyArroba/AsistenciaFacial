package dev.danny.asistencia.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.google.firebase.database.*
import dev.danny.asistencia.navigation.Screen

@Composable
fun InscribirEstudiantesScreen(navController: NavHostController, profesorId: String, materia: String) {
    val db = FirebaseDatabase.getInstance()
    val estudiantesRef = db.getReference("users")
    val materiaRef = db.getReference("materias/$materia/$profesorId/estudiantes")

    var estudiantesRegistrados by remember { mutableStateOf(listOf<String>()) }
    var nuevosEstudiantes by remember { mutableStateOf(listOf<String>()) }
    var nuevoEstudianteCedula by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        // Obtener estudiantes ya inscritos en la materia
        materiaRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val estudiantes = snapshot.children.mapNotNull { it.key }
                estudiantesRegistrados = estudiantes
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        // Obtener todos los estudiantes en la base de datos
        estudiantesRef.orderByChild("tipo").equalTo("estudiante").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val estudiantes = snapshot.children.mapNotNull { it.child("cedula").value.toString() }
                nuevosEstudiantes = estudiantes
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F6F6))
            .padding(16.dp)
    ) {
        Text("Inscribir Estudiantes en $materia", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF6200EE))

        Spacer(modifier = Modifier.height(16.dp))

        // Mostrar estudiantes ya inscritos
        Text("Estudiantes Inscritos:", fontSize = MaterialTheme.typography.titleMedium.fontSize)
        estudiantesRegistrados.forEach { estudiante ->
            Text("• $estudiante", fontSize = MaterialTheme.typography.bodyMedium.fontSize)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Campo para ingresar cédula del estudiante nuevo
        TextField(
            value = nuevoEstudianteCedula,
            onValueChange = { nuevoEstudianteCedula = it },
            label = { Text("Cédula del Estudiante") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (errorMessage.isNotEmpty()) {
            Text(errorMessage, color = Color.Red, modifier = Modifier.padding(8.dp))
        }

        Button(
            onClick = {
                if (nuevoEstudianteCedula in nuevosEstudiantes && nuevoEstudianteCedula !in estudiantesRegistrados) {
                    materiaRef.child(nuevoEstudianteCedula).setValue(true)
                    nuevoEstudianteCedula = ""
                    errorMessage = ""
                } else {
                    errorMessage = "Estudiante no encontrado o ya inscrito."
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Agregar")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Agregar Estudiante")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}
