package com.ravi.fluent

import android.os.Bundle
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.SpeechRecognizer.ERROR_AUDIO
import android.speech.SpeechRecognizer.ERROR_CLIENT
import android.speech.SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS
import android.speech.SpeechRecognizer.ERROR_NETWORK
import android.speech.SpeechRecognizer.ERROR_NETWORK_TIMEOUT
import android.speech.SpeechRecognizer.ERROR_NO_MATCH
import android.speech.SpeechRecognizer.ERROR_RECOGNIZER_BUSY
import android.speech.SpeechRecognizer.ERROR_SERVER
import android.speech.SpeechRecognizer.ERROR_SPEECH_TIMEOUT
import android.speech.SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.ravi.fluent.ui.theme.FluentTheme

private enum class AppTab(val label: String, val symbol: String) {
    HOME("Home", "⌂"), SPEAKING("Speaking", "◖"), LEARN("Learn", "▤"),
    PROGRESS("Progress", "↗"), SETTINGS("Settings", "⚙")
}

private enum class PracticeMode { GUIDED, FREE }

private val cefrLevels = listOf("A1", "A2", "B1", "B2", "C1", "C2")

private val learningTopics = listOf(
    "Sentence structure" to "Subject, verb, object and basic sentence patterns",
    "Tenses" to "Present, past and future with everyday examples",
    "Sentence types" to "Simple, compound, complex, conditional and imperative",
    "Practical patterns" to "Can, could, should, would, have to, used to and more",
    "Vocabulary" to "Verbs, nouns, adjectives, adverbs and useful expressions",
    "Natural expressions" to "Common phrases, phrasal verbs and conversation fillers"
)

private val sampleSentences = listOf(
    "I work in Nashik.",
    "I don't work on Sundays.",
    "Do you speak English?",
    "Where do you live?",
    "I am learning English every day."
)

private fun simplePresentSentencesForLevel(level: String): List<String> = when (level) {
    "A1" -> listOf("I live in Nashik.", "She likes tea.", "We work every day.", "He plays cricket.", "I do not eat meat.", "She does not drive.", "Do you speak English?", "Does he work here?", "Where do you live?", "What do you do?")
    "A2" -> listOf("I usually wake up at seven.", "My wife works from home.", "He travels by bus.", "We do not watch television every day.", "She does not eat breakfast early.", "Do they visit you often?", "Does your office open on Sunday?", "How often do you exercise?", "Where does your brother study?", "I sometimes cook dinner.")
    "B1" -> listOf("I manage design projects at work.", "She regularly checks the project schedule.", "Our team meets every Monday.", "This machine does not operate without power.", "He does not usually make decisions alone.", "Do you agree with this approach?", "Does the company provide technical training?", "Why do people prefer flexible working hours?", "How often do you review your goals?", "Good communication helps teams work effectively.")
    "B2" -> listOf("The department reviews each proposal before approving it.", "She consistently delivers work ahead of schedule.", "This process reduces errors and saves time.", "The system does not retain personal information.", "He rarely overlooks important details.", "Do these results support your conclusion?", "Does the policy apply to temporary employees?", "To what extent does experience influence performance?", "Why does this method produce more reliable results?", "Regular feedback improves the quality of our work.")
    "C1" -> listOf("The report identifies several factors that influence long-term performance.", "She approaches complex problems with remarkable clarity.", "The organisation prioritises sustainable improvements over short-term gains.", "This interpretation does not account for all the available evidence.", "He seldom makes assumptions without examining the underlying data.", "Does the proposal adequately address the concerns raised?", "How does the new framework accommodate changing requirements?", "Why does the author distinguish between correlation and causation?", "The evidence suggests that consistency matters more than intensity.", "Effective leadership encourages constructive disagreement.")
    else -> listOf("The analysis demonstrates how institutional incentives shape individual decision-making.", "Her argument draws on evidence that consistently challenges conventional assumptions.", "The framework distinguishes structural limitations from temporary operational constraints.", "The conclusion does not adequately acknowledge the ambiguity of the available evidence.", "He rarely advances a claim without qualifying its underlying assumptions.", "Does the proposed interpretation withstand closer methodological scrutiny?", "To what extent does the prevailing model account for competing explanations?", "Why does the distinction remain relevant in contemporary discourse?", "The discussion highlights tensions that simplistic explanations routinely overlook.", "A rigorous assessment considers both the implications and limitations of the findings.")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var darkMode by rememberSaveable { mutableStateOf(false) }
            FluentTheme(darkTheme = darkMode, dynamicColor = false) {
                FluentApp(darkMode = darkMode, onDarkModeChange = { darkMode = it })
            }
        }
    }
}

@Composable
private fun FluentApp(darkMode: Boolean, onDarkModeChange: (Boolean) -> Unit) {
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.HOME) }
    var selectedLevel by rememberSaveable { mutableStateOf("A1") }
    var selectedTopic by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedLesson by rememberSaveable { mutableStateOf<String?>(null) }
    var practiceMode by rememberSaveable { mutableStateOf(PracticeMode.GUIDED) }
    var sentenceIndex by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(enabled = selectedLesson != null || selectedTopic != null || selectedTab != AppTab.HOME) {
        when {
            selectedLesson != null -> selectedLesson = null
            selectedTopic != null -> selectedTopic = null
            else -> selectedTab = AppTab.HOME
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 4.dp) {
                AppTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab; selectedTopic = null; selectedLesson = null },
                        icon = { Text(tab.symbol, fontSize = 20.sp, fontWeight = FontWeight.SemiBold) },
                        label = { Text(tab.label, maxLines = 1, fontSize = 10.sp) }
                    )
                }
            }
        }
    ) { padding ->
        when (selectedTab) {
            AppTab.HOME -> HomeScreen(
                Modifier.padding(padding),
                onStartToday = { selectedTab = AppTab.SPEAKING },
                onOpenLearn = { selectedTab = AppTab.LEARN }
            )
            AppTab.SPEAKING -> SpeakingScreen(
                Modifier.padding(padding), selectedLevel,
                onLevelChange = { selectedLevel = it }
            )
            AppTab.LEARN -> {
                if (selectedLesson != null) {
                    TenseLessonScreen(
                        modifier = Modifier.padding(padding),
                        tense = selectedLesson!!,
                        level = selectedLevel,
                        onLevelChange = { selectedLevel = it },
                        mode = practiceMode,
                        sentenceIndex = sentenceIndex,
                        onModeChange = { practiceMode = it; sentenceIndex = 0 },
                        onNext = {
                            val count = tenseSentencesForLevel(selectedLesson!!, selectedLevel).size
                            sentenceIndex = (sentenceIndex + 1) % count
                        }
                    )
                } else if (selectedTopic == null) {
                    LearnScreen(Modifier.padding(padding)) {
                        selectedTopic = it
                        sentenceIndex = 0
                    }
                } else {
                    TopicScreen(
                        modifier = Modifier.padding(padding),
                        topic = selectedTopic!!,
                        level = selectedLevel,
                        mode = practiceMode,
                        sentenceIndex = sentenceIndex,
                        onModeChange = { practiceMode = it; sentenceIndex = 0 },
                        onNext = { sentenceIndex = (sentenceIndex + 1) % sampleSentences.size },
                        onOpenTense = { item ->
                            if (item.startsWith("CATEGORY:")) selectedTopic = "Tenses: " + item.removePrefix("CATEGORY:")
                            else selectedLesson = item
                            sentenceIndex = 0
                        }
                    )
                }
            }
            AppTab.PROGRESS -> ProgressScreen(Modifier.padding(padding))
            AppTab.SETTINGS -> SettingsScreen(Modifier.padding(padding), darkMode, onDarkModeChange)
        }
    }
}

