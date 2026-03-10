package com.example.fillformwithspeech

object NERParser {

    private val emailRegex =
        Regex("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-z]{2,}")

    private val ageRegex =
        Regex("\\b(\\d{1,3})\\b")

    fun extractEntities(text: String): FormEntity {

        val entity = FormEntity()

        emailRegex.find(text)?.let {
            entity.email = it.value
        }

        ageRegex.find(text)?.let {
            entity.age = it.value
        }

        val words = text.split(" ")

        if (words.isNotEmpty()) {
            entity.name = words[0]
        }

        return entity
    }
}