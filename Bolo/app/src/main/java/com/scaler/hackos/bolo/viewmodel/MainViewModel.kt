package com.scaler.hackos.bolo.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.scaler.hackos.bolo.data.model.AiIntentResult
import com.scaler.hackos.bolo.data.model.CivicComplaint
import com.scaler.hackos.bolo.data.model.Customer
import com.scaler.hackos.bolo.data.model.LearningLesson
import com.scaler.hackos.bolo.data.model.OrderItem
import com.scaler.hackos.bolo.data.model.Transaction
import com.scaler.hackos.bolo.data.repository.BoloRepository
import com.scaler.hackos.bolo.service.ai.AiRepository
import com.scaler.hackos.bolo.service.voice.VoiceServiceHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

class MainViewModel(application: Application) : AndroidViewModel(application) {

    val repository = BoloRepository(application)
    private val aiRepository = AiRepository()
    val voiceService = VoiceServiceHelper(application)

    private val _isOverlayVisible = MutableStateFlow(false)
    val isOverlayVisible: StateFlow<Boolean> = _isOverlayVisible.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    private val _aiResult = MutableStateFlow<AiIntentResult?>(null)
    val aiResult: StateFlow<AiIntentResult?> = _aiResult.asStateFlow()

    private val _lastCreatedTransaction = MutableStateFlow<Transaction?>(null)
    val lastCreatedTransaction: StateFlow<Transaction?> = _lastCreatedTransaction.asStateFlow()

    init {
        // Collect voice recognition text and feed to AI service
        viewModelScope.launch(Dispatchers.Default) {
            voiceService.recognizedText.collect { text ->
                if (text.length > 0) {
                    processVoiceQuery(text)
                }
            }
        }
    }

    fun startListening() {
        _isOverlayVisible.value = true
        _aiResult.value = null
        voiceService.startListening(repository.currentLanguage.value)
    }

    fun dismissOverlay() {
        _isOverlayVisible.value = false
        voiceService.stopListening()
        voiceService.stopSpeaking()
    }

    fun processVoiceQuery(query: String) {
        viewModelScope.launch(Dispatchers.Default) {
            _isAiLoading.value = true
            _aiResult.value = null
            try {
                var result = aiRepository.processUserSpeech(
                    speechText = query,
                    language = repository.currentLanguage.value,
                    isLiveMode = repository.isLiveAiEnabled.value,
                    apiKey = repository.geminiApiKey.value
                )

                if (result is AiIntentResult.ShopOrderIntent) {
                    val shopIntent = result
                    val currentCustomers = repository.dao.customersFlow.value
                    val currentProducts = repository.dao.productsFlow.value
                    val qLower = query.lowercase(Locale.ROOT)

                    // 1. Match spoken speech-to-text name against existing customers in SQLite database
                    var matchedCustomerName: String? = null
                    for (c in currentCustomers) {
                        val cNameLower = c.name.lowercase(Locale.ROOT)
                        val parts = cNameLower.split(" ")
                        for (k in 0..parts.lastIndex) {
                            val p = parts.get(k)
                            if (p.length > 2 && qLower.contains(p)) {
                                matchedCustomerName = c.name
                                break
                            }
                        }
                        if (matchedCustomerName != null) break
                    }

                    if (matchedCustomerName != null) {
                        val oldName = shopIntent.customerName
                        val newSummary = shopIntent.summaryText.replace(oldName, matchedCustomerName)
                        result = shopIntent.copy(
                            customerName = matchedCustomerName,
                            summaryText = newSummary
                        )
                    }

                    // 2. Match spoken speech-to-text items against active products in SQLite Catalogue
                    val matchedItems = ArrayList<OrderItem>()
                    var grandTotal = 0.0

                    for (product in currentProducts) {
                        val pName = product.name.lowercase(Locale.ROOT)
                        val pNameReg = product.nameRegional.lowercase(Locale.ROOT)

                        if (qLower.contains(pName) || (pNameReg.length > 0 && qLower.contains(pNameReg))) {
                            val qty = extractQtyFromSpeech(qLower)
                            val itemTotal = qty * product.price
                            matchedItems.add(
                                OrderItem(
                                    productName = product.name,
                                    quantity = qty,
                                    unit = product.unit,
                                    unitPrice = product.price,
                                    totalPrice = itemTotal
                                )
                            )
                            grandTotal += itemTotal
                        }
                    }

                    if (matchedItems.size > 0 && result is AiIntentResult.ShopOrderIntent) {
                        val activeShopIntent = result
                        result = activeShopIntent.copy(
                            items = matchedItems,
                            summaryText = "Catalogue Stock Order (${activeShopIntent.customerName}): ${matchedItems.size} items, Total ₹$grandTotal. Proceed to generate bill?"
                        )
                    }
                }

                _aiResult.value = result

                // Automatically speak response summary
                val summary = when (result) {
                    is AiIntentResult.ShopOrderIntent -> result.summaryText
                    is AiIntentResult.CivicComplaintIntent -> result.summaryText
                    is AiIntentResult.LearnQuestionIntent -> result.summaryText
                    is AiIntentResult.GeneralIntent -> result.responseText
                    is AiIntentResult.UnknownIntent -> result.responseText
                }
                voiceService.speak(summary, repository.currentLanguage.value)
            } finally {
                _isAiLoading.value = false
            }
        }
    }

