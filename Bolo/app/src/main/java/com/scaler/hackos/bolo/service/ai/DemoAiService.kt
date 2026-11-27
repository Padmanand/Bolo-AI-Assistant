package com.scaler.hackos.bolo.service.ai

import com.scaler.hackos.bolo.data.model.AiIntentResult
import com.scaler.hackos.bolo.data.model.Language
import com.scaler.hackos.bolo.data.model.OrderItem
import com.scaler.hackos.bolo.data.model.QuizQuestion
import kotlin.collections.mutableListOf
import kotlin.collections.listOf
import java.util.Locale

class DemoAiService {

    fun processQuery(query: String, language: Language): AiIntentResult {
        val lower = query.lowercase(Locale.ROOT)

        // 0. Customer Account Deletion Intent Matching (All 5 Languages)
        if (lower.contains("delete") || lower.contains("remove") || lower.contains("hatao") ||
            lower.contains("हटाएं") || lower.contains("ಅಳಿಸಿ") || lower.contains("நீக்கு") ||
            lower.contains("తొలగించు")
        ) {
            val customerName = extractCustomerName(query)
            val summaryText = when (language) {
                Language.HINDI -> "ग्राहक खाता हटाएं ($customerName): क्या आप इस ग्राहक को डेटाबेस से हटाना चाहते हैं?"
                Language.KANNADA -> "ಖಾತೆ ಅಳಿಸುವಿಕೆ ($customerName): ಈ ಗ್ರಾಹಕರನ್ನು ಡೇಟಾಬೇಸ್‌ನಿಂದ ಅಳಿಸಬೇಕೇ?"
                Language.TAMIL -> "வாடிக்கையாளர் கணக்கு நீக்கம் ($customerName): இந்த வாடிக்கையாளரை நீக்கவா?"
                Language.TELUGU -> "ఖాతా తొలగింపు ($customerName): ఈ ఖాతాను డేటాబేస్ నుండి తొలగించాలా?"
                Language.ENGLISH -> "Delete Customer Record ($customerName): Confirm to remove customer from local database?"
            }

            return AiIntentResult.ShopOrderIntent(
                customerName = customerName,
                items = listOf(OrderItem("Customer Account Deletion", 1.0, "account", 0.0, 0.0)),
                paymentMode = "DELETE",
                isCredit = false,
                requiresConfirmation = true,
                summaryText = summaryText
            )
        }

        // 1. Multilingual Udhar / Khata Credit Query Detection (All 5 Languages)
        if (lower.contains("khata") || lower.contains("khate") || lower.contains("udhar") ||
            lower.contains("खाता") || lower.contains("खाते") || lower.contains("उधार") ||
            lower.contains("ಖಾತೆ") || lower.contains("ಉದ್ಧಾರ") || lower.contains("கணக்கு") ||
            lower.contains("உத்தார்") || lower.contains("ఖాతా") || lower.contains("ఉద్ధార్") ||
            lower.contains("account") || lower.contains("ledger") || lower.contains("add karo") ||
            lower.contains("add") || lower.contains("சேர்க்க") || lower.contains("ಜೋಡಿಸಿ") || lower.contains("ಸೇರಿಸಿ")
        ) {
            val amount = extractAmount(lower, 300.0)
            val customerName = extractCustomerName(query)

            // Check if specific stock items (sugar, oil, milk, rice) were also mentioned
            val items = mutableListOf<OrderItem>()
            var total = 0.0

            if (lower.contains("cheeni") || lower.contains("sugar") || lower.contains("sakkare") ||
                lower.contains("ಸಕ್ಕರೆ") || lower.contains("sarkkarai") || lower.contains("சர்க்கரை") ||
                lower.contains("panchadara") || lower.contains("పంచదార") || lower.contains("चीनी")
            ) {
                val qty = extractQuantity(lower, 2.0)
                val price = qty * 42.0
                items.add(OrderItem("Sugar (चीनी / ಸಕ್ಕರೆ)", qty, "kg", 42.0, price))
                total += price
            }

            if (lower.contains("tel") || lower.contains("oil") || lower.contains("yenne") ||
                lower.contains("ಎಣ್ಣೆ") || lower.contains("ennai") || lower.contains("எண்ணெய்") ||
                lower.contains("nune") || lower.contains("నూనె") || lower.contains("तेल")
            ) {
                val qty = extractQuantity(lower, 1.0)
                val price = qty * 140.0
                items.add(OrderItem("Cooking Oil (तेल / ಎಣ್ಣೆ)", qty, "L", 140.0, price))
                total += price
            }

            if (items.isEmpty()) {
                items.add(OrderItem("Udhar / Ledger Addition", 1.0, "amount", amount, amount))
                total = amount
            }

            val summaryText = when (language) {
                Language.HINDI -> "उधार लेजर प्रविष्टि ($customerName): ₹$total खाते में जोड़ना। क्या आप लेजर अपडेट करना चाहते हैं?"
                Language.KANNADA -> "ಉದ್ಧಾರ ಖಾತೆ ನಮೂದು ($customerName): ₹$total ಖಾತೆಗೆ ಸೇರಿಸಲಾಗುತ್ತಿದೆ. ಖಾತೆ ನವೀಕರಿಸಬೇಕೇ?"
                Language.TAMIL -> "உத்தார் கணக்கு பதிவு ($customerName): ₹$total சேர்க்கப்பட்டது. லெட்ஜரைப் புதுப்பிக்கவா?"
                Language.TELUGU -> "ఉద్ధార్ ఖాతా నమోదు ($customerName): ₹$total ఖాతాలో జోడించబడింది. లెడ్జర్‌ను అప్‌డేట్ చేయాలా?"
                Language.ENGLISH -> "Udhar Ledger Entry for $customerName: Adding ₹$total to account balance. Confirm to update ledger?"
            }

            return AiIntentResult.ShopOrderIntent(
                customerName = customerName,
                items = items,
                paymentMode = "CREDIT",
                isCredit = true,
                requiresConfirmation = true,
                summaryText = summaryText
            )
        }

        // 2. Multilingual Standard Shop & Billing Intent Matching (All 5 Languages)
        if (lower.contains("cheeni") || lower.contains("sugar") || lower.contains("tel") ||
            lower.contains("oil") || lower.contains("doodh") || lower.contains("milk") ||
            lower.contains("rice") || lower.contains("chawal") || lower.contains("order") ||
            lower.contains("biscuit") || lower.contains("inventory") || lower.contains("stock") ||
            lower.contains("bill") || lower.contains("sakkare") || lower.contains("ಸಕ್ಕರೆ") ||
            lower.contains("sarkkarai") || lower.contains("சர்க்கரை") || lower.contains("panchadara") ||
            lower.contains("పంచదార") || lower.contains("yenne") || lower.contains("ಎಣ್ಣೆ") ||
            lower.contains("ennai") || lower.contains("எண்ணெய்") || lower.contains("nune") ||
            lower.contains("నూనె") || lower.contains("haalu") || lower.contains("ಹಾಲು") ||
            lower.contains("paal") || lower.contains("பால்") || lower.contains("paalu") ||
            lower.contains("పాలు") || lower.contains("akki") || lower.contains("ಅಕ್ಕಿ") ||
            lower.contains("arisi") || lower.contains("அரிசி") || lower.contains("biyyam") ||
            lower.contains("బియ్యం") || lower.contains("चीनी") || lower.contains("तेल") ||
            lower.contains("दूध") || lower.contains("चावल")
        ) {
            val items = mutableListOf<OrderItem>()
            var total = 0.0

            if (lower.contains("cheeni") || lower.contains("sugar") || lower.contains("sakkare") ||
                lower.contains("ಸಕ್ಕರೆ") || lower.contains("sarkkarai") || lower.contains("சர்க்கரை") ||
                lower.contains("panchadara") || lower.contains("పంచదార") || lower.contains("चीनी")
            ) {
                val qty = extractQuantity(lower, 2.0)
                val price = qty * 42.0
                items.add(OrderItem("Sugar (चीनी / ಸಕ್ಕರೆ)", qty, "kg", 42.0, price))
                total += price
            }

            if (lower.contains("tel") || lower.contains("oil") || lower.contains("yenne") ||
                lower.contains("ಎಣ್ಣೆ") || lower.contains("ennai") || lower.contains("எண்ணெய்") ||
                lower.contains("nune") || lower.contains("నూనె") || lower.contains("तेल")
            ) {
                val qty = extractQuantity(lower, 1.0)
                val price = qty * 140.0
                items.add(OrderItem("Cooking Oil (तेल / ಎಣ್ಣೆ)", qty, "L", 140.0, price))
                total += price
            }

            if (lower.contains("doodh") || lower.contains("milk") || lower.contains("haalu") ||
                lower.contains("ಹಾಲು") || lower.contains("paal") || lower.contains("பால்") ||
                lower.contains("paalu") || lower.contains("పాలు") || lower.contains("दूध")
            ) {
                val qty = extractQuantity(lower, 1.0)
                val price = qty * 30.0
                items.add(OrderItem("Milk (दूध / ಹಾಲು)", qty, "L", 30.0, price))
                total += price
            }

            if (lower.contains("chawal") || lower.contains("rice") || lower.contains("akki") ||
                lower.contains("ಅಕ್ಕಿ") || lower.contains("arisi") || lower.contains("அரிசி") ||
                lower.contains("biyyam") || lower.contains("బియ్యం") || lower.contains("चावल")
            ) {
                val qty = extractQuantity(lower, 5.0)
                val price = qty * 60.0
                items.add(OrderItem("Rice (चावल / ಅಕ್ಕಿ)", qty, "kg", 60.0, price))
                total += price
            }

            if (items.isEmpty()) {
                items.add(OrderItem("Sugar (चीनी / ಸಕ್ಕರೆ)", 2.0, "kg", 42.0, 84.0))
                items.add(OrderItem("Cooking Oil (तेल / ಎಣ್ಣೆ)", 1.0, "L", 140.0, 140.0))
                total = 224.0
            }

            val isCredit = lower.contains("udhar") || lower.contains("khata") || lower.contains("बाकी") ||
                           lower.contains("ಬಾಕಿ") || lower.contains("பாக்கி") || lower.contains("బాకీ")
            val customerName = extractCustomerName(query)

            val summaryText = when (language) {
                Language.HINDI -> "इन्वेंट्री बिल तैयार है ($customerName): ${items.size} सामान, कुल ₹$total। क्या आप बिल जनरेट करना चाहते हैं?"
                Language.KANNADA -> "ಇನ್ವೆಂಟರಿ ಬಿಲ್ ಸಿದ್ಧವಾಗಿದೆ ($customerName): ${items.size} ವಸ್ತುಗಳು, ಒಟ್ಟು ₹$total. ಬಿಲ್ ಮಾಡಲು ಬಯಸುವಿರಾ?"
                Language.TAMIL -> "சரக்கு இருப்பு பில் தயார் ($customerName): ${items.size} பொருட்கள், மொத்தம் ₹$total. பில் உருவாக்கவா?"
                Language.TELUGU -> "ఇన్వెంటరీ బిల్లు సిద్ధంగా ఉంది ($customerName): ${items.size} వస్తువులు, మొత్తం ₹$total. బిల్లు రూపొందించాలా?"
                Language.ENGLISH -> "Multilingual Inventory Bill generated for $customerName: ${items.size} items, Total ₹$total (${if (isCredit) "UDHAR LEDGER" else "CASH PAYMENT"}). Confirm to generate bill?"
            }

            return AiIntentResult.ShopOrderIntent(
                customerName = customerName,
                items = items,
                paymentMode = if (isCredit) "CREDIT" else "CASH",
                isCredit = isCredit,
                requiresConfirmation = true,
                summaryText = summaryText
            )
        }

        // 3. Multilingual Civic Services Intent Matching
        if (lower.contains("paani") || lower.contains("water") || lower.contains("light") ||
            lower.contains("road") || lower.contains("gaddha") || lower.contains("garbage") ||
            lower.contains("kachra") || lower.contains("ration") || lower.contains("certificate") ||
            lower.contains("ನೀರು") || lower.contains("ರಸ್ತೆ") || lower.contains("தண்ணீர்") ||
            lower.contains("சாலை") || lower.contains("నీరు") || lower.contains("రోడ్డు")
        ) {
            val category = when {
                lower.contains("paani") || lower.contains("water") || lower.contains("ನೀರು") || lower.contains("தண்ணீர்") || lower.contains("నీరు") -> "Water Supply"
                lower.contains("light") || lower.contains("bijli") -> "Broken Streetlight"
                lower.contains("garbage") || lower.contains("kachra") -> "Garbage Collection"
                lower.contains("ration") -> "Ration Card Issue"
                lower.contains("certificate") -> "Birth Certificate Issue"
                else -> "Road Damage"
            }

            val summaryText = when (language) {
                Language.HINDI -> "नागरिक शिकायत का मसौदा तैयार है: $category। क्या आप इसे स्थानीय वार्ड ड्राफ्ट के रूप में सहेजना चाहते हैं?"
                Language.KANNADA -> "ನಾಗರಿಕ ದೂರಿನ ಕರಡು ಸಿದ್ಧವಾಗಿದೆ: $category. ಸ್ಥಳೀಯ ಕರಡಾಗಿ ಉಳಿಸಬೇಕೇ?"
                Language.TAMIL -> "குடிமக்கள் புகார் வரைவு தயார்: $category. உள்ளூர் வரைவாக சேமிக்கவா?"
                Language.TELUGU -> "పౌర ఫిర్యాదు డ్రాఫ్ಟ್ సిద్ధంగా ఉంది: $category. లోకల్ డ్రాఫ్ట్‌గా సేవ్ చేయాలా?"
                Language.ENGLISH -> "Civic complaint draft prepared for '$category'. Save as local complaint draft?"
            }

            return AiIntentResult.CivicComplaintIntent(
                category = category,
                description = query,
                locationHint = "Ward Market Area",
                severity = if (category == "Water Supply" || category == "Road Damage") "High" else "Medium",
                summaryText = summaryText,
                requiresConfirmation = true
            )
        }

        // 4. Multilingual Learn & Education Intent Matching
        if (lower.contains("speed") || lower.contains("math") || lower.contains("science") ||
            lower.contains("english") || lower.contains("boiler") || lower.contains("chai") ||
            lower.contains("padhai") || lower.contains("gk") || lower.contains("meaning") ||
            lower.contains("ಏನು") || lower.contains("என்ன") || lower.contains("ఏమిటి")
        ) {
            val (subject, topic, explanation, example) = when {
                lower.contains("speed") || lower.contains("math") -> Quadruple(
                    "Mathematics",
                    "Speed & Distance",
                    "Speed measures how much distance a vehicle covers in a given time. Formula: Speed = Distance ÷ Time.",
                    "An auto-rickshaw running at 30 km/hr travels 60 km in 2 hours."
                )
                lower.contains("boiler") || lower.contains("chai") || lower.contains("science") -> Quadruple(
                    "Science",
                    "Boiling Point of Water",
                    "Water boils at 100°C when heated. Steam forms as liquid water turns into gas.",
                    "When making tea at home, water starts bubbling vigorously at 100°C."
                )
                else -> Quadruple(
                    "General Knowledge",
                    "Digital Payments (UPI)",
                    "UPI allows instant money transfers between bank accounts using a mobile phone and QR code.",
                    "Scanning a QR code at a Kirana shop to pay ₹50 for sugar."
                )
            }

            val summaryText = when (language) {
                Language.HINDI -> "पाठ्य व्याख्या: $subject ($topic)। सरल उदाहरण: $example"
                Language.KANNADA -> "ಪಾಠದ ವಿವರಣೆ: $subject ($topic). ಉದಾಹರಣೆ: $example"
                Language.TAMIL -> "பாடம் விளக்கம்: $subject ($topic). உதாரணம்: $example"
                Language.TELUGU -> "పాఠం వివరణ: $subject ($topic). ఉదాహರಣె: $example"
                Language.ENGLISH -> "Lesson: $subject ($topic). Example: $example"
            }

            val quiz = listOf(
                QuizQuestion(
                    question = "What is the speed if an auto travels 60 km in 2 hours?",
                    options = listOf("15 km/h", "30 km/h", "45 km/h", "60 km/h"),
                    correctAnswerIndex = 1,
                    explanation = "Speed = 60 km / 2 hours = 30 km/h"
                )
            )

            return AiIntentResult.LearnQuestionIntent(
                subject = subject,
                topic = topic,
                explanationText = explanation,
                indianExample = example,
                quiz = quiz,
                summaryText = summaryText
            )
        }

        // 5. Fallback General Response
        val generalResponse = when (language) {
            Language.HINDI -> "नमस्ते! मैं बोलो असिस्टेंट हूँ। आप मुझसे दुकान के ऑर्डर, नागरिक शिकायतें या पढ़ाई से जुड़े सवाल पूछ सकते हैं।"
            Language.KANNADA -> "ನಮಸ್ಕಾರ! ನಾನು ಬೋಲೊ ಸಹಾಯಕ. ಅಂಗಡಿ ಆರ್ಡರ್, ನಾಗರಿಕ ದೂರು ಅಥವಾ ಶಿಕ್ಷಣದ ಪ್ರಶ್ನೆಗಳನ್ನು ಕೇಳಿ."
            Language.TAMIL -> "வணக்கம்! நான் போலோ உதவி. கடை ஆர்டர்கள், குடிமக்கள் புகார்கள் அல்லது கல்வி கேள்விகளைக் கேட்கலாம்."
            Language.TELUGU -> "నమస్కారం! నేను బోలో అసిస్టెంట్. మీరు షాప్ ఆర్డర్‌లు, పೌర ఫిర్యాదులు లేదా చదువుకు సంబంధించిన ಪ್ರಶ್ನೆಗಳನ್ನು ಅಡಗಬಹುದು।"
            Language.ENGLISH -> "Hello! I am BOLO Assistant. You can speak to create shop bills, file civic complaints, or learn new topics."
        }

        return AiIntentResult.GeneralIntent(generalResponse)
    }

