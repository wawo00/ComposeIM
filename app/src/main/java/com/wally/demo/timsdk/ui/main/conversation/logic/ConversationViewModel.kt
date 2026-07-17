package com.wally.demo.timsdk.ui.main.conversation.logic

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.wally.demo.timsdk.MyApp
import com.wally.demo.timsdk.base.models.ActionResult
import com.wally.demo.timsdk.base.models.Chat
import com.wally.demo.timsdk.base.models.ConversationType
import com.wally.demo.timsdk.base.models.WallyConversation
import com.wally.demo.timsdk.logic.ComposeChat
import com.wally.demo.timsdk.models.ServerConnectState
import com.wally.demo.timsdk.ui.chat.ChatActivity
import com.wally.demo.timsdk.ui.main.friendship.logic.FriendshipViewModel
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.launch

open class ConversationViewModel : FriendshipViewModel() {

    val conversationProvider = ComposeChat.conversationProvider


    var conversationPageViewState by mutableStateOf(
        value = ConversationPageViewState(
            listState = LazyListState(),
            serverConnectState = ServerConnectState.Idle,
            conversationList = persistentListOf(),
            onClickConversation = ::onClickConversation,
            onDeleteConversation = ::deleteConversation,
            onPinConversation = ::pinConversation
        )
    )
        private set

    init {

        viewModelScope.launch {
            launch {
                conversationProvider.conversationList.collect { list ->
                    conversationPageViewState =
                        conversationPageViewState.copy(conversationList = list.toPersistentList())

                }
            }

            launch {
               ComposeChat.accountProvider.serverConnectStateFlow.collect { connectState ->
                    conversationPageViewState =
                        conversationPageViewState.copy(serverConnectState = connectState)
                }
            }


        }
        conversationProvider.refreshList("init")
    }


    private fun onClickConversation(conversation: WallyConversation) {
        when (conversation.type) {
            ConversationType.C2C -> {
                ChatActivity.navTo(
                    context = MyApp.instance,
                    chat = Chat.C2C(id = conversation.id)
                )
            }

            ConversationType.Group -> {
                ChatActivity.navTo(
                    context = MyApp.instance,
                    chat = Chat.Group(id = conversation.id)
                )
            }
        }
    }

    private fun deleteConversation(conversation: WallyConversation) {
        viewModelScope.launch {
            val result = when (conversation.type) {
                ConversationType.C2C -> {
                    conversationProvider.deleteC2CConversation(userId = conversation.id)
                }

                ConversationType.Group -> {
                    conversationProvider.deleteGroupConversation(groupId = conversation.id)
                }
            }
            when (result) {
                is ActionResult.Success -> {
                    showToast(msg = "操作成功")
                }

                is ActionResult.Fail -> {
                    showToast(msg = result.desc)
                }
            }
        }
    }

    private fun pinConversation(conversation: WallyConversation, pin: Boolean) {
        viewModelScope.launch {
            when (val result = conversationProvider.pinConversation(
                conversation = conversation,
                pin = pin
            )) {
                is ActionResult.Fail -> {
                    showToast(msg = result.desc)
                }

                is ActionResult.Success -> {
                    showToast(msg = "操作成功")
                    conversationPageViewState = conversationPageViewState.copy(
                        scrollTrigger = conversationPageViewState.scrollTrigger + 1
                    )
                }
            }
        }
    }
}