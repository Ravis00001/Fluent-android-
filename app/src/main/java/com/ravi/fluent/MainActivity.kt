package com.ravi.fluent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
                    SimplePresentLessonScreen(
                        modifier = Modifier.padding(padding),
                        level = selectedLevel,
                        mode = practiceMode,
                        sentenceIndex = sentenceIndex,
                        onModeChange = { practiceMode = it; sentenceIndex = 0 },
                        onNext = { sentenceIndex = (sentenceIndex + 1) % simplePresentSentencesForLevel(selectedLevel).size }
                    )
                } else if (selectedTopic == null) {
                    LearnScreen(Modifier.padding(padding), selectedLevel, { selectedLevel = it }) {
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
                        onOpenSimplePresent = { selectedLesson = "Simple Present Tense"; sentenceIndex = 0 }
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
    modifier: Modifier, level: String, onLevelChange: (String) -> Unit,
    onTopicClick: (String) -> Unit
) {
    ScreenColumn(modifier) {
        ScreenTitle("Learn", "Build sentences, understand grammar and practise speaking.")
        LevelSelector(level, onLevelChange)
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
    onOpenSimplePresent: () -> Unit
) {
    ScreenColumn(modifier) {
        ScreenTitle(topic, "$level level • Learn the pattern, then practise.")
        Text("PRACTICE MODE", color = MaterialTheme.colorScheme.primary,
            fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ModeButton("Guided practice", mode == PracticeMode.GUIDED, Modifier.weight(1f)) { onModeChange(PracticeMode.GUIDED) }
            ModeButton("Free practice", mode == PracticeMode.FREE, Modifier.weight(1f)) { onModeChange(PracticeMode.FREE) }
        }
        if (topic == "Tenses") {
            SectionHeading("Choose a tense")
            ClickableFeatureRow("◷", "Simple Present Tense", "Affirmative • Negative • Yes/No questions • WH questions", onOpenSimplePresent)
            ClickableFeatureRow("◷", "Past tense", "Simple past and other commonly used past forms") {}
            ClickableFeatureRow("◷", "Future tense", "Ways to talk about plans, decisions and the future") {}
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

private fun topicDescription(topic: String): String = when (topic) {
    "Sentence structure" -> "Learn how subjects, verbs and objects work together to form clear sentences."
    "Sentence types" -> "Explore simple, compound, complex, conditional, imperative and interrogative sentences."
    "Practical patterns" -> "Practise useful patterns such as can, could, should, would, have to, used to, want to and going to."
    else -> "Learn common patterns with clear explanations and practical examples."
}


@Composable
private fun SimplePresentLessonScreen(
    modifier: Modifier,
    level: String,
    mode: PracticeMode,
    sentenceIndex: Int,
    onModeChange: (PracticeMode) -> Unit,
    onNext: () -> Unit
) {
    val sentences = simplePresentSentencesForLevel(level)
    val levelGuidance = when (level) {
        "A1" -> "Start with short, common sentences about yourself, your family and daily life."
        "A2" -> "Practise routines, frequency words and familiar everyday situations."
        "B1" -> "Use the tense to describe work, habits, processes and general facts with more detail."
        "B2" -> "Build more precise sentences and explain processes, policies and general observations."
        "C1" -> "Practise formal, nuanced statements and explain complex ideas clearly."
        else -> "Work with precise, academic and abstract statements while maintaining grammatical accuracy."
    }
    ScreenColumn(modifier) {
        ScreenTitle("Simple Present Tense • $level", "Use it for habits, routines, facts and things that are generally true.")
        InfoCard("$level practice focus", levelGuidance)
        InfoCard("Basic pattern", "I / You / We / They + base verb\nHe / She / It + verb-s or verb-es")
        SectionHeading("1. Affirmative sentences")
        InfoCard("How to form it", "Use the base verb with I, you, we and they. Add -s or -es with he, she and it.\n\nI work every day.\nShe works in a bank.\nThey play cricket on Sundays.")
        SectionHeading("2. Negative sentences")
        InfoCard("How to form it", "Use do not (don't) with I, you, we and they. Use does not (doesn't) with he, she and it. Use the base verb after does.\n\nI don't drink tea.\nHe doesn't drive a car.")
        SectionHeading("3. Yes/No questions")
        InfoCard("How to form it", "Do + I/you/we/they + base verb?\nDoes + he/she/it + base verb?\n\nDo you speak English?\nDoes she live here?")
        SectionHeading("4. WH questions")
        InfoCard("How to form it", "WH word + do/does + subject + base verb?\n\nWhere do you work?\nWhat time does he wake up?")
        SectionHeading("5. Everyday sentences")
        InfoCard("Useful examples", "I usually have breakfast at home.\nMy office starts at nine.\nShe goes to work by bus.\nWe visit our family on weekends.")
        SectionHeading("Speaking practice")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ModeButton("Guided practice", mode == PracticeMode.GUIDED, Modifier.weight(1f)) { onModeChange(PracticeMode.GUIDED) }
            ModeButton("Free practice", mode == PracticeMode.FREE, Modifier.weight(1f)) { onModeChange(PracticeMode.FREE) }
        }
        if (mode == PracticeMode.GUIDED) {
            Text("Sentence ${sentenceIndex + 1} of ${sentences.size}",
                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            InfoCard(sentences[sentenceIndex], "Read the sentence aloud. Audio playback and microphone checking will be connected in a later step.")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {}, enabled = false, modifier = Modifier.weight(1f)) { Text("Listen") }
                OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.weight(1f)) { Text("Mic") }
            }
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) { Text("Next sentence") }
        } else {
            sentences.forEachIndexed { index, sentence ->
                InfoCard("${index + 1}. $sentence", "Choose any sentence to practise. Microphone practice will be enabled after speech recognition is implemented.")
            }
        }
        Text("Note: Speech-to-text can compare the words recognised by the phone. It does not, by itself, measure pronunciation accurately.",
            color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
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
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        }
        Text("›", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 24.sp)
    }
}

@Composable
private fun InfoCard(title: String, description: String) {
    Card(shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    ScreenColumn(modifier) {
        ScreenTitle("Your progress", "Your learning history will grow with every practice.")
        InfoCard("A fresh start", "Complete a lesson or speaking activity and your results will appear here.")
        FeatureRow("✓", "Practice history", "Review completed activities.")
        FeatureRow("✎", "My corrections", "Keep useful corrections together for revision.")
        FeatureRow("↻", "Revision", "Return to words and sentences you have practised.")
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
