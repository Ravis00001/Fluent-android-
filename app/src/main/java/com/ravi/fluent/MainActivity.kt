package com.ravi.fluent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ravi.fluent.ui.theme.FluentTheme

private enum class MainTab(val label: String, val mark: String) {
    CONVERSATIONS("Conversations", "◉"), SENTENCES("Sentences", "≡"), WORDS("Words", "Aa")
}
private data class Topic(val name: String, val description: String, val subtopics: List<String>)
private fun topic(name: String, description: String, vararg subs: String) = Topic(name, description, subs.toList())

private val conversations = listOf(
 topic("Office & workplace","Everyday communication at work","Talking to colleagues","Speaking to your manager","Asking for help","Giving updates","Explaining a problem","Deadlines and priorities","Office administration","Workplace small talk","First day at work","Handovers"),
 topic("Meetings & discussions","Participating clearly and confidently","Starting a meeting","Sharing opinions","Agreeing and disagreeing","Asking questions","Clarifying a point","Making suggestions","Presenting an idea","Summarising decisions","Interrupting politely","Following up"),
 topic("Interviews & career","Professional and career-related situations","Job interview","Introducing yourself","Describing experience","Discussing salary","Asking about a job","Resignation","Performance review","Career planning"),
 topic("Market & shopping","Buying and comparing products","Local market","Grocery store","Asking the price","Bargaining politely","Returning an item","Exchanging a product","Recommendations","Making a payment"),
 topic("Showroom & retail","Shopping for specific products","Electronics showroom","Mobile phone shop","Furniture showroom","Clothing store","Vehicle showroom","Asking about features","Comparing models","Warranty and service","Placing an order"),
 topic("Food & hospitality","Restaurants, cafés and accommodation","Restaurant","Café","Ordering food","Making a reservation","Hotel check-in","Room service","Complaints and requests"),
 topic("Travel & transport","Getting around and planning journeys","Railway station","Airport","Booking tickets","Asking for directions","Taxi and auto-rickshaw","Bus travel","Travel delays","Accommodation"),
 topic("Public services","Common service-provider interactions","Bank","ATM","Post office","Government office","Police station","Hospital","Pharmacy","Appointments"),
 topic("Home & family","Daily conversations with familiar people","Daily routine","Household tasks","Family plans","Making arrangements","Guests and visitors","Neighbours","Asking for a favour"),
 topic("Friends & social life","Natural informal English","Meeting a friend","Making plans","Inviting someone","Accepting and refusing invitations","Hobbies","Celebrations","Compliments","Apologising"),
 topic("Phone & online communication","Calls, messages and digital interactions","Making a phone call","Answering a call","Poor network connection","Leaving a message","Video calls","Text messages","Online orders","Customer support"),
 topic("Unexpected situations","Handling urgent or difficult situations","Asking for help","Lost belongings","Travel problems","Reporting an issue","Medical emergency","Misunderstanding","Making a complaint","Giving an explanation")
)
private val sentences = listOf(
 topic("Basic sentences","Useful foundations before tense-focused practice","Greetings and introductions","Yes and no responses","Polite expressions","Everyday needs","Likes and dislikes","Ability and permission","Possession","There is / There are","This / That / These / Those","Question words"),
 topic("Sentence patterns","Reusable structures for building natural sentences","Subject + verb","Subject + verb + object","It is / It was","I want to…","I need to…","I would like to…","I am going to…","I used to…","I have to…","Make / Let / Help"),
 topic("Phrases & expressions","Short groups of words used naturally","Daily phrases","Polite phrases","Asking for information","Giving information","Agreeing and disagreeing","Reacting naturally","Making requests","Giving suggestions","Time expressions","Conversation fillers"),
 topic("Present tense","Present-time sentence practice","Simple present","Present continuous","Present perfect","Present perfect continuous"),
 topic("Past tense","Talking about past events","Simple past","Past continuous","Past perfect","Past perfect continuous"),
 topic("Future forms","Plans, predictions and future events","Will","Going to","Future continuous","Future perfect","Future perfect continuous","Present forms with future meaning"),
 topic("Questions & negatives","Forming natural questions and negative statements","Yes / No questions","WH questions","Negative sentences","Question tags","Indirect questions","Short answers"),
 topic("Conditional sentences","Real, imagined and past-unreal situations","Zero conditional","First conditional","Second conditional","Third conditional","Mixed conditionals","Unless","Even if","As long as / Provided that"),
 topic("Connectors & paired structures","Linking ideas smoothly","Not only…but also","Either…or","Neither…nor","Both…and","Whether…or","As well as","Rather than","Not…but","Although / Though / Even though","Because / Since / As","So…that / Such…that"),
 topic("Comparisons & emphasis","Comparing and emphasising ideas","Comparatives","Superlatives","As…as","Too…to","Enough to","The more…the more","So do I / Neither do I","Emphatic sentences"),
 topic("Other useful structures","Common grammar patterns in spoken English","Imperatives and instructions","Passive voice","Reported speech","Relative clauses","Gerunds and infinitives","Used to / Be used to / Get used to","Wish and if only","Causative have / get","Modal questions")
)
private val words = listOf(
 topic("Verbs","Broad, practical collection of modern English verbs","Everyday action verbs","Movement and travel verbs","Communication verbs","Thinking and decision verbs","Feelings and relationship verbs","Workplace and business verbs","Technology and digital-life verbs","Study and learning verbs","Household verbs","Shopping and money verbs","Health and fitness verbs","Modern everyday verbs","Regular verbs","Irregular verbs","Verb forms: base / past / participle / -ing","Verb + preposition","Verb patterns: to / -ing"),
 topic("Phrasal verbs","Verb + particle combinations used in everyday English","Daily-life phrasal verbs","Workplace phrasal verbs","Communication phrasal verbs","Travel phrasal verbs","Technology phrasal verbs","Shopping and money phrasal verbs","Separable phrasal verbs","Inseparable phrasal verbs","Three-word phrasal verbs"),
 topic("Nouns","People, places, objects and ideas","People and relationships","Home and everyday objects","Work and business","Places and travel","Food and shopping","Technology and modern life","Abstract nouns","Countable and uncountable nouns","Noun combinations"),
 topic("Pronouns","Words used instead of nouns","Subject pronouns","Object pronouns","Possessive pronouns","Reflexive pronouns","Demonstrative pronouns","Indefinite pronouns","Relative pronouns"),
 topic("Adjectives","Words that describe people, things and situations","Personality","Appearance","Feelings and emotions","Size, shape and quantity","Quality and condition","Work and performance","Adjective + preposition","Adjective order"),
 topic("Adverbs","Words describing how, when, where or how often","Manner","Time","Place","Frequency","Degree","Sentence adverbs","Adverb position"),
 topic("Prepositions","Time, place, direction and relationships","Time","Place and position","Movement and direction","After verbs","After adjectives","Prepositional phrases"),
 topic("Conjunctions & linking words","Connecting words, phrases and ideas","Coordinating conjunctions","Subordinating conjunctions","Paired conjunctions","Contrast and reason","Result and purpose","Sequence and addition"),
 topic("Articles & determiners","Words that identify or limit nouns","A / An","The","Zero article","This / That / These / Those","Some / Any / Much / Many","Each / Every / Either / Neither","A few / Few / A little / Little"),
 topic("Modal & auxiliary verbs","Ability, possibility, advice and obligation","Can / Could","May / Might","Will / Would","Shall / Should","Must / Have to / Need to","Be / Do / Have auxiliaries","Modal perfect forms"),
 topic("Expressions & word groups","Multi-word vocabulary for natural speech","Collocations","Idioms","Common expressions","Contractions","Fillers and hesitation words","Discourse markers","Transition words","Interjections","Question words","Numbers and quantities","Time and frequency expressions")
)

