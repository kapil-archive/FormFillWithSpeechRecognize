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
    private lateinit var nerModel: TinyNERModel
    private lateinit var tokenizer: BertTokenizer
    // Running transcript
    private var fullSpeechText = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        checkAudioPermission()

        nerModel = TinyNERModel(this)
        tokenizer = BertTokenizer(this)

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)

        speechIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {

            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )

            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)

            // Increase silence timeout
            putExtra(
                RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS,
                20000
            )

            putExtra(
                RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS,
                20000
            )
        }

        speechRecognizer.setRecognitionListener(listener)

        binding.startBtn.setOnClickListener {

            fullSpeechText = ""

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

            val matches =
                bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)

            if (!matches.isNullOrEmpty()) {

                val spokenText = matches[0]

                fullSpeechText = spokenText

                binding.liveSpeechText.text = fullSpeechText

                processSpeech(fullSpeechText)
            }
        }

        override fun onResults(bundle: Bundle?) {

            val matches =
                bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)

            if (!matches.isNullOrEmpty()) {

                val spokenText = matches[0]

                fullSpeechText = spokenText

                binding.liveSpeechText.text = fullSpeechText

                processSpeech(fullSpeechText)
            }
        }

        override fun onError(error: Int) {

            Log.e("SpeechRecognizer", "Error code: $error")
        }

        override fun onReadyForSpeech(params: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}
        override fun onEvent(eventType: Int, params: Bundle?) {}
    }

    fun startListening() {

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        ) {

            speechRecognizer.cancel()

            speechRecognizer.startListening(speechIntent)
        }
    }

    fun stopListening() {

        speechRecognizer.stopListening()
    }

    // NLP processing
    fun processSpeech(text: String) {

        val entity = SpeechEntityParser.parse(text)

        entity.name?.let {
            binding.nameEditText.setText(it)
        }

        entity.age?.let {
            binding.ageEditText.setText(it)
        }

        entity.email?.let {
            binding.emailEditText.setText(it)
        }
    }

    override fun onDestroy() {

        super.onDestroy()

        speechRecognizer.destroy()
    }
}