package com.wally.demo.timsdk.ui.login

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.CombinedModifier
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wally.demo.timsdk.ui.login.logic.LoginPageViewState
import com.wally.demo.timsdk.ui.login.logic.LoginViewModel

@Composable
fun LoginScreen(pageVS: LoginPageViewState) { //todo:这种viewstate的作用是什么，不是用的话是什么样子
    val localActivity = LocalActivity.current
    val localKeyboardController = LocalSoftwareKeyboardController.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        TextField(
            value = pageVS.userId,
            onValueChange = pageVS.onUserIdInputChanged,
            label = { Text("Username") }
        )
        Button(onClick = {
            localActivity?.let {
                pageVS.onClickLogin(it)
            }
            localKeyboardController?.hide()
        }) {
            Text("Login")
        }
    }
}

