package com.wally.demo.timsdk.ui.login.logic

import android.app.Activity
import androidx.compose.ui.text.input.TextFieldValue

data class LoginPageViewState (
    val userId:TextFieldValue,
    val isPanelVisible: Boolean, // 是不是自动登录，自动登录不显示登录页面
    val onUserIdInputChanged: (userId: TextFieldValue) -> Unit,
    val onClickLogin:(activity: Activity) ->Unit
)
