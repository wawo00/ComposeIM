package com.wally.demo.timsdk.ui.friend

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import com.wally.demo.timsdk.base.BaseActivity
import com.wally.demo.timsdk.ui.friend.logic.FriendProfileViewModel
import com.wally.demo.timsdk.widgets.LoadingDialog

class FriendProfileActivity : BaseActivity() {


    private val friendProfileViewModel by viewModelsInstance {
        FriendProfileViewModel(friendId)
    }

    companion object{
        private var TAG="FriendProfileActivity"
        private const val FRIEND_ID = "keyFriendId"

        fun navTo(context: Context, friendId:String){
            var intent = Intent(context, FriendProfileActivity::class.java)
            if (context !is Activity){
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            intent.putExtra(FRIEND_ID,friendId)
            context.startActivity(intent)
        }


    }

    val friendId by lazy{
        intent.getStringExtra(FRIEND_ID) ?:""
    }



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FriendProfileScreen(pageViewState = friendProfileViewModel.pageViewState)
            SetFriendRemarkDialog(viewState = friendProfileViewModel.remarkDialogViewState)
            DeleteFriendDialog(viewState = friendProfileViewModel.deleteFriendDialogViewState)
            LoadingDialog(viewState = friendProfileViewModel.loadingDialogViewState)
        }
    }
}