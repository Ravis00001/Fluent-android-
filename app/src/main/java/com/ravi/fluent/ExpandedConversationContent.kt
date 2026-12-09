package com.ravi.fluent

private fun buildPracticalScenario(id: String, title: String, role: String, description: String, prompts: List<String>, examples: List<List<Pair<String, String>>>): ConversationScenario {
    val turns = prompts.mapIndexed { index, prompt ->
        ConversationTurn(prompt, examples[index].map { (reply, response) -> ConversationReply(reply, response, index + 1) })
    }
    return ConversationScenario(id, title, role, description, turns)
}

val expandedConversationScenarios = listOf(
    buildPracticalScenario("office-meeting", "Office meeting", "A team member", "Share updates, discuss delays and agree on actions.",
        listOf("Good morning. Shall we begin?", "Could you update us on your task?", "Is anything delaying your work?", "What support do you need?", "When can you finish it?", "Any other points before we finish?"),
        listOf(
            listOf("Good morning. Yes, let's begin." to "Great. Let's start with the project update.", "I'm ready. Please go ahead." to "Thank you. Let's review today's agenda.", "Sure. I have my notes ready." to "Perfect. We'll begin with your update."),
            listOf("I've completed the first part." to "Good. What remains to be done?", "I'm checking the final details." to "All right. When can we review them?", "The task is almost finished." to "That's good progress. Please continue."),
            listOf("I'm waiting for one component." to "When is it expected to arrive?", "We found an issue during testing." to "What does the test result show?", "Nothing is delaying me now." to "Excellent. Let's keep the schedule."),
            listOf("I need the updated measurements." to "I'll share them after the meeting.", "Could someone review the drawing?" to "Yes, I'll ask the design team.", "I need one more day for testing." to "Let's discuss the revised deadline."),
            listOf("I can finish it by tomorrow." to "Please send me an update tomorrow.", "I'll complete it by Friday." to "All right. Friday is our revised target.", "I'll confirm after checking the parts." to "That's fine. Let us know today."),
            listOf("Nothing else from my side." to "Thank you. Let's move to the next item.", "I have one question about the deadline." to "Of course. What would you like to know?", "Could you share the meeting notes?" to "Yes, I'll send them this afternoon.")
        )),
    buildPracticalScenario("office-help", "Asking a colleague for help", "A colleague", "Ask for help politely and explain a work problem.",
        listOf("You look busy. Is everything okay?", "What are you working on?", "Which part is difficult?", "Would you like me to check it with you?", "Does this solution make sense?", "Do you need anything else?"),
        listOf(
            listOf("I'm trying to finish this drawing." to "What part are you working on?", "I have a small issue with the project." to "Tell me what happened.", "I'm fine, thanks. I just need some help." to "Of course. What do you need?"),
            listOf("I'm checking the machine dimensions." to "Are the measurements matching?", "I'm trying to understand this error." to "What message does it show?", "I need to prepare a report." to "When does it need to be ready?"),
            listOf("The measurements don't match." to "Let's compare them with the drawing.", "I can't find the correct setting." to "I can show you where it is.", "I'm not sure how this part works." to "Let's check the manual together."),
            listOf("Yes, that would be helpful." to "All right. Show me the problem.", "Could you please have a look?" to "Sure. Let's check it.", "Thanks, but let me try once more." to "No problem. Let me know if you need me."),
            listOf("Yes, that makes sense now." to "Great. Try it once and see.", "I think we should test it first." to "Agreed. Let's run a quick test.", "Almost. We need to change one value." to "Which value should we change?"),
            listOf("No, that's all. Thank you." to "You're welcome.", "Could you explain that step again?" to "Of course. I'll explain it slowly.", "I'll ask if I need anything else." to "Anytime. Happy to help.")
        )),
    buildPracticalScenario("job-interview", "Job interview", "An interviewer", "Introduce yourself, explain your strengths and discuss experience.",
        listOf("Could you tell me about yourself?", "Why are you interested in this position?", "What are your strengths?", "Tell me about a challenge you handled.", "Which skill would you like to improve?", "Do you have any questions for us?"),
        listOf(
            listOf("I'm an engineer with experience in design and automation." to "What kind of projects have you worked on?", "I have been working in engineering for a few years." to "What have you learned in that time?", "I enjoy learning and solving practical problems." to "Can you give me an example?"),
            listOf("The role matches my technical interests." to "Which part of the role interests you most?", "I want to take on more responsibility." to "What responsibilities would you like to handle?", "Your work is relevant to my experience." to "Which experience would be most useful here?"),
            listOf("I'm organised and careful with details." to "How do you manage your workload?", "I learn new tools quickly." to "Which tools have you learned recently?", "I take responsibility for my work." to "How do you handle mistakes?"),
            listOf("I divided the problem into smaller tasks." to "How did you decide what to do first?", "I discussed it with the team and tested a solution." to "What was the result?", "I checked the root cause before changing anything." to "That's a careful approach."),
            listOf("I'd like to improve my communication skills." to "How are you working on that?", "I want to learn project management." to "Have you managed a small project before?", "I'm improving my technical knowledge." to "Which area are you focusing on?"),
            listOf("What would my main responsibilities be?" to "I'll explain the role in more detail.", "What does a typical day look like?" to "The team usually starts with a short review.", "What are the next steps?" to "We'll contact you after the interviews.")
        )),
    buildPracticalScenario("phone-call", "Making a phone call", "A service representative", "Make a call, explain your request and confirm details.",
        listOf("Good afternoon. How can I help you?", "May I know your name?", "What are you calling about?", "Could you explain the issue?", "Can I call you back after checking?", "Is this the best number to reach you?"),
        listOf(
            listOf("I'm calling to ask about my appointment." to "Certainly. I'll check that for you.", "I need some information, please." to "Of course. What would you like to know?", "I'd like to speak to someone about a service." to "I'll connect you to the right person."),
            listOf("This is Ravi speaking." to "Thank you. How can I help?", "My name is Rahul." to "Thank you, Rahul.", "I'm calling from Nashik." to "All right. Please go ahead."),
            listOf("I want to reschedule my booking." to "What date would suit you?", "I'm calling about a payment." to "Do you have the transaction details?", "I need help with a product." to "I'll be happy to assist."),
            listOf("The service has not started yet." to "I'm sorry about that. Let me check.", "I received a message I don't understand." to "I can explain the message.", "There seems to be a mistake in the bill." to "Let's review the bill together."),
            listOf("Yes, that's fine. Thank you." to "I'll call you as soon as I have an update.", "Could you call me in an hour?" to "Certainly. I'll note that.", "I'd prefer to stay on the line." to "Please hold for a moment."),
            listOf("Yes, this is my number." to "Thank you. I'll use this number.", "Please call after five." to "All right. I'll make a note.", "You can also reach me by email." to "Thank you for sharing that.")
        )),
    buildPracticalScenario("bank", "At the bank", "A bank employee", "Ask about an account, documents, charges and a loan enquiry.",
        listOf("Good morning. What can I help you with?", "Are you an existing customer?", "What service do you need?", "Do you have your identity documents?", "Would you like me to explain the charges?", "How else can I help you?"),
        listOf(
            listOf("I'd like to open a savings account." to "I'll explain the account options.", "I need help with my account." to "Certainly. What seems to be the problem?", "I'd like to ask about a gold loan." to "I can explain the basic requirements."),
            listOf("Yes, I already have an account here." to "Please share your account details securely at the counter.", "No, I'm a new customer." to "Welcome. I'll guide you through the process.", "I have an account at another branch." to "We can check whether it can be serviced here."),
            listOf("I want to know the required documents." to "I'll give you the document checklist.", "I'd like to apply for a loan." to "Let's first check the eligibility requirements.", "I need to update my address." to "I'll explain the address update process."),
            listOf("I have my identity documents." to "Thank you. Please show them at the counter.", "Could you tell me which documents are required?" to "Certainly. I'll list them for you.", "I have digital copies on my phone." to "I'll tell you whether those are accepted."),
            listOf("Yes, please explain them." to "I'll go through each charge.", "Are there any annual charges?" to "Let me show you the current schedule.", "Can I complete this process online?" to "Some steps may be available online."),
            listOf("How long will the process take?" to "It depends on the service and document checks.", "Can I book an appointment?" to "Yes. I'll explain how to book one.", "No, thank you. That's all." to "You're welcome. Have a good day.")
        )),
    buildPracticalScenario("bus-station", "At a bus station", "A ticket clerk", "Ask about routes, timings, tickets and platforms.",
        listOf("Where would you like to travel?", "When would you like to leave?", "Would you prefer an express bus?", "How many tickets do you need?", "Your bus leaves from platform four. Is that clear?", "Would you like a printed ticket?"),
        listOf(
            listOf("I'd like to go to Pune." to "There are several buses to Pune.", "I need a ticket to Mumbai." to "When would you like to travel?", "I'm travelling to my hometown." to "Which town are you going to?"),
            listOf("As early as possible." to "I'll check the next available bus.", "I'd prefer an afternoon bus." to "There is one at two thirty.", "Is there a bus around six?" to "Let me check the schedule."),
            listOf("An express bus, please." to "All right. The express bus is available.", "A regular bus is fine." to "Certainly. It costs a little less.", "Which one is more comfortable?" to "The express bus has fewer stops."),
            listOf("One ticket, please." to "Certainly. One ticket.", "Two tickets for adults." to "All right. Two adult tickets.", "One adult and one child ticket." to "Okay. I'll select the correct fare."),
            listOf("Yes, thank you." to "Have a safe journey.", "Could you show me platform four?" to "It's straight ahead on your left.", "Could you repeat the platform number?" to "Of course. Platform four."),
            listOf("Yes, please." to "Here is your ticket.", "A digital ticket is fine." to "I'll send it to your phone.", "No, thank you." to "All right. Keep your booking details safe.")
        )),
    buildPracticalScenario("hotel", "Checking into a hotel", "A hotel receptionist", "Check in, ask about facilities and confirm checkout details.",
        listOf("Good evening. Do you have a reservation?", "May I have the name on the booking?", "Could I see your identification?", "Would you like help with your luggage?", "Breakfast is served from seven to ten. Is that okay?", "What time will you check out?"),
        listOf(
            listOf("Yes, I booked a room online." to "May I have the booking confirmation?", "No, do you have a room available?" to "Let me check availability.", "I made a reservation yesterday." to "Certainly. What name is it under?"),
            listOf("It's booked under my name." to "Thank you. Let me find your booking.", "The booking is under Ravi." to "I found it. One moment, please.", "Let me show you the confirmation." to "Thank you. That will help."),
            listOf("Certainly. Here it is." to "Thank you. I'll verify the details.", "I have a digital copy." to "That's fine. You can show it here.", "Is a driving licence acceptable?" to "I'll confirm which identification we can accept."),
            listOf("Yes, please. Thank you." to "I'll ask someone to help you.", "No, I can manage." to "All right. Your room is ready.", "Could you help me with this bag?" to "Certainly. I'll arrange that."),
            listOf("That's fine. Thank you." to "You're welcome. Enjoy your stay.", "Is breakfast included?" to "Yes, breakfast is included.", "Can I have breakfast a little later?" to "I'll explain the breakfast timings."),
            listOf("I'll check out before noon." to "Certainly. Checkout is by eleven.", "Around eight in the morning." to "All right. We'll note that.", "Can I confirm the time later?" to "Yes, please let us know in advance.")
        )),
    buildPracticalScenario("clinic", "At a clinic reception", "A receptionist", "Book an appointment and explain the reason for your visit in simple terms.",
        listOf("Good morning. Do you have an appointment?", "What would you like to see the doctor for?", "Have you visited this clinic before?", "Would this afternoon be convenient?", "Could you arrive a little early?", "Shall I confirm your appointment?"),
        listOf(
            listOf("Yes, I have an appointment at eleven." to "Please wait while I check.", "No, I'd like to book one." to "Certainly. Which day would you prefer?", "I was asked to come today." to "All right. May I have your details?"),
            listOf("I'd like to discuss a health concern." to "I understand. I'll note that.", "I've had a problem for a few days." to "I'll add that to the appointment note.", "I need a follow-up consultation." to "Certainly. When was your last visit?"),
            listOf("Yes, I visited last month." to "I'll look up your previous visit.", "No, this is my first visit." to "Welcome. I'll help you register.", "I've been here once before." to "All right. Let's check your details."),
            listOf("Yes, that works for me." to "Your appointment is available.", "Do you have a morning slot?" to "I'll check the morning schedule.", "Could I come tomorrow instead?" to "Let me check tomorrow's availability."),
            listOf("Certainly. I'll be there early." to "Thank you. That will help.", "Is ten minutes early enough?" to "Yes, that should be fine.", "What should I bring?" to "Please bring your previous reports if you have them."),
            listOf("Yes, please confirm it." to "Your appointment is confirmed.", "Could you tell me the doctor's name?" to "Certainly. The doctor's name is on your confirmation.", "Can I receive a message confirmation?" to "Yes, we'll send you a message.")
        )),
    buildPracticalScenario("neighbour", "Talking to a neighbour", "A neighbour", "Make friendly conversation about the area and everyday life.",
        listOf("Hello! How are you doing?", "Have you been living here long?", "How do you find this neighbourhood?", "Do you know a good shop nearby?", "Would you like to join us for tea sometime?", "It was nice talking to you. See you around!"),
        listOf(
            listOf("I'm doing well, thank you. How about you?" to "I'm doing well too, thanks.", "I'm fine. Nice to see you." to "Nice to see you too.", "Not bad, thanks." to "Good to hear that."),
            listOf("I've been here for a few years." to "You must know the area well.", "I moved here recently." to "I hope you're settling in well.", "I've lived nearby most of my life." to "That's lovely. You know this place well."),
            listOf("It's peaceful and convenient." to "Yes, most things are close by.", "Traffic can be heavy sometimes." to "That's true, especially in the evening.", "I'm still getting used to it." to "You'll soon get to know the area."),
            listOf("There's a good shop around the corner." to "Thank you. I'll try it.", "Try the shop near the main road." to "I know where that is. Thanks.", "I'm not sure, but I can check." to "That's kind of you."),
            listOf("That would be lovely." to "Great. I'll let you know.", "Sure. Let me know when you're free." to "Of course. Have a good day.", "Thank you. I'd be happy to join." to "It'll be nice to catch up."),
            listOf("Nice talking to you too." to "See you soon.", "Have a good day!" to "You too. Take care.", "See you around." to "Bye for now.")
        )),
    buildPracticalScenario("repair", "Calling for a repair", "A service technician", "Describe a problem and arrange a service visit.",
        listOf("What seems to be the problem?", "When did you first notice it?", "Is it still working?", "Could you share the model number?", "Would tomorrow morning suit you?", "Can I confirm the service address?"),
        listOf(
            listOf("It has stopped working properly." to "What happens when you switch it on?", "It's making an unusual noise." to "When do you hear the noise?", "It starts and then switches off." to "Does it happen every time?"),
            listOf("I noticed it yesterday." to "Has it happened again since then?", "It started this morning." to "All right. I'll note that.", "It's been happening for a few days." to "I see. Let's arrange an inspection."),
            listOf("It works sometimes." to "Thank you for explaining.", "No, it isn't working at all." to "Understood. A visit may be needed.", "It runs, but not normally." to "We'll check it during the visit."),
            listOf("Yes, I'll read it out." to "Thank you. I've noted it.", "I'll send a photo of the label." to "That would be helpful.", "Where can I find the model number?" to "It is usually on the back or side."),
            listOf("Yes, tomorrow morning is fine." to "I'll book the morning slot.", "Could you come in the afternoon?" to "Let me check availability.", "Is there an earlier appointment?" to "I'll see what I can arrange."),
            listOf("Yes, that's correct." to "Thank you. The visit is arranged.", "I'll send the location by message." to "All right. Please send it before the visit.", "Please call when you arrive." to "Certainly. We'll call you.")
        )),
    buildPracticalScenario("making-plans", "Making plans with a friend", "A friend", "Suggest an activity, agree on a time and change plans politely.",
        listOf("Are you free this weekend?", "What would you like to do?", "Would Saturday afternoon work?", "Where should we meet?", "Something has come up. Can we change the time?", "Shall we confirm the plan?"),
        listOf(
            listOf("Yes, I'm free on Sunday." to "Great. What would you like to do?", "I might be free. What's the plan?" to "I was thinking of going out.", "I'm busy on Saturday, but free on Sunday." to "Sunday works for me too."),
            listOf("Let's watch a movie." to "Sounds good. Which movie?", "We could go out for lunch." to "That sounds nice.", "Why don't we visit a nearby place?" to "Good idea. Where shall we go?"),
            listOf("Saturday afternoon is perfect." to "Great. Let's decide the time.", "I'd prefer Sunday morning." to "That's fine with me.", "Could we meet a little later?" to "Sure. What time suits you?"),
            listOf("Let's meet near the bus stop." to "All right. I'll be there.", "We can meet at the entrance." to "Perfect. I'll see you there.", "I'll share the location." to "Thanks. I'll check it."),
            listOf("Sure. What time suits you?" to "How about six in the evening?", "No problem. We can meet later." to "Thanks for understanding.", "I'm sorry, but I may need to reschedule." to "That's okay. Let's find another day."),
            listOf("Yes, see you then." to "Looking forward to it.", "I'll message you the details." to "Great. Talk to you later.", "Perfect. Let's keep in touch." to "Absolutely. See you soon.")
        ))
)