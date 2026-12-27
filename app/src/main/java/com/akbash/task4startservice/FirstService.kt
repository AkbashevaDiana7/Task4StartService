package com.akbash.task4startservice

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class FirstService : Service() {

    private val coroutineScope = CoroutineScope(Dispatchers.Default)

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("SERVICE_TAG", "FirstService запущен")

        coroutineScope.launch {

            for (i in 1..5) {
                delay(1000)
                Log.d("SERVICE_TAG", "FirstService работает: $i сек")
            }

            Log.d("SERVICE_TAG", "FirstService запускает SecondService...")

//            ContextCompat.startForegroundService(
//                this@FirstService,
//                SecondService.newIntent(this@FirstService)
//            )
            startService(SecondService.newIntent(this@FirstService))

            stopSelf()
        }

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        coroutineScope.cancel()
        Log.d("SERVICE_TAG", "FirstService уничтожен")
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        fun newIntent(context: Context): Intent {
            return Intent(context, FirstService::class.java)
        }
    }
}