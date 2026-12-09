package com.ravi.fluent

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class DailyPrompt(val title: String, val prompt: String)
private val dailyPrompts = listOf(
    DailyPrompt("Describe your day", "What did you do today? What was the best part of your day?"),
    DailyPrompt("Talk about your work", "What are you working on these days? Explain one thing you did recently."),
    DailyPrompt("Share an opinion", "Do you prefer working alone or with a team? Why?"),
    DailyPrompt("Tell a memory", "Tell me about a memorable day from your life."),
    DailyPrompt("Make a plan", "What would you like to achieve this week? How will you do it?")
)

private data class ListeningLesson(val title: String, val text: String, val question: String, val answer: String)
private val listeningLessons = listOf(
    ListeningLesson("At a café", "Good morning. What would you like to order? I'd like a cup of tea and a vegetable sandwich, please. Would you like anything else? No, that's all. Thank you.", "What does the customer order?", "A cup of tea and a vegetable sandwich."),
    ListeningLesson("At the office", "Are you free for a quick meeting this afternoon? I have a deadline at two. Can we meet at three instead? That works for me. I'll send you an invitation.", "Why does the speaker suggest meeting at three?", "Because they have a deadline at two."),
    ListeningLesson("Asking directions", "Excuse me, how can I get to the railway station? Go straight and take the second left. The station will be opposite the post office. Thank you for your help.", "Where is the station?", "Opposite the post office."),
    ListeningLesson("Making an appointment", "I'd like to book an appointment for tomorrow. What time would be convenient? Is ten thirty available? Yes, that time is available. Please arrive ten minutes early.", "What time is the appointment?", "Ten thirty."),
    ListeningLesson("Weekend plans", "Are you doing anything this weekend? I'm thinking of visiting my parents. That sounds nice. I might go shopping with my sister on Sunday.", "Who is the speaker planning to visit?", "Their parents.")
)

private data class MarathiPhrase(val marathi: String, val english: List<String>, val note: String)
private val marathiPhrases = listOf(
    MarathiPhrase("मला थोडा वेळ हवा आहे.", listOf("I need some time.", "Give me a little time, please."), "Use 'need' when something is necessary."),
    MarathiPhrase("मी नंतर फोन करतो.", listOf("I'll call you later.", "I'll give you a call later."), "Both are natural in everyday conversation."),
    MarathiPhrase("मला समजलं नाही.", listOf("I didn't understand.", "I didn't quite get that."), "The second version sounds softer and conversational."),
    MarathiPhrase("तुम्ही काय म्हणत आहात ते मला समजतंय.", listOf("I understand what you mean.", "I see what you mean."), "'I see what you mean' is a common natural response."),
    MarathiPhrase("मी प्रयत्न करत आहे.", listOf("I'm trying.", "I'm giving it a try."), "Use the continuous form for an action happening now."),
    MarathiPhrase("काही हरकत नाही.", listOf("No problem.", "That's alright.", "Never mind."), "Choose the expression that fits the situation."),
    MarathiPhrase("मला खात्री नाही.", listOf("I'm not sure.", "I'm not quite sure about that."), "A useful polite way to express uncertainty."),
    MarathiPhrase("थोडं हळू बोला.", listOf("Please speak a little slowly.", "Could you speak a little more slowly, please?"), "The second version is more polite."),
    MarathiPhrase("मी तिथे आधी कधीच गेलो नाही.", listOf("I've never been there before."), "Use present perfect for life experience."),
    MarathiPhrase("तुम्हाला काय म्हणायचं आहे?", listOf("What do you mean?", "What exactly do you mean?"), "Tone matters; use a friendly tone."),
)

private val pronunciationItems = listOf("comfortable", "vegetable", "usually", "thought", "through", "world", "worked", "asked", "I would like a cup of tea.", "Could you please help me?")