@Composable
private fun ScreenColumn(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) { content() }
}

@Composable
private fun HomeScreen(modifier: Modifier, onStartToday: () -> Unit, onOpenLearn: () -> Unit) {
    ScreenColumn(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("FLUENT", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text("Speak with confidence.", style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold)
        }
        Card(shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Text("YOUR DAILY PRACTICE", color = Color.White.copy(alpha = 0.78f),
                    fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Text("A little practice.\nA more natural you.", color = Color.White,
                    style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
                    lineHeight = 31.sp)
                Text("Build everyday English, one useful activity at a time.",
                    color = Color.White.copy(alpha = 0.86f))
                Button(onClick = onStartToday, colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White, contentColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(14.dp)) {
                    Text("Start today's practice", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(8.dp)); Text("→")
                }
            }
        }
        SectionHeading("Choose where to begin")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionCard(Modifier.weight(1f), "◖", "Speaking", "Conversations and activities", onStartToday)
            ActionCard(Modifier.weight(1f), "▤", "Learn", "Grammar and sentence building", onOpenLearn)
        }
        SectionHeading("Your learning snapshot")
        InfoCard("Ready when you are", "Your completed lessons, speaking sessions and corrections will appear here.")
        Text("Designed for practical, everyday English.", color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun SpeakingScreen(modifier: Modifier, level: String, onLevelChange: (String) -> Unit) {
    ScreenColumn(modifier) {
        ScreenTitle("Speaking", "Choose your level and practise at your own pace.")
        LevelSelector(level, onLevelChange)
        FeatureRow("◉", "Daily speaking", "A short prompt to help you speak every day.")
        FeatureRow("↔", "Everyday situations", "Practise common real-life conversations.")
        FeatureRow("♫", "Listen and respond", "Listen to a line, then prepare your spoken response.")
        FeatureRow("文", "Marathi to English", "Turn the thoughts you have in Marathi into English.")
        InfoCard("Voice practice is being developed",
            "These activities are currently screen previews. Microphone recognition and spoken feedback are not active yet.")
    }
}

@Composable
private fun LearnScreen(
    modifier: Modifier,
    onTopicClick: (String) -> Unit
) {
    ScreenColumn(modifier) {
        ScreenTitle("Learn", "Build sentences, understand grammar and practise speaking.")
        Text("LEARNING LIBRARY", color = MaterialTheme.colorScheme.primary,
            fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        learningTopics.forEach { (title, description) ->
            ClickableFeatureRow("▤", title, description) { onTopicClick(title) }
        }
        InfoCard("Learn and speak",
            "Every topic is designed to include simple explanations, useful examples and both guided and free speaking practice.")
    }
}

@Composable
private fun TopicScreen(
    modifier: Modifier, topic: String, level: String, mode: PracticeMode,
    sentenceIndex: Int, onModeChange: (PracticeMode) -> Unit, onNext: () -> Unit,
    onOpenTense: (String) -> Unit
) {
    ScreenColumn(modifier) {
        ScreenTitle(topic.removePrefix("Tenses: "), "Learn the pattern, then practise.")
        if (topic != "Tenses" && !topic.startsWith("Tenses: ")) {
            Text("PRACTICE MODE", color = MaterialTheme.colorScheme.primary,
                fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ModeButton("Guided practice", mode == PracticeMode.GUIDED, Modifier.weight(1f)) { onModeChange(PracticeMode.GUIDED) }
                ModeButton("Free practice", mode == PracticeMode.FREE, Modifier.weight(1f)) { onModeChange(PracticeMode.FREE) }
            }
        }
        if (topic == "Tenses") {
            SectionHeading("Choose a tense category")
            listOf(
                "Simple Tenses" to "Simple Present • Simple Past • Simple Future",
                "Continuous Tenses" to "Present Continuous • Past Continuous • Future Continuous",
                "Perfect Tenses" to "Present Perfect • Past Perfect • Future Perfect",
                "Perfect Continuous Tenses" to "Present Perfect Continuous • Past Perfect Continuous • Future Perfect Continuous"
            ).forEach { (category, description) ->
                ClickableFeatureRow("◷", category, description) { onOpenTense("CATEGORY:$category") }
            }
        } else if (topic.startsWith("Tenses: ")) {
            val category = topic.removePrefix("Tenses: ")
            val tenseNames = when (category) {
                "Simple Tenses" -> listOf("Simple Present Tense", "Simple Past Tense", "Simple Future Tense")
                "Continuous Tenses" -> listOf("Present Continuous Tense", "Past Continuous Tense", "Future Continuous Tense")
                "Perfect Tenses" -> listOf("Present Perfect Tense", "Past Perfect Tense", "Future Perfect Tense")
                else -> listOf("Present Perfect Continuous Tense", "Past Perfect Continuous Tense", "Future Perfect Continuous Tense")
            }
            SectionHeading("Choose a tense")
            tenseNames.forEach { tense ->
                ClickableFeatureRow("◷", tense, "Explanation, examples and selectable CEFR practice.") { onOpenTense(tense) }
            }
        } else if (topic == "Vocabulary") {
            SectionHeading("Vocabulary categories")
            listOf("Verbs and verb forms", "Nouns", "Adjectives", "Adverbs", "Prepositions",
                "Conjunctions", "Common expressions", "Phrasal verbs").forEach {
                FeatureRow("Aa", it, "Words, meanings and practical example sentences.")
            }
        } else {
            SectionHeading("What you'll learn")
            Text(topicDescription(topic), color = MaterialTheme.colorScheme.onSurfaceVariant)
            listOf("Affirmative sentences", "Negative sentences", "Yes/No questions",
                "WH questions", "Everyday examples").forEach {
                FeatureRow("✓", it, "Understand the pattern and practise useful examples.")
            }
        }
        if (topic != "Tenses" && !topic.startsWith("Tenses: ")) {
            SectionHeading(if (mode == PracticeMode.GUIDED) "Guided sentence practice" else "Choose a sentence")
            if (mode == PracticeMode.GUIDED) {
                Text("Sentence ${sentenceIndex + 1} of ${sampleSentences.size}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                InfoCard(sampleSentences[sentenceIndex],
                    "Listen to the sentence, repeat it aloud and check the words you said.")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {}, enabled = false, modifier = Modifier.weight(1f)) { Text("Listen") }
                    OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.weight(1f)) { Text("Mic") }
                }
                Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) { Text("Preview next sentence") }
            } else {
                sampleSentences.forEachIndexed { index, sentence ->
                    ClickableFeatureRow("◉", sentence, "Tap to select this sentence for speaking practice.") {}
                }
            }
            InfoCard("Microphone practice is not active yet",
                "The current buttons are visual previews only. We will connect speech recognition and reliable offline support before enabling them.")
    
        }
    }
}

