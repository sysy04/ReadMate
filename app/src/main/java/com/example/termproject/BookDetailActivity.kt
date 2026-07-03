package com.example.termproject

import NaverBookItem
import android.os.Bundle
import android.widget.TextView
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BookDetailActivity : AppCompatActivity() {

    private lateinit var translator: Translator  // Google Translate API 호출 클래스

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_detail)

        translator = Translator("AIzaSyAksSUq-BCjA3m7QjPuzzAOHXMyWQlLWjs")

        val btnTranslate = findViewById<ImageButton>(R.id.btnTranslate)
        val textDescription = findViewById<TextView>(R.id.textDescription)

        val book = intent.getSerializableExtra("book") as? NaverBookItem
        if (book != null) {
            findViewById<TextView>(R.id.textTitle).text = book.title
            findViewById<TextView>(R.id.textAuthor).text = book.author
            findViewById<TextView>(R.id.textPublisher).text = book.publisher
            findViewById<TextView>(R.id.textPubdate).text = book.pubdate
            textDescription.text = book.description

            Glide.with(this).load(book.image).into(findViewById(R.id.imageCover))
        }

        // 번역 버튼 클릭 시 설명 텍스트 번역
        btnTranslate.setOnClickListener {
            val originalText = textDescription.text.toString()

            lifecycleScope.launch {
                try {
                    val sourceLang = withContext(Dispatchers.IO) {
                        translator.detectLanguage(originalText)  // 언어 자동 감지
                    }

                    // 한국어가 아닌 경우에만 번역 수행
                    if (sourceLang != "ko") {
                        val translatedText = withContext(Dispatchers.IO) {
                            translator.translateText(originalText, sourceLang, "ko")
                        }
                        textDescription.text = translatedText
                    } else {
                        textDescription.text = originalText
                    }
                } catch (e: Exception) {
                    textDescription.text = "번역 실패: ${e.message}"
                }
            }
        }
    }
}
