package com.you.transcript

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import android.widget.Toast

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { YouTranscriptApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YouTranscriptApp() {
    val context = LocalContext.current
    var transcript by remember { mutableStateOf("") }
    var listening by remember { mutableStateOf(false) }
    var mode by remember { mutableStateOf("Offline") }
    var language by remember { mutableStateOf("Hindi") }
    var status by remember { mutableStateOf("Ready to transcribe") }
    var recognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }

    fun begin() {
        startSpeech(context, mode, language, recognizer,
            { recognizer = it },
            { transcript = if (transcript.isBlank()) it else "$transcript\n$it" },
            { status = it }, { listening = it })
    }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) begin() else status = "Microphone permission denied. Allow it in Android Settings."
    }

    DisposableEffect(Unit) {
        onDispose { recognizer?.cancel(); recognizer?.destroy() }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Color(0xFF8B7CFF), secondary = Color(0xFF42D6C5),
        background = Color(0xFF0B1020), surface = Color(0xFF151C30)
    )) {
        Scaffold(containerColor = Color(0xFF0B1020), topBar = {
            TopAppBar(title = {
                Column {
                    Text("You Transcript", fontWeight = FontWeight.Bold)
                    Text("Speech to text studio", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9BA8C4))
                }
            }, actions = { Icon(Icons.Default.History, contentDescription = "History", tint = Color(0xFF9BA8C4), modifier = Modifier.padding(end = 16.dp)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0B1020), titleContentColor = Color.White))
        }) { pad ->
            Column(Modifier.fillMaxSize().padding(pad).padding(18.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF171F35)), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("TRANSCRIPTION MODE", color = Color(0xFF9BA8C4), style = MaterialTheme.typography.labelMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Offline", "Online").forEach { item ->
                                FilterChip(selected = mode == item, onClick = { mode = item }, label = { Text(item) })
                            }
                        }
                        Text("LANGUAGE", color = Color(0xFF9BA8C4), style = MaterialTheme.typography.labelMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Hindi", "English", "Hinglish").forEach { item ->
                                FilterChip(selected = language == item, onClick = { language = item }, label = { Text(item) })
                            }
                        }
                        Text(if (mode == "Offline") "Offline recognition needs a speech language pack installed on your phone." else "Online recognition uses your phone's speech service and internet.", color = Color(0xFF9BA8C4), style = MaterialTheme.typography.bodySmall)
                        OutlinedButton(
                            onClick = { openSpeechLanguageSettings(context) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Download / manage speech languages")
                        }
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF171F35)), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.size(94.dp).background(if (listening) Color(0xFF4B2940) else Color(0xFF25234A), RoundedCornerShape(50.dp)), contentAlignment = Alignment.Center) {
                            Icon(if (listening) Icons.Default.Stop else Icons.Default.Mic, contentDescription = null, tint = Color(0xFFB7AFFF), modifier = Modifier.size(42.dp))
                        }
                        Text(status, color = Color(0xFFCAD3E8))
                        Button(onClick = {
                            if (listening) {
                                recognizer?.stopListening()
                                listening = false
                                status = "Finishing…"
                            } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                begin()
                            } else permission.launch(Manifest.permission.RECORD_AUDIO)
                        }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) {
                            Icon(if (listening) Icons.Default.Stop else Icons.Default.Mic, contentDescription = null)
                            Spacer(Modifier.width(8.dp)); Text(if (listening) "Stop listening" else "Start transcribing")
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("YOUR TRANSCRIPT", color = Color.White, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { transcript = "" }) { Text("Clear") }
                }
                OutlinedTextField(value = transcript, onValueChange = { transcript = it }, modifier = Modifier.fillMaxWidth().heightIn(min = 190.dp), placeholder = { Text("Your words will appear here…") }, shape = RoundedCornerShape(18.dp), colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Color(0xFF303B56), focusedBorderColor = Color(0xFF8B7CFF), unfocusedTextColor = Color.White, focusedTextColor = Color.White))
                OutlinedButton(onClick = {
                    val clip = android.content.ClipData.newPlainText("Transcript", transcript)
                    (context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager).setPrimaryClip(clip)
                    Toast.makeText(context, "Transcript copied", Toast.LENGTH_SHORT).show()
                }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null); Spacer(Modifier.width(8.dp)); Text("Copy transcript")
                }
                Text("You Transcript • Version 1.0.1", color = Color(0xFF687693), style = MaterialTheme.typography.labelSmall, modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}

