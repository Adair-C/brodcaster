package com.example.broadcast

import android.Manifest
import android.content.Context
import android.os.Bundle
import android.widget.Toast // Importación necesaria para el aviso
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions // Para el teclado
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext // Para obtener el contexto en Compose
import androidx.compose.ui.text.input.KeyboardType // Para especificar tipo de teclado
import androidx.compose.ui.unit.dp
import com.example.broadcast.ui.theme.BroadcastTheme

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (!allGranted) {
            // Opcional: Avisar al usuario que la app no funcionará bien sin permisos
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.READ_PHONE_STATE,
                Manifest.permission.READ_CALL_LOG,
                Manifest.permission.SEND_SMS
            )
        )

        setContent {
            BroadcastTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SmsConfigScreen()
                }
            }
        }
    }
}

@Composable
fun SmsConfigScreen() {
    val context = LocalContext.current // Manera correcta de obtener contexto en Compose
    val prefs = remember { context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE) }

    // Usamos remember para que los valores persistan durante recomposiciones
    var phoneNumber by remember { mutableStateOf(prefs.getString("target_number", "") ?: "") }
    var smsMessage by remember { mutableStateOf(prefs.getString("sms_message", "") ?: "") }

    Column(
        modifier = Modifier
            .padding(24.dp)
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Configuración de Auto-Respuesta",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )

        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { phoneNumber = it },
            label = { Text("Número de teléfono") },
            modifier = Modifier.fillMaxWidth(),
            // MEJORA: Solo permite números
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true
        )

        OutlinedTextField(
            value = smsMessage,
            onValueChange = { smsMessage = it },
            label = { Text("Mensaje de respuesta") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Button(
            onClick = {
                if (phoneNumber.isNotBlank() && smsMessage.isNotBlank()) {
                    prefs.edit().apply {
                        putString("target_number", phoneNumber)
                        putString("sms_message", smsMessage)
                        apply()
                    }
                    Toast.makeText(context, "Configuración guardada", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Por favor completa ambos campos", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        ) {
            Text("Guardar Configuración")
        }
    }
}