private fun topics(tab: MainTab) = when(tab) {
 MainTab.CONVERSATIONS -> conversations
 MainTab.SENTENCES -> sentences
 MainTab.WORDS -> words
}

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState); enableEdgeToEdge()
  val prefs = getSharedPreferences("fluent_preferences", MODE_PRIVATE)
  setContent {
   var dark by rememberSaveable { mutableStateOf(prefs.getBoolean("dark_mode", false)) }
   FluentTheme(darkTheme = dark, dynamicColor = false) {
    FluentHome(dark, { dark = it; prefs.edit().putBoolean("dark_mode", it).apply() })
   }
  }
 }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FluentHome(dark: Boolean, onDarkChange: (Boolean) -> Unit) {
 var tab by rememberSaveable { mutableStateOf(MainTab.CONVERSATIONS) }
 var category by rememberSaveable { mutableStateOf<String?>(null) }
 var query by rememberSaveable { mutableStateOf("") }
 var selectedSubtopic by rememberSaveable { mutableStateOf<String?>(null) }
 var practiceScenarioId by rememberSaveable { mutableStateOf<String?>(null) }
 val context = LocalContext.current
 val prefs = remember(context) { context.getSharedPreferences("fluent_navigation", 0) }
 val saved = remember { mutableStateListOf<String>().apply { addAll(prefs.getStringSet("saved", emptySet()) ?: emptySet()) } }
 fun toggle(key: String) {
  if (saved.contains(key)) saved.remove(key) else saved.add(key)
  prefs.edit().putStringSet("saved", saved.toSet()).apply()
 }
 BackHandler(enabled = practiceScenarioId != null || selectedSubtopic != null || category != null || query.isNotBlank()) {
  when { practiceScenarioId != null -> practiceScenarioId = null; selectedSubtopic != null -> selectedSubtopic = null; category != null -> category = null; else -> query = "" }
 }
 val list = topics(tab)
 val selected = list.firstOrNull { it.name == category }
 val results = if (query.isBlank()) emptyList() else list.flatMap { t ->
  buildList {
   if (t.name.contains(query, true) || t.description.contains(query, true)) add(t.name to t.description)
   t.subtopics.filter { it.contains(query, true) }.forEach { add(t.name to it) }
  }
 }.distinct()
 Scaffold(
  containerColor = MaterialTheme.colorScheme.background,
  topBar = { TopAppBar(colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface), title = { Column {
   Text("FLUENT", fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
   Text("Speak naturally. Practise daily.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
  } }, actions = { Text(if (dark) "☾" else "☀", modifier = Modifier.padding(end = 5.dp)); Switch(dark, onDarkChange, modifier = Modifier.padding(end = 10.dp)) }) },
  bottomBar = { NavigationBar(containerColor = MaterialTheme.colorScheme.surface) { MainTab.entries.forEach { item ->
   NavigationBarItem(selected = tab == item, onClick = { tab = item; category = null; selectedSubtopic = null; practiceScenarioId = null; query = "" }, colors = NavigationBarItemDefaults.colors(indicatorColor = MaterialTheme.colorScheme.primaryContainer, selectedIconColor = MaterialTheme.colorScheme.primary, selectedTextColor = MaterialTheme.colorScheme.primary, unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant, unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant),
    icon = { Text(item.mark, fontWeight = FontWeight.SemiBold) }, label = { Text(item.label, maxLines = 1) })
  } } }
 ) { insets ->
  if (practiceScenarioId != null) {
   val scenario = (officeWorkplaceDialogues + officeWorkplaceDialoguesBatch2 + officeWorkplaceDialoguesBatch3 + meetingsDiscussionsDialoguesBatch4 + meetingsDiscussionsDialoguesBatch5 + interviewsCareerDialoguesBatch6 + interviewsMarketDialoguesBatch7 + marketDialoguesBatch8 + retailHospitalityDialoguesBatch9 + travelHospitalityDialoguesBatch10 + dailyLifeDialoguesBatch11 + publicLifeDialoguesBatch12 + socialLifeDialoguesBatch13 + socialLifeDialoguesBatch14 + socialLifeDialoguesBatch15 + retailDialoguesBatch16 + dialoguesBatch17).firstOrNull { it.id == practiceScenarioId }
   if (scenario != null) ConversationPracticeScreen(Modifier.fillMaxSize().padding(insets), scenario) { practiceScenarioId = null }
  } else Column(Modifier.fillMaxSize().padding(insets).padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
   if (category != null) {
    Text("‹  " + tab.label + "   /   " + category + (selectedSubtopic?.let { "   /   " + it } ?: ""), color = MaterialTheme.colorScheme.primary,
     fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { if (selectedSubtopic != null) selectedSubtopic = null else category = null }.padding(vertical = 3.dp))
   }
   OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true,
    label = { Text("Search " + tab.label.lowercase()) }, leadingIcon = { Text("⌕", fontSize = 22.sp) },
    trailingIcon = { if (query.isNotEmpty()) Text("Clear", Modifier.clickable { query = "" }.padding(8.dp), color = MaterialTheme.colorScheme.primary) })
   when {
    query.isNotBlank() -> {
     Text("SEARCH RESULTS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
     if (results.isEmpty()) EmptyNotice("No matching topics", "Try another word or category.")
     else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      items(results) { r -> Tile(r.second, "In " + r.first, saved.contains(tab.name + r.first + r.second),
       { toggle(tab.name + r.first + r.second) }, { category = r.first; selectedSubtopic = null }) }
     }
    }
    selected != null -> {
     Text(selected.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
     if (tab == MainTab.CONVERSATIONS && selected.name in listOf("Office & workplace", "Meetings & discussions", "Interviews & career", "Market & shopping", "Showroom & retail", "Food & hospitality", "Travel & transport", "Public services") && selectedSubtopic != null) {
      val scenarios = (if (selected.name == "Office & workplace") officeWorkplaceDialogues + officeWorkplaceDialoguesBatch2 + officeWorkplaceDialoguesBatch3 else if (selected.name == "Meetings & discussions") meetingsDiscussionsDialoguesBatch4 + meetingsDiscussionsDialoguesBatch5 else if (selected.name == "Interviews & career") interviewsCareerDialoguesBatch6 + interviewsMarketDialoguesBatch7 else if (selected.name == "Market & shopping") marketDialoguesBatch8 + retailDialoguesBatch16.filter { it.description.startsWith("Market & shopping • ") } else if (selected.name == "Showroom & retail") retailHospitalityDialoguesBatch9 + retailDialoguesBatch16.filter { it.description.startsWith("Showroom & retail • ") } + dialoguesBatch17.filter { it.description.startsWith("Showroom & retail • ") } else if (selected.name == "Food & hospitality") retailHospitalityDialoguesBatch9 + travelHospitalityDialoguesBatch10 else if (selected.name == "Travel & transport") travelHospitalityDialoguesBatch10 + dailyLifeDialoguesBatch11 else if (selected.name == "Public services") dailyLifeDialoguesBatch11 + publicLifeDialoguesBatch12 else if (selected.name == "Home & family") publicLifeDialoguesBatch12 + socialLifeDialoguesBatch13 else if (selected.name == "Friends & social life") socialLifeDialoguesBatch13 + socialLifeDialoguesBatch14 else if (selected.name == "Phone & online communication") socialLifeDialoguesBatch14 + socialLifeDialoguesBatch15.filter { it.description.startsWith("Phone & online communication • ") } else if (selected.name == "Unexpected situations") socialLifeDialoguesBatch15.filter { it.description.startsWith("Unexpected situations • ") } + dialoguesBatch17.filter { it.description.startsWith("Unexpected situations • ") } else interviewsMarketDialoguesBatch7).filter { it.description.endsWith("• " + selectedSubtopic) }
      Text(scenarios.size.toString() + " conversations", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
      LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
       items(scenarios) { scenario ->
        Card(Modifier.fillMaxWidth().clickable { practiceScenarioId = scenario.id }, shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
         Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(scenario.title, fontWeight = FontWeight.SemiBold)
          Text(scenario.turns.size.toString() + " speaking exchanges", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
         }
        }
       }
      }
     } else if (selectedSubtopic == null) {
      Text(selected.subtopics.size.toString() + " sections", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
      LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
       items(selected.subtopics) { sub ->
        val key = tab.name + ":" + selected.name + ":" + sub
        val ready = tab == MainTab.CONVERSATIONS && ((selected.name == "Office & workplace" && sub in listOf("Talking to colleagues", "Speaking to your manager", "Asking for help", "Giving updates", "Explaining a problem", "Deadlines and priorities", "Office administration", "Workplace small talk", "First day at work", "Handovers")) || (selected.name == "Meetings & discussions" && sub in listOf("Starting a meeting", "Sharing opinions", "Agreeing and disagreeing", "Asking questions", "Clarifying a point", "Making suggestions", "Presenting an idea", "Summarising decisions", "Interrupting politely", "Following up")) || (selected.name == "Interviews & career" && sub in listOf("Job interview", "Introducing yourself", "Describing experience", "Discussing salary", "Asking about a job", "Resignation", "Performance review", "Career planning")) || (selected.name == "Market & shopping" && sub in listOf("Local market", "Grocery store", "Asking the price", "Bargaining politely", "Returning an item", "Exchanging a product", "Recommendations", "Making a payment")) || (selected.name == "Showroom & retail" && sub in listOf("Electronics showroom", "Mobile phone shop", "Furniture showroom", "Clothing store", "Vehicle showroom", "Asking about features", "Comparing models", "Warranty and service", "Placing an order")) || (selected.name == "Food & hospitality" && sub in listOf("Restaurant", "Café", "Ordering food", "Making a reservation", "Hotel check-in", "Room service", "Complaints and requests")) || (selected.name == "Travel & transport" && sub in listOf("Railway station", "Airport", "Booking tickets", "Asking for directions", "Taxi and auto-rickshaw", "Bus travel", "Travel delays", "Accommodation")) || (selected.name == "Public services" && sub in listOf("Bank", "ATM", "Post office", "Government office", "Police station", "Hospital", "Pharmacy", "Appointments")) || (selected.name == "Home & family" && sub in listOf("Daily routine", "Household tasks", "Family plans", "Making arrangements", "Guests and visitors", "Neighbours", "Asking for a favour")) || (selected.name == "Friends & social life" && sub in listOf("Meeting a friend", "Making plans", "Inviting someone", "Accepting and refusing invitations", "Hobbies", "Celebrations", "Compliments", "Apologising")) || (selected.name == "Phone & online communication" && sub in listOf("Making a phone call", "Answering a call", "Poor network connection", "Leaving a message", "Video calls", "Text messages", "Online orders", "Customer support")) || (selected.name == "Unexpected situations" && sub in listOf("Asking for help", "Lost belongings", "Travel problems", "Reporting an issue", "Medical emergency", "Misunderstanding", "Making a complaint", "Giving an explanation"))))
        Tile(sub, if (ready) "10 conversations ready to practise" else "Practice section • Content will be added later", saved.contains(key), { toggle(key) }, { if (ready) selectedSubtopic = sub })
       }
      }
     } else {
      EmptyNotice("No conversations available", "More conversations for this section will be added in a future batch.")
     }
    }
    else -> {
     Text(when(tab) {
      MainTab.CONVERSATIONS -> "Choose a real-life situation to practise later."
      MainTab.SENTENCES -> "Explore sentence patterns and grammar structures."
      MainTab.WORDS -> "Explore word families and useful modern vocabulary."
     }, color = MaterialTheme.colorScheme.onSurfaceVariant)
     Text(list.size.toString() + " categories", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
     LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      items(list) { item ->
       val key = tab.name + ":" + item.name
       Card(Modifier.fillMaxWidth().clickable { category = item.name }, shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
         Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
          Text(item.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text(item.subtopics.size.toString() + " sections", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
         }
         Text(if (saved.contains(key)) "★" else "☆", Modifier.clickable { toggle(key) }.padding(8.dp), color = MaterialTheme.colorScheme.primary, fontSize = 21.sp)
         Text("›", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 24.sp)
        }
       }
      }
     }
    }
   }
  }
 }
}

@Composable
private fun Tile(title: String, subtitle: String, saved: Boolean, onSave: () -> Unit, onClick: () -> Unit) {
 Card(Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
  Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
   Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
    Text(title, fontWeight = FontWeight.Medium)
    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
   }
   Text(if (saved) "★" else "☆", Modifier.clickable(onClick = onSave).padding(8.dp), color = MaterialTheme.colorScheme.primary, fontSize = 21.sp)
  }
 }
}
@Composable
private fun EmptyNotice(title: String, message: String) {
 Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
  Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
   Text(title, fontWeight = FontWeight.SemiBold)
   Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
  }
 }
}