private fun openSpeechLanguageSettings(context: android.content.Context) {
    val intents = listOf(
        Intent(Settings.ACTION_VOICE_INPUT_SETTINGS),
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:com.google.android.tts")),
        Intent(Settings.ACTION_SETTINGS)
    )
    for (intent in intents) {
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            return
        } catch (_: Exception) { }
    }
    Toast.makeText(context, "Open Android Settings to manage Speech Services.", Toast.LENGTH_LONG).show()
}

private fun startSpeech(
    context: android.content.Context,
    mode: String,
    language: String,
    previous: SpeechRecognizer?,
    onRecognizer: (SpeechRecognizer) -> Unit,
    onText: (String) -> Unit,
    onStatus: (String) -> Unit,
    onListening: (Boolean) -> Unit,
    retryWithSystemService: Boolean = true
) {
    if (!SpeechRecognizer.isRecognitionAvailable(context)) {
        onStatus("No speech recognition service found. Install or enable Speech Services by Google.")
        return
    }

    previous?.cancel()
    previous?.destroy()

    val useOnDevice = mode == "Offline" && android.os.Build.VERSION.SDK_INT >= 31 &&
        SpeechRecognizer.isOnDeviceRecognitionAvailable(context)
    val sr = try {
        if (useOnDevice) SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
        else SpeechRecognizer.createSpeechRecognizer(context)
    } catch (_: Exception) {
        onStatus("Could not start speech service. Open language settings and enable Speech Services.")
        return
    }
    onRecognizer(sr)

    sr.setRecognitionListener(object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) { onStatus("Listening… speak now"); onListening(true) }
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() { onListening(false); onStatus("Processing…") }
        override fun onError(error: Int) {
            onListening(false)
            if (error == SpeechRecognizer.ERROR_CLIENT && useOnDevice && retryWithSystemService) {
                onStatus("Trying the phone's standard speech service…")
                sr.cancel()
                sr.destroy()
                startSpeech(context, mode, language, null, onRecognizer, onText, onStatus, onListening, false)
                return
            }
            val message = when (error) {
                SpeechRecognizer.ERROR_CLIENT -> "Speech service could not start. Open language settings, enable/update Speech Services by Google, then try again."
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is missing. Allow microphone access in Settings."
                SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network problem. Check internet or choose Offline with a downloaded speech pack."
                SpeechRecognizer.ERROR_NO_MATCH -> "No speech detected clearly. Move closer to the mic and try again."
                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech service is busy. Wait a moment and try again."
                SpeechRecognizer.ERROR_SERVER -> "Speech service server error. Please try again."
                else -> "Speech recognition failed (error $error). Please try again."
            }
            onStatus(message)
        }
        override fun onResults(results: Bundle?) {
            val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
            if (!text.isNullOrBlank()) onText(text)
            onListening(false)
            onStatus(if (text.isNullOrBlank()) "No speech detected. Try speaking a little louder." else "Transcription complete")
        }
        override fun onPartialResults(partialResults: Bundle?) {}
        override fun onEvent(eventType: Int, params: Bundle?) {}
    })

    val locale = if (language == "English") "en-IN" else "hi-IN"
    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, locale)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, mode == "Offline")
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
    }
    try {
        sr.startListening(intent)
        onStatus("Starting microphone…")
    } catch (_: Exception) {
        onListening(false)
        onStatus("Could not start listening. Open language settings and check microphone permission.")
    }
}