    private fun extractQtyFromSpeech(text: String): Double {
        val words = text.split(" ")
        for (k in 0..words.lastIndex) {
            val w = words.get(k)
            val d = w.toDoubleOrNull()
            if (d != null && d > 0.0 && d < 100.0) return d
            when (w) {
                "ek", "one", "1", "एक", "ಒಂದು", "ஒன்று", "ఒకటి", "ondu", "ondru", "okati" -> return 1.0
                "do", "two", "2", "दो", "ಎರಡು", "இரண்டு", "ರెండు", "eradu", "irandu", "rendu" -> return 2.0
                "teen", "three", "3", "तीन", "ಮೂರು", "மூன்று", "మూడు", "mooru", "moondru", "moodu" -> return 3.0
                "chaar", "four", "4", "चार", "ನಾಲ್ಕು", "நான்கு", "నాలుగు", "naalku", "naangu", "naalugu" -> return 4.0
                "paanch", "five", "5", "पांच", "ಐದು", "ಐందు", "ఐదు", "aidhu", "ainthu" -> return 5.0
            }
        }
        return 1.0
    }

    fun confirmAiAction(intent: AiIntentResult) {
        viewModelScope.launch(Dispatchers.Default) {
            when (intent) {
                is AiIntentResult.ShopOrderIntent -> {
                    if (intent.paymentMode.lowercase(Locale.ROOT) == "delete") {
                        repository.dao.deleteCustomerByName(intent.customerName)
                        repository.dao.refreshAllData()
                    } else {
                        var total = 0.0
                        for (item in intent.items) {
                            total += item.totalPrice
                        }

                        // Match or create customer record in SQLite to link customer_id for Udhar ledger updates
                        val currentCustomers = repository.dao.customersFlow.value
                        var customerId: Long? = null

                        for (c in currentCustomers) {
                            val cNameLower = c.name.lowercase(Locale.ROOT)
                            val targetNameLower = intent.customerName.lowercase(Locale.ROOT)
                            if (cNameLower.contains(targetNameLower) || targetNameLower.contains(cNameLower)) {
                                customerId = c.id
                                break
                            }
                        }

                        val isCreditTx = intent.paymentMode.lowercase(Locale.ROOT) == "credit" || intent.isCredit

                        if (isCreditTx) {
                            if (customerId == null) {
                                customerId = repository.dao.insertCustomer(
                                    Customer(
                                        name = intent.customerName,
                                        phone = "+91 98765 00000",
                                        udharBalance = 0.0,
                                        lastTransactionDate = "2026-03-03"
                                    )
                                )
                            }
                        }

                        val tx = Transaction(
                            customerId = customerId,
                            customerName = intent.customerName,
                            items = intent.items,
                            totalAmount = total,
                            paymentMode = if (intent.isCredit) "CREDIT" else intent.paymentMode,
                            timestamp = "2026-03-03 11:00 AM",
                            isSynced = false
                        )
                        repository.dao.insertTransaction(tx)
                        repository.dao.refreshAllData()
                        _lastCreatedTransaction.value = tx
                    }
                }
                is AiIntentResult.CivicComplaintIntent -> {
                    val complaint = CivicComplaint(
                        category = intent.category,
                        description = intent.description,
                        location = if (intent.locationHint.length == 0) "Ward Area" else intent.locationHint,
                        severity = intent.severity,
                        status = "Local Draft",
                        timestamp = "2026-03-03 11:00 AM",
                        isSynced = false,
                        aiSuggestedAction = "Draft registered in local system."
                    )
                    repository.dao.insertCivicComplaint(complaint)
                    repository.dao.refreshAllData()
                }
                is AiIntentResult.LearnQuestionIntent -> {
                    val lesson = LearningLesson(
                        subject = intent.subject,
                        topic = intent.topic,
                        explanation = intent.explanationText,
                        indianExample = intent.indianExample,
                        quizQuestions = intent.quiz,
                        difficulty = "Beginner",
                        timestamp = "2026-03-03 11:00 AM"
                    )
                    repository.dao.insertLearningLesson(lesson)
                    repository.dao.refreshAllData()
                }
                else -> {}
            }
            _isOverlayVisible.value = false
            voiceService.stopListening()
            voiceService.stopSpeaking()
        }
    }

    fun dismissReceipt() {
        _lastCreatedTransaction.value = null
    }

    override fun onCleared() {
        super.onCleared()
        repository.dao.refreshAllData()
    }
}
