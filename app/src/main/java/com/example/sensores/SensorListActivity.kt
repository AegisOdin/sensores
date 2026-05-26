package com.example.sensores

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sensores.ui.theme.SensoresTheme

class SensorListActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SensoresTheme {
                SensorListScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SensorListScreen() {
    val context = LocalContext.current
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    val sensors = remember {
        sensorManager.getSensorList(Sensor.TYPE_ALL)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lista de Sensores") },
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
        if (sensors.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(48.dp))
                Text(
                    text = "No se encontraron sensores",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                items(sensors) { sensor ->
                    SensorCard(sensor = sensor)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun SensorCard(sensor: Sensor) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = sensor.name,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            SensorInfoRow(label = "Fabricante", value = sensor.vendor)
            SensorInfoRow(label = "Tipo", value = getSensorTypeName(sensor.type))
            SensorInfoRow(label = "Versión", value = "${sensor.version}")
            SensorInfoRow(label = "Potencia (mA)", value = "${sensor.power} mA")
            SensorInfoRow(label = "Resolución", value = "${sensor.resolution}")
            SensorInfoRow(label = "Rango máximo", value = "${sensor.maximumRange}")
            SensorInfoRow(label = "Delay mínimo (µs)", value = "${sensor.minDelay}")
        }
    }
}

@Composable
fun SensorInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Text(
            text = "$label: ",
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            modifier = Modifier.width(140.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * Devuelve el nombre legible del tipo de sensor según las constantes de la API de Android.
 */
fun getSensorTypeName(type: Int): String = when (type) {
    Sensor.TYPE_ACCELEROMETER -> "Acelerómetro"
    Sensor.TYPE_AMBIENT_TEMPERATURE -> "Temperatura Ambiente"
    Sensor.TYPE_GAME_ROTATION_VECTOR -> "Vector de Rotación (Juego)"
    Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR -> "Vector de Rotación Geomagnético"
    Sensor.TYPE_GRAVITY -> "Gravedad"
    Sensor.TYPE_GYROSCOPE -> "Giroscopio"
    Sensor.TYPE_GYROSCOPE_UNCALIBRATED -> "Giroscopio (No Calibrado)"
    Sensor.TYPE_HEART_RATE -> "Ritmo Cardíaco"
    Sensor.TYPE_LIGHT -> "Luz"
    Sensor.TYPE_LINEAR_ACCELERATION -> "Aceleración Lineal"
    Sensor.TYPE_MAGNETIC_FIELD -> "Campo Magnético"
    Sensor.TYPE_MAGNETIC_FIELD_UNCALIBRATED -> "Campo Magnético (No Calibrado)"
    Sensor.TYPE_ORIENTATION -> "Orientación (Obsoleto)"
    Sensor.TYPE_PRESSURE -> "Presión"
    Sensor.TYPE_PROXIMITY -> "Proximidad"
    Sensor.TYPE_RELATIVE_HUMIDITY -> "Humedad Relativa"
    Sensor.TYPE_ROTATION_VECTOR -> "Vector de Rotación"
    Sensor.TYPE_SIGNIFICANT_MOTION -> "Movimiento Significativo"
    Sensor.TYPE_STEP_COUNTER -> "Contador de Pasos"
    Sensor.TYPE_STEP_DETECTOR -> "Detector de Pasos"
    Sensor.TYPE_TEMPERATURE -> "Temperatura (Obsoleto)"
    // Tipos añadidos en API 20+
    21 -> "Sensor de Postura"         // TYPE_POSE_6DOF
    22 -> "Sensor de Parada"          // TYPE_STATIONARY_DETECT
    23 -> "Sensor de Movimiento"      // TYPE_MOTION_DETECT
    24 -> "Sensor de Latido"          // TYPE_HEART_BEAT
    // Tipos añadidos en API 24+
    25 -> "Presión Dinámica"          // TYPE_DYNAMIC_SENSOR_META
    // Tipos añadidos en API 26+
    27 -> "Pose 6DOF"                 // TYPE_POSE_6DOF (renombrado)
    28 -> "Detector de Parada"        // TYPE_STATIONARY_DETECT
    29 -> "Detector de Movimiento"    // TYPE_MOTION_DETECT
    30 -> "Latido de Corazón"         // TYPE_HEART_BEAT
    31 -> "Sensor de Baja Latencia"   // TYPE_LOW_LATENCY_OFFBODY_DETECT
    32 -> "Acelerómetro sin calibrar" // TYPE_ACCELEROMETER_UNCALIBRATED
    else -> "Tipo desconocido ($type)"
}