    private fun extractCustomerName(text: String): String {
        val lower = text.lowercase(Locale.ROOT)
        return when {
            lower.contains("sunita") || lower.contains("सुनीता") || lower.contains("ಸುನೀತಾ") || lower.contains("சுனிதா") || lower.contains("సునీత") -> "Sunita Devi"
            lower.contains("suresh") || lower.contains("सुरेश") || lower.contains("ಸುರೇಶ್") || lower.contains("சுரேஷ்") || lower.contains("సురేష్") -> "Suresh Sharma"
            lower.contains("anil") || lower.contains("अनिल") || lower.contains("ಅನಿಲ್") -> "Anil Gupta"
            lower.contains("priya") || lower.contains("प्रिया") || lower.contains("ಪ್ರಿಯಾ") -> "Priya Sharma"
            lower.contains("mahesh") || lower.contains("महेश") || lower.contains("ಮಹೇಶ್") -> "Mahesh Verma"
            lower.contains("kiran") || lower.contains("किरण") || lower.contains("ಕಿರಣ್") -> "Kiran Reddy"
            lower.contains("rajesh") || lower.contains("राजेश") || lower.contains("ರಾಜೇಶ್") -> "Rajesh Patel"
            lower.contains("ramesh") || lower.contains("रमेश") || lower.contains("ರಮೇಶ್") || lower.contains("ரமேஷ்") || lower.contains("రమేష్") -> "Ramesh Kumar"
            lower.contains("udhar") || lower.contains("khata") || lower.contains("बाकी") -> "Customer Udhar Account"
            else -> "Cash Customer"
        }
    }

