package com.ravi.fluent

private fun officeDialogue(id: String, title: String, category: String, role: String, lines: List<String>): ConversationScenario {
    require(lines.size == 8) { "Each dialogue must contain exactly eight lines." }
    val turns = (0 until 4).map { i ->
        ConversationTurn(lines[i * 2], listOf(ConversationReply(lines[i * 2 + 1], "", i + 1)))
    }
    return ConversationScenario(id, title, role, "Office & workplace • $category", turns)
}

val officeWorkplaceDialogues = listOf(
    // Subcategory 1: Talking to colleagues
    officeDialogue("office-colleagues-01", "Catching up after the weekend", "Talking to colleagues", "Alex", listOf(
        "Hey, how was your weekend?", "It was good. I visited my parents.",
        "Nice! Do they live nearby?", "Not really. It takes about two hours to get there.",
        "Did you stay there overnight?", "Yes, I came back yesterday evening.",
        "Sounds relaxing. Did you enjoy the visit?", "Definitely. It was good to spend some time with them."
    )),
    officeDialogue("office-colleagues-02", "Asking about a new project", "Talking to colleagues", "Priya", listOf(
        "Hey, have you started working on the new project?", "Yes, I started this morning.",
        "How is it going so far?", "It's going well, but I need some information from the client.",
        "Have you contacted them?", "Yes, I'm waiting for their reply.",
        "Let me know if you need any help.", "Thanks. I'll let you know."
    )),
    officeDialogue("office-colleagues-03", "Finding out who handles a task", "Talking to colleagues", "Neha", listOf(
        "Do you know who is handling the machine layout?", "I think Karan is working on it.",
        "Is he in the office today?", "Yes, he came in a little while ago.",
        "Do you know where he is sitting?", "He's near the meeting room.",
        "Okay, I'll speak to him.", "Sure, he's available now."
    )),
    officeDialogue("office-colleagues-04", "Asking a colleague to check something", "Talking to colleagues", "Rahul", listOf(
        "Could you check this drawing once?", "Sure. What should I look for?",
        "Please check the dimensions and hole positions.", "Have you already checked them?",
        "Yes, but I want a second opinion.", "No problem. Give me a few minutes.",
        "Take your time.", "I'll let you know if I find anything."
    )),
    officeDialogue("office-colleagues-05", "Discussing a busy day", "Talking to colleagues", "Amit", listOf(
        "You look busy today.", "I have three things to finish before the evening.",
        "Are all of them urgent?", "Two are urgent. The other one can wait.",
        "That's a lot to handle.", "Yes, I'm trying to finish the important ones first.",
        "Hope you get everything done.", "Thanks. I hope so too."
    )),
    officeDialogue("office-colleagues-06", "Talking about lunch", "Talking to colleagues", "Sam", listOf(
        "Have you had lunch yet?", "Not yet. I'm waiting for a few people.",
        "Are you going to the canteen?", "Yes, probably in ten minutes.",
        "Great. Can I join you?", "Of course. Let's go together.",
        "I'll just finish this email.", "No problem. I'll wait for you."
    )),
    officeDialogue("office-colleagues-07", "Asking about an unfamiliar machine", "Talking to colleagues", "Karan", listOf(
        "Have you worked with this machine before?", "No, this is my first time.",
        "Do you know how it operates?", "I understand the basics, but not the full process.",
        "I worked on a similar machine last year.", "Really? Could you show me the main steps?",
        "Sure, let's have a look.", "That would be helpful. Thanks."
    )),
    officeDialogue("office-colleagues-08", "Checking whether someone is available", "Talking to colleagues", "Neha", listOf(
        "Are you free for a minute?", "Yes, what's up?",
        "I wanted to discuss something about the report.", "Is there a problem with it?",
        "I'm not sure about one of the figures.", "Okay, show me what you mean.",
        "It's on the second page.", "Let's check it together."
    )),
    officeDialogue("office-colleagues-09", "Explaining why you missed a message", "Talking to colleagues", "Rahul", listOf(
        "Did you see my message yesterday?", "Sorry, I missed it.",
        "I sent it in the afternoon.", "I was away from my desk at that time.",
        "That's okay. I just wanted to confirm the update.", "I've seen it now. I'll check and reply.",
        "Thanks. I need to share the update with the team.", "I'll get back to you shortly."
    )),
    officeDialogue("office-colleagues-10", "Saying goodbye at the end of the day", "Talking to colleagues", "Alex", listOf(
        "Are you leaving now?", "Yes, I've finished my work for today.",
        "Lucky you! I still have one thing to complete.", "Is it urgent?",
        "No, I'll finish it tomorrow morning.", "All right. See you tomorrow.",
        "See you. Have a good evening.", "You too. Take care."
    )),

    // Subcategory 2: Speaking to your manager
    officeDialogue("office-manager-11", "Asking about today's priorities", "Speaking to your manager", "Manager", listOf(
        "Good morning. What should I focus on first today?", "Please finish the client drawing first.",
        "Should I keep the machine layout on hold?", "Yes, complete the drawing before moving to that.",
        "Do you need it by lunchtime?", "If possible, send it by 1 p.m.",
        "All right. I'll work on it first.", "Let me know if you need any information."
    )),
    officeDialogue("office-manager-12", "Requesting a day off", "Speaking to your manager", "Employee", listOf(
        "Could I take leave this Friday?", "Is everything okay?",
        "Yes, I have some personal work to attend to.", "Have you completed your pending tasks?",
        "I'll finish the urgent ones by Thursday.", "All right. Please submit the leave request.",
        "Sure. I'll do that today.", "Thanks for informing me in advance."
    )),
    officeDialogue("office-manager-13", "Explaining a heavy workload", "Speaking to your manager", "Employee", listOf(
        "Could we discuss my current workload?", "Sure. What's the issue?",
        "I'm handling three tasks at the moment.", "Are you finding it difficult to manage them?",
        "I'm managing, but the deadlines are quite close.", "Which task is taking the most time?",
        "The machine layout. It needs a few revisions.", "Okay. Let's review the priorities and adjust the deadlines if needed."
    )),
    officeDialogue("office-manager-14", "Asking for feedback", "Speaking to your manager", "Employee", listOf(
        "Do you have a few minutes to review my work?", "Yes. What would you like me to check?",
        "I'd like your feedback on the latest design.", "Overall, it looks good. The mounting arrangement needs some changes.",
        "Is there anything else I should improve?", "Please make the dimensions and notes clearer.",
        "Understood. I'll revise them.", "Good. Share the updated version when it's ready."
    )),
    officeDialogue("office-manager-15", "Explaining a delay", "Speaking to your manager", "Employee", listOf(
        "I wanted to update you about the project.", "Sure. What's the status?",
        "The work is taking longer than expected.", "What's causing the delay?",
        "We're still waiting for the supplier's measurements.", "Have you followed up with them?",
        "Yes, they said they'll send them today.", "All right. Keep me updated."
    )),
    officeDialogue("office-manager-16", "Requesting permission to leave early", "Speaking to your manager", "Employee", listOf(
        "Could I leave an hour early today?", "Is there a particular reason?",
        "I have an appointment in the evening.", "Have you finished your important work?",
        "Yes, I've completed the urgent tasks.", "All right. You can leave early today.",
        "Thank you. I'll make sure nothing is pending.", "That's fine. Take care."
    )),
    officeDialogue("office-manager-17", "Clarifying an instruction", "Speaking to your manager", "Employee", listOf(
        "I wanted to clarify one point about the layout.", "Sure. What isn't clear?",
        "Should I follow the previous design or make a new arrangement?", "Keep the basic arrangement, but change the actuator position.",
        "Should I update the assembly drawing as well?", "Yes, update both the assembly and the individual part drawings.",
        "Okay. I'll follow that.", "Let me know if you have any more questions."
    )),
    officeDialogue("office-manager-18", "Reporting a mistake", "Speaking to your manager", "Employee", listOf(
        "I noticed a mistake in the drawing I shared yesterday.", "What kind of mistake?",
        "One of the hole positions is incorrect.", "Has the drawing been sent to production?",
        "No, it hasn't been released yet.", "Good. Correct it and share the new version.",
        "I'll do that immediately.", "Please double-check the other dimensions too."
    )),
    officeDialogue("office-manager-19", "Discussing a new responsibility", "Speaking to your manager", "Employee", listOf(
        "I heard that I'll be handling the new project.", "Yes, I'd like you to coordinate the design work.",
        "Could you explain what I'll be responsible for?", "You'll track the design tasks and coordinate with the team.",
        "Will I also communicate with the client?", "Yes, for technical updates. I'll handle the commercial discussions.",
        "All right. I'll take care of it.", "Good. We'll review the progress every week."
    )),
    officeDialogue("office-manager-20", "Discussing performance and improvement", "Speaking to your manager", "Employee", listOf(
        "I'd like to know how I'm doing in my role.", "You're making good progress.",
        "Is there any area where I need to improve?", "You should work on planning and estimating task time.",
        "I sometimes take longer than expected to complete a design.", "That's normal while learning, but try to break large tasks into smaller steps.",
        "I'll work on that.", "Good. We'll discuss your progress again next month."
    )),

    // Subcategory 3: Asking for help
    officeDialogue("office-help-21", "Asking for help with a computer issue", "Asking for help", "Rahul", listOf(
        "Could you help me with my computer?", "Sure. What's wrong with it?",
        "It's running very slowly.", "Did you restart it?",
        "Yes, but it hasn't improved.", "Let me check the background applications.",
        "Thanks. I'm unable to finish my work.", "I'll take a look and see what's causing it."
    )),
    officeDialogue("office-help-22", "Asking someone to explain a process", "Asking for help", "Neha", listOf(
        "Could you explain this process to me?", "Of course. Which part is confusing?",
        "I'm not sure what happens after approval.", "Once it's approved, we send it to the purchase team.",
        "Do I need to prepare anything before that?", "Yes, attach the final quotation.",
        "Okay, I understand now.", "Let me know if you need help with anything else."
    )),
    officeDialogue("office-help-23", "Asking for a missing file", "Asking for help", "Amit", listOf(
        "Do you have the latest assembly drawing?", "I think so. Do you need it now?",
        "Yes, I can't find it in the project folder.", "Let me check my email.",
        "It might have been shared yesterday.", "Found it. I'll forward it to you.",
        "Great, thanks a lot.", "No problem."
    )),
    officeDialogue("office-help-24", "Asking someone to demonstrate software", "Asking for help", "Rahul", listOf(
        "Could you show me how to use this feature?", "Sure. What are you trying to do?",
        "I want to create a section view.", "First, select the section view tool.",
        "Do I need to select the cutting line?", "Yes, then place the view on the drawing.",
        "That's easier than I thought.", "You'll get used to it after a little practice."
    )),
    officeDialogue("office-help-25", "Asking for help with a deadline", "Asking for help", "Neha", listOf(
        "Could you help me finish this report?", "Sure. How much work is left?",
        "I need to check the data and format the tables.", "I can take care of the tables.",
        "That would save me a lot of time.", "Send me the latest file.",
        "I'll share it with you right away.", "Great. Let's try to finish it today."
    )),
    officeDialogue("office-help-26", "Asking someone to repeat information", "Asking for help", "Alex", listOf(
        "Could you repeat the last point?", "Sure. I said we need to update the material list.",
        "Sorry, I didn't catch that.", "We need to add the new components to the list.",
        "Should I include their part numbers too?", "Yes, include the part numbers and quantities.",
        "Got it. Thanks for repeating that.", "No worries."
    )),
    officeDialogue("office-help-27", "Asking for advice about a technical issue", "Asking for help", "Karan", listOf(
        "Can I get your opinion on something?", "Sure. What's the issue?",
        "The actuator isn't reaching its full stroke.", "Have you checked the mechanical stops?",
        "Yes, they seem fine.", "Check the position settings as well.",
        "That's a good point. I'll check them.", "Let me know what you find."
    )),
    officeDialogue("office-help-28", "Asking someone to cover your work", "Asking for help", "Priya", listOf(
        "Could you look after my tasks for an hour?", "Sure. Where do you need to go?",
        "I have to visit the accounts department.", "Is there anything urgent I should know?",
        "Just keep an eye on the supplier's email.", "All right. I'll let you know if they reply.",
        "Thanks, I really appreciate it.", "Don't worry. I'll handle it."
    )),
    officeDialogue("office-help-29", "Asking for help with a difficult customer", "Asking for help", "Rahul", listOf(
        "I need your help with a customer call.", "What's the situation?",
        "The customer isn't satisfied with the delivery date.", "Have you explained the reason for the delay?",
        "Yes, but they still want an earlier date.", "Let's discuss what we can realistically offer.",
        "Could you join the next call?", "Yes. Send me the meeting details."
    )),
    officeDialogue("office-help-30", "Thanking someone for their help", "Asking for help", "Amit", listOf(
        "I've finished the presentation.", "Great! Did you manage to fix the charts?",
        "Yes, your suggestion worked.", "Glad to hear that.",
        "Thanks for helping me yesterday.", "You're welcome. It wasn't a big deal.",
        "Still, I appreciate your time.", "Anytime. Just ask if you need help again."
    )),

    // Subcategory 4: Giving updates
    officeDialogue("office-updates-31", "Giving a morning work update", "Giving updates", "Manager", listOf(
        "What's the update on the machine design?", "I've completed the base frame design.",
        "What about the remaining components?", "I'm working on the actuator mounting now.",
        "When can you finish it?", "I should be able to finish it by this afternoon.",
        "All right. Share the drawing once it's ready.", "Sure. I'll send it to you."
    )),
    officeDialogue("office-updates-32", "Updating a colleague about an email", "Giving updates", "Priya", listOf(
        "Did the supplier reply to your email?", "Yes, they replied a few minutes ago.",
        "What did they say?", "They've confirmed the delivery date.",
        "That's good. When will the material arrive?", "They expect to deliver it on Monday.",
        "Could you forward me their confirmation?", "Sure. I'll send it now."
    )),
    officeDialogue("office-updates-33", "Reporting completed work", "Giving updates", "Manager", listOf(
        "Have you finished the inspection report?", "Yes, I've completed it.",
        "Did you include all the observations?", "Yes, I've added the measurements and photographs.",
        "Has anyone reviewed it?", "Not yet. I wanted you to check it first.",
        "Send it to me.", "I'll share it right away."
    )),
    officeDialogue("office-updates-34", "Updating about a pending task", "Giving updates", "Amit", listOf(
        "What's happening with the quotation?", "It's still pending.",
        "Is there any particular reason?", "We haven't received the final price from the vendor.",
        "Have you contacted them again?", "Yes, they're supposed to send it today.",
        "Keep me informed.", "Sure. I'll update you as soon as I receive it."
    )),
    officeDialogue("office-updates-35", "Giving an update about a site visit", "Giving updates", "Manager", listOf(
        "How was the site visit?", "It went well. We checked the machine installation area.",
        "Did you find any issues?", "Yes, the available space is slightly less than expected.",
        "Will that affect the installation?", "We may need to adjust the machine position.",
        "Have you taken the measurements?", "Yes, I'll share the details with you."
    )),
    officeDialogue("office-updates-36", "Updating a customer about progress", "Giving updates", "Customer", listOf(
        "Could you tell me the current status of the machine?", "The assembly work is almost complete.",
        "What work is still pending?", "Electrical wiring and final testing are pending.",
        "When do you expect to complete them?", "We're targeting the end of this week.",
        "Please keep us updated.", "Certainly. I'll share the progress regularly."
    )),
    officeDialogue("office-updates-37", "Informing the team about a schedule change", "Giving updates", "Rahul", listOf(
        "Has the meeting time changed?", "Yes, it's been moved to 3 p.m.",
        "Was everyone informed?", "I've sent a message in the group.",
        "What about the people working at the site?", "I'll call them and let them know.",
        "Okay, thanks for the update.", "No problem."
    )),
    officeDialogue("office-updates-38", "Giving an update when there is no progress", "Giving updates", "Manager", listOf(
        "Any progress on the issue?", "Not much, unfortunately.",
        "What's stopping the work?", "We're waiting for the replacement sensor.",
        "Did the supplier confirm the dispatch?", "Yes, but they haven't shared the tracking details yet.",
        "Follow up with them once more.", "I'll contact them today."
    )),
    officeDialogue("office-updates-39", "Updating a colleague after a meeting", "Giving updates", "Neha", listOf(
        "How did the meeting go?", "It went well. We finalised the design changes.",
        "Were there any new requirements?", "Yes, they asked us to reduce the overall height.",
        "When do we need to submit the revised drawing?", "By Thursday.",
        "I'll update my part accordingly.", "Great. I'll share the meeting notes with you."
    )),
    officeDialogue("office-updates-40", "Giving an end-of-day update", "Giving updates", "Manager", listOf(
        "Before you leave, can you give me a quick update?", "I've completed the drawings and sent them for review.",
        "What's left for tomorrow?", "I need to make the corrections and update the parts list.",
        "Is anything urgent?", "The revised layout should be ready by noon.",
        "All right. We can discuss it tomorrow.", "Sure. Have a good evening."
    ))
)
