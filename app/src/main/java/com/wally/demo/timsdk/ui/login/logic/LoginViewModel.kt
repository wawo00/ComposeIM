package com.wally.demo.timsdk.ui.login.logic

import android.app.Activity
import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.viewModelScope
import com.wally.demo.timsdk.ui.main.MainActivity
import com.wally.demo.timsdk.base.BaseViewModel
import com.wally.demo.timsdk.base.datasource.LoginSpPreferences
import com.wally.demo.timsdk.base.models.ActionResult
import com.wally.demo.timsdk.logic.ComposeChat
import kotlinx.coroutines.launch

class LoginViewModel : BaseViewModel() {

    var loginPageViewState by mutableStateOf(
        value = buildLoginPageViewState()
    )
        private set


    private fun buildLoginPageViewState(): LoginPageViewState {
        val lastLoginUserId = LoginSpPreferences.lastLoginUserId
        var userIdTextField = TextFieldValue(
            text = lastLoginUserId,
            selection = TextRange(lastLoginUserId.length)
        )
        val autoLogin=lastLoginUserId.isNotBlank()&& LoginSpPreferences.isAutoLoginEnabled
        return LoginPageViewState(
            userId=userIdTextField,
            isPanelVisible=!autoLogin,
            onUserIdInputChanged=::usrIdChange,
            onClickLogin= :: clickLogin,
        )

    }

    fun usrIdChange(userId: TextFieldValue){
        var orignalText=userId.text.trim()
        if (orignalText.length <= 12) {
            loginPageViewState = loginPageViewState.copy(
                userId = userId
            )
        }
    }
    fun clickLogin(activity: Activity){
        viewModelScope.launch {
            var userId=loginPageViewState.userId.text
            if(userId.isBlank()){
                showToast("用户名缺失")
                return@launch
            }
            showLoading()
            val success = login(userId)
            hideLoading()
            if (success) {
                goToMainActivity(activity)
            }
        }
    }

    fun tryAutoLogin(activity: Activity){
        val lastLoginUserId = LoginSpPreferences.lastLoginUserId
        val autoLogin=lastLoginUserId.isNotBlank()&& LoginSpPreferences.isAutoLoginEnabled
        if (autoLogin){
            viewModelScope.launch {
                showLoading()
                var result=login(lastLoginUserId)
                if (result){
                    goToMainActivity(activity)
                }else{
                    loginPageViewState = loginPageViewState.copy(isPanelVisible = true)
                }
            }
        }
    }


    private suspend  fun logOut() {
        var result= ComposeChat.accountProvider.logout()
        when (result) {
            is ActionResult.Success -> {
                LoginSpPreferences.onUserLogout()
            }
            is ActionResult.Fail -> {
                showToast(msg = result.desc)
            }
        }
    }
    private suspend fun login(userId: String): Boolean {
        var userIdForm = userId.trim().lowercase()
        var result = ComposeChat.accountProvider.login(userIdForm)
        return when (result) {
            is ActionResult.Success -> {
                LoginSpPreferences.onUserLogin(userIdForm)
                true
            }

            is ActionResult.Fail -> {
                showToast(msg = result.desc)
                false
            }
        }
    }

    fun goToMainActivity(activity: Activity){
        activity.startActivity(Intent(activity, MainActivity::class.java))
        activity.finish()
    }


}