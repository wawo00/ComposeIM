package com.wally.demo.timsdk.widgets

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class LoadingDialogViewState(
    val isVisiable: MutableState<Boolean> = mutableStateOf<Boolean>(false),
    val isCancelable :  MutableState<Boolean> =mutableStateOf<Boolean>(false)
){
    fun show(isCancelable: Boolean =false){
        this.isCancelable.value=isCancelable
        isVisiable.value=true

    }

    fun dismiss(){
        isVisiable.value=false
    }
}


@Composable
fun LoadingDialog(modifier: Modifier = Modifier,viewState: LoadingDialogViewState){
    // todo:这里使用了动画，AnimatedVisibility
    AnimatedVisibility(visible = viewState.isVisiable.value) {
        BackHandler(
            enabled = !viewState.isCancelable.value,
            onBack = {}
        )
        Box(modifier=modifier.fillMaxSize()){
            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
        }
    }

}