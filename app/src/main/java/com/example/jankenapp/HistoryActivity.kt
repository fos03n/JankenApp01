package com.example.jankenapp

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class HistoryActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        val historyText: TextView = findViewById(R.id.historyText)
        val backButton: Button = findViewById(R.id.backButton)

        // スマホに保存されている履歴データを読み込んで表示する
        val pref = getSharedPreferences("janken_prefs", Context.MODE_PRIVATE)
        val savedHistory = pref.getString("history_data", "【対戦履歴】\nまだ記録がありません")
        historyText.text = savedHistory

        // 戻るボタンを押したときの処理
        backButton.setOnClickListener {
            finish() // 今の画面を閉じて、前の画面（じゃんけん画面）に戻る魔法
        }
    }
}