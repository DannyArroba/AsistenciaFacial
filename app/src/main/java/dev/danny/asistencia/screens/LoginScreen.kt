package dev.danny.asistencia.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.*

@Composable
fun LoginScreen(navController: NavController, onLogin: (Boolean) -> Unit, onRegister: () -> Unit) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseDatabase.getInstance().getReference("users")

    val emailPrefix = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val passwordVisible = remember { mutableStateOf(false) }
    val successMessage = remember { mutableStateOf("") }
    val errorMessage = remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 🔹 Nombre de la app
        Text("AsistEdu", fontSize = MaterialTheme.typography.displayLarge.fontSize, color = Color(0xFF6200EE))

        Spacer(modifier = Modifier.height(16.dp))

        Text("Inicio de Sesión", style = MaterialTheme.typography.titleLarge, color = Color(0xFF6200EE))

        Spacer(modifier = Modifier.height(16.dp))

        // 🔹 Campo de correo con @espoch.edu.ec preescrito
        TextField(
            value = emailPrefix.value,
            onValueChange = { emailPrefix.value = it },
            label = { Text("Correo Electrónico") },
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = { Text("@espoch.edu.ec") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFE8F5E9),
                unfocusedContainerColor = Color(0xFFE8F5E9)
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 🔹 Campo de contraseña con botón de mostrar/ocultar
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
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFE8F5E9),
                unfocusedContainerColor = Color(0xFFE8F5E9)
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 🔹 Mensaje de error si los campos están vacíos o hay un error
        if (errorMessage.value.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .background(Color(0xFFFF5252), shape = RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = errorMessage.value,
                    color = Color.White,
                    modifier = Modifier.padding(8.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            // 🔹 Ocultar mensaje de error después de 3 segundos
            coroutineScope.launch {
                delay(3000)
                errorMessage.value = ""
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 🔹 Botón de inicio de sesión
        Button(
            onClick = {
                val email = "${emailPrefix.value}@espoch.edu.ec"

                // 🔹 Validación: No permitir inicio de sesión si los campos están vacíos
                if (emailPrefix.value.isBlank() || password.value.isBlank()) {
                    errorMessage.value = "Debe llenar todos los campos"
                    return@Button
                }

                auth.signInWithEmailAndPassword(email, password.value)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val userId = auth.currentUser?.uid ?: return@addOnCompleteListener

                            // 🔹 Verificar si es profesor o estudiante en Firebase Database
                            db.child(userId).get().addOnSuccessListener { snapshot ->
                                if (snapshot.exists()) {
                                    val userType = snapshot.child("tipo").value.toString()
                                    successMessage.value = "Inicio de sesión exitoso"
                                    errorMessage.value = ""

                                    coroutineScope.launch {
                                        delay(1000)
                                        if (userType == "profesor") {
                                            navController.navigate("professorScreen")
                                        } else {
                                            navController.navigate("studentScreen")
                                        }
                                    }
                                } else {
                                    errorMessage.value = "No se encontraron datos del usuario"
                                    successMessage.value = ""
                                }
                            }.addOnFailureListener {
                                errorMessage.value = "Error al obtener datos"
                                successMessage.value = ""
                            }
                        } else {
                            errorMessage.value = "Error: ${task.exception?.message}"
                            successMessage.value = ""
                        }
                    }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6200EE))
        ) {
            Text("Iniciar Sesión", color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 🔹 Botón para ir a la pantalla de seguridad antes del registro
        Button(
            onClick = { navController.navigate("securityKeyScreen") },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF03DAC5))
        ) {
            Text("Registrarse", color = Color.White)
        }
    }
}
