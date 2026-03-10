package com.example.fillformwithspeech

object TextVectorizer {

    fun vectorize(text: String): Array<FloatArray> {

        val vector = FloatArray(128)

        val chars = text.toCharArray()

        for (i in chars.indices) {

            if (i >= 128) break

            vector[i] = chars[i].code.toFloat() / 255f
        }

        return arrayOf(vector)
    }
}