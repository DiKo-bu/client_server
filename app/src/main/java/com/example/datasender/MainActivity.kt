package com.example.datasender

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

class MainActivity : AppCompatActivity() {
    private lateinit var urlEditText: EditText
    private lateinit var dataEditText: EditText
    private lateinit var sendButton: Button
    private lateinit var resultTextView: TextView
    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        urlEditText = findViewById(R.id.urlEditText)
        dataEditText = findViewById(R.id.dataEditText)
        sendButton = findViewById(R.id.sendButton)
        resultTextView = findViewById(R.id.resultTextView)

        sendButton.setOnClickListener {
            sendData()
        }
    }

    private fun sendData() {
        val url = urlEditText.text.toString().trim()
        val data = dataEditText.text.toString()

        if (url.isEmpty()) {
            resultTextView.text = "Введите URL"
            return
        }

        resultTextView.text = "Отправка..."

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    val requestBody = data.toRequestBody("text/plain".toMediaTypeOrNull())
                    val request = Request.Builder()
                        .url(url)
                        .post(requestBody)
                        .build()
                    client.newCall(request).execute()
                }
                resultTextView.text = if (response.isSuccessful) {
                    "Успех: ${response.code} ${response.message}"
                } else {
                    "Ошибка: ${response.code} ${response.message}"
                }
            } catch (e: Exception) {
                resultTextView.text = "Ошибка: ${e.message}"
            }
        }
    }
}
