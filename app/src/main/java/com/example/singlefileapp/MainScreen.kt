package com.example.singlefileapp

import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainScreen(private val app: MainActivity) {

    private lateinit var endpointSummary: TextView
    private lateinit var inputField: EditText
    private lateinit var logArea: TextView

    fun buildView(): View {
        val rootLayout = LinearLayout(app).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
            setBackgroundColor(Color.WHITE)
        }

        // ヘッダー行（タイトル ＋ 設定ボタン）
        val headerRow = LinearLayout(app).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 24)
        }
        val titleText = TextView(app).apply {
            text = "メイン画面"
            textSize = 22f
            setTextColor(Color.BLACK)
        }
        val settingsBtn = Button(app).apply {
            text = "設定"
            setOnClickListener {
                app.navigateTo(addToBackStack = true) {
                    SettingsScreen(app).buildView()
                }
            }
        }
        headerRow.addView(titleText, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f))
        headerRow.addView(settingsBtn)

        // 現在の設定値の表示
        val savedEndpoint = app.getSetting("endpoint_url", "（未設定）")
        val savedUser = app.getSetting("user_name", "ゲスト")
        endpointSummary = TextView(app).apply {
            text = "ユーザー: $savedUser\n接続先: $savedEndpoint"
            textSize = 14f
            setTextColor(Color.DKGRAY)
            setBackgroundColor(Color.parseColor("#F5F5F5"))
            setPadding(24, 24, 24, 24)
        }

        // 入力欄
        inputField = EditText(app).apply {
            hint = "送信データまたはメモを入力..."
            textSize = 16f
        }

        // 実行ボタン
        val runBtn = Button(app).apply {
            text = "処理を実行"
            textSize = 16f
            setOnClickListener { onExecute() }
        }

        // ログ出力エリア
        logArea = TextView(app).apply {
            text = "--- 実行ログ ---\n"
            textSize = 14f
            setTextColor(Color.BLACK)
            setPadding(16, 24, 16, 16)
        }
        val scrollView = ScrollView(app).apply {
            addView(logArea)
        }

        rootLayout.addView(headerRow)
        rootLayout.addView(endpointSummary)
        rootLayout.addView(inputField)
        rootLayout.addView(runBtn)
        rootLayout.addView(scrollView, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            0,
            1.0f
        ))

        return rootLayout
    }

    private fun onExecute() {
        val text = inputField.text.toString().ifBlank { "(空入力)" }
        val user = app.getSetting("user_name", "ゲスト")
        val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        logArea.append("[$time] ($user) $text\n")
        inputField.text.clear()
    }
}
