package com.example.jankenapp

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private var gameCount = 0

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 通知の設定
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        // 【テスト用】起動から10秒後に1回だけ通知を出す
        val testWorkRequest = androidx.work.OneTimeWorkRequestBuilder<DailyNotificationWorker>()
            .setInitialDelay(10, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(this).enqueue(testWorkRequest)

        val computerHandText: TextView = findViewById(R.id.computerHandText)
        val resultText: TextView = findViewById(R.id.resultText)
        val rockButton: Button = findViewById(R.id.rockButton)
        val scissorsButton: Button = findViewById(R.id.scissorsButton)
        val paperButton: Button = findViewById(R.id.paperButton)
        // 履歴ボタンを取得
        val historyButton: Button = findViewById(R.id.historyButton)

        // 保存された回数を読み込んでおく
        val pref = getSharedPreferences("janken_prefs", Context.MODE_PRIVATE)
        gameCount = pref.getInt("game_count", 0)

        // じゃんけんボタン
        rockButton.setOnClickListener { playGame(0, computerHandText, resultText) }
        scissorsButton.setOnClickListener { playGame(1, computerHandText, resultText) }
        paperButton.setOnClickListener { playGame(2, computerHandText, resultText) }

        // 【追加】履歴ボタンを押したら、HistoryActivity に移動する！
        historyButton.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            startActivity(intent)
        }
    }

    private fun playGame(playerHand: Int, computerHandText: TextView, resultText: TextView) {
        val hands = arrayOf("✊", "✌️", "🖐️")
        val computerHand = (0..2).random()

        val result = when {
            playerHand == computerHand -> "あいこ！"
            (playerHand == 0 && computerHand == 1) ||
                    (playerHand == 1 && computerHand == 2) ||
                    (playerHand == 2 && computerHand == 0) -> "あなたの勝ち！"
            else -> "コンピュータの勝ち"
        }

        computerHandText.text = hands[computerHand]
        resultText.text = result

        // データの作成と保存（この画面には表示せず、保存だけする）
        gameCount++
        val newHistoryLine = "${gameCount}回目: あなた ${hands[playerHand]} vs ${hands[computerHand]} ➡ $result\n"

        val pref = getSharedPreferences("janken_prefs", Context.MODE_PRIVATE)
        val currentHistory = pref.getString("history_data", "【対戦履歴】\n")?.replace("【対戦履歴】\n", "") ?: ""
        val updatedHistory = "【対戦履歴】\n" + newHistoryLine + currentHistory

        val editor = pref.edit()
        editor.putInt("game_count", gameCount)
        editor.putString("history_data", updatedHistory)
        editor.apply()
    }
}