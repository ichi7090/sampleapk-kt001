package com.example.singlefileapp

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.Gravity
import android.view.Menu
import android.view.MenuItem
import android.view.MotionEvent
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainScreen(private val app: MainActivity) : AppScreen {

    override val title: String = "メイン"

    private lateinit var inputField: EditText
    private lateinit var logArea: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var miniWebView: WebView
    private var selectedMode: String = "通常モード"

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

    @SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
    override fun buildView(): View {
        val pad = app.dp(16)
        val scrollView = ScrollView(app)
        val rootLayout = LinearLayout(app).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }

        // ------------------------------------------
        // 1. ステータスサマリー
        // ------------------------------------------
        val savedEndpoint = app.getSetting("endpoint_url", "（未設定）")
        val savedUser = app.getSetting("user_name", "ゲスト")
        val summaryText = TextView(app).apply {
            text = "ユーザー: $savedUser / 接続先: $savedEndpoint"
            textSize = 13f
            setPadding(0, 0, 0, app.dp(12))
        }

        // ------------------------------------------
        // 2. ドロップダウン選択 (Spinner)
        // ------------------------------------------
        val modeLabel = TextView(app).apply {
            text = "動作モード (Spinner)"
            textSize = 12f
        }
        val modes = arrayOf("通常モード", "高速スキャン", "省電力モード", "デバッグ検証")
        val modeSpinner = Spinner(app).apply {
            adapter = ArrayAdapter(app, android.R.layout.simple_spinner_dropdown_item, modes)
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                    selectedMode = modes[pos]
                }
                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
        }

        // ------------------------------------------
        // 3. スイッチ (Switch) & チェックボックス (CheckBox)
        // ------------------------------------------
        val toggleRow = LinearLayout(app).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, app.dp(8), 0, app.dp(8))
        }
        val autoSyncSwitch = Switch(app).apply {
            text = "自動更新 "
            isChecked = true
            setOnCheckedChangeListener { _, isChecked ->
                appendLog("スイッチ切替: 自動更新=${if (isChecked) "ON" else "OFF"}")
            }
        }
        val detailCheckBox = CheckBox(app).apply {
            text = "詳細ログ"
            isChecked = false
            setOnCheckedChangeListener { _, isChecked ->
                appendLog("チェック切替: 詳細ログ=${if (isChecked) "有効" else "無効"}")
            }
        }
        toggleRow.addView(autoSyncSwitch, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        toggleRow.addView(detailCheckBox)

        // ------------------------------------------
        // 4. スライダー (SeekBar)
        // ------------------------------------------
        val seekLabel = TextView(app).apply {
            text = "しきい値設定 (SeekBar): 50%"
            textSize = 13f
            setPadding(0, app.dp(4), 0, 0)
        }
        val seekBar = SeekBar(app).apply {
            max = 100
            progress = 50
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, value: Int, fromUser: Boolean) {
                    seekLabel.text = "しきい値設定 (SeekBar): ${value}%"
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {
                    appendLog("しきい値を ${sb?.progress}% に変更")
                }
            })
        }

        // ------------------------------------------
        // 5. テキスト入力 (EditText) & ボタン + プログレスバー
        // ------------------------------------------
        inputField = EditText(app).apply {
            hint = "コマンドまたはメモを入力"
            textSize = 15f
        }

        val actionRow = LinearLayout(app).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, app.dp(4), 0, app.dp(12))
        }
        val runBtn = Button(app, null, 0, android.R.style.Widget_Material_Button_Colored).apply {
            text = "実行"
            setOnClickListener {
                onExecute(seekBar.progress, autoSyncSwitch.isChecked, detailCheckBox.isChecked)
            }
        }
        val dialogBtn = Button(app).apply {
            text = "確認ダイアログ"
            setOnClickListener {
                app.showAlert("現在の状態", "モード: $selectedMode\nしきい値: ${seekBar.progress}%")
            }
        }
        progressBar = ProgressBar(app, null, android.R.attr.progressBarStyleSmall).apply {
            visibility = View.GONE
            setPadding(app.dp(12), 0, 0, 0)
        }
        actionRow.addView(runBtn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        actionRow.addView(dialogBtn)
        actionRow.addView(progressBar)

        // ------------------------------------------
        // 6. ミニ WebView（ローカルHTML描画 / 外部URL表示）
        // ------------------------------------------
        val webLabel = TextView(app).apply {
            text = "ミニ WebView プレビュー"
            textSize = 13f
            setPadding(0, app.dp(4), 0, app.dp(4))
        }
        miniWebView = WebView(app).apply {
            settings.javaScriptEnabled = true
            webViewClient = WebViewClient() // 外部ブラウザを開かず枠内で遷移させる
            // 親ScrollViewにタッチ操作を奪われないようにするお作法
            setOnTouchListener { v, event ->
                if (event.action == MotionEvent.ACTION_DOWN || event.action == MotionEvent.ACTION_MOVE) {
                    v.parent.requestDisallowInterceptTouchEvent(true)
                }
                false
            }
        }
        updateMiniWebView("初期状態", 50)

        // ------------------------------------------
        // 7. 実行ログ表示エリア
        // ------------------------------------------
        logArea = TextView(app).apply {
            text = "--- 操作ログ ---\n"
            textSize = 13f
            setPadding(0, app.dp(12), 0, 0)
        }

        // ルートレイアウトへ順番に配置
        rootLayout.addView(summaryText)
        rootLayout.addView(modeLabel)
        rootLayout.addView(modeSpinner)
        rootLayout.addView(toggleRow)
        rootLayout.addView(seekLabel)
        rootLayout.addView(seekBar)
        rootLayout.addView(inputField)
        rootLayout.addView(actionRow)
        rootLayout.addView(webLabel)
        rootLayout.addView(miniWebView, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            app.dp(160) // 高さを160dpに固定したコンパクト枠
        ))
        rootLayout.addView(logArea)

        scrollView.addView(rootLayout)
        return scrollView
    }

    private fun onExecute(threshold: Int, autoSync: Boolean, detail: Boolean) {
        val text = inputField.text.toString().ifBlank { "(空入力)" }
        progressBar.visibility = View.VISIBLE

        appendLog("実行 [$selectedMode] 入力='$text' 閾値=$threshold% auto=$autoSync detail=$detail")
        updateMiniWebView(text, threshold)
        inputField.text.clear()

        // 0.6秒後にスピナーを消す（擬似非同期処理の演出）
        app.mainHandler.postDelayed({
            progressBar.visibility = View.GONE
        }, 600)
    }

    /**
     * WebView内にHTMLを直接流し込んで簡易ダッシュボードやグラフ・表を描画する例
     */
    private fun updateMiniWebView(latestText: String, threshold: Int) {
        val safeText = latestText
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
        val html = """
            <!DOCTYPE html>
            <html>
            <head>
              <meta name="viewport" content="width=device-width, initial-scale=1.0">
              <style>
                body { font-family: sans-serif; margin: 8px; background: #1e293b; color: #f8fafc; font-size: 13px; }
                .badge { display: inline-block; padding: 2px 8px; background: #0284c7; border-radius: 4px; font-weight: bold; }
                .bar-bg { width: 100%; height: 10px; background: #334155; border-radius: 5px; margin-top: 8px; }
                .bar-fg { width: ${threshold}%; height: 10px; background: #38bdf8; border-radius: 5px; }
              </style>
            </head>
            <body>
              <div>WebView内描画 <span class="badge">$selectedMode</span></div>
              <p style="margin:6px 0;">最新入力: <b>$safeText</b></p>
              <div>しきい値バー: ${threshold}%</div>
              <div class="bar-bg"><div class="bar-fg"></div></div>
            </body>
            </html>
        """.trimIndent()
        miniWebView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }

    private fun appendLog(msg: String) {
        val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        logArea.append("[$time] $msg\n")
    }
}
