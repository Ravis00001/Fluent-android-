package com.ravi.fluent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ConversationLibraryScreen(
    modifier: Modifier,
    level: String,
    onLevelChange: (String) -> Unit,
    onOpenConversation: (String) -> Unit
) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Everyday conversations", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Choose a situation. Your reply changes what the other person says next.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("YOUR LEVEL", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("A1", "A2", "B1", "B2", "C1", "C2").forEach { item ->
                FilterChip(selected = level == item, onClick = { onLevelChange(item) }, label = { Text(item) })
            }
        }
        Text("Choose a conversation", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        conversationScenarios.forEachIndexed { index, scenario ->
            Card(onClick = { onOpenConversation(scenario.id) }, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("0" + (index + 1), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(scenario.title, fontWeight = FontWeight.SemiBold)
                        Text(scenario.description, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        Text("With: " + scenario.partnerRole + " • 8 exchanges", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                    }
                    Text("›", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        Text("These conversations are stored in the app and work offline. More situations can be added to the library.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun ConversationPracticeScreen(modifier: Modifier, scenario: ConversationScenario, onFinish: () -> Unit) {
    var turnIndex by rememberSaveable(scenario.id) { mutableIntStateOf(0) }
    var selectedReplyIndex by rememberSaveable(scenario.id) { mutableIntStateOf(-1) }
    val turn = scenario.turns.getOrNull(turnIndex)
    val selectedReply = turn?.replies?.getOrNull(selectedReplyIndex)
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(scenario.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("You're speaking with: " + scenario.partnerRole, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LinearProgressIndicator(progress = { (turnIndex + if (selectedReply != null) 1 else 0).toFloat() / scenario.turns.size }, modifier = Modifier.fillMaxWidth())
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
                }
            }
            if (selectedReply == null) {
                Text("Choose how you would reply:", fontWeight = FontWeight.SemiBold)
                turn.replies.forEach { reply ->
                    OutlinedButton(onClick = { selectedReplyIndex = turn.replies.indexOf(reply) }, modifier = Modifier.fillMaxWidth()) {
                        Text(reply.text, modifier = Modifier.fillMaxWidth())
                    }
                }
                Text("Each reply leads to its own response and can change the next question.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            } else {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("YOU", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(selectedReply!!.text, fontWeight = FontWeight.Medium)
                        Text(scenario.partnerRole.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(selectedReply!!.partnerResponse, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Button(onClick = {
                    turnIndex = selectedReply!!.nextTurn
                    selectedReplyIndex = -1
                }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (selectedReply!!.nextTurn >= scenario.turns.size) "Finish conversation" else "Continue conversation  →")
                }
                TextButton(onClick = { selectedReply = null }) { Text("Choose a different reply") }
            }
        }
    }
}
