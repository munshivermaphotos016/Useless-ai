package com.sherpa.tts

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private lateinit var ttsManager: TTSManager
    private lateinit var voiceSynthesizer: VoiceSynthesizer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        ttsManager = TTSManager(this)
        voiceSynthesizer = VoiceSynthesizer()

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TTSDashboard(ttsManager, voiceSynthesizer)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        ttsManager.release()
        voiceSynthesizer.release()
    }
}

@Composable
fun TTSDashboard(ttsManager: TTSManager, synthesizer: VoiceSynthesizer) {
    var textToSpeak by remember { mutableStateOf("Hello, I am using on-device zero-shot voice cloning.") }
    var isReady by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("Initializing Engine...") }
    
    val scope = rememberCoroutineScope()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            statusMessage = "Permissions Granted. Ready."
        }
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        
        withContext(Dispatchers.IO) {
            ttsManager.initEngine()
            isReady = true
            statusMessage = "Engine Ready. Ready for Zero-Shot Cloning."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Sherpa-ONNX Voice Cloning",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Status: $statusMessage",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = textToSpeak,
            onValueChange = { textToSpeak = it },
            label = { Text("Text to Synthesize") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isProcessing
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    scope.launch {
                        isProcessing = true
                        statusMessage = "Cloning voice from 5s sample..."
                        // Simulate or Point to enrollment logic
                        withContext(Dispatchers.IO) {
                            ttsManager.generateSpeakerEmbedding("dummy_path.wav")
                        }
                        statusMessage = "Voice Profile Loaded!"
                        isProcessing = false
                    }
                },
                modifier = Modifier.weight(1f),
                enabled = isReady && !isProcessing
            ) {
                Text("Enroll Voice")
            }

            Button(
                onClick = {
                    scope.launch {
                        isProcessing = true
                        statusMessage = "Synthesizing..."
                        val audio = withContext(Dispatchers.IO) {
                            ttsManager.synthesize(textToSpeak)
                        }
                        if (audio != null) {
                            statusMessage = "Playing..."
                            synthesizer.play(audio.samples)
                            statusMessage = "Done."
                        } else {
                            statusMessage = "Synthesis Failed."
                        }
                        isProcessing = false
                    }
                },
                modifier = Modifier.weight(1f),
                enabled = isReady && !isProcessing
            ) {
                Text("Speak")
            }
        }
        
        if (isProcessing) {
            Spacer(modifier = Modifier.height(16.dp))
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
    }
}
