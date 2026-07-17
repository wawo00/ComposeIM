package com.wally.demo.timsdk.ui.group

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.wally.demo.timsdk.base.BaseActivity
import com.wally.demo.timsdk.ui.group.logic.GroupProfileViewModel
import com.wally.demo.timsdk.widgets.LoadingDialog

class GroupProfileActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GroupProfileScreen(viewModel.pageViewState)
            LoadingDialog(viewState = viewModel.loadingDialogViewState)
        }
    }

    companion object{
        val KEY_ID="KEY_ID"
        fun navTo(cxt: Context, groupId:String){
            val  intent= Intent(cxt,GroupProfileActivity::class.java)
            intent.putExtra(KEY_ID,groupId)
            if (cxt !is  Activity){
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            cxt.startActivity(intent)
        }
    }

    private val viewModel by viewModelsInstance {
        GroupProfileViewModel(groupId)
    }
    private val groupId by lazy { intent.getStringExtra(KEY_ID) ?: "" }

}