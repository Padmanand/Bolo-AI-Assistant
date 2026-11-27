package com.scaler.hackos.bolo.localization

import com.scaler.hackos.bolo.data.model.Language

object BoloStrings {

    fun appName(language: Language): String = when (language) {
        Language.ENGLISH -> "BOLO Assistant"
        Language.HINDI -> "बोलो असिस्टेंट"
        Language.KANNADA -> "ಬೋಲೊ ಸಹಾಯಕ"
        Language.TAMIL -> "போலோ உதவி"
        Language.TELUGU -> "బోలో అసిస్టెంట్"
    }

    fun tagline(language: Language): String = when (language) {
        Language.ENGLISH -> "Your Voice. Your Language. Your Digital Assistant."
        Language.HINDI -> "आपकी आवाज। आपकी भाषा। आपका डिजिटल सहायक।"
        Language.KANNADA -> "ನಿಮ್ಮ ಧ್ವನಿ. ನಿಮ್ಮ ಭಾಷೆ. ನಿಮ್ಮ ಡಿಜಿಟಲ್ ಸಹಾಯಕ."
        Language.TAMIL -> "உங்கள் குரல். உங்கள் மொழி. உங்கள் டிஜிட்டல் உதவி."
        Language.TELUGU -> "మీ స్వరం. మీ భాష. మీ డిజిటల్ అసిస్టెంట్."
    }

    fun speakUnderstandAct(language: Language): String = when (language) {
        Language.ENGLISH -> "Speak. Understand. Act."
        Language.HINDI -> "बोलो। समझो। कार्य करो।"
        Language.KANNADA -> "ಮಾತನಾಡಿ. ಅರ್ಥಮಾಡಿಕೊಳ್ಳಿ. ಕಾರ್ಯನಿರ್ವಹಿಸಿ."
        Language.TAMIL -> "பேசு. புரிந்துகொள். செயல்படு."
        Language.TELUGU -> "మాట్లాడండి. అర్థం చేసుకోండి. నిర్వహించండి."
    }

    fun speakNow(language: Language): String = when (language) {
        Language.ENGLISH -> "Tap to Speak"
        Language.HINDI -> "बोलने के लिए दबाएं"
        Language.KANNADA -> "ಮಾತನಾಡಲು ಸ್ಪರ್ಶಿಸಿ"
        Language.TAMIL -> "பேச தட்டவும்"
        Language.TELUGU -> "మాట్లాడేందుకు నొక్కండి"
    }

    fun listening(language: Language): String = when (language) {
        Language.ENGLISH -> "Listening..."
        Language.HINDI -> "सुन रहा हूँ..."
        Language.KANNADA -> "ಆಲಿಸಲಾಗುತ್ತಿದೆ..."
        Language.TAMIL -> "கேட்கிறது..."
        Language.TELUGU -> "వింటోంది..."
    }

    fun navHome(language: Language): String = when (language) {
        Language.ENGLISH -> "Home"
        Language.HINDI -> "होम"
        Language.KANNADA -> "ಮುಖಪುಟ"
        Language.TAMIL -> "முகப்பு"
        Language.TELUGU -> "హోమ్"
    }

    fun navShop(language: Language): String = when (language) {
        Language.ENGLISH -> "Shop & Billing"
        Language.HINDI -> "दुकान व बिलिंग"
        Language.KANNADA -> "ಅಂಗಡಿ ಮತ್ತು ಬಿಲ್ಲಿಂಗ್"
        Language.TAMIL -> "கடை & பில்லிங்"
        Language.TELUGU -> "షాప్ & బిల్లింగ్"
    }

    fun navCivic(language: Language): String = when (language) {
        Language.ENGLISH -> "Civic Services"
        Language.HINDI -> "जन सेवाएँ"
        Language.KANNADA -> "ನಾಗರಿಕ ಸೇವೆಗಳು"
        Language.TAMIL -> "குடிமக்கள் சேவைகள்"
        Language.TELUGU -> "పౌర సేవలు"
    }

    fun navLearn(language: Language): String = when (language) {
        Language.ENGLISH -> "Learn & Education"
        Language.HINDI -> "शिक्षा व ज्ञान"
        Language.KANNADA -> "ಕಲಿಕೆ ಮತ್ತು ಶಿಕ್ಷಣ"
        Language.TAMIL -> "கல்வி & கற்றல்"
        Language.TELUGU -> "నేర్చుకోండి & విద్య"
    }

    fun navMore(language: Language): String = when (language) {
        Language.ENGLISH -> "More & Settings"
        Language.HINDI -> "अधिक व सेटिंग्स"
        Language.KANNADA -> "ಹೆಚ್ಚಿನವು"
        Language.TAMIL -> "மேலும்"
        Language.TELUGU -> "మరిన్ని"
    }

    fun liveAiMode(language: Language): String = when (language) {
        Language.ENGLISH -> "Live AI Mode (Gemini)"
        Language.HINDI -> "लाइव AI मोड (जेमिनी)"
        Language.KANNADA -> "ಲೈವ್ AI ಮೋಡ್"
        Language.TAMIL -> "லைவ் AI பயன்முறை"
        Language.TELUGU -> "లైవ్ AI మోడ్"
    }

