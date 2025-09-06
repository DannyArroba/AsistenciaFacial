package dev.danny.asistencia.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Image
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
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.asImageBitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix

@Composable
fun QRScreen(navController: NavHostController) {
    val auth = FirebaseAuth.getInstance()
    val userId = auth.currentUser?.uid ?: ""
    var cedula by remember { mutableStateOf("Cargando...") }
    val db = FirebaseDatabase.getInstance().getReference("users/$userId")

    // 🔹 Obtener la cédula del usuario
    LaunchedEffect(Unit) {
        db.child("cedula").get().addOnSuccessListener {
            cedula = it.value.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F6F6)) // 🔹 Fondo gris claro
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // 🔹 Título centrado
        Text(
            text = "Código QR",
            fontSize = 28.sp,
            color = Color(0xFF6A1B9A),
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // 🔹 Generar y mostrar el QR
        val qrBitmap = generateQRBitmap(cedula)
        qrBitmap?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = "QR Cedula",
                modifier = Modifier
                    .size(450.dp) // ✅ QR más grande
                    .padding(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 🔹 Botón estilizado para regresar
        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A))
        ) {
            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Regresar")
            Spacer(modifier = Modifier.width(8.dp))
            Text("REGRESAR", color = Color.White, fontSize = 16.sp)
        }
    }
}

// 🔹 Generar el QR en Bitmap
fun generateQRBitmap(content: String): Bitmap? {
    val width = 450
    val height = 450
    val bitMatrix: BitMatrix = MultiFormatWriter().encode(content, BarcodeFormat.QR_CODE, width, height)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
    for (x in 0 until width) {
        for (y in 0 until height) {
            bitmap.setPixel(x, y, if (bitMatrix[x, y]) AndroidColor.BLACK else AndroidColor.WHITE)
        }
    }
    return bitmap
}
