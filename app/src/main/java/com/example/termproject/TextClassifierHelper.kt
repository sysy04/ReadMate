package com.example.termproject

import android.content.Context
import android.util.Log
import org.tensorflow.lite.task.text.nlclassifier.NLClassifier

class TextClassifierHelper(context: Context) {

    private val classifier: NLClassifier = NLClassifier.createFromFile(context, "text_classification_v2.tflite")

    fun preprocessText(text: String): String {
        return text
            .lowercase()
            .replace(Regex("[^a-zA-Z가-힣0-9\\s]"), "")  // 특수문자 제거
            .replace(Regex("\\s+"), " ")                // 중복 공백 제거
            .trim()
    }

    fun classify(text: String): String {
        val cleanText = preprocessText(text)  // 여기에 적용!
        val results = classifier.classify(cleanText)

        for (result in results) {
            Log.d("Text Emotion Analysis", "Label: ${result.label}, Score: ${result.score}")
        }

        val negativeScore = results.find { it.label.lowercase() == "negative" }?.score ?: 0f
        val best = results.maxByOrNull { it.score }

        return when {
            negativeScore >= 0.4f -> "negative"
            best != null -> best.label
            else -> "unknown"
        }
    }
}
