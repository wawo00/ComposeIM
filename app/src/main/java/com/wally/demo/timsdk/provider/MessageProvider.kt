package com.wally.demo.timsdk.provider

import android.graphics.BitmapFactory
import com.tencent.imsdk.v2.V2TIMAdvancedMsgListener
import com.tencent.imsdk.v2.V2TIMManager
import com.tencent.imsdk.v2.V2TIMMessage
import com.tencent.imsdk.v2.V2TIMSendCallback
import com.tencent.imsdk.v2.V2TIMValueCallback
import com.wally.demo.timsdk.AppCoroutineScope
import com.wally.demo.timsdk.R
import com.wally.demo.timsdk.base.models.Chat
import com.wally.demo.timsdk.base.models.ImageMessage
import com.wally.demo.timsdk.base.models.LoadMessageResult
import com.wally.demo.timsdk.base.models.Message
import com.wally.demo.timsdk.base.models.MessageDetail
import com.wally.demo.timsdk.base.models.MessageState
import com.wally.demo.timsdk.base.models.PersonProfile
import com.wally.demo.timsdk.base.models.SystemMessage
import com.wally.demo.timsdk.base.models.TextMessage
import com.wally.demo.timsdk.base.models.TimeMessage
import com.wally.demo.timsdk.base.proxy.Converters
import com.wally.demo.timsdk.tools.StringResources.getString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.lang.ref.SoftReference
import kotlin.coroutines.resume
import kotlin.random.Random

/**
 * @author Wally(25054984)
 * @since 2026/7/9
 * @email wanlei@haier.com
 * @desciption 消息的内容提供者
 */
object MessageProvider {

    interface WallyMessageListener {
        fun onReceiveMessage(message: Message)
    }

    val msgListenerMap = mutableMapOf<String, SoftReference<WallyMessageListener>>()


    init {
        // 追加回调，用于获得新消息
        V2TIMManager.getMessageManager().addAdvancedMsgListener(object : V2TIMAdvancedMsgListener() {

            //获得新的消息
            override fun onRecvNewMessage(msg: V2TIMMessage) {
                val partId = msg.groupID ?: msg.userID ?: ""
                var listener = msgListenerMap[partId]
                val actualListener = listener?.get()
                if (actualListener != null) {
                    var message = Converters.convertMessage(timMessage = msg)
                    actualListener.onReceiveMessage(message)
                } else {
                    msgListenerMap.remove(partId)
                }
            }
        })
    }

    suspend fun getHistoryMessage(chat: Chat, lastMsg: Message?): LoadMessageResult {
        val chatId = chat.id
        val count = 60
       return suspendCancellableCoroutine { coroutine ->

            val callback = object : V2TIMValueCallback<List<V2TIMMessage>> {
                override fun onSuccess(list: List<V2TIMMessage>) {
                    coroutine.resume(value= LoadMessageResult.Success(messageList =  Converters.convertMessage(messageList = list),
                        isLoadFinished = list.size< count))
                }

                override fun onError(errorCode: Int, errorMsg: String?) {
                    coroutine.resume(value = LoadMessageResult.Failed(reason = errorMsg ?: "Unknown Error"))
                }

            }

            when (chat) {
                is Chat.C2C -> {
                    V2TIMManager.getMessageManager().getC2CHistoryMessageList(
                        chatId,
                        count,
                        lastMsg?.tag  as?  V2TIMMessage,
                        callback
                    )

                }

                is Chat.Group -> {
                    V2TIMManager.getMessageManager().getGroupHistoryMessageList(
                        chatId,
                        count,
                        lastMsg?.tag as? V2TIMMessage,
                        callback
                    )
                }
            }
        }

    }

    fun startReceive(chat: Chat, listener: WallyMessageListener) {
        msgListenerMap.remove(chat.id)
        msgListenerMap[chat.id] = SoftReference(listener)
        removeUselessListener()
    }

    fun stopReceive(chat: Chat){
        msgListenerMap.remove(chat.id)
        removeUselessListener()
    }
    /**
     * 去掉没用的listener
     */
    private fun removeUselessListener() {
        var filter=msgListenerMap.filter { entity-> entity.value.get() == null }
        for (entry in filter){
            msgListenerMap.remove(entry.key)
        }
    }