@Composable
fun LearningToolsScreen(modifier: Modifier = Modifier, onOpenTool: (String) -> Unit) {
    Column(modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("More ways to practise", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Build speaking confidence with short, practical activities.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        val tools = listOf(
            Triple("daily", "Daily speaking journal", "Speak freely about a daily topic"),
            Triple("revision", "Smart revision", "Review sentences saved in your Mistake Book"),
            Triple("pronunciation", "Pronunciation practice", "Listen and practise difficult words"),
            Triple("listening", "Listening practice", "Listen to short conversations and answer"),
            Triple("marathi", "Marathi to natural English", "Express everyday Marathi thoughts naturally"),
            Triple("insights", "Learning insights", "See patterns in your saved mistakes")
        )
        tools.forEach { item ->
            Card(onClick = { onOpenTool(item.first) }, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(item.second, fontWeight = FontWeight.SemiBold)
                        Text(item.third, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                    Text("›", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun LearningToolScreen(tool: String, modifier: Modifier = Modifier) {
    when (tool) {
        "daily" -> DailyJournalScreen(modifier)
        "revision" -> SmartRevisionScreen(modifier)
        "pronunciation" -> PronunciationScreen(modifier)
        "listening" -> ListeningScreen(modifier)
        "marathi" -> MarathiEnglishScreen(modifier)
        "insights" -> LearningInsightsScreen(modifier)
    }
}

@Composable
private fun ToolColumn(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp), content = content)
}

@Composable
private fun SpeechCaptureButton(onResult: (String) -> Unit, label: String = "Speak") {
    val context = LocalContext.current
    var status by remember { mutableStateOf("Ready") }
    var listening by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) beginCapture(context, onResult) { message, active -> status = message; listening = active }
        else status = "Microphone permission was not granted."
    }
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Button(onClick = {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                beginCapture(context, onResult) { message, active -> status = message; listening = active }
            } else launcher.launch(Manifest.permission.RECORD_AUDIO)
        }, modifier = Modifier.fillMaxWidth(), enabled = !listening) { Text(if (listening) "Listening…" else "🎙 $label") }
        Text(status, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
    }
}

private fun beginCapture(context: android.content.Context, onResult: (String) -> Unit, onStatus: (String, Boolean) -> Unit) {
    if (!SpeechRecognizer.isRecognitionAvailable(context)) { onStatus("Speech recognition is unavailable on this device.", false); return }
    try {
        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { onStatus("Listening…", true) }
            override fun onBeginningOfSpeech() { onStatus("Speak now…", true) }
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { onStatus("Processing…", false) }
            override fun onError(error: Int) { onStatus(if (error == SpeechRecognizer.ERROR_NO_MATCH) "No speech recognised. Try again." else "Speech recognition failed. Check the speech service or connection.", false); recognizer.destroy() }
            override fun onResults(results: Bundle?) {
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (spoken.isNotBlank()) { onResult(spoken); onStatus("Speech captured.", false) } else onStatus("No words were recognised. Try again.", false)
                recognizer.destroy()
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        recognizer.startListening(intent)
    } catch (e: Exception) { onStatus("Could not start speech recognition.", false) }
}

@Composable
private fun SpeakTextButton(text: String, label: String = "Listen") {
    val context = LocalContext.current
    val tts = remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        val engine = TextToSpeech(context) { status -> if (status == TextToSpeech.SUCCESS) tts.value?.language = Locale.forLanguageTag("en-IN") }
        tts.value = engine
        onDispose { engine.stop(); engine.shutdown(); tts.value = null }
    }
    OutlinedButton(onClick = { tts.value?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "fluent_extra_audio") }, modifier = Modifier.fillMaxWidth()) { Text("🔊 $label") }
}

@Composable
private fun DailyJournalScreen(modifier: Modifier) {
    val context = LocalContext.current
    val today = SimpleDateFormat("yyyyMMdd", Locale.ROOT).format(Date())
    val prompt = dailyPrompts[(today.toIntOrNull() ?: 0) % dailyPrompts.size]
    var transcript by rememberSaveable { mutableStateOf("") }
    var saved by rememberSaveable { mutableStateOf(false) }
    ToolColumn(modifier) {
        Text("Daily speaking journal", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Speak naturally for one or two minutes. You don't need to prepare a perfect answer.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Text(prompt.title, fontWeight = FontWeight.Bold); Text(prompt.prompt); SpeakTextButton(prompt.prompt, "Listen to topic") } }
        SpeechCaptureButton(onResult = { transcript = it; saved = false }, label = "Record my answer")
        if (transcript.isNotBlank()) {
            Text("YOUR TRANSCRIPT", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
            Card { Text(transcript, Modifier.padding(15.dp)) }
            Button(onClick = { context.getSharedPreferences("fluent_extras", 0).edit().putString("journal_$today", transcript).apply(); saved = true }, modifier = Modifier.fillMaxWidth()) { Text("Save today's entry") }
            if (saved) Text("Saved on this device.", color = MaterialTheme.colorScheme.primary)
        }
        val previous = context.getSharedPreferences("fluent_extras", 0).getString("journal_$today", null)
        if (previous != null && transcript.isBlank()) { Text("TODAY'S SAVED ENTRY", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium); Card { Text(previous, Modifier.padding(15.dp)) } }
        Text("Note: speech recognition creates a transcript; it does not measure fluency or pronunciation by itself.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SmartRevisionScreen(modifier: Modifier) {
    val context = LocalContext.current
    val store = remember(context) { MistakeStore(context) }
    var items by remember { mutableStateOf(store.getActive()) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    ToolColumn(modifier) {
        Text("Smart revision", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Practise sentences you previously struggled with.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (items.isEmpty()) { Text("Your Mistake Book is empty. Incorrect practice sentences will appear here.") }
        else {
            Text("${items.size} sentence(s) to revise • ${index + 1} of ${items.size}", color = MaterialTheme.colorScheme.primary)
            val item = items[index.coerceIn(items.indices)]
            Card { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("TRY AGAIN", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                Text(item.target, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Earlier attempt: ${item.spoken}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(item.feedback, style = MaterialTheme.typography.bodySmall)
                SpeakTextButton(item.target, "Listen to sentence")
                SpeechCaptureButton(onResult = { spoken ->
                    val normA = spoken.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9 ]"), " ").replace(Regex("\\s+"), " ").trim()
                    val normB = item.target.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9 ]"), " ").replace(Regex("\\s+"), " ").trim()
                    if (normA == normB) { store.markCorrected(item.id); items = store.getActive(); index = 0 }
                }, label = "Say it again")
            } }
            if (items.isNotEmpty()) OutlinedButton(onClick = { index = (index + 1) % items.size }, modifier = Modifier.fillMaxWidth()) { Text("Next sentence") }
        }
        Text("Revision matching currently compares recognised words with the saved target. It is not a full grammar or meaning assessment.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PronunciationScreen(modifier: Modifier) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    var transcript by rememberSaveable { mutableStateOf("") }
    val target = pronunciationItems[index.coerceIn(pronunciationItems.indices)]
    ToolColumn(modifier) {
        Text("Pronunciation practice", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Listen carefully, then say the word or sentence aloud.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("ITEM ${index + 1} OF ${pronunciationItems.size}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
        Card { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { Text(target, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold); SpeakTextButton(target, "Listen to pronunciation") } }
        SpeechCaptureButton(onResult = { transcript = it }, label = "Repeat after listening")
        if (transcript.isNotBlank()) { Text("Speech recognition heard:", style = MaterialTheme.typography.labelMedium); Text(transcript); Text(if (transcript.equals(target, true)) "The recognised words match." else "The recognised words differ. Listen again and retry.", color = MaterialTheme.colorScheme.primary) }
        Text("This checks the recognised text only. It cannot reliably score individual sounds, accent or pronunciation accuracy.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { index = (index - 1).coerceAtLeast(0); transcript = "" }, modifier = Modifier.weight(1f), enabled = index > 0) { Text("Previous") }
            Button(onClick = { index = (index + 1) % pronunciationItems.size; transcript = "" }, modifier = Modifier.weight(1f)) { Text("Next") }
        }
    }
}

@Composable
private fun ListeningScreen(modifier: Modifier) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    var answer by rememberSaveable { mutableStateOf("") }
    var checked by rememberSaveable { mutableStateOf(false) }
    val lesson = listeningLessons[index.coerceIn(listeningLessons.indices)]
    ToolColumn(modifier) {
        Text("Listening practice", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Listen first. Try not to read the transcript until you have answered.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("LESSON ${index + 1} OF ${listeningLessons.size}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
        Card { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { Text(lesson.title, fontWeight = FontWeight.Bold); SpeakTextButton(lesson.text, "Play conversation") } }
        OutlinedTextField(value = answer, onValueChange = { answer = it; checked = false }, modifier = Modifier.fillMaxWidth(), label = { Text(lesson.question) })
        Button(onClick = { checked = true }, modifier = Modifier.fillMaxWidth(), enabled = answer.isNotBlank()) { Text("Check answer") }
        if (checked) {
            val correct = answer.lowercase(Locale.ROOT).contains(lesson.answer.lowercase(Locale.ROOT).take(12)) || lesson.answer.lowercase(Locale.ROOT).contains(answer.lowercase(Locale.ROOT))
            Text(if (correct) "Your answer looks correct." else "Suggested answer: ${lesson.answer}", color = MaterialTheme.colorScheme.primary)
        }
        TextButton(onClick = { answer = ""; checked = false; index = (index + 1) % listeningLessons.size }) { Text("Next listening lesson →") }
        Text("Audio is generated using your installed text-to-speech engine. A natural recorded-speaker library can be added separately later.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MarathiEnglishScreen(modifier: Modifier) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    val phrase = marathiPhrases[index.coerceIn(marathiPhrases.indices)]
    ToolColumn(modifier) {
        Text("Marathi to natural English", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Learn how to express common Marathi thoughts in everyday English.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("PHRASE ${index + 1} OF ${marathiPhrases.size}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
        Card { Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("मराठी", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
            Text(phrase.marathi, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Divider()
            Text("NATURAL ENGLISH", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
            phrase.english.forEach { english ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("•  $english", style = MaterialTheme.typography.bodyLarge)
                    SpeakTextButton(english, "Listen")
                }
            }
            Text(phrase.note, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        } }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { index = (index - 1).coerceAtLeast(0) }, modifier = Modifier.weight(1f), enabled = index > 0) { Text("Previous") }
            Button(onClick = { index = (index + 1) % marathiPhrases.size }, modifier = Modifier.weight(1f)) { Text("Next phrase") }
        }
        Text("This is a curated offline starter set, not an open-ended Marathi translator. More phrases can be added to the content library.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun LearningInsightsScreen(modifier: Modifier) {
    val context = LocalContext.current
    val store = remember(context) { MistakeStore(context) }
    val active = remember { store.getActive() }
    val completed = remember { store.getCompleted() }
    val all = active + completed
    val articleCount = all.count { it.target.contains(Regex("\\b(a|an|the)\\b", RegexOption.IGNORE_CASE)) || it.spoken.contains(Regex("\\b(a|an|the)\\b", RegexOption.IGNORE_CASE)) }
    val tenseCount = all.count { it.target.contains(Regex("\\b(was|were|has|have|had|will|did|does)\\b", RegexOption.IGNORE_CASE)) }
    val lengthCount = all.count { it.target.split(Regex("\\s+")).size >= 8 }
    ToolColumn(modifier) {
        Text("Learning insights", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("A simple overview based on sentences in your Mistake Book.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            InsightCard("${all.size}", "Saved examples", Modifier.weight(1f))
            InsightCard("${active.size}", "To revise", Modifier.weight(1f))
            InsightCard("${completed.size}", "Corrected", Modifier.weight(1f))
        }
        Text("Patterns to review", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        InsightRow("Articles (a / an / the)", articleCount)
        InsightRow("Verb forms and tenses", tenseCount)
        InsightRow("Longer sentence patterns", lengthCount)
        Text("These are keyword-based estimates from saved examples, not a formal assessment of your English level. A pattern may be counted even when the original sentence was correct.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun InsightCard(value: String, label: String, modifier: Modifier = Modifier) {
    Card(modifier) { Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) { Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold); Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) } }
}

@Composable
private fun InsightRow(label: String, count: Int) {
    Card { Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(label); Text("$count", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) } }
}