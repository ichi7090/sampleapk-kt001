package com.example.singlefileapp

import android.text.InputType
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class SettingsScreen(private val app: MainActivity) : AppScreen {

    override val title: String = "設定"

    override fun buildView(): View {
        val pad = app.dp(16)
        val scrollView = ScrollView(app)
        val rootLayout = LinearLayout(app).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }

        // 項目1：ユーザー名
        val userLabel = TextView(app).apply {
            text = "表示ユーザー名"
            textSize = 13f
        }
        val userInput = EditText(app).apply {
            setText(app.getSetting("user_name", ""))
            hint = "例: Yamada"
            inputType = InputType.TYPE_CLASS_TEXT
        }

        // 項目2：接続先URL
        val urlLabel = TextView(app).apply {
            text = "APIエンドポイントURL"
            textSize = 13f
            setPadding(0, app.dp(16), 0, 0)
        }
        val urlInput = EditText(app).apply {
            setText(app.getSetting("endpoint_url", ""))
            hint = "例: https://example.com/api"
            inputType = InputType.TYPE_TEXT_VARIATION_URI
        }

        // 保存ボタン（標準プライマリボタン）
        val saveBtn = Button(app, null, 0, android.R.style.Widget_Material_Button_Colored).apply {
            text = "保存"
            setOnClickListener {
                app.saveSetting("user_name", userInput.text.toString().trim())
                app.saveSetting("endpoint_url", urlInput.text.toString().trim())
                app.showToast("設定を保存しました")
                app.goBack()
            }
        }

        rootLayout.addView(userLabel)
        rootLayout.addView(userInput)
        rootLayout.addView(urlLabel)
        rootLayout.addView(urlInput)
        rootLayout.addView(saveBtn, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = app.dp(24)
        })

        scrollView.addView(rootLayout)
        return scrollView
    }
}
