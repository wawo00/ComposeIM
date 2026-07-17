package com.wally.demo.timsdk.ui.chat.logic

import android.net.Uri
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.wally.demo.timsdk.MyApp
import com.wally.demo.timsdk.base.BaseViewModel
import com.wally.demo.timsdk.base.models.Chat
import com.wally.demo.timsdk.base.models.ImageMessage
import com.wally.demo.timsdk.base.models.LoadMessageResult
import com.wally.demo.timsdk.base.models.Message
import com.wally.demo.timsdk.base.models.MessageState
import com.wally.demo.timsdk.base.models.SystemMessage
import com.wally.demo.timsdk.base.models.TextMessage
import com.wally.demo.timsdk.base.models.TimeMessage
import com.wally.demo.timsdk.logic.ComposeChat
import com.wally.demo.timsdk.provider.MessageProvider.WallyMessageListener
import com.wally.demo.timsdk.tools.CompressImageUtils
import com.wally.demo.timsdk.ui.chat.PreviewActivity
import com.wally.demo.timsdk.ui.friend.FriendProfileActivity
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ChatViewModel(var chat: Chat) : BaseViewModel() {
    private val messageMinInterval = 60 * 1000L //两条消失间隔超过一分钟，中间插入一个发送时间的消息

    private val allMessage = mutableListOf<Message>()
    private val scrollToLatestMessageFlow = MutableSharedFlow<Long>()
    private val messageProvider = ComposeChat.messageProvider

    // 用于显示图片
    private val imageUrlList = mutableListOf<String>()
    var chatPageViewState by mutableStateOf(
        value = ChatPageViewState(
            chat = chat,
            listState = LazyListState(),
            scrollToLatestMessageFlow = scrollToLatestMessageFlow,
            topBarTitle = "",
            messageList = persistentListOf(),
            onClickAvatar = ::onClickAvatar,
            onClickMessage = ::onClickMessage
        )
    )


    var bottomBarViewState by mutableStateOf(
        value = ChatPageBottomBarViewState(
            inputSelector = InputSelectorType.None,
            onInputSelectChanged = ::onInputSelectChanged,
            onSendTextMessage = ::onSendTextMessage,
            onSendImageMessage = ::sendImageMessage
        )
    )

    fun onSendTextMessage(msg: String) {
        viewModelScope.launch {
            val messageChannel = messageProvider.sendText(chat = chat, text = msg)
            handleMessageChannel(messageChannel = messageChannel)
        }
    }

    private fun sendImageMessage(imageUri: Uri) {
        viewModelScope.launch {
            val imageFile = CompressImageUtils.compressImage(
                context = appContext,
                imageUri = imageUri
            )
            val imagePath = imageFile?.absolutePath
            if (imagePath.isNullOrBlank()) {
                showToast("图片不可用，地址获取不到")
            } else {
                val messageChannel = messageProvider.sendImage(chat = chat, imagePath = imagePath)
                handleMessageChannel(messageChannel = messageChannel)
            }
        }
    }


    private suspend fun handleMessageChannel(messageChannel: Channel<Message>) {
        withContext(context = Dispatchers.Main.immediate) {
            lateinit var sendingMessage: Message
            for (message in messageChannel) {
                when (val messageState = message.detail.state) {
                    MessageState.Sending -> {
                        sendingMessage = message
                        attachNewMessage(newMessage = message)
                        forceScrollToLatestMessage()
                        markMessageAsRead()
                    }

                    MessageState.Success -> {
                        resetMessageState(
                            msgId = sendingMessage.detail.msgId,
                            messageState = messageState
                        )
                    }

                    is MessageState.Failed -> {
                        resetMessageState(
                            msgId = sendingMessage.detail.msgId,
                            messageState = messageState
                        )
                        val failReason = messageState.reason
                        if (failReason.isNotBlank()) {
                            showToast(msg = failReason)
                        }
                    }
                }
            }
        }
    }

    private suspend fun resetMessageState(msgId: String, messageState: MessageState) {
        withContext(context = Dispatchers.Main.immediate) {
            val messageIndex = allMessage.indexOfFirst { message ->
                message.detail.msgId == msgId
            }
            if (messageIndex < 0) {
                return@withContext
            }
            val targetMessage = allMessage[messageIndex]
            val messageDetail = targetMessage.detail
            val newMessage = when (targetMessage) {
                is ImageMessage -> {
                    targetMessage.copy(messageDetail = messageDetail.copy(state = messageState))
                }

                is TextMessage -> {
                    targetMessage.copy(messageDetail = messageDetail.copy(state = messageState))
                }

                is SystemMessage, is TimeMessage -> {
                    throw IllegalArgumentException()
                }
            }
            allMessage[messageIndex] = newMessage
            publishMessageList()
        }
    }

    fun onInputSelectChanged(type: InputSelectorType) {
        if (bottomBarViewState.inputSelector != type) {
            bottomBarViewState = bottomBarViewState.copy(inputSelector = type)
        }
    }

    var loadMessageViewState by mutableStateOf(
        value = LoadMessageViewState(
            isRefreshing = false,
            isRefreshFinished = false,
            onExecuteRefresh = ::onLoadMoreMessage
        )
    )

    fun onLoadMoreMessage() {
        viewModelScope.launch {
            // 获得现在的allmessage中最近的一条，去请求历史消息
            val lastMessage = allMessage.lastOrNull { it !is TimeMessage }
            loadMessageViewState = loadMessageViewState.copy(isRefreshing = true)
            var historyMsgs = messageProvider.getHistoryMessage(chat, lastMsg = lastMessage)
            var isLoadFinish = when (historyMsgs) {
                is LoadMessageResult.Success -> {
                    addMessageToFooter(historyMsgs.messageList)
                    historyMsgs.isLoadFinished
                }

                is LoadMessageResult.Failed -> {
                    false
                }

            }
            loadMessageViewState = loadMessageViewState.copy(isRefreshing = false, isRefreshFinished = isLoadFinish)
        }

    }

    /**
     * 新消息都要加到列表数据的结构的底部，不是页面的底部，index =0 表示最新的消息
     */
    private suspend fun addMessageToFooter(newMessageList: List<Message>) {
        if (newMessageList.isEmpty()) {
            return
        }
        withContext(context = Dispatchers.Main.immediate) {
            if (allMessage.isNotEmpty()) {
                if (allMessage[allMessage.size - 1].detail.milliseconds - newMessageList[0].detail.milliseconds > messageMinInterval) {
                    allMessage.add(element = TimeMessage(targetMessage = allMessage[allMessage.size - 1]))
                }
            }
            var filteredMsg = 1
            for (index in newMessageList.indices) {
                val currentMsg = newMessageList[index]
                val preMsg = newMessageList.getOrNull(index + 1)
                allMessage.add(element = currentMsg)
                if (preMsg == null ||
                    currentMsg.detail.milliseconds - preMsg.detail.milliseconds > messageMinInterval ||
                    filteredMsg >= 10
                ) {
                    allMessage.add(element = TimeMessage(targetMessage = currentMsg))
                    filteredMsg = 1
                } else {
                    filteredMsg++
                }
            }
            rebuildImageUrlList()
            publishMessageList()
        }
    }
    //重置了一下
    private fun rebuildImageUrlList() {
        imageUrlList.clear()
        for (index in allMessage.indices.reversed()) {
            val message = allMessage[index]
            if (message is ImageMessage) {
                imageUrlList.add(element = message.previewImageUrl)
            }
        }
    }

    private val messageListener = object : WallyMessageListener {
        override fun onReceiveMessage(message: Message) {
            viewModelScope.launch {
                attachNewMessage(message)
                tryScrollToLatestMessage()
                markMessageAsRead()
            }

        }


    }


    init {
        intTitleText()
        messageProvider.startReceive(chat, messageListener)
        //拉取历史消息
        onLoadMoreMessage()
    }

    private fun intTitleText() {
        viewModelScope.launch {

            var titleText = when (chat) {
                is Chat.C2C -> {
                    ComposeChat.friendShipProvder.getFriendProfile(chat.id)?.showName
                }

                is Chat.Group -> {
                    ComposeChat.groupProvider.getGroupInfo(chat.id)?.name
                }
            }
            chatPageViewState = chatPageViewState.copy(topBarTitle = titleText ?: "未知")
        }


    }

    // 追加新消息
    //todo:需要扩展对图片和第一条消息的支持
    private fun attachNewMessage(newMessage: Message) {

        val firstIndexEntity = allMessage.firstOrNull()
        // 是不是连续十个都没有出现时间类型的消息了，如果是的话，要先追加时间消息
        var isOver10NoTimeMessage = allMessage.take(10).all {
                when (it) {
                    is ImageMessage,
                    is SystemMessage,
                    is TextMessage,
                        -> {
                        true
                    }

                    is TimeMessage -> {
                        false
                    }
                }
            }
        if (firstIndexEntity == null || newMessage.detail.milliseconds - firstIndexEntity.detail.milliseconds > messageMinInterval||isOver10NoTimeMessage) {
            allMessage.add(0, TimeMessage(targetMessage = newMessage))
        }
        allMessage.add(0, newMessage)
        if (newMessage is ImageMessage) {
            imageUrlList.add(element = newMessage.previewImageUrl)
        }
        publishMessageList()
    }

    private fun publishMessageList() {
        chatPageViewState = chatPageViewState.copy(
            messageList = allMessage.toPersistentList()
        )
    }

    private fun markMessageAsRead() {
        messageProvider.cleanUnreadMessageCount(chat)
    }

    //当用户正盯着“最新”的区域看时，新消息来了才自动帮他顶上去；如果他已经翻到后面去看旧消息了，说明他现在不想被新消息打扰，所以就不自动滚动了。
    private suspend fun tryScrollToLatestMessage() {
        if (chatPageViewState.listState.firstVisibleItemIndex <= 1) {
            forceScrollToLatestMessage()
        }
    }

    private suspend fun forceScrollToLatestMessage() {
        withContext(context = Dispatchers.Main.immediate) {
            scrollToLatestMessageFlow.emit(value = System.currentTimeMillis())
        }
    }


    private fun onClickAvatar(msg: Message) {
        FriendProfileActivity.navTo(MyApp.instance, msg.detail.sender.id)
    }

    private fun onClickMessage(msg: Message) {
        //别的也没点击事件
        if (msg is ImageMessage){
            PreviewActivity.navTo(MyApp.instance, imgUrls = imageUrlList, initPosition = imageUrlList.indexOf(msg.previewImageUrl).coerceAtLeast(0))
        }

    }

    override fun onCleared() {
        super.onCleared()
        messageProvider.stopReceive(chat)
        messageProvider.cleanUnreadMessageCount(chat)
    }


}