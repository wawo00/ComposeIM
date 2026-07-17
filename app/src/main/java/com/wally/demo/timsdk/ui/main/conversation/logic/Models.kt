package com.wally.demo.timsdk.ui.main.conversation.logic

import androidx.compose.foundation.lazy.LazyListState
import com.wally.demo.timsdk.base.models.WallyConversation
import com.wally.demo.timsdk.models.ServerConnectState
import kotlinx.collections.immutable.PersistentList

data class ConversationPageViewState(
    var listState: LazyListState,
    val serverConnectState: ServerConnectState,
    val conversationList: PersistentList<WallyConversation>,
    val onClickConversation: (conversation: WallyConversation) -> Unit,
    val onDeleteConversation: (conversation: WallyConversation) -> Unit,
    val onPinConversation: (conversation: WallyConversation, pin: Boolean) -> Unit,
    val scrollTrigger: Int = 0

)