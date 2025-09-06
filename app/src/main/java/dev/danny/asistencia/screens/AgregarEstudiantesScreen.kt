package dev.danny.asistencia.screens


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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

@Composable
fun AgregarEstudiantesScreen(navController: NavHostController) {
    val auth = FirebaseAuth.getInstance()
    val userId = auth.currentUser?.uid ?: ""

    var materia by remember { mutableStateOf("") }
    var estudiantes by remember { mutableStateOf(mapOf<String, String>()) } // Cedula -> Nombre
    var estudianteSeleccionado by remember { mutableStateOf("") }
    var estudiantesEnMateria by remember { mutableStateOf(listOf<String>()) }
    var mensaje by remember { mutableStateOf("") }

    val db = FirebaseDatabase.getInstance()
    val userRef = db.getReference("users/$userId")
    val estudiantesRef = db.getReference("users")
    val materiaRef = remember { mutableStateOf<DatabaseReference?>(null) }

    LaunchedEffect(Unit) {
        // Obtener la materia del profesor
        userRef.child("materia").get().addOnSuccessListener {
            materia = it.value.toString()
            if (materia.isNotEmpty()) {
                materiaRef.value = db.getReference("materias/$materia/$userId/estudiantes")

                // Obtener estudiantes de Firebase con tipo "estudiante"
                estudiantesRef.orderByChild("tipo").equalTo("estudiante").addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val mapaEstudiantes = snapshot.children.associate {
                            it.key.toString() to "${it.child("nombre").value} ${it.child("apellido").value}"
                        }
                        estudiantes = mapaEstudiantes
                    }

                    override fun onCancelled(error: DatabaseError) {}
                })

                // Obtener estudiantes ya inscritos en la materia
                materiaRef.value?.addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        estudiantesEnMateria = snapshot.children.mapNotNull { it.key }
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
        // 🔹 Encabezado con botón de regreso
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
                text = "Inscribir Estudiante en $materia",
                fontSize = MaterialTheme.typography.headlineMedium.fontSize,
                color = Color(0xFF6A1B9A),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 🔹 Selección de estudiante con ComboBox
        Text("Seleccionar Estudiante:", fontSize = MaterialTheme.typography.titleMedium.fontSize)
        Spacer(modifier = Modifier.height(8.dp))

        var expanded by remember { mutableStateOf(false) }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, shape = RoundedCornerShape(8.dp))
                .clickable { expanded = !expanded }
                .padding(16.dp)
        ) {
            Text(estudiantes[estudianteSeleccionado] ?: "Selecciona un estudiante")
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                estudiantes.forEach { (cedula, nombre) ->
                    DropdownMenuItem(
                        text = { Text(nombre) },
                        onClick = {
                            estudianteSeleccionado = cedula
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 🔹 Botón para añadir estudiante a la materia
        Button(
            onClick = {
                if (estudianteSeleccionado.isNotEmpty() && estudianteSeleccionado !in estudiantesEnMateria) {
                    materiaRef.value?.child(estudianteSeleccionado)?.setValue(true)
                    estudiantesRef.child(estudianteSeleccionado).child("materias").child(materia).setValue(true)
                    mensaje = "Estudiante agregado correctamente"
                } else {
                    mensaje = "El estudiante ya está inscrito en esta materia"
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF64B5F6))
        ) {
            Text("Añadir a la Materia", color = Color.White, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 🔹 Lista de estudiantes ya inscritos
        Text("Estudiantes Inscritos:", fontSize = MaterialTheme.typography.titleMedium.fontSize)
        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            estudiantesEnMateria.forEach { cedula ->
                val nombre = estudiantes[cedula] ?: "Desconocido"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(nombre, fontSize = 16.sp)
                    Button(
                        onClick = {
                            materiaRef.value?.child(cedula)?.removeValue()
                            estudiantesRef.child(cedula).child("materias").child(materia).removeValue()
                            mensaje = "Estudiante eliminado de la materia"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Text("Eliminar", color = Color.White)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 🔹 Mensaje de confirmación o error
        if (mensaje.isNotEmpty()) {
            Text(mensaje, color = if (mensaje.contains("Eliminado")) Color.Red else Color.Green)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 🔹 Botón VOLVER
        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A))
        ) {
            Text("Volver", color = Color.White, fontSize = 16.sp)
        }
    }
}
