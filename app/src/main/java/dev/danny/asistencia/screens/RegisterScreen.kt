package dev.danny.asistencia.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.*

@Composable
fun RegisterScreen(onBack: () -> Unit, onRegisterSuccess: () -> Unit) {
    val db = FirebaseDatabase.getInstance().getReference("users")
    val auth = FirebaseAuth.getInstance()

    val isProfessor = remember { mutableStateOf(false) }
    val nombre = remember { mutableStateOf("") }
    val apellido = remember { mutableStateOf("") }
    val cedula = remember { mutableStateOf("") }
    val emailPrefix = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val materia = remember { mutableStateOf("") }
    val sexo = remember { mutableStateOf("Masculino") }
    val passwordVisible = remember { mutableStateOf(false) }
    val errorMessage = remember { mutableStateOf("") }
    val successMessage = remember { mutableStateOf("") }

    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Botón de volver en la parte superior izquierda
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(56.dp)
            ) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Regresar", tint = Color.Black)
            }
        }

        Text("Registro de Usuario", style = MaterialTheme.typography.titleLarge, color = Color(0xFF6200EE))

        Spacer(modifier = Modifier.height(16.dp))

        TextField(value = nombre.value, onValueChange = { nombre.value = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))

        TextField(value = apellido.value, onValueChange = { apellido.value = it }, label = { Text("Apellido") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))

        // Campo de cédula (máximo 10 números)
        TextField(
            value = cedula.value,
            onValueChange = { if (it.length <= 10 && it.all { char -> char.isDigit() }) cedula.value = it },
            label = { Text("Cédula (Máximo 10 dígitos)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Campo de correo automático con @espoch.edu.ec
        TextField(
            value = emailPrefix.value,
            onValueChange = { emailPrefix.value = it },
            label = { Text("Correo Electrónico") },
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = { Text("@espoch.edu.ec") }
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Campo de contraseña con botón de mostrar/ocultar
        TextField(
            value = password.value,
            onValueChange = { password.value = it },
            label = { Text("Contraseña") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = if (passwordVisible.value) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible.value = !passwordVisible.value }) {
                    Icon(
                        imageVector = if (passwordVisible.value) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = if (passwordVisible.value) "Ocultar contraseña" else "Mostrar contraseña"
                    )
                }
            }
        )
        Spacer(modifier = Modifier.height(8.dp))

        // 🔹 Diseño Mejorado para "Sexo"
        Text("Sexo:", modifier = Modifier.align(Alignment.Start), style = MaterialTheme.typography.bodyLarge)
        Row(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                RadioButton(selected = sexo.value == "Masculino", onClick = { sexo.value = "Masculino" })
                Text("Masculino", modifier = Modifier.padding(start = 4.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                RadioButton(selected = sexo.value == "Femenino", onClick = { sexo.value = "Femenino" })
                Text("Femenino", modifier = Modifier.padding(start = 4.dp))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 🔹 Diseño Mejorado para "¿Es Profesor?"
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = isProfessor.value, onCheckedChange = { isProfessor.value = it })
            Text("¿Es Profesor?", modifier = Modifier.padding(start = 8.dp))
        }

        // 🔹 Si es profesor, mostrar campo de materia
        if (isProfessor.value) {
            Spacer(modifier = Modifier.height(8.dp))
            TextField(value = materia.value, onValueChange = { materia.value = it }, label = { Text("Materia") }, modifier = Modifier.fillMaxWidth())
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 🔹 Alerta si los campos están vacíos
        if (errorMessage.value.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .background(Color(0xFFFF5252)), // Fondo rojo
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = errorMessage.value,
                    color = Color.White,
                    modifier = Modifier.padding(8.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        // Botón Registrar con validación de campos
        Button(
            onClick = {
                if (nombre.value.isEmpty() || apellido.value.isEmpty() || cedula.value.isEmpty() || emailPrefix.value.isEmpty() || password.value.isEmpty() || (isProfessor.value && materia.value.isEmpty())) {
                    errorMessage.value = "Todos los campos son obligatorios"
                    return@Button
                }

                val email = "${emailPrefix.value}@espoch.edu.ec"

                auth.createUserWithEmailAndPassword(email, password.value)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val userId = auth.currentUser?.uid ?: ""
                            val userData = mapOf(
                                "nombre" to nombre.value,
                                "apellido" to apellido.value,
                                "email" to email,
                                "cedula" to cedula.value,
                                "sexo" to sexo.value,
                                "tipo" to if (isProfessor.value) "profesor" else "estudiante",
                                "materia" to if (isProfessor.value) materia.value else ""
                            )
                            db.child(userId).setValue(userData)
                                .addOnSuccessListener {
                                    errorMessage.value = ""
                                    successMessage.value = "Usuario registrado correctamente"
                                    nombre.value = ""
                                    apellido.value = ""
                                    cedula.value = ""
                                    emailPrefix.value = ""
                                    password.value = ""
                                    materia.value = ""
                                }
                                .addOnFailureListener { error ->
                                    errorMessage.value = "Error al guardar datos: ${error.message}"
                                }
                        } else {
                            errorMessage.value = "Error: ${task.exception?.message}"
                        }
                    }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6200EE))
        ) {
            Text("Registrar", color = Color.White)
        }
    }
}
