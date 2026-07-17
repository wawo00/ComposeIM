package com.wally.demo.timsdk.ui.login

import android.os.Bundle
import androidx.activity.viewModels
import com.wally.demo.timsdk.base.BaseActivity
import com.wally.demo.timsdk.ui.login.logic.LoginViewModel
import com.wally.demo.timsdk.widgets.LoadingDialog

class LoginActivity : BaseActivity() {

    private val loginViewModel by viewModels <LoginViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LoginScreen(pageVS= loginViewModel.loginPageViewState)
            LoadingDialog(viewState = loginViewModel.loadingDialogViewState)
        }
        loginViewModel.tryAutoLogin(this)
    }

}