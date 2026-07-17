package com.wally.demo.timsdk.base

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.lifecycle.ViewModel
import com.wally.demo.timsdk.MyApp
import com.wally.demo.timsdk.widgets.LoadingDialogViewState

open class BaseViewModel : ViewModel() {

    val appContext: Context = MyApp.instance

    val loadingDialogViewState = LoadingDialogViewState()
    fun showLoading(isCanCancel: Boolean =false){
        loadingDialogViewState.show(isCanCancel)
    }

    fun hideLoading(){
        loadingDialogViewState.dismiss()
    }


    protected fun showToast(msg: String) {
        Toast.makeText(appContext, msg, Toast.LENGTH_SHORT).show()
    }

    inline fun <reified T : Activity> Context.startActivity() {
        val intent = Intent(this, T::class.java)
        if (this !is Activity) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(intent)
    }


    fun toast(msg:String){
        Toast.makeText(MyApp.instance, msg, Toast.LENGTH_SHORT).show()
    }
}