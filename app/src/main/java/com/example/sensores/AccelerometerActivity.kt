package com.example.sensores

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.ToneGenerator
import android.media.AudioManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sensores.ui.theme.SensoresTheme
import kotlin.math.sqrt

class AccelerometerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SensoresTheme {
                AccelerometerScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccelerometerScreen() {
    val context = LocalContext.current
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    val accelerometer = remember {
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    // Estados para mostrar los valores del acelerómetro
    var xValue by remember { mutableFloatStateOf(0f) }
    var yValue by remember { mutableFloatStateOf(0f) }
    var zValue by remember { mutableFloatStateOf(0f) }
    var magnitude by remember { mutableFloatStateOf(0f) }

    // Estado para indicar sacudida detectada
    var shakeDetected by remember { mutableStateOf(false) }

    // ToneGenerator para el pitido (suena por el altavoz de llamada)
    val toneGenerator = remember { ToneGenerator(AudioManager.STREAM_MUSIC, 80) }

    // Listener del acelerómetro
    val sensorListener = remember {
        object : SensorEventListener {
            private var lastShakeTime = 0L
            private val shakeThreshold = 15f     // m/s² — umbral para considerar sacudida
            private val shakeDebounceMs = 1500L   // tiempo mínimo entre pitidos

            override fun onSensorChanged(event: SensorEvent?) {
                if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
                    val x = event.values[0]
                    val y = event.values[1]
                    val z = event.values[2]

                    xValue = x
                    yValue = y
                    zValue = z

                    // Magnitud del vector de aceleración
                    val mag = sqrt(x * x + y * y + z * z)
                    magnitude = mag

                    // Detección de sacudida
                    val now = System.currentTimeMillis()
                    if (mag > shakeThreshold && (now - lastShakeTime) > shakeDebounceMs) {
                        lastShakeTime = now

                        // Reproducir pitido
                        toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 300)

                        // Marcar sacudida para animación
                        shakeDetected = true

                        // Mostrar toast en el hilo principal
                        (context as? android.app.Activity)?.runOnUiThread {
                            Toast.makeText(context, "¡Sacudida detectada!", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                // No necesario para este caso
            }
        }
    }

    // Registrar y desregistrar el listener según el ciclo de vida de Compose
    DisposableEffect(Unit) {
        sensorManager.registerListener(
            sensorListener,
            accelerometer,
            SensorManager.SENSOR_DELAY_UI  // ~60ms, suficiente para detectar sacudidas
        )

        onDispose {
            sensorManager.unregisterListener(sensorListener)
            toneGenerator.release()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Acelerómetro") },
                navigationIcon = {
                    IconButton(onClick = {
                        (context as? android.app.Activity)?.finish()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Indicador visual de sacudida
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(
                        if (shakeDetected)
                            MaterialTheme.colorScheme.errorContainer
                        else
                            MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (shakeDetected) "¡SHAKE!" else "Quieto",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (shakeDetected)
                        MaterialTheme.colorScheme.onErrorContainer
                    else
                        MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Magnitud total
            Text(
                text = "Magnitud: %.2f m/s²".format(magnitude),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Valores por eje
            AxisValueCard(label = "Eje X", value = xValue, unit = "m/s²")
            Spacer(modifier = Modifier.height(12.dp))
            AxisValueCard(label = "Eje Y", value = yValue, unit = "m/s²")
            Spacer(modifier = Modifier.height(12.dp))
            AxisValueCard(label = "Eje Z", value = zValue, unit = "m/s²")

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Agita el dispositivo para activar la detección",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun AxisValueCard(label: String, value: Float, unit: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                modifier = Modifier.width(60.dp)
            )
            // Barra de progreso simple con texto
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "%.3f %s".format(value, unit),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
