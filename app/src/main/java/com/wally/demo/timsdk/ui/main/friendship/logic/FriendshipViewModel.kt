package com.wally.demo.timsdk.ui.main.friendship.logic

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.wally.demo.timsdk.MyApp
import com.wally.demo.timsdk.base.models.ActionResult
import com.wally.demo.timsdk.base.models.Chat
import com.wally.demo.timsdk.logic.ComposeChat
import com.wally.demo.timsdk.ui.chat.ChatActivity
import com.wally.demo.timsdk.ui.friend.FriendProfileActivity
import com.wally.demo.timsdk.ui.person.logic.PersonProfileViewModel
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

open class FriendshipViewModel : PersonProfileViewModel() {
    private val groupProvider = ComposeChat.groupProvider
    private val friendshipProvider = ComposeChat.friendShipProvder


    var friendshipPageViewState by mutableStateOf(
        value = FriendshipPageViewState(
            listState = LazyListState(
                firstVisibleItemIndex = 0,
                firstVisibleItemScrollOffset = 0
            ),
            joinedGroupList = persistentListOf(),
            friendList = persistentListOf(),
            onItemClick = ::onFriendShipClickItem,
            onClickShowFriendShipDialog = ::onClickShowFriendShipDialog,
            onDismissBottomSheet = ::onDismissBottomSheet,
            onAddFriend = ::onAddFriend,
            onJoinGroup = ::onJoinGroup,
        )
    )
        private set

    init {
        viewModelScope.launch {
            groupProvider.joinedGroupListFlow.collect { joinedGroupList ->
                friendshipPageViewState =
                    friendshipPageViewState.copy(joinedGroupList = joinedGroupList.toPersistentList())
            }
        }
        viewModelScope.launch {
            friendshipProvider.friendListFlow.collect { friendList ->
                friendshipPageViewState = friendshipPageViewState.copy(friendList = friendList.toPersistentList())
            }
        }

        groupProvider.refreshJoinedGroupList()
        friendshipProvider.refreshFriendList("FriendshipViewModel init")
    }


    fun onFriendShipClickItem(id: String, type: FriendShipType) {
        if (type == FriendShipType.FRIEND) {
            FriendProfileActivity.navTo(context = MyApp.instance, id)
        } else {
            ChatActivity.navTo(context = MyApp.instance, chat = Chat.Group(id = id))
        }
    }

    fun onClickShowFriendShipDialog() {
        //显示一个底部的bottom
        friendshipPageViewState = friendshipPageViewState.copy(isShowBottomSheet = true)
    }

    fun onDismissBottomSheet() {
        // 只要把状态改为 false，界面就会消失
        friendshipPageViewState = friendshipPageViewState.copy(isShowBottomSheet = false)
    }

    fun onAddFriend(id: String) {
        viewModelScope.launch {
            showLoading()
            var result = friendshipProvider.addFriend(id)
            hideLoading()
            when (result) {
                ActionResult.Success -> {
                    toast("操作成功，准备跳转")
                    delay(1000)
                    ChatActivity.navTo(MyApp.instance, chat = Chat.C2C(id))
                }

                is ActionResult.Fail -> {
                    toast("操作失败" + result.desc)
                }
            }
        }
    }

    fun onJoinGroup(index: Int) {
        val ids = listOf(
            "@TGS#3SSMB3WHI",
            "@TGS#3VOZA3WHT",
            "@TGS#3W42A3WHP",
            "@TGS#3DMJIK6MS",
            "@TGS#3YCNIK6MC"
        )
        viewModelScope.launch {
            showLoading()
            val result = groupProvider.joinGroup(ids[index])
            hideLoading()
            when (result) {
                ActionResult.Success -> {
                    toast("操作成功，准备跳转")
                    delay(1000)
                    ChatActivity.navTo(MyApp.instance, chat = Chat.Group(ids[index]))
                }

                is ActionResult.Fail -> {
                    toast("操作失败" + result.desc)
                }
            }
        }
    }
}