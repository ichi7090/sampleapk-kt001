package com.example.singlefileapp

import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainScreen(private val app: MainActivity) : AppScreen {

    override val title: String = "メイン"

    private lateinit var inputField: EditText
    private lateinit var logArea: TextView

    companion object {
        private const val MENU_SETTINGS = 1
    }

    override fun onCreateOptionsMenu(menu: Menu) {
        menu.add(0, MENU_SETTINGS, 0, "設定").apply {
            setIcon(android.R.drawable.ic_menu_preferences)
            setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM)
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == MENU_SETTINGS) {
            app.navigateTo(addToBackStack = true) { SettingsScreen(app) }
            return true
        }
        return false
    }

    override fun buildView(): View {
        val pad = app.dp(16)
        val rootLayout = LinearLayout(app).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }

        val savedEndpoint = app.getSetting("endpoint_url", "（未設定）")
        val savedUser = app.getSetting("user_name", "ゲスト")
        val summaryText = TextView(app).apply {
            text = "ユーザー: $savedUser\n接続先: $savedEndpoint"
            textSize = 14f
            setPadding(0, 0, 0, app.dp(12))
        }

        inputField = EditText(app).apply {
            hint = "送信データまたはメモを入力"
            textSize = 16f
        }

        // Material標準のアクセントカラーボタン（Widget.Material.Button.Colored）
        val runBtn = Button(app, null, 0, android.R.style.Widget_Material_Button_Colored).apply {
            text = "実行"
            setOnClickListener { onExecute() }
        }

        logArea = TextView(app).apply {
            text = "--- 実行ログ ---\n"
            textSize = 14f
            setPadding(0, app.dp(12), 0, 0)
        }
        val scrollView = ScrollView(app).apply {
            addView(logArea)
        }

        rootLayout.addView(summaryText)
        rootLayout.addView(inputField)
        rootLayout.addView(runBtn, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = app.dp(8)
        })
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
