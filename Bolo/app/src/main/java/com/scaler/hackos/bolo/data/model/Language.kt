package com.scaler.hackos.bolo.data.model

enum class Language(
    val code: String,
    val localeTag: String,
    val displayName: String,
    val nativeName: String,
    val flagEmoji: String
) {
    ENGLISH("en", "en-IN", "English", "English", "🇮🇳"),
    HINDI("hi", "hi-IN", "Hindi", "हिंदी", "🇮🇳"),
    KANNADA("kn", "kn-IN", "Kannada", "ಕನ್ನಡ", "🇮🇳"),
    TAMIL("ta", "ta-IN", "Tamil", "தமிழ்", "🇮🇳"),
    TELUGU("te", "te-IN", "Telugu", "తెలుగు", "🇮🇳");

    companion object {
        fun fromCode(code: String): Language {
            for (lang in entries) {
                if (lang.code.equals(code, ignoreCase = true)) {
                    return lang
                }
            }
            return HINDI
        }
    }
}