    //取消所有未读
     fun cleanUnreadMessageCount(chat: Chat) {
        V2TIMManager.getConversationManager().cleanConversationUnreadMessageCount(
            Converters.getConversationKey(chat = chat),
            0,
            0,
            null
        )
    }

    //=======================用于发送消息=====================


     suspend fun sendText(chat: Chat, text: String): Channel<Message> {
        val localTempMessage =
            TextMessage(
                messageDetail = generatePreSendMessageDetail(),
                text = text
            )
        val createdMessage = V2TIMManager.getMessageManager().createTextMessage(text)
        return sendMessage(
            chat = chat,
            timMessage = createdMessage,
            localTempMessage = localTempMessage
        )
    }
    private suspend fun sendMessage(
        chat: Chat,
        timMessage: V2TIMMessage,
        localTempMessage: Message
    ): Channel<Message> {
        val messageChannel = Channel<Message>(capacity = 2)
        val c2cId: String
        val groupId: String
        when (chat) {
            is Chat.C2C -> {
                c2cId = chat.id
                groupId = ""
            }

            is Chat.Group -> {
                c2cId = ""
                groupId = chat.id
            }
        }
        messageChannel.send(localTempMessage)
        V2TIMManager.getMessageManager().sendMessage(
            timMessage,
            c2cId,
            groupId,
            V2TIMMessage.V2TIM_PRIORITY_HIGH,
            false,
            null,
            object : V2TIMSendCallback<V2TIMMessage> {
                override fun onSuccess(messsage: V2TIMMessage) {
                    AppCoroutineScope.launch {
                        val convertMessage = Converters.convertMessage(timMessage = messsage)
                        messageChannel.send(element = convertMessage)
                        messageChannel.close()
                    }
                }

                override fun onError(code: Int, desc: String?) {
                    AppCoroutineScope.launch {
                        messageChannel.send(
                            element = localTempMessage.resetToFailed(
                                failReason = getString(
                                    resId = R.string.error_load_message,
                                    code,
                                    desc ?: ""
                                )
                            )
                        )
                        messageChannel.close()
                    }
                }

                override fun onProgress(progress: Int) {

                }
            })
        return messageChannel
    }


     suspend fun sendImage(chat: Chat, imagePath: String): Channel<Message> {
        return withContext(context = Dispatchers.Default) {
            val options = BitmapFactory.Options()
            options.inJustDecodeBounds = true
            BitmapFactory.decodeFile(imagePath, options)
            val localTempMessage = ImageMessage(
                messageDetail = generatePreSendMessageDetail(),
                original = ImageMessage.ImageElement(
                    width = options.outWidth,
                    height = options.outHeight,
                    url = imagePath
                ),
                large = null,
                thumb = null
            )
            val createdMessage = V2TIMManager.getMessageManager().createImageMessage(imagePath)
            sendMessage(
                chat = chat,
                timMessage = createdMessage,
                localTempMessage = localTempMessage
            )
        }
    }

    private suspend fun generatePreSendMessageDetail(): MessageDetail {
        return MessageDetail(
            msgId = generateMessageId(),
            milliseconds = generateMessageTimestamp(),
            state = MessageState.Sending,
            sender = Converters.getSelfProfile() ?: PersonProfile.Empty,
            isOwnMessage = true
        )
    }

    private fun generateMessageId(): String {
        return (System.currentTimeMillis() + Random.nextInt(from = 1024, until = 2048)).toString()
    }

    private fun generateMessageTimestamp(): Long {
        return V2TIMManager.getInstance().serverTime * 1000L
    }


}

private fun Message.resetToFailed(failReason: String): Message {
    val failedState = MessageState.Failed(reason = failReason)
    return when (this) {
        is TextMessage -> {
            this.copy(messageDetail = this.detail.copy(state = failedState))
        }

        is ImageMessage -> {
            this.copy(messageDetail = this.detail.copy(state = failedState))
        }

        is TimeMessage -> {
            throw IllegalArgumentException()
        }

        is SystemMessage -> {
            throw IllegalArgumentException()
        }
    }
}
