package com.example.singlefileapp

import android.graphics.Color
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class SettingsScreen(private val app: MainActivity) {

    fun buildView(): View {
        val rootLayout = LinearLayout(app).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
            setBackgroundColor(Color.WHITE)
        }

        val titleText = TextView(app).apply {
            text = "設定画面"
            textSize = 22f
            setTextColor(Color.BLACK)
            setPadding(0, 0, 0, 32)
        }

        // 項目1：ユーザー名
        val userLabel = TextView(app).apply {
            text = "表示ユーザー名"
            textSize = 14f
            setTextColor(Color.DKGRAY)
        }
        val userInput = EditText(app).apply {
            setText(app.getSetting("user_name", ""))
            hint = "例: Yamada"
        }

        // 項目2：接続先URL
        val urlLabel = TextView(app).apply {
            text = "APIエンドポイントURL"
            textSize = 14f
            setTextColor(Color.DKGRAY)
            setPadding(0, 24, 0, 0)
        }
        val urlInput = EditText(app).apply {
            setText(app.getSetting("endpoint_url", ""))
            hint = "例: https://example.com/api"
        }

        // 保存ボタン
        val saveBtn = Button(app).apply {
            text = "保存して戻る"
            textSize = 16f
            setOnClickListener {
                app.saveSetting("user_name", userInput.text.toString().trim())
                app.saveSetting("endpoint_url", urlInput.text.toString().trim())
                app.showToast("設定を保存しました")
                app.goBack()
            }
        }

        // キャンセルボタン
        val cancelBtn = Button(app).apply {
            text = "キャンセル"
            textSize = 16f
            setOnClickListener {
                app.goBack()
            }
        }

        rootLayout.addView(titleText)
        rootLayout.addView(userLabel)
        rootLayout.addView(userInput)
        rootLayout.addView(urlLabel)
        rootLayout.addView(urlInput)
        rootLayout.addView(saveBtn)
        rootLayout.addView(cancelBtn)

        return rootLayout
    }
}
