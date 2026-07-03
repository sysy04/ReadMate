package com.example.termproject

import com.google.cloud.translate.Translate
import com.google.cloud.translate.TranslateOptions

class Translator(private val apiKey: String) {

    private val translate: Translate = TranslateOptions.newBuilder()
        .setApiKey(apiKey)
        .build()
        .service

    // 1. 언어 감지 함수 추가
    fun detectLanguage(text: String): String {
        val detection = translate.detect(text)
        return detection.language
    }

    // 2. sourceLang → targetLang 번역
    fun translateText(text: String, sourceLanguage: String, targetLanguage: String): String {
        val translation = translate.translate(
            text,
            Translate.TranslateOption.sourceLanguage(sourceLanguage),
            Translate.TranslateOption.targetLanguage(targetLanguage)
        )
        return translation.translatedText
    }

    // 3. sourceLanguage 없이 번역 (자동 감지되어도 OK한 경우)
    fun translateText(text: String, targetLanguage: String): String {
        val translation = translate.translate(
            text,
            Translate.TranslateOption.targetLanguage(targetLanguage)
        )
        return translation.translatedText
    }
}
