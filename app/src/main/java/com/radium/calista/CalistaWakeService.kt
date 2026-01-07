package com.radium.calista

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import androidx.core.app.NotificationCompat

class CalistaWakeService : Service(), RecognitionListener {

    private var speechRecognizer: SpeechRecognizer? = null
    private var isListening = false
    private var wakeEnabled = true
    private var lastTriggerTime = 0L  // evita disparo duplo

    companion object {
        private const val CHANNEL_ID = "calista_wake_channel"
        private const val NOTIFICATION_ID = 777
        private const val TAG = "CalistaWakeService"
        private const val TRIGGER_COOLDOWN = 2000L // 2s para não abrir 2x
    }

    override fun onCreate() {
        super.onCreate()

        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Log.e(TAG, "Reconhecimento de voz não disponível.")
            stopSelf()
            return
        }

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechRecognizer?.setRecognitionListener(this)

        startListening()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        when (intent?.action) {
            "PAUSE_WAKE" -> pauseWakeWord()
            "RESUME_WAKE" -> resumeWakeWord()
        }

        if (!isListening && wakeEnabled) {
            startListening()
        }

        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        speechRecognizer?.destroy()
        speechRecognizer = null
    }

    override fun onBind(intent: Intent?): IBinder? = null

    // ================================================================
    // 🔥 CONTROLE DE WAKE WORD
    // ================================================================
    private fun pauseWakeWord() {
        wakeEnabled = false
        speechRecognizer?.cancel()
        isListening = false
        Log.d(TAG, "Wake-word PAUSADA.")
    }

    private fun resumeWakeWord() {
        wakeEnabled = true
        restartListeningWithDelay(800)
        Log.d(TAG, "Wake-word REATIVADA.")
    }

    // ================================================================
    // 🔔 NOTIFICAÇÃO FOREGROUND
    // ================================================================
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Calista - Escuta de voz",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            putExtra("open_calista_voice", true)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            this, 0, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Calista está ouvindo")
            .setContentText("Diga 'Calista' para ativar.")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    // ================================================================
    // 🎤 INICIAR ESCUTA
    // ================================================================
    private fun startListening() {
        if (!wakeEnabled || isListening) return

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }

        try {
            speechRecognizer?.startListening(intent)
            isListening = true
            Log.d(TAG, "🔊 Escutando wake-word...")
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao iniciar reconhecimento: ${e.message}")
            restartListeningWithDelay()
        }
    }

    private fun restartListeningWithDelay(delayMs: Long = 600) {
        if (!wakeEnabled) return

        isListening = false
        Handler(mainLooper).postDelayed({
            startListening()
        }, delayMs)
    }

    // ================================================================
    // 📡 CALLBACKS DO RECONHECIMENTO
    // ================================================================
    override fun onReadyForSpeech(params: Bundle?) {}
    override fun onBeginningOfSpeech() {}
    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}

    override fun onEndOfSpeech() {
        isListening = false
    }

    override fun onError(error: Int) {
        isListening = false
        Log.w(TAG, "Erro no reconhecimento: $error")
        restartListeningWithDelay(1000)
    }

    override fun onResults(results: Bundle?) {
        isListening = false

        if (!wakeEnabled) return

        val texto = results
            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            ?.joinToString(" ")
            ?.lowercase() ?: ""

        processWakeWord(texto)

        restartListeningWithDelay()
    }

    override fun onPartialResults(partialResults: Bundle?) {
        if (!wakeEnabled) return

        val texto = partialResults
            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            ?.joinToString(" ")
            ?.lowercase() ?: ""

        processWakeWord(texto)
    }

    override fun onEvent(eventType: Int, params: Bundle?) {}

    // ================================================================
    // 🚀 PROCESSAR A PALAVRA "CALISTA"
    // ================================================================
    private fun processWakeWord(texto: String) {
        if (texto.contains("calista")) {

            // evita disparo duplo
            val agora = System.currentTimeMillis()
            if (agora - lastTriggerTime < TRIGGER_COOLDOWN) return
            lastTriggerTime = agora

            abrirTelaCalista()
        }
    }

    // ================================================================
    // 🚀 ABRIR A TELA CALISTA
    // ================================================================
    private fun abrirTelaCalista() {
        Log.d(TAG, "🔥 Wake-word detectada → Abrindo a IA")

        val intent = Intent(this, MainActivity::class.java).apply {
            action = Intent.ACTION_MAIN
            addCategory(Intent.CATEGORY_LAUNCHER)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP

            putExtra("open_calista_voice", true)
        }

        startActivity(intent)
    }
}