private fun topicDescription(topic: String): String = when (topic) {
    "Sentence structure" -> "Learn how subjects, verbs and objects work together to form clear sentences."
    "Sentence types" -> "Explore simple, compound, complex, conditional, imperative and interrogative sentences."
    "Practical patterns" -> "Practise useful patterns such as can, could, should, would, have to, used to, want to and going to."
    else -> "Learn common patterns with clear explanations and practical examples."
}


private fun tenseSentencesForLevel(tense: String, level: String): List<String> {
    if (tense == "Simple Present Tense") return simplePresentSentencesForLevel(level).take(4)
    val levelExamples = when (level) {
        "A1" -> listOf("I am eating now.", "I have finished my work.", "I have been waiting.", "I visited my friend.", "I was sleeping.", "I had finished my work.", "I had been waiting.", "I will call you.", "I will be working.", "I will have finished by noon.", "I will have been working for two hours.")
        "A2" -> listOf("She is talking to her manager.", "He has already booked the tickets.", "I have been practising English for a week.", "I travelled to Mumbai last week.", "She was preparing dinner at seven.", "I had finished dinner before he arrived.", "She had been working there for a year.", "I will visit my parents tomorrow.", "I will be travelling tomorrow morning.", "I will have completed the work by Friday.", "By June, I will have been working here for a year.")
        "B1" -> listOf("The team is testing the new machine.", "The company has introduced a new process.", "I have been working on this project since Monday.", "I completed the design before the deadline.", "The technicians were repairing the equipment.", "I had submitted the report before the manager arrived.", "The machine had been producing unusual noise.", "I will discuss the proposal with my manager.", "The engineers will be testing the equipment tomorrow.", "The team will have tested the system before delivery.", "The team will have been testing the machine for six hours.")
        "B2" -> listOf("The department is reviewing the revised proposal.", "The new process has reduced production errors.", "The team has been investigating the issue since yesterday.", "The inspection revealed several unexpected defects.", "The technicians were calibrating the equipment when power failed.", "The organisation had completed the assessment before announcing its decision.", "The engineers had been monitoring the vibration for several hours.", "The revised strategy will improve coordination.", "The project team will be assessing the results next week.", "The contractor will have completed installation by month-end.", "The researchers will have been analysing the results for several months.")
        "C1" -> listOf("Researchers are examining how these variables interact.", "The investigation has identified previously overlooked factors.", "The organisation has been implementing structural reforms since January.", "The inquiry exposed weaknesses in oversight procedures.", "The committee was considering alternatives when new evidence emerged.", "The board had approved the framework before objections became public.", "The institution had been experiencing financial pressure for several years.", "The findings will inform subsequent resource-allocation decisions.", "The committee will be examining the recommendations next session.", "The researchers will have completed the analysis by then.", "The institution will have been undergoing restructuring for eighteen months.")
        else -> listOf("The analysis is reassessing assumptions underpinning the current strategy.", "The accumulated evidence has challenged foundational assumptions.", "Researchers have been scrutinising institutional incentives and individual behaviour.", "The investigation revealed inconsistencies that weakened the original hypothesis.", "Scholars were questioning the framework as contradictory evidence accumulated.", "The researchers had formulated the hypothesis before contradictory evidence emerged.", "The discipline had been debating the distinction for several decades.", "The emerging evidence will necessitate a more nuanced interpretation.", "Researchers will be examining the implications as evidence becomes available.", "The study will have evaluated the competing explanations by then.", "Scholars will have been investigating the phenomenon for several decades.")
    }
    val index = when (tense) {
        "Present Continuous Tense" -> 0
        "Present Perfect Tense" -> 1
        "Present Perfect Continuous Tense" -> 2
        "Simple Past Tense" -> 3
        "Past Continuous Tense" -> 4
        "Past Perfect Tense" -> 5
        "Past Perfect Continuous Tense" -> 6
        "Simple Future Tense" -> 7
        "Future Continuous Tense" -> 8
        "Future Perfect Tense" -> 9
        else -> 10
    }
    val first = levelExamples[index]
    val second = when (index) {
        0 -> first.replace("I am", "She is").replace("The team is", "The department is")
        1 -> first.replace("I have", "She has").replace("The company has", "The organisation has")
        2 -> first.replace("I have", "She has").replace("The team has", "The department has")
        3 -> first.replace("I ", "She ").replace("The inspection", "The review")
        4 -> first.replace("I was", "They were").replace("The technicians were", "The engineers were")
        5 -> first.replace("I had", "She had").replace("The board had", "The committee had")
        6 -> first.replace("I had", "She had").replace("The engineers had", "The technicians had")
        7 -> first.replace("I will", "She will").replace("The revised strategy", "The updated strategy")
        8 -> first.replace("I will", "She will").replace("The project team", "The engineering team")
        9 -> first.replace("I will have", "She will have").replace("The contractor", "The supplier")
        else -> first.replace("The researchers", "The research team").replace("Scholars will", "Researchers will")
    }
    return listOf(first, second, levelExamples[(index + 1) % levelExamples.size], levelExamples[(index + 2) % levelExamples.size])
}

