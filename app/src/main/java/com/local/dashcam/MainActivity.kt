package com.local.dashcam

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.local.dashcam.RecordingService.Companion.isRecording

class MainActivity : ComponentActivity() {

    private val requiredPermissions: List<String> by lazy {
        buildList {
            add(Manifest.permission.CAMERA)
            add(Manifest.permission.RECORD_AUDIO)
            if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val missing = requiredPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) permissionLauncher.launch(missing.toTypedArray())

        setContent {
            MaterialTheme { DashcamScreen() }
        }
    }
}

@Composable
private fun DashcamScreen() {
    val ctx = LocalContext.current

    var recording by remember { mutableStateOf(isRecording(ctx)) }
    LaunchedEffect(Unit) {
        while (true) {
            recording = isRecording(ctx)
            kotlinx.coroutines.delay(1000)
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Dashcam", style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold)
            Text(
                "Records video in the background. A notification stays visible the whole time " +
                    "it is recording — this is not a hidden camera.",
                style = MaterialTheme.typography.bodyMedium
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Status", style = MaterialTheme.typography.labelLarge)
                    Text(
                        if (recording) "● Recording…" else "○ Idle",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (recording) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Clips are saved to Movies/Dashcam/",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            if (recording) {
                Button(
                    onClick = {
                        ctx.startService(
                            Intent(ctx, RecordingService::class.java)
                                .setAction(RecordingService.ACTION_STOP)
                        )
                        recording = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("■  Stop recording") }
            } else {
                Button(
                    onClick = {
                        ctx.startForegroundService(
                            Intent(ctx, RecordingService::class.java)
                                .setAction(RecordingService.ACTION_START)
                        )
                        recording = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("●  Start recording") }
            }

            Text(
                "How to use: tap Start, then leave the app (Home). The video keeps recording " +
                    "with the notification showing. Tap Stop in the app or the notification to finish.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}