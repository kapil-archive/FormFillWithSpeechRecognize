package com.example.fillformwithspeech

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.fillformwithspeech.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var speechRecognizer: SpeechRecognizer
    private lateinit var speechIntent: Intent

    private val RECORD_PERMISSION_CODE = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Request permission at start
        checkAudioPermission()

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)

        speechIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        speechIntent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )
        speechIntent.putExtra(
            RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS,
            20000
        )
        speechIntent.putExtra(
            RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS,
            20000
        )


        speechRecognizer.setRecognitionListener(listener)

        binding.startBtn.setOnClickListener {
            binding.liveSpeechText.text = ""
            startListening()
        }

        binding.stopBtn.setOnClickListener {
            stopListening()
        }
    }


    // Permission check
    private fun checkAudioPermission() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                RECORD_PERMISSION_CODE
            )
        }
    }

    // Permission result
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == RECORD_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {
                binding.liveSpeechText.text = "Permission Granted"
            } else {
                binding.liveSpeechText.text = "Microphone Permission Required"
            }
        }
    }

    private val listener = object : RecognitionListener {

        override fun onPartialResults(bundle: Bundle?) {
            val matches = bundle?.getStringArrayList(
                SpeechRecognizer.RESULTS_RECOGNITION
            )

            matches?.let {
                val spokenText = it[0]

                // Show live speech
                binding.liveSpeechText.text = spokenText

                processSpeech(spokenText)
            }
        }

        override fun onResults(bundle: Bundle?) {

            val matches = bundle?.getStringArrayList(
                SpeechRecognizer.RESULTS_RECOGNITION
            )

            matches?.let {

                val spokenText = it[0]

                binding.liveSpeechText.text = spokenText

                processSpeech(spokenText)
            }

        }

        override fun onReadyForSpeech(params: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}
        override fun onError(error: Int) {}
        override fun onEvent(eventType: Int, params: Bundle?) {}
    }

    fun startListening() {

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        ) {

            speechRecognizer.cancel() // important
            speechRecognizer.startListening(speechIntent)
        }
    }

    fun stopListening() {
        speechRecognizer.stopListening()
    }

    fun processSpeech(text: String) {

        val formData = SpeechNLPParser.parse(text)

        formData.name?.let {
            binding.nameEditText.setText(it)
        }

        formData.age?.let {
            binding.ageEditText.setText(it)
        }

        formData.email?.let {
            binding.emailEditText.setText(it)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        speechRecognizer.destroy()
    }
}