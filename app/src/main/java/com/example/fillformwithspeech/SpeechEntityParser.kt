package com.example.fillformwithspeech

data class SpeechEntity(
    val name: String? = null,
    val age: String? = null,
    val email: String? = null
)

object SpeechEntityParser {

    private val emailRegex =
        Regex("[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+")

    private val ageRegex =
        Regex("\\b(\\d{1,3})\\b")

    fun parse(text: String): SpeechEntity {

        val lower = text.lowercase()

        var name: String? = null
        var age: String? = null
        var email: String? = null

        // EMAIL
        emailRegex.find(lower)?.let {
            email = it.value
        }

        // AGE
        ageRegex.find(lower)?.let {
            val value = it.value.toInt()
            if (value in 1..120) {
                age = value.toString()
            }
        }

        // NAME patterns
        when {
            lower.contains("my name is") -> {
                name = extractName(lower, "my name is")
            }

            lower.contains("i am") -> {
                name = extractName(lower, "i am")
            }

            lower.contains("i'm") -> {
                name = extractName(lower, "i'm")
            }
        }

        return SpeechEntity(name, age, email)
    }

    private fun extractName(text: String, key: String): String {

        val part = text.substringAfter(key)

        val cleaned = part
            .replace(",", " ")
            .replace("email", "")
            .replace("age", "")
            .replace("years", "")
            .replace("old", "")
            .trim()

        val words = cleaned.split(" ")

        return words.take(2).joinToString(" ").replaceFirstChar { it.uppercase() }
    }
}