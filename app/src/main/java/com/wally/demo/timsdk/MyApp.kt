package com.wally.demo.timsdk

import android.app.Application
import com.wally.demo.timsdk.base.datasource.LoginSpPreferences
import com.wally.demo.timsdk.logic.ComposeChat
import com.wally.demo.timsdk.provider.AppThemeProvider

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        instance=this
        ComposeChat.accountProvider.init(application = this)
        AppThemeProvider.init(this)
        LoginSpPreferences.init(application = this)

    }
    companion object{
        lateinit var instance: MyApp
            private set
    }
}