    fun demoMode(language: Language): String = when (language) {
        Language.ENGLISH -> "Demo Mode (Simulated)"
        Language.HINDI -> "डेमो मोड (सिम्युलेटेड)"
        Language.KANNADA -> "ಡೆಮೊ ಮೋಡ್"
        Language.TAMIL -> "டெಮೊ பயன்முறை"
        Language.TELUGU -> "డెమో మోడ్"
    }

    fun confirmOrder(language: Language): String = when (language) {
        Language.ENGLISH -> "Confirm Order & Generate Bill"
        Language.HINDI -> "ऑर्डर की पुष्टि करें और बिल बनाएं"
        Language.KANNADA -> "ಆರ್ಡರ್ ಖಚಿತಪಡಿಸಿ ಮತ್ತು ಬಿಲ್ ಮಾಡಿ"
        Language.TAMIL -> "ஆர்டரை உறுதிசெய்து பில் தயாரிக்கவும்"
        Language.TELUGU -> "ఆర్డర్‌ను నిర్ధారించి బిల్లు సృష్టించండి"
    }

    fun confirmDraft(language: Language): String = when (language) {
        Language.ENGLISH -> "Save Civic Complaint Draft"
        Language.HINDI -> "शिकायत ड्राफ्ट सहेजें"
        Language.KANNADA -> "ದೂರು ಕರಡನ್ನು ಉಳಿಸಿ"
        Language.TAMIL -> "புகார் வரைவை சேமிக்கவும்"
        Language.TELUGU -> "ఫిర్యాదు డ్రాఫ్ట్‌ను సేవ్ చేయండి"
    }

    fun editPrompt(language: Language): String = when (language) {
        Language.ENGLISH -> "Edit Command Text"
        Language.HINDI -> "कमांड बदलें"
        Language.KANNADA -> "ಆಜ್ಞೆಯನ್ನು ಸಂಪಾದಿಸಿ"
        Language.TAMIL -> "கட்டளையைத் திருத்து"
        Language.TELUGU -> "కమాండ్ ఎడిట్ చేయండి"
    }

    fun repeatSpeech(language: Language): String = when (language) {
        Language.ENGLISH -> "Listen Response (TTS)"
        Language.HINDI -> "उत्तर सुनें"
        Language.KANNADA -> "ಉತ್ತರ ಆಲಿಸಿ"
        Language.TAMIL -> "பதிலைக் கேளுங்கள்"
        Language.TELUGU -> "సమాధానం వినండి"
    }

    fun totalSales(language: Language): String = when (language) {
        Language.ENGLISH -> "Total Sales"
        Language.HINDI -> "कुल बिक्री"
        Language.KANNADA -> "ಒಟ್ಟು ಮಾರಾಟ"
        Language.TAMIL -> "மொத்த விற்பனை"
        Language.TELUGU -> "మొత్తం అమ్మకాలు"
    }

    fun udharBalance(language: Language): String = when (language) {
        Language.ENGLISH -> "Udhar Balance"
        Language.HINDI -> "कुल बकाया उधार"
        Language.KANNADA -> "ಒಟ್ಟು ಬಾಕಿ (ಉದ್ಧಾರ)"
        Language.TAMIL -> "உத்தார் பாக்கி"
        Language.TELUGU -> "ఉద్ధార్ బాకీ"
    }

    fun catalogueTab(language: Language): String = when (language) {
        Language.ENGLISH -> "Catalogue"
        Language.HINDI -> "कैटलॉग"
        Language.KANNADA -> "ಕ್ಯಾಟಲಾಗ್"
        Language.TAMIL -> "பட்டியல்"
        Language.TELUGU -> "కాటలాగ్"
    }

    fun udharLedgerTab(language: Language): String = when (language) {
        Language.ENGLISH -> "Udhar Ledger"
        Language.HINDI -> "उधार लेजर"
        Language.KANNADA -> "ಉದ್ಧಾರ ಖಾತೆ"
        Language.TAMIL -> "உத்தார் லெட்ஜர்"
        Language.TELUGU -> "ఉద్ధార్ లెడ్జర్"
    }

    fun billsHistoryTab(language: Language): String = when (language) {
        Language.ENGLISH -> "Bills History"
        Language.HINDI -> "बिल इतिहास"
        Language.KANNADA -> "ಬಿಲ್ಲುಗಳ ಇತಿಹಾಸ"
        Language.TAMIL -> "பில்கள் வரலாறு"
        Language.TELUGU -> "బిల్లుల హిస్టరీ"
    }

    fun clearUdharBtn(language: Language): String = when (language) {
        Language.ENGLISH -> "Clear Udhar"
        Language.HINDI -> "उधार चुकता करें"
        Language.KANNADA -> "ಬಾಕಿ ತೀರಿಸಿ"
        Language.TAMIL -> "பாக்கி தீர்க்கவா"
        Language.TELUGU -> "బాకీ క్లియర్ చేయండి"
    }

    fun itemsCount(count: Int, language: Language): String = when (language) {
        Language.ENGLISH -> "$count items"
        Language.HINDI -> "$count सामान"
        Language.KANNADA -> "$count ವಸ್ತುಗಳು"
        Language.TAMIL -> "$count பொருட்கள்"
        Language.TELUGU -> "$count వస్తువులు"
    }
}