private fun tenseTeachingContent(tense: String): Triple<String, String, String> = when (tense) {
    "Simple Present Tense" -> Triple("Use for habits, routines, facts and general truths.", "I / You / We / They + base verb; He / She / It + verb-s/-es.", "I work every day.\nShe works in a bank.\nI do not drink tea.\nDo you speak English?\nWhere does he work?")
    "Present Continuous Tense" -> Triple("Use for actions happening now or around the present time.", "Subject + am / is / are + verb-ing.", "I am studying now.\nShe is cooking dinner.\nThey are not sleeping.\nAre you listening?\nWhat are they doing?")
    "Present Perfect Tense" -> Triple("Use for past actions connected to the present, experiences or recent results.", "Subject + have / has + past participle (V3).", "I have finished my work.\nShe has visited Pune.\nWe have not eaten yet.\nHave you seen this film?\nWhat have you done?")
    "Present Perfect Continuous Tense" -> Triple("Use for an action that started in the past and continues, or has a present result.", "Subject + have / has + been + verb-ing.", "I have been waiting for an hour.\nShe has been studying since morning.\nHe has not been sleeping well.\nHave you been working?\nHow long have they been waiting?")
    "Simple Past Tense" -> Triple("Use for completed actions at a finished time in the past.", "Subject + past form of verb (V2). For negatives and questions, use did + base verb.", "I visited my friend.\nShe cooked dinner.\nI did not call him.\nDid you see her?\nWhere did they go?")
    "Past Continuous Tense" -> Triple("Use for an action in progress at a particular time in the past.", "Subject + was / were + verb-ing.", "I was reading.\nThey were playing.\nShe was not sleeping.\nWere you waiting?\nWhat were you doing?")
    "Past Perfect Tense" -> Triple("Use for an action completed before another past action or time.", "Subject + had + past participle (V3).", "I had finished before noon.\nShe had left early.\nWe had not met before.\nHad you eaten?\nWhy had he left?")
    "Past Perfect Continuous Tense" -> Triple("Use to show how long an action had continued before a point in the past.", "Subject + had been + verb-ing.", "I had been working for hours.\nIt had been raining.\nShe had not been feeling well.\nHad they been waiting?\nHow long had you been studying?")
    "Simple Future Tense" -> Triple("Use for predictions, promises, quick decisions and future actions.", "Subject + will + base verb. Going to is also common for plans and intentions.", "I will call you.\nShe will arrive tomorrow.\nWe will not be late.\nWill you help me?\nWhen will they come?")
    "Future Continuous Tense" -> Triple("Use for an action that will be in progress at a particular future time.", "Subject + will be + verb-ing.", "I will be working at ten.\nThey will be travelling.\nShe will not be sleeping.\nWill you be waiting?\nWhat will you be doing?")
    "Future Perfect Tense" -> Triple("Use for an action that will be completed before a particular future time.", "Subject + will have + past participle (V3).", "I will have finished by noon.\nShe will have arrived by then.\nWe will not have completed it.\nWill you have eaten?\nWhen will they have finished?")
    else -> Triple("Use to emphasise the duration of an action up to a particular future time.", "Subject + will have been + verb-ing.", "I will have been working for two hours.\nShe will have been studying all day.\nThey will not have been waiting long.\nWill you have been working?\nHow long will it have been raining?")
}