    private fun extractAmount(text: String, defaultAmount: Double): Double {
        val words = text.split(Regex("[^0-9.]+"))
        for (w in words) {
            val d = w.toDoubleOrNull()
            if (d != null && d >= 10.0) return d
        }
        return defaultAmount
    }

    private fun extractQuantity(text: String, defaultQty: Double): Double {
        val words = text.split(Regex("\\s+"))
        for (w in words) {
            val d = w.toDoubleOrNull()
            if (d != null && d > 0.0) return d
            when (w) {
                "ek", "one", "1", "एक", "ಒಂದು", "ஒன்று", "ఒకటి", "ondu", "ondru", "okati" -> return 1.0
                "do", "two", "2", "दो", "ಎರಡು", "இரண்டு", "రెండు", "eradu", "irandu", "rendu" -> return 2.0
                "teen", "three", "3", "तीन", "ಮೂರು", "மூன்று", "మూడు", "mooru", "moondru", "moodu" -> return 3.0
                "chaar", "four", "4", "चार", "ನಾಲ್ಕು", "நான்கு", "నాలుగు", "naalku", "naangu", "naalugu" -> return 4.0
                "paanch", "five", "5", "पांच", "ಐದು", "ಐందు", "ఐదు", "aidhu", "ainthu" -> return 5.0
            }
        }
        return defaultQty
    }

    private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
