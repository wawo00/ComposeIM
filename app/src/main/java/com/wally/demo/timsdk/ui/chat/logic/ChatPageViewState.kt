package com.wally.demo.timsdk.ui.chat.logic

import android.net.Uri
import androidx.compose.foundation.lazy.LazyListState
import com.wally.demo.timsdk.base.models.Chat
import com.wally.demo.timsdk.base.models.Message
import kotlinx.collections.immutable.PersistentList
import kotlinx.coroutines.flow.Flow

data class ChatPageViewState(
    val chat: Chat,
    val listState: LazyListState,
    // 有当用户正盯着“最新”的区域看时，新消息来了才自动帮他顶上去；如果他已经翻到后面去看旧消息了，说明他现在不想被新消息打扰，所以就不自动滚动了。
    val scrollToLatestMessageFlow: Flow<Long>,
    val topBarTitle: String,
    val messageList: PersistentList<Message>,
    val onClickAvatar: (message: Message) -> Unit,
    val onClickMessage: (message: Message) -> Unit
)


data class LoadMessageViewState(

    //这有个点比较绕，首先refresh动作是挂载到box上的，通过下拉进行刷新，而刷新会执行加载数据的动作，所以
    // refresh 表示的是ui ，load表示的数据操作，进行了加载历史消息的动作
    var isRefreshing: Boolean,
    var isRefreshFinished: Boolean,  //
    val onExecuteRefresh: () -> Unit // 触发了刷新 (加载)
)

data class ChatPageBottomBarViewState(
    val inputSelector: InputSelectorType,
    val onInputSelectChanged: (InputSelectorType)-> Unit,
    val onSendTextMessage: (text: String) -> Unit,
    val onSendImageMessage: (imageUri: Uri) -> Unit
)


// 上传的消息内容
//
enum class InputSelectorType {
    None,
    Emoji,
    Picture;
}