@Composable
private fun TenseLessonScreen(
    modifier: Modifier,
    tense: String,
    level: String,
    onLevelChange: (String) -> Unit,
    mode: PracticeMode,
    sentenceIndex: Int,
    onModeChange: (PracticeMode) -> Unit,
    onNext: () -> Unit
) {
    val sentences = tenseSentencesForLevel(tense, level)
    val safeIndex = sentenceIndex.coerceIn(0, sentences.lastIndex)
    var autoAdvance by remember(tense, level) { mutableStateOf(false) }
    LaunchedEffect(autoAdvance) {
        if (autoAdvance) {
            delay(1100)
            onNext()
            autoAdvance = false
        }
    }
    val (usage, pattern, examples) = tenseTeachingContent(tense)
    val levelGuidance = when (level) {
        "A1" -> "Practise short, familiar sentences about daily life."
        "A2" -> "Practise common situations, routines and simple details."
        "B1" -> "Use this tense to describe everyday events, work and experiences."
        "B2" -> "Build more precise sentences and explain events and processes clearly."
        "C1" -> "Practise nuanced statements and communicate complex ideas accurately."
        else -> "Work with precise, abstract and academic ideas while maintaining grammatical accuracy."
    }
    ScreenColumn(modifier) {
        ScreenTitle(tense, usage)
        SectionHeading("Choose your English level")
        LevelSelector(level, onLevelChange)
        InfoCard(level + " practice focus", levelGuidance)
        InfoCard("Basic sentence pattern", pattern)
        SectionHeading("Examples")
        InfoCard("Affirmative, negative and questions", examples)
        SectionHeading("Speaking practice")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ModeButton("Guided practice", mode == PracticeMode.GUIDED, Modifier.weight(1f)) { onModeChange(PracticeMode.GUIDED) }
            ModeButton("Free practice", mode == PracticeMode.FREE, Modifier.weight(1f)) { onModeChange(PracticeMode.FREE) }
        }
        if (mode == PracticeMode.GUIDED) {
            Text("Sentence " + (safeIndex + 1) + " of " + sentences.size, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            InfoCard(sentences[safeIndex], "Listen to the sentence, then repeat it using the microphone.")
            VoicePracticeControls(sentences[safeIndex], onAccepted = { autoAdvance = true })
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) { Text("Next sentence") }
        } else {
            sentences.forEachIndexed { index, sentence ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoCard((index + 1).toString() + ". " + sentence, "Practise this sentence whenever you like.")
                    VoicePracticeControls(sentence)
                }
            }
        }
        Text("Speech recognition checks the words it hears. It does not provide a complete pronunciation score.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun VoicePracticeControls(sentence: String, onAccepted: (() -> Unit)? = null) {
    val context = LocalContext.current
    var status by remember(sentence) { mutableStateOf("Ready") }
    var recognisedText by remember(sentence) { mutableStateOf("") }
    var feedback by remember(sentence) { mutableStateOf<Pair<Boolean, String>?>(null) }
    var ttsReady by remember { mutableStateOf(false) }
    val isListeningState = remember(sentence) { mutableStateOf(false) }
    val speechRecognizerState = remember { mutableStateOf<SpeechRecognizer?>(null) }
    val mistakeStore = remember(context) { MistakeStore(context) }
    val saveScope = rememberCoroutineScope()

    val textToSpeech = remember {
        TextToSpeech(context) { result ->
            ttsReady = result == TextToSpeech.SUCCESS
        }
    }

    DisposableEffect(textToSpeech) {
        onDispose {
            textToSpeech.stop()
            textToSpeech.shutdown()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            speechRecognizerState.value?.destroy()
            speechRecognizerState.value = null
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            isListeningState.value = true
            startOnDeviceRecognition(
                context = context,
                sentence = sentence,
                recognizerState = speechRecognizerState,
                isListeningState = isListeningState,
                onStatus = { status = it },
                onTranscript = {
                    recognisedText = it
                    val result = evaluateSentenceMatch(sentence, it)
                    feedback = result
                    triggerPracticeHaptic(context, result.first)
                    status = if (result.first) "Sentence matched." else "Check the word differences below."
                    if (result.first) onAccepted?.invoke()
                    else saveScope.launch(Dispatchers.IO) { mistakeStore.saveIncorrect(sentence, it, result.second) }
                }
            )
        } else {
            status = "Microphone permission was not granted."
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = {
                if (ttsReady) {
                    textToSpeech.language = Locale.forLanguageTag("en-IN")
                    textToSpeech.setSpeechRate(0.88f)
                    textToSpeech.speak(sentence, TextToSpeech.QUEUE_FLUSH, null, "fluent_sentence")
                    status = "Playing sentence…"
                } else {
                    status = "English voice is not ready. Check your phone's Text-to-Speech settings."
                }
            },
            modifier = Modifier.weight(1f)
        ) {
            Text("🔊 Listen")
        }
        Button(
            onClick = {
                if (isListeningState.value) {
                    isListeningState.value = false
                    status = "Stopping microphone…"
                    try {
                        speechRecognizerState.value?.stopListening()
                    } catch (_: Exception) {
                        status = "Microphone stopped. Tap Start speaking to try again."
                    }
                } else {
                    val permission = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.RECORD_AUDIO
                    )
                    if (permission == PackageManager.PERMISSION_GRANTED) {
                        isListeningState.value = true
                        startOnDeviceRecognition(
                            context = context,
                            sentence = sentence,
                            recognizerState = speechRecognizerState,
                            isListeningState = isListeningState,
                            onStatus = { status = it },
                            onTranscript = {
                                recognisedText = it
                                val result = evaluateSentenceMatch(sentence, it)
                                feedback = result
                                status = if (result.first) "Sentence matched." else "Check the word differences below."
                                if (result.first) onAccepted?.invoke()
                                else saveScope.launch(Dispatchers.IO) { mistakeStore.saveIncorrect(sentence, it, result.second) }
                            }
                        )
                    } else {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isListeningState.value) Color(0xFFC62828) else MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.weight(1f)
        ) {
            Text(if (isListeningState.value) "■ Stop speaking" else "🎙 Start speaking")
        }
    }

    Text(status, color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodySmall)
    if (recognisedText.isNotBlank()) {
        InfoCard("Phone recognised", recognisedText)
    }
    feedback?.let { result ->
        InfoCard(
            if (result.first) "Correct! Well done." else "Not an exact match",
            result.second,
            isIncorrect = !result.first,
            isCorrect = result.first
        )
    }
}


private fun triggerPracticeHaptic(context: android.content.Context, isCorrect: Boolean) {
    val vibrator = context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as? Vibrator ?: return
    if (!vibrator.hasVibrator()) return
    val effect = if (isCorrect) {
        // A light, positive tick for a correct answer.
        VibrationEffect.createOneShot(45, 90)
    } else {
        // Two short pulses make an incorrect answer noticeable without being harsh.
        VibrationEffect.createWaveform(longArrayOf(0, 75, 55, 115), -1)
    }
    vibrator.vibrate(effect)
}

private fun evaluateSentenceMatch(target: String, spoken: String): Pair<Boolean, String> {
    val numberWords = mapOf(
        "zero" to "0", "oh" to "0", "one" to "1", "two" to "2",
        "three" to "3", "four" to "4", "five" to "5", "six" to "6",
        "seven" to "7", "eight" to "8", "nine" to "9", "ten" to "10",
        "eleven" to "11", "twelve" to "12", "thirteen" to "13",
        "fourteen" to "14", "fifteen" to "15", "sixteen" to "16",
        "seventeen" to "17", "eighteen" to "18", "nineteen" to "19",
        "twenty" to "20", "thirty" to "30", "forty" to "40",
        "fifty" to "50", "sixty" to "60", "seventy" to "70",
        "eighty" to "80", "ninety" to "90"
    )

    fun words(value: String): List<String> {
        val normalized = value.lowercase(Locale.ROOT)
            .replace(Regex("\\b(\\d{1,2}):00\\b")) { match -> match.groupValues[1] }
            .replace(Regex("[^\\p{L}\\p{N}']+"), " ")
            .trim()
        if (normalized.isEmpty()) return emptyList()
        return normalized.split(Regex("\\s+")).filter { it.isNotBlank() }
            .map { token -> numberWords[token] ?: token }
    }

    val expected = words(target)
    val actual = words(spoken)
    if (expected == actual) return true to "You said the sentence correctly."

    val dp = Array(expected.size + 1) { IntArray(actual.size + 1) }
    for (i in 0..expected.size) dp[i][0] = i
    for (j in 0..actual.size) dp[0][j] = j
    for (i in 1..expected.size) {
        for (j in 1..actual.size) {
            val cost = if (expected[i - 1] == actual[j - 1]) 0 else 1
            dp[i][j] = minOf(
                dp[i - 1][j] + 1,
                dp[i][j - 1] + 1,
                dp[i - 1][j - 1] + cost
            )
        }
    }

    val differences = mutableListOf<String>()
    var i = expected.size
    var j = actual.size
    while (i > 0 || j > 0) {
        if (i > 0 && j > 0 && expected[i - 1] == actual[j - 1] &&
            dp[i][j] == dp[i - 1][j - 1]) {
            i--; j--
        } else if (i > 0 && j > 0 && dp[i][j] == dp[i - 1][j - 1] + 1) {
            differences.add("You said '${actual[j - 1]}'; expected '${expected[i - 1]}'.")
            i--; j--
        } else if (i > 0 && dp[i][j] == dp[i - 1][j] + 1) {
            differences.add("Missing word: '${expected[i - 1]}'.")
            i--
        } else {
            differences.add("Extra word: '${actual[j - 1]}'.")
            j--
        }
    }
    val detail = differences.asReversed().joinToString("\n")
    return false to "$detail\n\nTarget: $target"
}

private fun startOnDeviceRecognition(
    context: android.content.Context,
    sentence: String,
    recognizerState: androidx.compose.runtime.MutableState<SpeechRecognizer?>,
    isListeningState: androidx.compose.runtime.MutableState<Boolean>,
    onStatus: (String) -> Unit,
    onTranscript: (String) -> Unit
) {
    if (!SpeechRecognizer.isRecognitionAvailable(context)) {
        isListeningState.value = false
        onStatus("No speech recognition service is available on this phone.")
        return
    }

    try {
        recognizerState.value?.cancel()
        recognizerState.value?.destroy()
        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        recognizerState.value = recognizer
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { isListeningState.value = true; onStatus("Listening… Speak now.") }
            override fun onBeginningOfSpeech() { isListeningState.value = true; onStatus("Hearing your voice…") }
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListeningState.value = false; onStatus("Processing your speech…") }
            override fun onError(error: Int) {
                isListeningState.value = false
                onStatus(when (error) {
                    ERROR_AUDIO -> "Audio recording error. Please try again."
                    ERROR_CLIENT -> "Recognition was cancelled. Please try again."
                    ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required."
                    ERROR_NETWORK, ERROR_NETWORK_TIMEOUT, ERROR_SERVER -> "Speech recognition could not complete. Please try again."
                    ERROR_NO_MATCH -> "I couldn't recognise the sentence. Please speak clearly and try again."
                    ERROR_RECOGNIZER_BUSY -> "The microphone is busy. Please wait and try again."
                    ERROR_SPEECH_TIMEOUT -> "I didn't hear anything. Tap Speak and try again."
                    ERROR_LANGUAGE_NOT_SUPPORTED -> "English recognition is not supported by the selected speech service."
                    else -> "Speech recognition failed. Please try again."
                })
            }
            override fun onResults(results: Bundle?) {
                isListeningState.value = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val transcript = matches?.firstOrNull().orEmpty()
                if (transcript.isNotBlank()) {
                    onTranscript(transcript)

                } else {
                    onStatus("No words were recognised. Please try again.")
                }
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
        onStatus("Preparing microphone…")
        Handler(Looper.getMainLooper()).postDelayed({
            if (recognizerState.value === recognizer && isListeningState.value) recognizer.startListening(intent)
        }, 350)
    } catch (exception: Exception) {
        isListeningState.value = false
        onStatus("Could not start speech recognition: ${exception.localizedMessage ?: "unknown error"}")
    }
}

@Composable
private fun LevelSelector(level: String, onLevelChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("YOUR ENGLISH LEVEL", fontSize = 11.sp, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            cefrLevels.forEach { item ->
                if (item == level) {
                    Button(onClick = { onLevelChange(item) }, contentPadding =
                        androidx.compose.foundation.layout.PaddingValues(horizontal = 11.dp, vertical = 8.dp)) {
                        Text(item, fontSize = 12.sp)
                    }
                } else {
                    OutlinedButton(onClick = { onLevelChange(item) }, contentPadding =
                        androidx.compose.foundation.layout.PaddingValues(horizontal = 11.dp, vertical = 8.dp)) {
                        Text(item, fontSize = 12.sp)
                    }
                }
            }
        }
        Text("You can choose any level at any time. No levels are locked.",
            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ModeButton(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    if (selected) Button(onClick = onClick, modifier = modifier) { Text(label, fontSize = 12.sp) }
    else OutlinedButton(onClick = onClick, modifier = modifier) { Text(label, fontSize = 12.sp) }
}

@Composable
private fun ActionCard(modifier: Modifier, symbol: String, title: String, subtitle: String, onClick: () -> Unit) {
    Card(modifier = modifier, onClick = onClick, shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(symbol, color = MaterialTheme.colorScheme.primary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(title, fontWeight = FontWeight.Bold)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ClickableFeatureRow(symbol: String, title: String, description: String, onClick: () -> Unit) {
    Card(onClick = onClick, shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        FeatureRowContent(symbol, title, description)
    }
}

@Composable
private fun FeatureRow(symbol: String, title: String, description: String) {
    Card(shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        FeatureRowContent(symbol, title, description)
    }
}

@Composable
private fun FeatureRowContent(symbol: String, title: String, description: String) {
    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp))
            .background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
            Text(symbol, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = Color(0xFF202124))
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        }
        Text("›", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 24.sp)
    }
}

@Composable
private fun InfoCard(title: String, description: String, isIncorrect: Boolean = false, isCorrect: Boolean = false) {
    val cardColor = when {
        isIncorrect -> Color(0xFFFFE4E1)
        isCorrect -> Color(0xFFE2F3E7)
        else -> MaterialTheme.colorScheme.surface
    }
    Card(shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(description, color = Color(0xFF202124))
        }
    }
}

@Composable
private fun SectionHeading(title: String) {
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@Composable
private fun ScreenTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ProgressScreen(modifier: Modifier) {
    val context = LocalContext.current
    val store = remember(context) { MistakeStore(context) }
    val scope = rememberCoroutineScope()
    var showCompleted by rememberSaveable { mutableStateOf(false) }
    var refreshKey by remember { mutableIntStateOf(0) }
    var mistakes by remember { mutableStateOf<List<SavedMistake>>(emptyList()) }
    var selectedMistakeId by rememberSaveable { mutableStateOf<Long?>(null) }

    LaunchedEffect(refreshKey, showCompleted) {
        mistakes = withContext(Dispatchers.IO) {
            if (showCompleted) store.getCompleted() else store.getActive()
        }
        if (selectedMistakeId != null && mistakes.none { it.id == selectedMistakeId }) {
            selectedMistakeId = null
        }
    }

    ScreenColumn(modifier) {
        ScreenTitle("Your progress", "Review mistakes and see how much you have improved.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ModeButton("Mistake Book", !showCompleted, Modifier.weight(1f)) {
                showCompleted = false
                selectedMistakeId = null
            }
            ModeButton("Completed", showCompleted, Modifier.weight(1f)) {
                showCompleted = true
                selectedMistakeId = null
            }
        }
        if (mistakes.isEmpty()) {
            InfoCard(
                if (showCompleted) "Nothing completed yet" else "Your Mistake Book is empty",
                if (showCompleted) "Mistakes you successfully correct will appear here."
                else "When you make a mistake during speaking practice, Fluent will save it here automatically."
            )
        } else {
            Text(
                if (showCompleted) "${mistakes.size} corrected sentence(s)" else "${mistakes.size} sentence(s) to practise",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
            mistakes.forEach { item ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Target sentence", fontWeight = FontWeight.SemiBold)
                        Text(item.target)
                        Text("You said", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.error)
                        Text(item.spoken)
                        if (showCompleted) {
                            Text("Successfully corrected", color = Color(0xFF2E7D32), style = MaterialTheme.typography.bodySmall)
                        } else {
                            OutlinedButton(
                                onClick = { selectedMistakeId = if (selectedMistakeId == item.id) null else item.id },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (selectedMistakeId == item.id) "Close practice" else "Practise this sentence")
                            }
                            if (selectedMistakeId == item.id) {
                                Text("Listen to the target, then repeat it.", style = MaterialTheme.typography.bodySmall)
                                VoicePracticeControls(item.target, onAccepted = {
                                    scope.launch {
                                        withContext(Dispatchers.IO) { store.markCorrected(item.id) }
                                        selectedMistakeId = null
                                        refreshKey++
                                    }
                                })
                            }
                        }
                    }
                }
            }
        }
        Text(
            "A sentence leaves the active Mistake Book only after speech recognition matches the target sentence.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun SettingsScreen(modifier: Modifier, darkMode: Boolean, onDarkModeChange: (Boolean) -> Unit) {
    ScreenColumn(modifier) {
        ScreenTitle("Settings", "Make Fluent comfortable for your learning.")
        Card(shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Row(Modifier.fillMaxWidth().padding(18.dp), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Dark theme", fontWeight = FontWeight.SemiBold)
                    Text("Use a darker appearance", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
                Switch(checked = darkMode, onCheckedChange = onDarkModeChange)
            }
        }
        FeatureRow("↓", "Offline content", "Manage downloaded lessons and audio.")
        FeatureRow("ⓘ", "About Fluent", "Everyday English practice, designed to work offline.")
    }
}
 }1")
            .replace(Regex("[^\\p{L}\\p{N}']+"), " ")
            .trim()
        if (normalized.isEmpty()) return emptyList()
        return normalized.split(Regex("\\s+")).filter { it.isNotBlank() }
            .map { token -> numberWords[token] ?: token }
    }

    val expected = words(target)
    val actual = words(spoken)
    if (expected == actual) return true to "You said the sentence correctly."

    val dp = Array(expected.size + 1) { IntArray(actual.size + 1) }
    for (i in 0..expected.size) dp[i][0] = i
    for (j in 0..actual.size) dp[0][j] = j
    for (i in 1..expected.size) {
        for (j in 1..actual.size) {
            val cost = if (expected[i - 1] == actual[j - 1]) 0 else 1
            dp[i][j] = minOf(
                dp[i - 1][j] + 1,
                dp[i][j - 1] + 1,
                dp[i - 1][j - 1] + cost
            )
        }
    }

    val differences = mutableListOf<String>()
    var i = expected.size
    var j = actual.size
    while (i > 0 || j > 0) {
        if (i > 0 && j > 0 && expected[i - 1] == actual[j - 1] &&
            dp[i][j] == dp[i - 1][j - 1]) {
            i--; j--
        } else if (i > 0 && j > 0 && dp[i][j] == dp[i - 1][j - 1] + 1) {
            differences.add("You said '${actual[j - 1]}'; expected '${expected[i - 1]}'.")
            i--; j--
        } else if (i > 0 && dp[i][j] == dp[i - 1][j] + 1) {
            differences.add("Missing word: '${expected[i - 1]}'.")
            i--
        } else {
            differences.add("Extra word: '${actual[j - 1]}'.")
            j--
        }
    }
    val detail = differences.asReversed().joinToString("\n")
    return false to "$detail\n\nTarget: $target"
}

