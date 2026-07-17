package com.wally.demo.timsdk.ui.main

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.wally.demo.timsdk.base.BaseActivity
import com.wally.demo.timsdk.ui.main.logic.MainViewModel

class MainActivity : BaseActivity() {
    private val mainViewModel by viewModels<MainViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MainScreen(
                mainPageDrawerViewState = mainViewModel.mainPageDrawerViewState,
                conversationPageViewState = mainViewModel.conversationPageViewState,
                friendshipPageViewState = mainViewModel.friendshipPageViewState,
                personProfilePageViewState = mainViewModel.profilePageViewState
            )
        }
    }
}

