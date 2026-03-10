package com.example.fillformwithspeech

import android.content.Context
import java.io.BufferedReader
import java.io.InputStreamReader

class BertTokenizer(context: Context) {

    private val vocab = HashMap<String, Int>()
    private val maxLen = 128

    init {

        val reader = BufferedReader(
            InputStreamReader(context.assets.open("vocab.txt"))
        )

        var index = 0

        reader.forEachLine {
            vocab[it] = index
            index++
        }

        reader.close()
    }

    fun tokenize(text: String): Array<IntArray> {

        val tokens = text.lowercase().split(" ")

        val inputIds = IntArray(maxLen)

        var i = 0

        for (token in tokens) {

            if (i >= maxLen) break

            inputIds[i] = vocab[token] ?: vocab["[UNK]"] ?: 0

            i++
        }

        return arrayOf(inputIds)
    }
}