private fun startOnDeviceRecognition(
    context: android.content.Context,
    sentence: String,
    recognizerState: androidx.compose.runtime.MutableState<SpeechRecognizer?>,
    isListeningState: androidx.compose.runtime.MutableState<Boolean>,
    onStatus: (String) -> Unit,
    onTranscript: (String) -> Unit
) {
    if (!SpeechRecognizer.isRecognitionAvailable(context)) {
        isListeningState.value = false
        onStatus("No speech recognition service is available on this phone.")
        return
    }

    try {
        recognizerState.value?.cancel()
        recognizerState.value?.destroy()
        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        recognizerState.value = recognizer
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { isListeningState.value = true; onStatus("Listening… Speak now.") }
            override fun onBeginningOfSpeech() { isListeningState.value = true; onStatus("Hearing your voice…") }
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListeningState.value = false; onStatus("Processing your speech…") }
            override fun onError(error: Int) {
                isListeningState.value = false
                onStatus(when (error) {
                    ERROR_AUDIO -> "Audio recording error. Please try again."
                    ERROR_CLIENT -> "Recognition was cancelled. Please try again."
                    ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required."
                    ERROR_NETWORK, ERROR_NETWORK_TIMEOUT, ERROR_SERVER -> "Speech recognition could not complete. Please try again."
                    ERROR_NO_MATCH -> "I couldn't recognise the sentence. Please speak clearly and try again."
                    ERROR_RECOGNIZER_BUSY -> "The microphone is busy. Please wait and try again."
                    ERROR_SPEECH_TIMEOUT -> "I didn't hear anything. Tap Speak and try again."
                    ERROR_LANGUAGE_NOT_SUPPORTED -> "English recognition is not supported by the selected speech service."
                    else -> "Speech recognition failed. Please try again."
                })
            }
            override fun onResults(results: Bundle?) {
                isListeningState.value = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val transcript = matches?.firstOrNull().orEmpty()
                if (transcript.isNotBlank()) {
                    onTranscript(transcript)

                } else {
                    onStatus("No words were recognised. Please try again.")
                }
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
        onStatus("Preparing microphone…")
        Handler(Looper.getMainLooper()).postDelayed({
            if (recognizerState.value === recognizer && isListeningState.value) recognizer.startListening(intent)
        }, 350)
    } catch (exception: Exception) {
        isListeningState.value = false
        onStatus("Could not start speech recognition: ${exception.localizedMessage ?: "unknown error"}")
    }
}

