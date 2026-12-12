package com.ravi.fluent

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import java.util.Locale

@Composable
fun ConversationLibraryScreen(modifier: Modifier, onOpenConversation: (String) -> Unit) {
    val categoryOrder = listOf("daily", "office", "shopping", "travel", "food", "bank", "health", "social", "service", "emergency")
    val categoryTitles = mapOf(
        "daily" to "Daily life and family",
        "office" to "Office and workplace",
        "shopping" to "Shopping and markets",
        "travel" to "Travel and transport",
        "food" to "Restaurants and food",
        "bank" to "Banking and financial services",
        "health" to "Health and appointments",
        "social" to "Social life and friendships",
        "service" to "Phone calls and customer service",
        "emergency" to "Emergencies and unexpected situations"
    )
    val grouped = conversationScenarios.groupBy { scenario ->
        if (scenario.partnerRole in categoryOrder) scenario.partnerRole else "starter"
    }
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Everyday conversations", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Listen to the other person and answer naturally using your voice.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("${conversationScenarios.size} REAL-LIFE SITUATIONS  •  PRACTISE AT YOUR OWN PACE", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
        categoryOrder.forEach { category ->
            val scenarios = grouped[category].orEmpty()
            if (scenarios.isNotEmpty()) {
                Text(categoryTitles.getValue(category), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                scenarios.forEach { scenario ->
                    Card(onClick = { onOpenConversation(scenario.id) }, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(scenario.title, fontWeight = FontWeight.SemiBold)
                                Text(scenario.description, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                                Text("${scenario.turns.size} exchanges", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                            }
                            Text("›", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
        val starter = grouped["starter"].orEmpty()
        if (starter.isNotEmpty()) {
            Text("Original conversations", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            starter.forEach { scenario ->
                Card(onClick = { onOpenConversation(scenario.id) }, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(scenario.title, fontWeight = FontWeight.SemiBold)
                        Text(scenario.description, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        Text("${scenario.turns.size} exchanges", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        Text("Conversation prompts and examples are stored in the app. Speech recognition may require your phone's speech service or an internet connection.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun ConversationPracticeScreen(modifier: Modifier, scenario: ConversationScenario, onFinish: () -> Unit) {
    val context = LocalContext.current
    var turnIndex by rememberSaveable(scenario.id) { mutableIntStateOf(0) }
    var selectedReplyIndex by rememberSaveable(scenario.id) { mutableIntStateOf(-1) }
    var transcript by rememberSaveable(scenario.id) { mutableStateOf("") }
    var status by remember { mutableStateOf("Listen to the conversation partner.") }
    var isListening by remember { mutableStateOf(false) }
    var ttsReady by remember { mutableStateOf(false) }
    val recognizerState = remember { mutableStateOf<SpeechRecognizer?>(null) }
    val turn = scenario.turns.getOrNull(turnIndex)
    val selectedReply = turn?.replies?.getOrNull(selectedReplyIndex)
    val ttsReference = remember { mutableStateOf<TextToSpeech?>(null) }
    val tts = remember {
        TextToSpeech(context, { result ->
            val engine = ttsReference.value
            if (result == TextToSpeech.SUCCESS && engine != null) {
                // Do not choose a voice manually. Let Google's TTS engine use
                // the voice selected by the user in Android's Text-to-Speech settings.
                val languageResult = engine.setLanguage(Locale.forLanguageTag("en-IN"))
                if (languageResult != TextToSpeech.LANG_MISSING_DATA &&
                    languageResult != TextToSpeech.LANG_NOT_SUPPORTED
                ) {
                    engine.setSpeechRate(0.88f)
                    engine.setPitch(1.0f)
                    ttsReady = true
                } else {
                    ttsReady = false
                }
            } else {
                ttsReady = false
            }
        }, "com.google.android.tts").also { ttsReference.value = it }
    }

    DisposableEffect(tts) { onDispose { tts.stop(); tts.shutdown() } }
    DisposableEffect(Unit) {
        onDispose { recognizerState.value?.cancel(); recognizerState.value?.destroy(); recognizerState.value = null }
    }

    fun speakLine(line: String) {
        if (ttsReady) {
            tts.setSpeechRate(0.88f)
            tts.setPitch(1.0f)
            tts.speak(line, TextToSpeech.QUEUE_FLUSH, null, "fluent_conversation")
            status = "Speaking…"
        } else status = "English voice is not ready. Check your phone Text-to-Speech settings."
    }

    val latestResult = rememberUpdatedState<(String) -> Unit>({ spoken ->
        transcript = spoken
        val index = turn?.let { chooseConversationReply(it.replies, spoken) } ?: -1
        if (index >= 0) {
            selectedReplyIndex = index
            status = "Your reply was recognised. Listen to the response."
        } else status = "I could not match that reply. Please try again."
    })

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        status = if (granted) "Microphone permission granted. Tap Speak to answer." else "Microphone permission is required."
    }

    fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            status = "No speech recognition service is available on this phone."
            return
        }
        try {
            recognizerState.value?.cancel()
            recognizerState.value?.destroy()
            val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
            recognizerState.value = recognizer
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { isListening = true; status = "Listening… Speak now." }
                override fun onBeginningOfSpeech() { isListening = true; status = "Hearing your voice…" }
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() { isListening = false; status = "Processing your speech…" }
                override fun onError(error: Int) {
                    isListening = false
                    status = when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH -> "I could not recognise that. Please try again."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "I did not hear anything. Tap Speak and try again."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required."
                        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT, SpeechRecognizer.ERROR_SERVER -> "Speech recognition failed. Check your connection and try again."
                        else -> "Speech recognition failed. Please try again."
                    }
                }
                override fun onResults(results: Bundle?) {
                    isListening = false
                    val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                    if (spoken.isNotBlank()) latestResult.value(spoken) else status = "No words were recognised. Please try again."
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "en-IN")
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            recognizer.startListening(intent)
            isListening = true
            status = "Preparing microphone…"
        } catch (exception: Exception) {
            isListening = false
            status = "Could not start the microphone: " + (exception.localizedMessage ?: "unknown error")
        }
    }

    LaunchedEffect(ttsReady, turnIndex, selectedReplyIndex) {
        if (ttsReady && turn != null) {
            if (selectedReply == null) speakLine(turn.partnerPrompt)
            else if (selectedReply.partnerResponse.isNotBlank()) speakLine(selectedReply.partnerResponse)
            else status = "Your reply was recognised. Continue to the next exchange."
        }
    }

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(scenario.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Conversation with: " + scenario.partnerRole, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LinearProgressIndicator(progress = { turnIndex.toFloat() / scenario.turns.size }, modifier = Modifier.fillMaxWidth())
        if (turn == null) {
            Card {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Conversation complete", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Well done! You completed " + scenario.turns.size + " exchanges.")
                }
            }
            Button(onClick = onFinish, modifier = Modifier.fillMaxWidth()) { Text("Back to conversations") }
        } else {
            Text("EXCHANGE " + (turnIndex + 1) + " OF " + scenario.turns.size, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(scenario.partnerRole, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    Text(turn.partnerPrompt, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                    OutlinedButton(onClick = { speakLine(turn.partnerPrompt) }) { Text("Replay question  🔊") }
                }
            }
            if (selectedReply == null) {
                val hasSuggestions = turn.replies.any { it.text.isNotBlank() }
                if (hasSuggestions) {
                    Text("Some ways you could reply", fontWeight = FontWeight.SemiBold)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        turn.replies.filter { it.text.isNotBlank() }.forEach { suggestion ->
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                Text("•  " + suggestion.text, modifier = Modifier.fillMaxWidth().padding(12.dp), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    Text("These are examples only. Don't select them. Say your own answer, or use one as inspiration.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                } else {
                    Text("This final line has no supplied reply. Respond naturally to complete the dialogue.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
                Button(onClick = {
                    val permission = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
                    if (permission == PackageManager.PERMISSION_GRANTED) startListening()
                    else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }, modifier = Modifier.fillMaxWidth(), enabled = !isListening) {
                    Text(if (isListening) "Listening…" else "🎙 Speak your reply")
                }
            } else {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("YOU SAID", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(transcript, fontWeight = FontWeight.Medium)
                        if (selectedReply.partnerResponse.isNotBlank()) {
                            Text(scenario.partnerRole.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(selectedReply.partnerResponse, style = MaterialTheme.typography.bodyLarge)
                            OutlinedButton(onClick = { speakLine(selectedReply.partnerResponse) }) { Text("Replay response  🔊") }
                        } else {
                            Text("Good job. Continue to the next line of the conversation.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Button(onClick = {
                    turnIndex = selectedReply.nextTurn
                    selectedReplyIndex = -1
                    transcript = ""
                }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (selectedReply.nextTurn >= scenario.turns.size) "Finish conversation" else "Continue")
                }
                TextButton(onClick = { selectedReplyIndex = -1; transcript = ""; status = "Try saying your reply again." }) { Text("Try again") }
            }
        }
        Text(status, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
    }
}

private fun chooseConversationReply(replies: List<ConversationReply>, spoken: String): Int {
    if (replies.isNotEmpty() && replies.all { it.text.isBlank() }) return 0
    val stopWords = setOf("a", "an", "the", "is", "am", "are", "i", "you", "to", "of", "and", "please", "would", "like", "can", "could", "my", "we", "it")
    val spokenWords = spoken.lowercase(Locale.ROOT).split(Regex("[^a-z0-9]+")).filter { it.length > 1 && it !in stopWords }.toSet()
    if (spokenWords.isEmpty()) return 0
    var bestIndex = 0
    var bestScore = -1
    replies.forEachIndexed { index, reply ->
        val replyWords = reply.text.lowercase(Locale.ROOT).split(Regex("[^a-z0-9]+")).filter { it.length > 1 && it !in stopWords }.toSet()
        val score = spokenWords.intersect(replyWords).size
        if (score > bestScore) { bestScore = score; bestIndex = index }
    }
    return if (bestScore > 0) bestIndex else -1
}
