package com.wally.demo.timsdk.base.models

sealed class UIEvent {
    data class ShowToast(val msg: String) : UIEvent()
    data class NavigateTo(val screen: String) : UIEvent()
    object showLoading : UIEvent()
    object hideLoading : UIEvent()
    object showDialog : UIEvent()
}