package com.akbash.task4startservice

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SecondService : Service() {

    private val coroutineScope = CoroutineScope(Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()

    //        startForeground(NOTIFICATION_ID, createNotification("SecondService ожидает 40 сек..."))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("SERVICE_TAG", "SecondService start (Foreground)")

        coroutineScope.launch {
            // Ждем 40 секунд на фоновом потоке
            for (i in 1..40) {
                delay(1000)
                Log.d("SERVICE_TAG", "SecondService таймер: $i из 40 сек")
            }

            Log.d("SERVICE_TAG", "40 секунд прошло! Открываем MainActivity из приложения задания3...")
            openTargetActivity()

            stopSelf()
        }

        return START_NOT_STICKY
    }

    private fun openTargetActivity() {
        try {

            val intent = Intent().apply {
                component = ComponentName(
                    "com.akbash.squarecalculator",
                    "com.akbash.squarecalculator.MainActivity"
                )

                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (e: Exception) {
            Log.e("SERVICE_TAG", "Не удалось открыть Activity: ${e.message}")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        coroutineScope.cancel()
        Log.d("SERVICE_TAG", "SecondService уничтожен")
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Фоновая работа",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(text: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Выполнение долгой задачи")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "second_service_channel"
        private const val NOTIFICATION_ID = 201

        fun newIntent(context: Context): Intent {
            return Intent(context, SecondService::class.java)
        }
    }
}