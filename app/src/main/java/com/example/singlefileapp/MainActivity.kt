package com.example.singlefileapp

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.FrameLayout
import android.widget.Toast
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : Activity() {

    private lateinit var screenContainer: FrameLayout
    private val backStack = ArrayDeque<() -> View>()
    private var currentScreenFactory: (() -> View)? = null

    val mainHandler = Handler(Looper.getMainLooper())
    lateinit var prefs: SharedPreferences
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("app_settings", Context.MODE_PRIVATE)

        screenContainer = FrameLayout(this)
        setContentView(screenContainer)

        // 初期画面（メイン画面）を表示
        navigateTo(addToBackStack = false) { MainScreen(this).buildView() }
    }

    /**
     * 画面を切り替える共通メソッド
     * @param addToBackStack trueの場合、端末の戻るボタンで前の画面に戻れるように履歴へ積む
     * @param screenFactory 表示する画面のViewを生成するラムダ
     */
    fun navigateTo(addToBackStack: Boolean = true, screenFactory: () -> View) {
        if (addToBackStack && currentScreenFactory != null) {
            backStack.addLast(currentScreenFactory!!)
        }
        currentScreenFactory = screenFactory
        screenContainer.removeAllViews()
        screenContainer.addView(screenFactory())
    }

    /**
     * 1つ前の画面へ戻る
     */
    fun goBack(): Boolean {
        val prevFactory = backStack.removeLastOrNull() ?: return false
        currentScreenFactory = prevFactory
        screenContainer.removeAllViews()
        screenContainer.addView(prevFactory())
        return true
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (!goBack()) {
            super.onBackPressed()
        }
    }

    // ==========================================
    // 共通ユーティリティ（設定保存・通知・通信）
    // ==========================================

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
