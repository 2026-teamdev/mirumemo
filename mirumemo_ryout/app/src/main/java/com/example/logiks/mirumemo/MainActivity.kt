package com.example.logiks.mirumemo

import android.os.Bundle
import android.os.SystemClock
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        val startTime = SystemClock.uptimeMillis()

        // 起動直後から、テーマに指定されたロゴを表示
        val splashScreen = installSplashScreen()

        super.onCreate(savedInstanceState)

        // ログイン画面を準備
        setContentView(R.layout.activity_main)

        // 起動処理を含め、約2秒間はロゴを表示
        splashScreen.setKeepOnScreenCondition {
            SystemClock.uptimeMillis() - startTime < 2000L
        }
    }
}