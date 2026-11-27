# ProGuard / R8 Keep Rules for BOLO Android App

# Keep Gson Serialized Data Models
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep class com.scaler.hackos.bolo.data.model.** { *; }

# Keep Firebase & Play Services
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# Keep Kotlin Coroutines
-keepclassmembers class * extends kotlinx.coroutines.internal.MainDispatcherFactory {
    public <init>();
}
-keepclassmembers class kotlinx.coroutines.android.AndroidDispatcherFactory {
    public <init>();
}

# Keep Android Speech Recognizer & TTS
-keep class android.speech.SpeechRecognizer { *; }
-keep class android.speech.tts.TextToSpeech { *; }
