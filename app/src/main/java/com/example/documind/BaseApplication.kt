package com.example.documind

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.cloudinary.android.MediaManager
import dagger.hilt.android.HiltAndroidApp

const val CHANNEL_ID = "Profile_Upload_Channel_id"
const val CHANNEL_NAME = "Profile_Upload_Channel"

@HiltAndroidApp
class BaseApplication: Application(){

    override fun onCreate() {
        super.onCreate()

        val config: HashMap<String, String> = HashMap()
        config["cloud_name"] = "djbue6bwd"
        config["api_key"] = "335967877378363"
        config["api_secret"] = "3tmSrXaq8ZASslEH-VxnQtn4o08"

        MediaManager.init(this,config)

        if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.O){

            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Shows notification when uploading profile image"
            }

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)

        }

    }

}