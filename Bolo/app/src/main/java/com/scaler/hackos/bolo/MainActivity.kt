package com.scaler.hackos.bolo

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.ViewModelProvider
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.scaler.hackos.bolo.ui.components.*
import com.scaler.hackos.bolo.ui.screens.civic.CivicScreen
import com.scaler.hackos.bolo.ui.screens.home.HomeScreen
import com.scaler.hackos.bolo.ui.screens.learn.LearnScreen
import com.scaler.hackos.bolo.ui.screens.more.MoreScreen
import com.scaler.hackos.bolo.ui.screens.onboarding.OnboardingScreen
import com.scaler.hackos.bolo.ui.screens.shop.ShopScreen
import com.scaler.hackos.bolo.ui.theme.BoloTheme
import com.scaler.hackos.bolo.viewmodel.MainViewModel
import kotlin.arrayOf

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: MainViewModel

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.CAMERA,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        )

        setContent {
            BoloTheme {
                val currentLanguage by viewModel.repository.currentLanguage.collectAsState()
                val isLiveAiEnabled by viewModel.repository.isLiveAiEnabled.collectAsState()
                val geminiApiKey by viewModel.repository.geminiApiKey.collectAsState()

                val products by viewModel.repository.dao.productsFlow.collectAsState()
                val customers by viewModel.repository.dao.customersFlow.collectAsState()
                val transactions by viewModel.repository.dao.transactionsFlow.collectAsState()
                val complaints by viewModel.repository.dao.civicFlow.collectAsState()
                val lessons by viewModel.repository.dao.learningFlow.collectAsState()
                val vocabularyWords by viewModel.repository.dao.vocabularyFlow.collectAsState()

                val isOverlayVisible by viewModel.isOverlayVisible.collectAsState()
                val isListening by viewModel.voiceService.isListening.collectAsState()
                val isSpeaking by viewModel.voiceService.isSpeaking.collectAsState()
                val isAiLoading by viewModel.isAiLoading.collectAsState()
                val partialText by viewModel.voiceService.partialText.collectAsState()
                val recognizedText by viewModel.voiceService.recognizedText.collectAsState()
                val errorMessage by viewModel.voiceService.errorMessage.collectAsState()
                val aiResult by viewModel.aiResult.collectAsState()
                val lastCreatedTransaction by viewModel.lastCreatedTransaction.collectAsState()

                var currentDestination by remember { mutableStateOf(BoloNavDestination.HOME) }
                var showCameraDialog by remember { mutableStateOf(false) }
                var isOnboardingCompleted by remember { mutableStateOf(false) }

                if (!isOnboardingCompleted) {
                    OnboardingScreen(
                        currentLanguage = currentLanguage,
                        onLanguageSelected = { viewModel.repository.setLanguage(it) },
                        onContinue = { isOnboardingCompleted = true }
                    )
                } else {
                    Scaffold(
                        topBar = {
                            BoloTopBar(
                                currentLanguage = currentLanguage,
                                onLanguageSelected = { viewModel.repository.setLanguage(it) },
                                isLiveAiEnabled = isLiveAiEnabled,
                                onToggleLiveAi = { viewModel.repository.setLiveAi(!isLiveAiEnabled) }
                            )
                        },
                        bottomBar = {
                            BoloBottomNav(
                                currentDestination = currentDestination,
                                currentLanguage = currentLanguage,
                                onNavigate = { currentDestination = it }
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (currentDestination) {
                                BoloNavDestination.HOME -> HomeScreen(
                                    currentLanguage = currentLanguage,
                                    isListening = isListening,
                                    onStartListening = { viewModel.startListening() },
                                    onNavigate = { currentDestination = it }
                                )
                                BoloNavDestination.SHOP -> ShopScreen(
                                    products = products,
                                    customers = customers,
                                    transactions = transactions,
                                    currentLanguage = currentLanguage,
                                    onStartVoiceOrder = { viewModel.startListening() },
                                    onClearUdhar = { viewModel.repository.dao.clearCustomerUdhar(it) },
                                    onViewReceipt = { /* shown via dialog */ },
                                    onAddProduct = { viewModel.repository.dao.insertProduct(it) },
                                    onRefresh = { viewModel.repository.dao.refreshAllData() }
                                )
                                BoloNavDestination.CIVIC -> CivicScreen(
                                    complaints = complaints,
                                    currentLanguage = currentLanguage,
                                    onStartVoiceComplaint = { viewModel.startListening() },
                                    onSubmitManualComplaint = { cat, desc ->
                                        val c = com.scaler.hackos.bolo.data.model.CivicComplaint(
                                            category = cat,
                                            description = desc,
                                            location = "Ward 12, Main Market Road",
                                            timestamp = "2026-03-03 11:00 AM",
                                            isSynced = false
                                        )
                                        viewModel.repository.dao.insertCivicComplaint(c)
                                    },
                                    onAttachPhoto = { showCameraDialog = true }
                                )
                                BoloNavDestination.LEARN -> LearnScreen(
                                    lessons = lessons,
                                    vocabularyWords = vocabularyWords,
                                    currentLanguage = currentLanguage,
                                    onStartVoiceQuestion = { viewModel.startListening() },
                                    onScanTextbook = { showCameraDialog = true },
                                    onSpeakWord = { viewModel.voiceService.speak(it, currentLanguage) }
                                )
                                BoloNavDestination.MORE -> MoreScreen(
                                    currentLanguage = currentLanguage,
                                    onLanguageSelected = { viewModel.repository.setLanguage(it) },
                                    isLiveAiEnabled = isLiveAiEnabled,
                                    onToggleLiveAi = { viewModel.repository.setLiveAi(it) },
                                    apiKey = geminiApiKey,
                                    onSaveApiKey = { viewModel.repository.setApiKey(it) },
                                    onResetDatabase = { viewModel.repository.dao.refreshAllData() }
                                )
                            }
                        }
                    }

                    // Voice Overlay Sheet
                    VoiceOverlayDialog(
                        isVisible = isOverlayVisible,
                        isListening = isListening,
                        isSpeaking = isSpeaking,
                        isAiLoading = isAiLoading,
                        partialText = partialText,
                        recognizedText = recognizedText,
                        errorMessage = errorMessage,
                        aiResult = aiResult,
                        currentLanguage = currentLanguage,
                        onDismiss = { viewModel.dismissOverlay() },
                        onStartMic = { viewModel.startListening() },
                        onProcessText = { text -> viewModel.processVoiceQuery(text) },
                        onSpeakTts = { viewModel.voiceService.speak(it, currentLanguage) },
                        onStopTts = { viewModel.voiceService.stopSpeaking() },
                        onConfirmAction = { viewModel.confirmAiAction(it) }
                    )

                    // Receipt Modal Dialog
                    ReceiptDialog(
                        transaction = lastCreatedTransaction,
                        onDismiss = { viewModel.dismissReceipt() }
                    )

                    // Camera View Dialog
                    CameraCaptureView(
                        isVisible = showCameraDialog,
                        onDismiss = { showCameraDialog = false },
                        onPhotoCaptured = {
                            showCameraDialog = false
                            viewModel.processVoiceQuery("Textbook image captured. Please explain this lesson.")
                        }
                    )
                }
            }
        }
    }
}
