package com.wally.demo.timsdk.ui.friend.logic

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.wally.demo.timsdk.MyApp
import com.wally.demo.timsdk.base.BaseViewModel
import com.wally.demo.timsdk.base.models.ActionResult
import com.wally.demo.timsdk.base.models.Chat
import com.wally.demo.timsdk.logic.ComposeChat
import com.wally.demo.timsdk.ui.chat.ChatActivity
import com.wally.demo.timsdk.ui.main.MainActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class FriendProfileViewModel(val friendId:String) : BaseViewModel(){
    val friendProvider= ComposeChat.friendShipProvder

    // 包括下面几个能力 ： 删除，添加备注，开始聊天，获得用户信息

    var pageViewState by mutableStateOf(
        value = FriendProfilePageViewState(
            personProfile = null,
            isMe = false,
            isFriend = false,
            onClickSetFriendRemark = ::showSetFriendRemarkDialog,
            onClickAddFriend = ::addFriend,
            onClickDeleteFriend = ::showDeleteFriendDialog,
            onClickChat = ::openChat
        )

    )
        private set


    var remarkDialogViewState by mutableStateOf(
        value = SetFriendRemarkDialogViewState(
            isVisible = false,
            remark = "",
            onDismissDialog = ::dismissSetFriendRemarkDialog,
            onSetFriendRemark = ::setFriendRemark
        )
    )
        private set

    var deleteFriendDialogViewState by mutableStateOf(
        value = DeleteFriendDialogViewState(
            isVisible = false,
            onDismissDialog = ::dismissDeleteFriendDialog,
            onDeleteFriend = ::confirmDeleteFriend
        )
    )
        private set


    init {
        getFriendProfile()
    }

    private fun addFriend() {
        viewModelScope.launch {
            when (val result = friendProvider.addFriend(friendId)) {
                is ActionResult.Success -> {
                    delay(timeMillis = 400L)
                    getFriendProfile()
                    showToast("操作成功")
                }

                is ActionResult.Fail -> {
                    showToast(msg = result.desc)
                }
            }
        }
    }



    fun confirmDeleteFriend(){
        viewModelScope.launch {
          var result=  friendProvider.deleteFriend(friendId)
            when(result){
                is ActionResult.Success -> {
                    showToast("操作成功")
                    friendProvider.refreshFriendList("FriendProfileViewModel deleted success")
                    MyApp.instance.startActivity<MainActivity>()
                }
                is ActionResult.Fail -> {
                    showToast("删除失败 :${result.desc}")
                }
            }
        }
    }

    fun setFriendRemark(remark: String) {
        viewModelScope.launch {
            showLoading()
            val result = friendProvider.setFriendRemark(friendId, remark)
            hideLoading()
            when (result) {
                is ActionResult.Success -> {
                    showToast("修改成功")
                    delay(300)
                    getFriendProfile()
                    dismissSetFriendRemarkDialog()
                }
                is ActionResult.Fail -> {
                    showToast("修改失败: ${result.desc}")
                }
            }
        }
    }

    fun getFriendProfile() {
        viewModelScope.launch {
            showLoading()
            var result=friendProvider.getFriendProfile(friendId)
            if (result==null){
                pageViewState= pageViewState.copy(personProfile = null)
            }else{
                val selfId= ComposeChat.accountProvider.personProfileFlow.value.id
                val isMe=selfId.isBlank() || selfId==friendId
                pageViewState= pageViewState.copy(
                    personProfile = result,
                    isMe =isMe,
                    isFriend = if(isMe) false else result.isFriend
                )
                remarkDialogViewState=remarkDialogViewState.copy(
                    isVisible = false,
                    remark = result.remark
                )
            }
            hideLoading()
        }
    }

    // 用于ui显示
    fun dismissSetFriendRemarkDialog(){
        remarkDialogViewState=remarkDialogViewState.copy(isVisible = false)
    }
    private fun showSetFriendRemarkDialog() {
        remarkDialogViewState = remarkDialogViewState.copy(isVisible = true)
    }

    private fun showDeleteFriendDialog() {
        deleteFriendDialogViewState = deleteFriendDialogViewState.copy(isVisible = true)
    }

    private fun dismissDeleteFriendDialog() {
        deleteFriendDialogViewState = deleteFriendDialogViewState.copy(isVisible = false)
    }
    private fun openChat() {
        showToast("跟${friendId} 去唠嗑}")
        ChatActivity.navTo(context = MyApp.instance, chat = Chat.C2C(id = friendId))
    }


}