package com.example.sensores

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.sensores.ui.theme.SensoresTheme
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GeoLocationActivity : ComponentActivity() {

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        recreate()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SensoresTheme {
                GeoLocationScreen(permissionLauncher = permissionLauncher)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeoLocationScreen(
    permissionLauncher: androidx.activity.result.ActivityResultLauncher<Array<String>>
) {
    val context = LocalContext.current

    val hasFineLocation = ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    val hasCoarseLocation = ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    val hasPermission = hasFineLocation || hasCoarseLocation

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Geolocalización") },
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
        if (!hasPermission) {
            PermissionRequestScreen(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                onRequestPermission = {
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            )
        } else {
            LocationDisplayScreen(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }
    }
}

@Composable
fun PermissionRequestScreen(
    modifier: Modifier = Modifier,
    onRequestPermission: () -> Unit
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Permiso de Ubicación Requerido",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Esta aplicación necesita acceso a la ubicación de tu dispositivo para mostrar las coordenadas GPS.",
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onRequestPermission,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(
                imageVector = Icons.Default.MyLocation,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Conceder Permiso")
        }
    }
}

@Composable
fun LocationDisplayScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    // Estados de UI
    var latitude by remember { mutableStateOf<Double?>(null) }
    var longitude by remember { mutableStateOf<Double?>(null) }
    var altitude by remember { mutableStateOf<Double?>(null) }
    var accuracy by remember { mutableStateOf<Float?>(null) }
    var speed by remember { mutableStateOf<Float?>(null) }
    var provider by remember { mutableStateOf<String?>(null) }
    var lastUpdateTime by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var locationStatus by remember { mutableStateOf("Iniciando...") }

    // Cliente de ubicación — se crea una sola vez
    val fusedLocationClient: FusedLocationProviderClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    // Guardamos el callback activo para poder removerlo antes de re-registrar
    var activeCallback by remember { mutableStateOf<LocationCallback?>(null) }

    /**
     * Actualiza los estados con los datos de una Location.
     */
    fun updateLocationState(location: Location?) {
        location?.let { loc ->
            latitude = loc.latitude
            longitude = loc.longitude
            altitude = if (loc.hasAltitude()) loc.altitude else null
            accuracy = if (loc.hasAccuracy()) loc.accuracy else null
            speed = if (loc.hasSpeed()) loc.speed else null
            provider = loc.provider
            lastUpdateTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                .format(Date(loc.time))
            locationStatus = "Ubicación obtenida"
        }
    }

    /**
     * Registra actualizaciones continuas. Primero remueve el callback anterior
     * para evitar acumulación.
     */
    @SuppressLint("MissingPermission")
    fun startContinuousUpdates() {
        isLoading = true
        locationStatus = "Solicitando ubicación..."

        // 1) Remover callback viejo si existe (evita acumulación)
        activeCallback?.let { fusedLocationClient.removeLocationUpdates(it) }

        // 2) Crear request
        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY, 5000
        )
            .setMinUpdateIntervalMillis(3000)
            .setMaxUpdateDelayMillis(10000)
            .build()

        // 3) Crear un callback nuevo y guardarlo
        val callback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                updateLocationState(locationResult.lastLocation)
                isLoading = false
            }
        }
        activeCallback = callback

        // 4) Registrar
        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            callback,
            Looper.getMainLooper()
        )
    }

    /**
     * Obtiene la última ubicación conocida (rápido, un solo disparo).
     * Si falla o es null, arranca las actualizaciones continuas.
     */
    @SuppressLint("MissingPermission")
    fun fetchLastLocation() {
        isLoading = true
        locationStatus = "Consultando última ubicación..."

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location: Location? ->
                if (location != null) {
                    updateLocationState(location)
                    isLoading = false
                }
                // Si lastLocation es null, iniciamos updates continuos
                if (location == null) {
                    locationStatus = "Sin ubicación previa, esperando GPS..."
                    startContinuousUpdates()
                }
            }
            .addOnFailureListener { exception ->
                locationStatus = "Error: ${exception.localizedMessage}"
                isLoading = false
                // Intentar con updates continuos de todas formas
                startContinuousUpdates()
            }
    }

    // Al montar la pantalla: primero lastLocation, luego updates continuos
    DisposableEffect(Unit) {
        fetchLastLocation()
        // Después de obtener lastLocation, aseguramos updates continuos
        startContinuousUpdates()

        onDispose {
            // Limpiar callback al salir de la pantalla
            activeCallback?.let { fusedLocationClient.removeLocationUpdates(it) }
            activeCallback = null
        }
    }

    // ---- UI ----

    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Botón de refrescar: remueve callback viejo, vuelve a empezar
        Button(
            onClick = {
                activeCallback?.let { fusedLocationClient.removeLocationUpdates(it) }
                activeCallback = null
                fetchLastLocation()
                startContinuousUpdates()
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
            } else {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(text = if (isLoading) locationStatus else "Actualizar Ubicación")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Tarjeta de coordenadas
        if (latitude != null && longitude != null) {
            LocationCard(
                latitude = latitude!!,
                longitude = longitude!!,
                altitude = altitude,
                accuracy = accuracy,
                speed = speed,
                provider = provider,
                lastUpdate = lastUpdateTime
            )
        } else if (!isLoading) {
            Text(
                text = "No se pudo obtener la ubicación.\nAsegúrate de que el GPS esté activado.",
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            // Cargando... mostramos el estado
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp)
            ) {
                CircularProgressIndicator(modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = locationStatus,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun LocationCard(
    latitude: Double,
    longitude: Double,
    altitude: Double?,
    accuracy: Float?,
    speed: Float?,
    provider: String?,
    lastUpdate: String?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Ubicación Actual",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            LocationInfoRow("Latitud", "%.6f°".format(latitude))
            LocationInfoRow("Longitud", "%.6f°".format(longitude))
            LocationInfoRow("Altitud", altitude?.let { "%.1f m".format(it) } ?: "N/D")
            LocationInfoRow("Precisión", accuracy?.let { "%.1f m".format(it) } ?: "N/D")
            LocationInfoRow("Velocidad", speed?.let { "%.1f m/s".format(it) } ?: "N/D")
            LocationInfoRow("Proveedor", provider ?: "Desconocido")
            if (lastUpdate != null) {
                LocationInfoRow("Última actualización", lastUpdate)
            }
        }
    }
}

@Composable
fun LocationInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.4f)
        )
        Text(
            text = value,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.6f)
        )
    }
}
