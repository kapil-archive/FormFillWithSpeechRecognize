package com.example.fillformwithspeech

object SpeechNLPParser {

    private val emailRegex =
        Regex("[a-zA-Z0-9._-]+@[a-z]+\\.[a-z]+")

    private val ageRegex =
        Regex("\\b(\\d{1,3})\\s*(years?|year|age)?\\b")

    private val nameRegex =
        Regex("(?:my name is|i am|i'm|name is)\\s+([a-zA-Z]+)", RegexOption.IGNORE_CASE)

    fun parse(text: String): FormData {

        val data = FormData()

        // EMAIL
        emailRegex.find(text)?.let {
            data.email = it.value
        }

        // AGE
        ageRegex.find(text)?.let {
            data.age = it.groupValues[1]
        }

        // NAME
        nameRegex.find(text)?.let {
            data.name = it.groupValues[1]
        }

        return data
    }
}