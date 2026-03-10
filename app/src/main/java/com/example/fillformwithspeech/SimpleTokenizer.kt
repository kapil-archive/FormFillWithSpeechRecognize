package com.example.fillformwithspeech

object SimpleTokenizer {

    private const val MAX_LEN = 128

    fun tokenize(text: String): Array<IntArray> {

        val tokens = text.lowercase().split(" ")

        val ids = IntArray(MAX_LEN)

        for (i in tokens.indices) {

            if (i >= MAX_LEN) break

            ids[i] = tokens[i].hashCode()
        }

        return arrayOf(ids)
    }
}