@Composable
private fun LevelSelector(level: String, onLevelChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("YOUR ENGLISH LEVEL", fontSize = 11.sp, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            cefrLevels.forEach { item ->
                if (item == level) {
                    Button(onClick = { onLevelChange(item) }, contentPadding =
                        androidx.compose.foundation.layout.PaddingValues(horizontal = 11.dp, vertical = 8.dp)) {
                        Text(item, fontSize = 12.sp)
                    }
                } else {
                    OutlinedButton(onClick = { onLevelChange(item) }, contentPadding =
                        androidx.compose.foundation.layout.PaddingValues(horizontal = 11.dp, vertical = 8.dp)) {
                        Text(item, fontSize = 12.sp)
                    }
                }
            }
        }
        Text("You can choose any level at any time. No levels are locked.",
            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ModeButton(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    if (selected) Button(onClick = onClick, modifier = modifier) { Text(label, fontSize = 12.sp) }
    else OutlinedButton(onClick = onClick, modifier = modifier) { Text(label, fontSize = 12.sp) }
}

@Composable
private fun ActionCard(modifier: Modifier, symbol: String, title: String, subtitle: String, onClick: () -> Unit) {
    Card(modifier = modifier, onClick = onClick, shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(symbol, color = MaterialTheme.colorScheme.primary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(title, fontWeight = FontWeight.Bold)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ClickableFeatureRow(symbol: String, title: String, description: String, onClick: () -> Unit) {
    Card(onClick = onClick, shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        FeatureRowContent(symbol, title, description)
    }
}

@Composable
private fun FeatureRow(symbol: String, title: String, description: String) {
    Card(shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        FeatureRowContent(symbol, title, description)
    }
}

@Composable
private fun FeatureRowContent(symbol: String, title: String, description: String) {
    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp))
            .background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
            Text(symbol, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = Color(0xFF202124))
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        }
        Text("›", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 24.sp)
    }
}

@Composable
private fun InfoCard(title: String, description: String, isIncorrect: Boolean = false, isCorrect: Boolean = false) {
    val cardColor = when {
        isIncorrect -> Color(0xFFFFE4E1)
        isCorrect -> Color(0xFFE2F3E7)
        else -> MaterialTheme.colorScheme.surface
    }
    Card(shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(description, color = Color(0xFF202124))
        }
    }
}

