package dev.danny.asistencia.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.unit.sp

@Composable
fun SecurityKeyScreen(onAccessGranted: () -> Unit, onBack: () -> Unit) {
    val adminKey = "1234"  // 🔹 Clave de seguridad
    val enteredKey = remember { mutableStateOf("") }
    val errorMessage = remember { mutableStateOf("") }
    val keyVisible = remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 🔹 Botón para volver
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

        // 🔹 Título
        Text("Clave de Seguridad", fontSize = 24.sp, color = Color(0xFF6200EE))

        Spacer(modifier = Modifier.height(16.dp))

        // 🔹 Campo de clave con botón para mostrar/ocultar
        TextField(
            value = enteredKey.value,
            onValueChange = { enteredKey.value = it },
            label = { Text("Ingrese la Clave") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            visualTransformation = if (keyVisible.value) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { keyVisible.value = !keyVisible.value }) {
                    Icon(
                        imageVector = if (keyVisible.value) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = if (keyVisible.value) "Ocultar clave" else "Mostrar clave"
                    )
                }
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFE8F5E9),
                unfocusedContainerColor = Color(0xFFE8F5E9)
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 🔹 Mensaje de error si la clave es incorrecta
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
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 🔹 Botón para validar la clave
        Button(
            onClick = {
                if (enteredKey.value == adminKey) {
                    onAccessGranted()  // 🔹 Si la clave es correcta, se redirige a `RegisterScreen`
                } else {
                    errorMessage.value = "Clave incorrecta"
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6200EE))
        ) {
            Text("Acceder", color = Color.White)
        }
    }
}
