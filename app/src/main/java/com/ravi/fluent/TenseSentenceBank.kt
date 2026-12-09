package com.ravi.fluent

// Bundled sentence bank: examples progress from everyday language to more detailed use.
private val tenseSentenceBank: Map<String, List<String>> = mapOf(
    "Simple Present Tense" to listOf(
        "I work every day.", "She lives near the station.", "We do not eat out every night.", "Do you speak English?",
        "My manager checks the schedule every morning.", "How often do they visit their grandparents?", "The machine stops when the safety door opens.", "Although he works long hours, he usually finds time to exercise."
    ),
    "Present Continuous Tense" to listOf(
        "I am learning English.", "She is cooking dinner now.", "They are not waiting outside.", "Are you listening to me?",
        "We are preparing the documents for tomorrow's meeting.", "Why is the bus taking so long today?", "The technicians are checking the wiring at the moment.", "More people are choosing public transport because traffic is getting worse."
    ),
    "Present Perfect Tense" to listOf(
        "I have finished my work.", "She has visited Pune twice.", "We have not received the message yet.", "Have you seen this film?",
        "He has already sent the updated drawing.", "How long have you known your neighbour?", "The team has completed the first stage of testing.", "I have never experienced such a sudden change in the weather."
    ),
    "Present Perfect Continuous Tense" to listOf(
        "I have been waiting for an hour.", "She has been studying since morning.", "He has not been sleeping well lately.", "Have you been working today?",
        "We have been practising these sentences for a few weeks.", "How long have they been repairing the road?", "The engineers have been investigating the vibration since Monday.", "The company has been improving its process to reduce repeated errors."
    ),
    "Simple Past Tense" to listOf(
        "I called my friend yesterday.", "She bought a new phone last week.", "We did not go out last night.", "Did you finish your work?",
        "The meeting started ten minutes late.", "Why did the technician replace that part?", "I checked the measurements before I sent the drawing.", "Although the journey was tiring, we reached home safely."
    ),
    "Past Continuous Tense" to listOf(
        "I was reading a book.", "They were playing cricket.", "She was not feeling well.", "Were you sleeping when I called?",
        "We were discussing the project at lunchtime.", "What were you doing when the power went off?", "The machine was running when the operator noticed the noise.", "While the team was testing the system, the supply suddenly failed."
    ),
    "Past Perfect Tense" to listOf(
        "I had finished before noon.", "She had left before I arrived.", "We had not met before that day.", "Had you eaten before the meeting?",
        "The bus had already left when we reached the stop.", "Why had the manager changed the schedule?", "The technicians had checked the wiring before they switched on the machine.", "By the time the customer called again, we had resolved the original issue."
    ),
    "Past Perfect Continuous Tense" to listOf(
        "I had been waiting for an hour.", "She had been working there for years.", "They had not been sleeping well.", "Had you been studying before the exam?",
        "We had been driving for three hours before we stopped.", "How long had the machine been running before it stopped?", "The team had been testing the prototype for several days before the fault appeared.", "He was tired because he had been handling urgent requests throughout the morning."
    ),
    "Simple Future Tense" to listOf(
        "I will call you tomorrow.", "She will visit us next week.", "We will not be late.", "Will you help me?",
        "I'll send you the updated file this evening.", "When will the next bus arrive?", "The team will review the test results after lunch.", "If the parts arrive today, we will complete the assembly tomorrow."
    ),
    "Future Continuous Tense" to listOf(
        "I will be working at ten.", "They will be travelling tomorrow.", "She will not be waiting outside.", "Will you be using the computer this evening?",
        "We will be discussing the new plan after lunch.", "What will you be doing this time tomorrow?", "The technicians will be monitoring the machine during the trial.", "This time next week, the team will be installing the equipment at the customer's site."
    ),
    "Future Perfect Tense" to listOf(
        "I will have finished by noon.", "She will have arrived by then.", "We will not have completed it by Friday.", "Will you have eaten before you leave?",
        "They will have repaired the road by next month.", "How many lessons will you have completed by Sunday?", "The engineers will have tested every safety function before delivery.", "By the end of this quarter, the company will have introduced the revised process."
    ),
    "Future Perfect Continuous Tense" to listOf(
        "By noon, I will have been working for four hours.", "Next month, she will have been living here for a year.", "By then, they will not have been waiting for long.", "Will you have been studying for two hours by eight?",
        "By June, we will have been learning English together for six months.", "How long will he have been working here by December?", "At six o'clock, the technicians will have been testing the system for three hours.", "By the time the project ends, the team will have been working together for nearly a year."
    )
)

fun expandedTenseSentences(tense: String, level: String): List<String> {
    val all = tenseSentenceBank[tense] ?: return emptyList()
    val count = when (level) {
        "A1" -> 4
        "A2" -> 5
        "B1" -> 6
        "B2" -> 7
        else -> 8
    }
    return all.take(count)
}