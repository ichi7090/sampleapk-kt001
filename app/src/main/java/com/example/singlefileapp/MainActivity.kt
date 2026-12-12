package com.example.singlefileapp

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.FrameLayout
import android.widget.Toast
import java.net.HttpURLConnection
import java.net.URL

// 各画面が共通で実装するインターフェース（タイトルやメニューをActionBarへ渡すため）
interface AppScreen {
    val title: String
    fun buildView(): View
    fun onCreateOptionsMenu(menu: Menu) {}
    fun onOptionsItemSelected(item: MenuItem): Boolean = false
}

class MainActivity : Activity() {

    private lateinit var screenContainer: FrameLayout
    private val backStack = ArrayDeque<() -> AppScreen>()
    private var currentScreenFactory: (() -> AppScreen)? = null
    private var currentScreen: AppScreen? = null

    val mainHandler = Handler(Looper.getMainLooper())
    lateinit var prefs: SharedPreferences
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("app_settings", Context.MODE_PRIVATE)

        screenContainer = FrameLayout(this)
        setContentView(screenContainer)

        navigateTo(addToBackStack = false) { MainScreen(this) }
    }

    fun navigateTo(addToBackStack: Boolean = true, screenFactory: () -> AppScreen) {
        if (addToBackStack && currentScreenFactory != null) {
            backStack.addLast(currentScreenFactory!!)
        }
        currentScreenFactory = screenFactory
        renderScreen(screenFactory())
    }

    fun goBack(): Boolean {
        val prevFactory = backStack.removeLastOrNull() ?: return false
        currentScreenFactory = prevFactory
        renderScreen(prevFactory())
        return true
    }

    private fun renderScreen(screen: AppScreen) {
        currentScreen = screen
        // ActionBarにタイトルと「戻る矢印（階層があるときのみ）」を設定
        actionBar?.apply {
            title = screen.title
            setDisplayHomeAsUpEnabled(backStack.isNotEmpty())
        }
        // 右上オプションメニューを再構築
        invalidateOptionsMenu()

        screenContainer.removeAllViews()
        screenContainer.addView(screen.buildView())
    }

    // システム標準の右上メニュー構築
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        currentScreen?.onCreateOptionsMenu(menu)
        return true
    }

    // システム標準の左上「←」および右上メニュータップ時の処理
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            goBack()
            return true
        }
        if (currentScreen?.onOptionsItemSelected(item) == true) {
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (!goBack()) {
            super.onBackPressed()
        }
    }

    // ==========================================
    // 標準UIヘルパー（dp換算・ダイアログ・トースト・設定）
    // ==========================================

    /** dp値を端末解像度に応じたpxへ変換する */
    fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }

    fun showAlert(title: String, message: String) {
        mainHandler.post {
            AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show()
        }
    }

    fun getSetting(key: String, defaultValue: String = ""): String {
        return prefs.getString(key, defaultValue) ?: defaultValue
    }

    fun saveSetting(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    fun showToast(message: String) {
        mainHandler.post {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }
    }

    fun httpGetAsync(urlString: String, onResult: (Result<String>) -> Unit) {
        Thread {
            try {
                val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 5000
                    readTimeout = 5000
                }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val body = stream?.bufferedReader()?.use { it.readText() } ?: ""
                mainHandler.post {
                    if (code in 200..299) {
                        onResult(Result.success(body))
                    } else {
                        onResult(Result.failure(RuntimeException("HTTP $code: $body")))
                    }
                }
            } catch (e: Exception) {
                mainHandler.post { onResult(Result.failure(e)) }
            }
        }.start()
    }
}