@Composable
private fun SectionHeading(title: String) {
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@Composable
private fun ScreenTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ProgressScreen(modifier: Modifier) {
    val context = LocalContext.current
    val store = remember(context) { MistakeStore(context) }
    val scope = rememberCoroutineScope()
    var showCompleted by rememberSaveable { mutableStateOf(false) }
    var refreshKey by remember { mutableIntStateOf(0) }
    var mistakes by remember { mutableStateOf<List<SavedMistake>>(emptyList()) }
    var selectedMistakeId by rememberSaveable { mutableStateOf<Long?>(null) }

    LaunchedEffect(refreshKey, showCompleted) {
        mistakes = withContext(Dispatchers.IO) {
            if (showCompleted) store.getCompleted() else store.getActive()
        }
        if (selectedMistakeId != null && mistakes.none { it.id == selectedMistakeId }) {
            selectedMistakeId = null
        }
    }

    ScreenColumn(modifier) {
        ScreenTitle("Your progress", "Review mistakes and see how much you have improved.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ModeButton("Mistake Book", !showCompleted, Modifier.weight(1f)) {
                showCompleted = false
                selectedMistakeId = null
            }
            ModeButton("Completed", showCompleted, Modifier.weight(1f)) {
                showCompleted = true
                selectedMistakeId = null
            }
        }
        if (mistakes.isEmpty()) {
            InfoCard(
                if (showCompleted) "Nothing completed yet" else "Your Mistake Book is empty",
                if (showCompleted) "Mistakes you successfully correct will appear here."
                else "When you make a mistake during speaking practice, Fluent will save it here automatically."
            )
        } else {
            Text(
                if (showCompleted) "${mistakes.size} corrected sentence(s)" else "${mistakes.size} sentence(s) to practise",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
            mistakes.forEach { item ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Target sentence", fontWeight = FontWeight.SemiBold)
                        Text(item.target)
                        Text("You said", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.error)
                        Text(item.spoken)
                        if (showCompleted) {
                            Text("Successfully corrected", color = Color(0xFF2E7D32), style = MaterialTheme.typography.bodySmall)
                        } else {
                            OutlinedButton(
                                onClick = { selectedMistakeId = if (selectedMistakeId == item.id) null else item.id },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (selectedMistakeId == item.id) "Close practice" else "Practise this sentence")
                            }
                            if (selectedMistakeId == item.id) {
                                Text("Listen to the target, then repeat it.", style = MaterialTheme.typography.bodySmall)
                                VoicePracticeControls(item.target, onAccepted = {
                                    scope.launch {
                                        withContext(Dispatchers.IO) { store.markCorrected(item.id) }
                                        selectedMistakeId = null
                                        refreshKey++
                                    }
                                })
                            }
                        }
                    }
                }
            }
        }
        Text(
            "A sentence leaves the active Mistake Book only after speech recognition matches the target sentence.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun SettingsScreen(modifier: Modifier, darkMode: Boolean, onDarkModeChange: (Boolean) -> Unit) {
    ScreenColumn(modifier) {
        ScreenTitle("Settings", "Make Fluent comfortable for your learning.")
        Card(shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Row(Modifier.fillMaxWidth().padding(18.dp), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Dark theme", fontWeight = FontWeight.SemiBold)
                    Text("Use a darker appearance", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
                Switch(checked = darkMode, onCheckedChange = onDarkModeChange)
            }
        }
        FeatureRow("↓", "Offline content", "Manage downloaded lessons and audio.")
        FeatureRow("ⓘ", "About Fluent", "Everyday English practice, designed to work offline.")
    }
}
